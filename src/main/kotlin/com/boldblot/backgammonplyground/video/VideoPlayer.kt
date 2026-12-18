package com.boldblot.backgammonplyground.video

import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.core.Stamp
import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.log2

data class PlayerState(
    /** The file playing, as a place in the list; -1 with no files. */
    val file: Int = -1,
    val fileCount: Int = 0,
    val fileName: String = "",
    /** Position and length within the file, in milliseconds. */
    val ms: Long = 0,
    val length: Long = 0,
    val paused: Boolean = true,
    val speed: Double = 1.0,
    /** Display dimensions of the current video (0 until loaded). */
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    /** Why the current file does not play. */
    val error: String? = null,
)

/** A picture of the video, as large as the panel asked for, black around it where the shapes differ. */
class VideoFrame(val bitmap: Bitmap, val number: Long)

/**
 * A video made of one or more files played one after the other, decoded by libmpv into pictures in memory (no window of its
 * own), so that the same picture can be drawn in the main window or in another. All calls to libmpv are made on the player's
 * own thread; the functions here only ask.
 *
 * @param silent no sound (tests).
 */
class VideoPlayer(private val silent: Boolean = false) : AutoCloseable {

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private val _frame = MutableStateFlow<VideoFrame?>(null)
    val frame: StateFlow<VideoFrame?> = _frame.asStateFlow()

    /** Where the video is, or null with no file. */
    val position: Stamp? get() = _state.value.let { if (it.file < 0) null else Stamp(it.file, it.ms) }

    private val requests = ConcurrentLinkedQueue<() -> Unit>()
    @Volatile private var closed = false
    @Volatile private var width = 640
    @Volatile private var height = 360

    // Only the player's thread from here.
    private var mpv: Pointer? = null
    private var render: Pointer? = null
    private lateinit var lib: LibMpv
    private var files: List<String> = emptyList()
    private var file = -1
    private var loaded = false
    /** Where to go once the file is loaded, in seconds; negative: from the end. */
    private var startAt = 0.0
    private var playing = false
    private var zoom = 1.0
    private var panX = 0.0
    private var panY = 0.0
    /**
     * Where the last seek is going, in ms (negative: from the end, the length not being known yet), until mpv gets there.
     * Meanwhile it still reports where it was, which the next jump must not start from.
     */
    private var target: Long? = null
    private var targetSince = 0L

    private val thread: Thread?

    /** Null when the player can start, else why not. */
    val unavailable: String? = if (LibMpv.load.isSuccess) null else LibMpv.missingText

    init {
        thread = if (unavailable != null) null else Thread(::run, "video").apply { isDaemon = true; start() }
        LibMpv.load.exceptionOrNull()?.let { AppLog.i("libmpv did not load: ${it.message}") }
    }

    private fun ask(request: () -> Unit) {
        if (thread != null && !closed) requests.add(request)
    }

    /** The video's files; the one playing keeps playing if it is still among them, else the first is opened, paused. */
    fun setFiles(list: List<String>) = ask {
        val current = files.getOrNull(file)
        files = list
        val at = list.indexOf(current)
        if (current != null && at >= 0) {
            file = at
            publishFile()
        } else if (list.isEmpty()) {
            file = -1
            loaded = false
            target = null
            command("stop")
            _state.value = PlayerState()
            _frame.value = null
        } else {
            playing = false
            open(0, 0.0)
        }
    }

    fun setSize(w: Int, h: Int) {
        width = w.coerceIn(16, 3840)
        height = h.coerceIn(16, 2160)
    }

    fun playPause() = ask {
        if (file < 0) return@ask
        // Played to the very end: from the start of the list again.
        if (!playing && file == files.lastIndex && property("eof-reached") == "yes") open(0, 0.0)
        playing = !playing
        set("pause", if (playing) "no" else "yes")
        _state.update { it.copy(paused = !playing) }
    }

