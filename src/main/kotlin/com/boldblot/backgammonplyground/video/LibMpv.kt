package com.boldblot.backgammonplyground.video

import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.DataDirs
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import java.io.File

/** The part of libmpv's client and render APIs (client.h, render.h) the player calls. */
internal interface LibMpv : Library {
    fun mpv_create(): Pointer?
    fun mpv_initialize(ctx: Pointer): Int
    fun mpv_terminate_destroy(ctx: Pointer)
    fun mpv_set_option_string(ctx: Pointer, name: String, value: String): Int
    fun mpv_set_property_string(ctx: Pointer, name: String, value: String): Int
    fun mpv_get_property_string(ctx: Pointer, name: String): Pointer?
    fun mpv_free(data: Pointer)
    fun mpv_command_async(ctx: Pointer, replyUserdata: Long, args: Array<String>): Int
    fun mpv_wait_event(ctx: Pointer, timeout: Double): Pointer
    fun mpv_error_string(error: Int): String
    fun mpv_render_context_create(res: PointerByReference, mpv: Pointer, params: Pointer): Int
    fun mpv_render_context_update(ctx: Pointer): Long
    fun mpv_render_context_render(ctx: Pointer, params: Pointer): Int
    fun mpv_render_context_free(ctx: Pointer)

    companion object {
        private val options = mapOf(Library.OPTION_STRING_ENCODING to "UTF-8")

        /** The bundled libraries, held so that none of them is unloaded. */
        private val held = mutableListOf<NativeLibrary>()

        /** The library, or why it cannot be used. */
        val load: Result<LibMpv> by lazy {
            runCatching {
                // The Windows package carries the DLL among its resources, the AppImage its libraries in native/mpv.
                val name = if (DataDirs.isWindows) "libmpv-2" else "mpv"
                val native = System.getProperty("compose.application.resources.dir")?.let { File(it, "native") }
                native?.let { NativeLibrary.addSearchPath(name, it.path) }
                native?.let { bundled(File(it, "mpv")) } ?: Native.load(name, LibMpv::class.java, options)
            }
        }

        /** The AppImage's own libmpv (scripts/bundle-libmpv.sh). Null without one, or if it does not load: then the system's serves. */
        private fun bundled(dir: File): LibMpv? {
            val order = File(dir, "load-order.txt")
            if (!order.isFile) return null
            return runCatching {
                val files = order.readLines().filter { it.isNotBlank() }.map { File(dir, it).path }
                // Each comes after what it needs, which the dynamic linker then finds already loaded, by name.
                files.dropLast(1).forEach { held.add(NativeLibrary.getInstance(it)) }
                Native.load(files.last(), LibMpv::class.java, options)
            }.onFailure { AppLog.error("The bundled libmpv did not load; trying the system's", it) }.getOrNull()
        }

        /** What to tell the user when [load] failed. */
        val missingText: String
            get() = if (DataDirs.isWindows) "Video needs libmpv-2.dll, which did not load. It also needs vulkan-1.dll, which comes with the graphics driver."
            else "Video needs libmpv. Install the libmpv2 package (sudo apt install libmpv2), then start the app again."
    }
}

/** libmpv refuses to start unless numbers are read and written with a decimal point, and Java sets the system's own. */
internal object CLocale {
    private interface C : Library {
        fun setlocale(category: Int, locale: String): Pointer?
    }

    fun useDecimalPoint() {
        // LC_NUMERIC is 1 in glibc and 4 in Windows' C runtime.
        runCatching {
            if (DataDirs.isWindows) Native.load("ucrtbase", C::class.java).setlocale(4, "C")
            else Native.load("c", C::class.java).setlocale(1, "C")
        }
    }
}

internal object MpvConst {
    const val EVENT_NONE = 0
    const val EVENT_SHUTDOWN = 1
    const val EVENT_START_FILE = 6
    const val EVENT_END_FILE = 7
    const val EVENT_FILE_LOADED = 8
    const val RENDER_PARAM_API_TYPE = 1
    const val RENDER_PARAM_BLOCK_FOR_TARGET_TIME = 12
    const val RENDER_PARAM_SW_SIZE = 17
    const val RENDER_PARAM_SW_FORMAT = 18
    const val RENDER_PARAM_SW_STRIDE = 19
    const val RENDER_PARAM_SW_POINTER = 20
    const val RENDER_UPDATE_FRAME = 1L
}
