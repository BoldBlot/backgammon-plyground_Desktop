package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.foundation.background
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.foundation.gestures.detectTapGestures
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
/** The board keeps at least this width when the side panel is dragged wider. */
private val MIN_BOARD = 480.dp
private val DIVIDER = 7.dp
/** The room [BoardAndPanel] leaves under the board when it has something there. */
private val UNDER_BOARD = 96.dp

/**
 * The main window's one layout: the board, the largest that fits, with the side panel beside it. Every view with a board (play,
 * review, position, quiz) uses it, so the board stays where it is when the view changes. [board] gets the modifier that
 * gives it its size. View → Side panel hides the panel and the board takes the room.
 */
@Composable
fun BoardAndPanel(
    panelRight: Boolean,
    board: @Composable (Modifier) -> Unit,
    under: (@Composable ColumnScope.() -> Unit)? = null,
    /** The room [under] needs. */
    underHeight: Dp = UNDER_BOARD,
    /** What the view has besides its own panel, for the side panel's sub-tabs: its practice, a review's summary. */
    views: List<ViewTab> = emptyList(),
    /** The view's own sub-tab was clicked: [views] go to the back. */
    onView: () -> Unit = {},
    /** The view's video: its panel in the middle, between the board and the side panel, or in its own window. */
    video: VideoSession? = null,
    panel: @Composable ColumnScope.() -> Unit,
) {
    val shell = LocalShell.current
    val showPanel = shell.panelVisible && !shell.boardOnly
    val kind = LocalTab.current?.kind ?: TabKind.PLAY
    // The window the video can be undocked into is the shell's; a view that leaves takes its video with it.
    DisposableEffect(video) {
        shell.video = video
        onDispose {
            if (shell.video === video) shell.video = null
            video?.pause()
        }
    }
    val docked = video != null && !shell.videoUndocked
    val path = LocalPath.current
    val docks = shell.docked
    DisposableEffect(Unit) { shell.canDock = true; onDispose { shell.canDock = false } }
    val tool = shell.dockTab?.takeIf { it in docks }
    val part = views.firstOrNull { it.selected }?.content?.takeIf { tool == null }
    val content: @Composable ColumnScope.() -> Unit = {
        if (path.isNotEmpty()) PathLine(path)
        if (tool == null && part == null) panel()
        // The view's own panel stays at work behind what covers it: its commands and keys are its own.
        else Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().hidden()) { panel() }
            if (tool != null) ToolContent(tool, shell, docked = true) else part?.invoke()
        }
    }
    val side: @Composable (Dp) -> Unit = { w ->
        Column(Modifier.width(w).fillMaxHeight()) {
            SubTabs(shell, kind, views, tool, onView)
            PanelSurface(Modifier.weight(1f).fillMaxWidth(), content)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boardHeight: Dp = maxHeight - 12.dp - if (under != null) underHeight else 0.dp
        // With the video beside the board the side panel is at its narrowest.
        // Its width: as the user dragged it in this kind of view, else what the largest board leaves.
        val most = (maxWidth - MIN_BOARD).coerceAtLeast(MIN_PANEL)
        val dragged = shell.panelWidths[kind.name]?.dp?.coerceIn(MIN_PANEL, most)
        val width = if (docked) MIN_PANEL else dragged ?: (maxWidth - boardHeight * BOARD_ASPECT - 13.dp).coerceIn(MIN_PANEL, MAX_PANEL)
        val divider: @Composable () -> Unit = {
            if (docked) VerticalDivider() else PanelDivider(shell, kind, width, panelRight, MIN_PANEL, most)
        }
        val middle: Dp = maxWidth - if (showPanel) width + (if (docked) 1.dp else DIVIDER) else 0.dp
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
                side(width)
                divider()
            }
            if (!docked) boardColumn(Modifier.weight(1f).fillMaxHeight())
            else VideoAndBoard(video!!, shell, boardFirst = panelRight, stacked = middle / height < 1.15f, width = middle, boardColumn, Modifier.weight(1f).fillMaxHeight())
            if (showPanel && panelRight) {
                divider()
                side(width)
            }
        }
    }
}

/** At work, but not drawn and out of the mouse's reach. */
private fun Modifier.hidden(): Modifier = layout { m, c -> val p = m.measure(c); layout(p.width, p.height) {} }

/** The line between the board and the side panel: drag it to share the room, double-click for the usual width. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun PanelDivider(shell: ShellState, kind: TabKind, width: Dp, panelRight: Boolean, min: Dp, max: Dp) {
    val density = LocalDensity.current.density
    val now = androidx.compose.runtime.rememberUpdatedState(width)
    Box(
        Modifier.width(DIVIDER).fillMaxHeight()
            .pointerHoverIcon(PointerIcon(java.awt.Cursor(java.awt.Cursor.E_RESIZE_CURSOR)))
            .pointerInput(kind) { detectTapGestures(onDoubleTap = { shell.panelWidth(kind, null, save = true) }) }
            .pointerInput(kind, panelRight, min, max) {
                var at = 0f
                detectHorizontalDragGestures(
                    onDragStart = { at = now.value.value },
                    onDragEnd = { shell.panelWidth(kind, now.value.value.toInt(), save = true) },
                ) { change, dx ->
                    change.consume()
                    at += (if (panelRight) -dx else dx) / density
                    shell.panelWidth(kind, at.coerceIn(min.value, max.value).toInt(), save = false)
                }
            },
        contentAlignment = Alignment.Center,
    ) { VerticalDivider() }
}

/** Where the view is, "Match Library › Sage · 11 pt": a click goes back there. */
@Composable
private fun PathLine(path: List<PathStep>) {
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        path.forEachIndexed { i, step ->
            if (i > 0) Text("›", Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val go = step.go
            if (go != null) Text(
                step.label, Modifier.clickable(onClick = go).pointerHoverIcon(PointerIcon.Hand), style = MaterialTheme.typography.labelMedium, maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
            )
            else Text(
                step.label, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelMedium, maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            )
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
