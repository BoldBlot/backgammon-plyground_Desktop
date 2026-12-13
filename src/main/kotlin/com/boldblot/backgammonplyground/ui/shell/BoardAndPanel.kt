package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.boldblot.backgammonplyground.ui.video.VideoPanel
import com.boldblot.backgammonplyground.ui.video.VideoSession
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.ui.components.PanelSurface

/** Width over height of the board. */
const val BOARD_ASPECT = 1.38f

private val MIN_PANEL = 340.dp
private val MAX_PANEL = 440.dp
/** The room [BoardAndPanel] leaves under the board when it has something there. */
private val UNDER_BOARD = 96.dp

/**
 * The main window's one layout: the board, the largest that fits, with the side panel beside it. Every view (start, play,
 * review, position, quiz) uses it, so the board stays where it is when the view changes. [board] gets the modifier that
 * gives it its size. View → Side panel hides the panel and the board takes the room.
 */
@Composable
fun BoardAndPanel(
    panelRight: Boolean,
    board: @Composable (Modifier) -> Unit,
    under: (@Composable ColumnScope.() -> Unit)? = null,
    /** The view's video: its panel in the middle, between the board and the side panel, or in its own window. */
    video: VideoSession? = null,
    panel: @Composable ColumnScope.() -> Unit,
) {
    val shell = LocalShell.current
    val showPanel = shell.panelVisible
    // The window the video can be undocked into is the shell's; a view that leaves takes its video with it.
    DisposableEffect(video) {
        shell.video = video
        onDispose {
            if (shell.video === video) shell.video = null
            video?.pause()
        }
    }
    val docked = video != null && !shell.videoUndocked
    val back = LocalCommands.current[Cmd.CLOSE_VIEW]
    val content: @Composable ColumnScope.() -> Unit = {
        if (back != null) {
            FilledTonalButton(onClick = { back.run() }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(back.label ?: "Back")
            }
        }
        panel()
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boardHeight: Dp = maxHeight - 12.dp - if (under != null) UNDER_BOARD else 0.dp
        // With the video beside the board the side panel is at its narrowest.
        val width = if (docked) MIN_PANEL else (maxWidth - boardHeight * BOARD_ASPECT - 13.dp).coerceIn(MIN_PANEL, MAX_PANEL)
        val middle: Dp = maxWidth - if (showPanel) width + 1.dp else 0.dp
        val boardColumn: @Composable (Modifier) -> Unit = { m ->
            Column(m.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    board(Modifier.aspectRatio(BOARD_ASPECT))
                }
                under?.invoke(this)
            }
        }
        val height = maxHeight
        Row(Modifier.fillMaxSize()) {
            if (showPanel && !panelRight) {
                PanelSurface(Modifier.width(width), content)
                VerticalDivider()
            }
            if (!docked) boardColumn(Modifier.weight(1f).fillMaxHeight())
            else VideoAndBoard(video!!, shell, boardFirst = panelRight, stacked = middle / height < 1.15f, width = middle, boardColumn, Modifier.weight(1f).fillMaxHeight())
            if (showPanel && panelRight) {
                VerticalDivider()
                PanelSurface(Modifier.width(width), content)
            }
        }
    }
}

/**
 * The video in the middle of the window: beside the board, with a divider to drag, or above it where the room is narrow.
 */
@Composable
private fun VideoAndBoard(
    video: VideoSession, shell: ShellState, boardFirst: Boolean, stacked: Boolean, width: Dp,
    board: @Composable (Modifier) -> Unit, modifier: Modifier,
) {
    val panel: @Composable (Modifier) -> Unit = { m -> VideoPanel(video, undocked = false, onUndock = { shell.videoUndocked = true }, modifier = m) }
    val share = shell.videoShare
    if (stacked) {
        Column(modifier) {
            panel(Modifier.weight(share).fillMaxWidth())
            HorizontalDivider()
            board(Modifier.weight(1f - share).fillMaxWidth())
        }
        return
    }
    val pixels = with(LocalDensity.current) { width.toPx() }
    val divider: @Composable () -> Unit = {
        Box(
            Modifier.width(7.dp).fillMaxHeight()
                .pointerHoverIcon(PointerIcon(java.awt.Cursor(java.awt.Cursor.E_RESIZE_CURSOR)))
                .pointerInput(boardFirst, pixels) {
                    detectHorizontalDragGestures { change, dx ->
                        change.consume()
                        val to = shell.videoShare + (if (boardFirst) -dx else dx) / pixels
                        shell.videoShare = to.coerceIn(0.25f, 0.75f)
                    }
                },
            contentAlignment = Alignment.Center,
        ) { VerticalDivider() }
    }
    Row(modifier) {
        if (boardFirst) {
            board(Modifier.weight(1f - share).fillMaxHeight())
            divider()
            panel(Modifier.weight(share).fillMaxHeight())
        } else {
            panel(Modifier.weight(share).fillMaxHeight())
            divider()
            board(Modifier.weight(1f - share).fillMaxHeight())
        }
    }
}
