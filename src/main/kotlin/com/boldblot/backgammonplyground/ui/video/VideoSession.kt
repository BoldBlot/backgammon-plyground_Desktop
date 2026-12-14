package com.boldblot.backgammonplyground.ui.video

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.Stamp
import com.boldblot.backgammonplyground.video.VideoPlayer
import com.boldblot.backgammonplyground.video.VideoView
import com.boldblot.backgammonplyground.video.VideoViews
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * One view's video: the player and what its controls do there. It belongs to the view's ViewModel, so that the picture moves
 * between the main window and its own without starting again. The player itself starts when there is a file to play.
 */
class VideoSession(val app: PlyGroundApp, private val views: VideoViews = VideoViews.default) {
    private var made: VideoPlayer? = null
    var player: VideoPlayer? by mutableStateOf(null)
        private set

    var files: List<String> by mutableStateOf(emptyList())
        private set

    var view: VideoView by mutableStateOf(VideoView())
        private set
    private var viewKey: String? = null
    private var saveJob: Job? = null
    private var viewportW = 0
    private var viewportH = 0

    var onPreviousMove: () -> Unit = {}
    var onNextMove: () -> Unit = {}
    /** The list of files was changed in the panel. */
    var onFiles: ((List<String>) -> Unit)? = null

    /** A file was found again elsewhere: the same place in the list, so its timestamps stay. */
    var onRelocate: ((Int, String) -> Unit)? = null

    fun relocate(index: Int, path: String) {
        showFiles(files.toMutableList().also { it[index] = path })
        onRelocate?.invoke(index, path)
    }

    /** The board follows the video (review); null where the view does not offer it. */
    var follow: Boolean? by mutableStateOf(null)

    /** The colours picked from the picture so far ([ColourPick]); null: not picking. */
    var picked: List<Long>? by mutableStateOf(null)

    var message: String? by mutableStateOf(null)

    /** The list of files is open: the views keep their keys to themselves. */
    var filesOpen by mutableStateOf(false)

    val position: Stamp? get() = player?.position

    fun showFiles(list: List<String>) {
        val key = list.firstOrNull()?.let { File(it).absolutePath }
        if (key != viewKey) {
            flushSave()
            viewKey = key
            view = key?.let { views.load(it) } ?: VideoView()
        }
        files = list
        if (player == null && list.isNotEmpty()) player = VideoPlayer().also { made = it }
        player?.setFiles(list)
        applyView()
    }

    /** Records the picture canvas size in pixels so rotation can re-clamp pan. */
    fun setViewportSize(width: Int, height: Int) {
        viewportW = width
        viewportH = height
    }

    /** Turns the picture 90° clockwise (0→90→180→270→0). */
    fun rotate90() {
        val s = player?.state?.value
        updateView(rotateView90(view, viewportW, viewportH, s?.videoWidth ?: 0, s?.videoHeight ?: 0))
    }

    /** Zooms by wheel delta [scrollDeltaY] (negative = zoom in), keeping the point at ([cursorX], [cursorY]) fixed. */
    fun zoomBy(scrollDeltaY: Float, cursorX: Float, cursorY: Float, canvasW: Int, canvasH: Int) {
        if (canvasW <= 0 || canvasH <= 0 || scrollDeltaY == 0f) return
        viewportW = canvasW
        viewportH = canvasH
        val s = player?.state?.value
        updateView(zoomView(view, scrollDeltaY, cursorX, cursorY, canvasW, canvasH, s?.videoWidth ?: 0, s?.videoHeight ?: 0))
    }

    /** Sets zoom to [targetZoom] (1.0..8.0), keeping the canvas centre fixed and resetting pan at 1×. */
    fun setZoom(targetZoom: Double) {
        val s = player?.state?.value
        updateView(zoomViewAtCentre(view, targetZoom, viewportW, viewportH, s?.videoWidth ?: 0, s?.videoHeight ?: 0))
    }

    /** Pans by ([deltaX], [deltaY]) pixels in display coordinates, clamped to the scaled video edges. */
    fun panBy(deltaX: Float, deltaY: Float, canvasW: Int, canvasH: Int) {
        if (canvasW <= 0 || canvasH <= 0 || view.zoom <= 1.0) return
        viewportW = canvasW
        viewportH = canvasH
        val s = player?.state?.value
        updateView(panView(view, deltaX, deltaY, canvasW, canvasH, s?.videoWidth ?: 0, s?.videoHeight ?: 0))
    }

    /** Resets zoom and pan back to the whole frame, keeping rotation. */
    fun resetView() {
        updateView(view.copy(zoom = 1.0, panX = 0.0, panY = 0.0))
    }

    private fun updateView(next: VideoView) {
        if (next == view) return
        view = next
        applyView()
        scheduleSave()
    }

    private fun applyView() {
        player?.setView(view.zoom, view.panX, view.panY)
    }

    private fun scheduleSave() {
        val key = viewKey ?: return
        val current = view
        saveJob?.cancel()
        saveJob = app.appScope.launch(Dispatchers.IO) {
            delay(300)
            views.save(key, current)
        }
    }

    private fun flushSave() {
        val job = saveJob ?: return
        saveJob = null
        if (job.isActive) {
            job.cancel()
            viewKey?.let { views.save(it, view) }
        }
    }

    /** From the panel: the files added, taken away or put in another order. */
    fun changeFiles(list: List<String>) {
        showFiles(list)
        onFiles?.invoke(list)
    }

    fun seek(to: Stamp) {
        player?.seek(to)
    }

    fun pause() {
        player?.pause()
    }

    fun close() {
        flushSave()
        made?.close()
        made = null
        player = null
    }
}
