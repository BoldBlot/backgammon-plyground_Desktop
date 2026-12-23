package com.boldblot.backgammonplyground.ui.learning

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.CubeContext
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.shell.BOARD_ASPECT
import com.boldblot.backgammonplyground.ui.shell.ShellState
import com.boldblot.backgammonplyground.ui.shell.TabKind

/** The position of an XGID, for a view that offers the map nothing more than what is on its board. */
private fun requestOf(xgid: String): TempRequest? = runCatching {
    val s = PositionIds.parse(xgid)
    val ctx = CubeContext(s.matchLength, s.score, s.crawford, s.jacoby, s.cube, s.onRoll)
    TempRequest(beforeScene(s.board, ctx, s.dice, names = false), null, "Before roll", "the board", startAfter = false)
}.getOrNull()

/**
 * The Temperature map, in its window or [docked] in the side panel: it follows the position on the main board, and shows the play of
 * the roll pointed at or clicked, also on a board of its own if that is on.
 */
@Composable
fun TempMapWindow(shell: ShellState, docked: Boolean) {
    val settings by shell.app.settings.settings.collectAsState(initial = null)
    val s = settings ?: return
    val temp = rememberTempMap(shell.app).also { it.previews = true }
    // A game's and a quiz's positions come only from the view itself: it knows what may be seen, and counts a hint.
    val kind = shell.tabs.selected.kind
    val own = kind != TabKind.PLAY && kind != TabKind.PRACTICE && kind != TabKind.QUIZ
    val request = if (shell.tempHidden) null else shell.tempSource ?: shell.position?.takeIf { own }?.let(::requestOf)
    LaunchedEffect(request?.before, request?.after, request?.startAfter) {
        if (request == null) temp.close() else temp.follow(request, s.tempDepth)
    }
    if (request == null || !temp.isOpen) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                if (shell.tempHidden) "Hidden while you mark the rolls." else "No position to work out on the board.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    val board = shell.tempBoard ?: !docked
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val panel: @Composable (Modifier) -> Unit = { m -> TempMapPanel(temp, s, if (docked) m else m.padding(8.dp), onClose = { shell.closeTool(com.boldblot.backgammonplyground.ui.shell.Tool.TEMP_MAP) }, board = board, onBoard = { shell.tempBoard = it }) }
        if (!board) panel(Modifier.fillMaxSize())
        else if (maxWidth >= 700.dp) Row(Modifier.fillMaxSize()) {
            SmallBoard(temp, s, Modifier.weight(1f).fillMaxHeight())
            panel(Modifier.width(380.dp).fillMaxHeight())
        } else Column(Modifier.fillMaxSize()) {
            SmallBoard(temp, s, Modifier.fillMaxWidth().aspectRatio(BOARD_ASPECT))
            panel(Modifier.weight(1f).fillMaxWidth())
        }
    }
}

@Composable
private fun SmallBoard(temp: TempMapState, settings: Settings, modifier: Modifier) {
    val study = temp.board() ?: return
    Box(modifier.padding(6.dp), contentAlignment = Alignment.Center) {
        BoardView(
            board = study.board, modifier = Modifier.aspectRatio(BOARD_ASPECT), colors = boardColorsFor(settings), mirrored = settings.mirrorBoard,
            dice = listOfNotNull(study.dice), cube = study.cube, crawford = study.crawford, crawfordSign = settings.crawfordSign,
            dmp = study.dmp, pips = listOf(study.board.pipCount(Player.HUMAN), study.board.pipCount(Player.CPU)),
        )
    }
}