    fun pause() = ask {
        playing = false
        set("pause", "yes")
        _state.update { it.copy(paused = true) }
    }

    fun setSpeed(speed: Double) = ask {
        set("speed", speed.toString())
        _state.update { it.copy(speed = speed) }
    }

    /** Sets [zoom] (clamped to 1.0..8.0) and pan offsets in fractions of the scaled video size. */
    fun setView(zoom: Double, panX: Double, panY: Double) = ask {
        this.zoom = zoom.coerceIn(1.0, 8.0)
        this.panX = panX
        this.panY = panY
        applyView()
    }

    /** [ms] forwards or back, into the file next door when it goes past this one's end. */
    fun jump(ms: Long) = ask {
        if (file < 0) return@ask
        val going = target
        if (going != null && going < 0) {
            // Still loading the file before at a place counted from its end.
            val back = going + ms
            when {
                back < 0 -> open(file, back / 1000.0)
                file < files.lastIndex -> open(file + 1, back / 1000.0)
            }
            return@ask
        }
        val at = if (loaded && going == null) ((property("time-pos")?.toDoubleOrNull() ?: 0.0) * 1000).toLong() else _state.value.ms
        val length = _state.value.length
        val to = at + ms
        when {
            to < 0 && file > 0 -> open(file - 1, to / 1000.0)
            length > 0 && to >= length && file < files.lastIndex -> open(file + 1, (to - length) / 1000.0)
            else -> seekWithin(to.coerceAtLeast(0) / 1000.0)
        }
    }

    fun seek(to: Stamp) = ask {
        if (to.file !in files.indices) return@ask
        if (to.file != file) open(to.file, to.ms / 1000.0) else seekWithin(to.ms / 1000.0)
    }

    /** The place [globalMs] of a recording in several files, on [map] (the lengths of the files given to [setFiles]). */
    fun seekGlobal(globalMs: Long, map: TimelineMap) = seek(map.toStamp(globalMs))

    /** One picture forwards or back; the video stops. */
    fun step(forward: Boolean) = ask {
        if (file < 0) return@ask
        playing = false
        target = null
        command(if (forward) "frame-step" else "frame-back-step")
        _state.update { it.copy(paused = true) }
    }

    override fun close() {
        if (closed) return
        closed = true
        thread?.join(2000)
    }

    // ---- the player's thread ---------------------------------------------------------

    private fun open(index: Int, seconds: Double) {
        file = index
        startAt = seconds
        loaded = false
        // As a property, not an argument of loadfile, which changed between mpv versions. "-2" is two seconds before the end.
        set("start", if (seconds < 0) "%.3f".format(java.util.Locale.ROOT, seconds) else "+%.3f".format(java.util.Locale.ROOT, seconds))
        set("pause", if (playing) "no" else "yes")
        val path = files[index]
        publishFile()
        if (!File(path).isFile) {
            target = null
            command("stop")
            _frame.value = null
            _state.update { it.copy(error = "The file is not there: $path", length = 0, ms = 0, videoWidth = 0, videoHeight = 0) }
            return
        }
        _state.update { it.copy(error = null, ms = (seconds * 1000).toLong().coerceAtLeast(0), length = 0, videoWidth = 0, videoHeight = 0) }
        going((seconds * 1000).toLong())
        command("loadfile", path, "replace")
    }

    private fun going(ms: Long) {
        target = ms
        targetSince = System.nanoTime() / 1_000_000
    }

    private fun publishFile() {
        _state.update { it.copy(file = file, fileCount = files.size, fileName = files.getOrNull(file)?.let { p -> File(p).name }.orEmpty()) }
    }

    private fun seekWithin(seconds: Double) {
        if (!loaded) open(file, seconds)
        else {
            command("seek", "%.3f".format(java.util.Locale.ROOT, seconds), "absolute+exact")
            going((seconds * 1000).toLong().coerceAtLeast(0))
            _state.update { it.copy(ms = (seconds * 1000).toLong().coerceAtLeast(0)) }
        }
    }

