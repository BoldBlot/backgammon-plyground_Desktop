package com.boldblot.backgammonplyground.ui.video

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.Stamp
import com.boldblot.backgammonplyground.video.VideoPlayer

/**
 * One view's video: the player and what its controls do there. It belongs to the view's ViewModel, so that the picture moves
 * between the main window and its own without starting again. The player itself starts when there is a file to play.
 */
class VideoSession(val app: PlyGroundApp) {
    private var made: VideoPlayer? = null
    var player: VideoPlayer? by mutableStateOf(null)
        private set

    var files: List<String> by mutableStateOf(emptyList())
        private set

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
        files = list
        if (player == null && list.isNotEmpty()) player = VideoPlayer().also { made = it }
        player?.setFiles(list)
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
        made?.close()
        made = null
        player = null
    }
}