    private fun applyView() {
        set("video-zoom", log2(zoom).toString())
        set("video-pan-x", panX.toString())
        set("video-pan-y", panY.toString())
    }

    private fun command(vararg args: String) {
        val m = mpv ?: return
        lib.mpv_command_async(m, 0, arrayOf(*args))
    }

    private fun set(name: String, value: String) {
        val m = mpv ?: return
        val r = lib.mpv_set_property_string(m, name, value)
        if (r < 0) AppLog.i("mpv: $name=$value: ${lib.mpv_error_string(r)}")
    }

    private fun property(name: String): String? {
        val m = mpv ?: return null
        val p = lib.mpv_get_property_string(m, name) ?: return null
        return p.getString(0, "UTF-8").also { lib.mpv_free(p) }
    }

    private fun start(): Boolean {
        lib = LibMpv.load.getOrThrow()
        CLocale.useDecimalPoint()
        val m = lib.mpv_create() ?: return false
        mpv = m
        val options = mutableListOf(
            "vo" to "libmpv", "config" to "no", "terminal" to "no", "osd-level" to "0", "hwdec" to "no", "keep-open" to "yes",
            "idle" to "yes", "hr-seek" to "yes", "pause" to "yes", "sid" to "no", "input-default-bindings" to "no",
        )
        if (silent) options += "ao" to "null"
        for ((name, value) in options) lib.mpv_set_option_string(m, name, value)
        if (lib.mpv_initialize(m) < 0) return false
        val res = PointerByReference()
        val api = text("sw")
        val params = params(MpvConst.RENDER_PARAM_API_TYPE to api)
        if (lib.mpv_render_context_create(res, m, params) < 0) return false
        render = res.value
        return true
    }

    private fun run() {
        try {
            if (!start()) {
                _state.update { it.copy(error = "The video player did not start.") }
                AppLog.i("mpv did not start")
                return
            }
            loop()
        } catch (e: Throwable) {
            AppLog.error("Video player", e)
            _state.update { it.copy(error = "The video player stopped: ${e.message}") }
        } finally {
            render?.let { lib.mpv_render_context_free(it) }
            render = null
            mpv?.let { lib.mpv_terminate_destroy(it) }
            mpv = null
        }
    }

    private fun loop() {
        val m = mpv!!
        val context = render!!
        val target = Target()
        var polled = 0L
        var frames = 0L
        while (!closed) {
            while (true) (requests.poll() ?: break).invoke()
            // Waits a few milliseconds for an event, which is also what paces the loop.
            var event = lib.mpv_wait_event(m, 0.005)
            while (true) {
                when (event.getInt(0)) {
                    MpvConst.EVENT_NONE -> break
                    MpvConst.EVENT_SHUTDOWN -> return
                    MpvConst.EVENT_START_FILE -> loaded = false
                    // Said again here: with keep-open, a file played to its end pauses the player until the next one is in.
                    MpvConst.EVENT_FILE_LOADED -> {
                        loaded = true
                        set("pause", if (playing) "no" else "yes")
                        applyView()
                    }
                    MpvConst.EVENT_END_FILE -> {}
                }
                event = lib.mpv_wait_event(m, 0.0)
            }
            val newSize = target.resize(width, height)
            val newFrame = lib.mpv_render_context_update(context) and MpvConst.RENDER_UPDATE_FRAME != 0L
            if (file >= 0 && (newFrame || newSize)) {
                if (lib.mpv_render_context_render(context, target.params) >= 0) _frame.value = VideoFrame(target.picture(), ++frames)
            }
            val now = System.nanoTime() / 1_000_000
            if (loaded && now - polled >= 40) {
                polled = now
                poll()
            }
        }
    }

    private fun poll() {
        val ms = property("time-pos")?.toDoubleOrNull()?.let { (it * 1000).toLong().coerceAtLeast(0) }
        val length = property("duration")?.toDoubleOrNull()?.let { (it * 1000).toLong() }
        var goal = target
        if (goal != null) {
            if (goal < 0 && length != null) goal = (length + goal).coerceAtLeast(0).also { target = it }
            val there = goal >= 0 && ms != null && property("seeking") != "yes" && ms in goal - 150..goal + 500
            // Given up on after a while: past the end of the file, say.
            if (there || System.nanoTime() / 1_000_000 - targetSince > 2000) target = null
        }
        val shown = if (target == null) ms else goal?.takeIf { it >= 0 }
        val vw = property("video-out-params/dw")?.toIntOrNull() ?: property("dwidth")?.toIntOrNull() ?: 0
        val vh = property("video-out-params/dh")?.toIntOrNull() ?: property("dheight")?.toIntOrNull() ?: 0
        _state.update {
            it.copy(ms = shown ?: it.ms, length = length ?: it.length, paused = !playing, videoWidth = vw, videoHeight = vh)
        }
        if (playing && target == null && property("eof-reached") == "yes") {
            if (file < files.lastIndex) open(file + 1, 0.0) else {
                playing = false
                _state.update { it.copy(paused = true) }
            }
        }
    }

    /** The memory libmpv draws into, and two bitmaps taking turns so the one on screen is not written over. */
    private class Target {
        private var w = 0
        private var h = 0
        private var stride = 0
        private lateinit var whole: Memory
        private lateinit var pixels: Memory
        private lateinit var bytes: ByteArray
        private var bitmaps: List<Bitmap> = emptyList()
        private var next = 0
        private val size = Memory(8)
        private val strideRef = Memory(8)
        private val format = text("bgr0")
        private val noWait = Memory(4).apply { setInt(0, 0) }
        lateinit var params: Memory

        /** True when the size changed. */
        fun resize(width: Int, height: Int): Boolean {
            if (width == w && height == h) return false
            w = width
            h = height
            // libmpv wants rows that start on a 64-byte boundary.
            stride = (w * 4 + 63) / 64 * 64
            whole = Memory(stride.toLong() * h + 64)
            pixels = whole.align(64) as Memory
            bytes = ByteArray(stride * h)
            bitmaps = List(2) { Bitmap().also { it.allocPixels(ImageInfo(w, h, ColorType.BGRA_8888, ColorAlphaType.OPAQUE)) } }
            size.setInt(0, w)
            size.setInt(4, h)
            strideRef.setLong(0, stride.toLong())
            params = params(
                MpvConst.RENDER_PARAM_SW_SIZE to size, MpvConst.RENDER_PARAM_SW_FORMAT to format,
                MpvConst.RENDER_PARAM_SW_STRIDE to strideRef, MpvConst.RENDER_PARAM_SW_POINTER to pixels,
                MpvConst.RENDER_PARAM_BLOCK_FOR_TARGET_TIME to noWait,
            )
            return true
        }

        fun picture(): Bitmap {
            pixels.read(0, bytes, 0, bytes.size)
            // libmpv leaves the fourth byte at zero, which drawing takes for see-through whatever the bitmap says.
            for (i in 3 until bytes.size step 4) bytes[i] = -1
            next = 1 - next
            return bitmaps[next].also { it.installPixels(it.imageInfo, bytes, stride) }
        }
    }
}

private fun text(s: String) = Memory(s.length + 1L).apply { setString(0, s) }

/** An array of mpv_render_param (a type and a pointer each), ended by a zero type. */
private fun params(vararg entries: Pair<Int, Pointer>): Memory {
    val m = Memory((entries.size + 1) * 16L)
    m.clear()
    entries.forEachIndexed { i, (type, data) ->
        m.setInt(i * 16L, type)
        m.setPointer(i * 16L + 8, data)
    }
    return m
}
