package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.core.PracticeStart
import com.boldblot.backgammonplyground.data.GameChoices
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.CheckerIcon
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import com.boldblot.backgammonplyground.ui.controls.TextButton
import kotlinx.coroutines.launch

/** Play from here: which side to play in [xgid] and against whom; the game opens in a tab of its own. */
@Composable
fun PracticeDialog(app: PlyGroundApp, shell: ShellState, xgid: String, onDismiss: () -> Unit) {
    val s = app.settings.settings.collectAsState(initial = null).value ?: return
    val position = remember(xgid) { runCatching { PositionIds.parseXgid(xgid) }.getOrNull() }
    val problem = if (position == null) "This position can't be read." else PracticeStart.problem(position)
    val form = remember { NewGameState(GameChoices.of(s)) }
    var player by remember(position) { mutableIntStateOf(position?.let(PracticeStart::decider) ?: Player.HUMAN) }
    val colors = boardColorsFor(s)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Play from here") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (position == null || problem != null) {
                    Text(problem.orEmpty())
                    return@Column
                }
                val seen = PracticeStart.seenBy(position, player)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BoardView(
                        board = seen.board, modifier = Modifier.width(260.dp).aspectRatio(BOARD_ASPECT), colors = if (player == Player.HUMAN) colors else colors.swapped(),
                        mirrored = s.mirrorBoard, dice = listOfNotNull(seen.dice?.let { DiceView(seen.onRoll, it.highFirst) }), cube = seen.cube, crawford = seen.crawford,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("You play", style = MaterialTheme.typography.labelLarge)
                        for (p in listOf(Player.HUMAN, Player.CPU)) FilterChip(
                            selected = player == p, onClick = { player = p }, label = { Text(if (p == PracticeStart.decider(position)) "The side to decide" else "The other side") },
                            leadingIcon = { CheckerIcon(if (p == Player.HUMAN) colors.human else colors.cpu, rim = if (p == Player.HUMAN) colors.humanRim else colors.cpuRim) },
                        )
                    }
                }
                OpponentRows(form)
                Text(
                    "One game, with the score and the cube of the position. It doesn't count in your statistics, and a match in progress stays as it is.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(enabled = position != null && problem == null && form.menu == null, onClick = {
                val c = form.choices
                val start = PracticeStart(PracticeStart.seenBy(position!!, player), c.level, c.mistakes, c.engine)
                val id = System.nanoTime()
                app.practices[id] = start
                app.appScope.launch { app.settings.update { it.copy(cpuLevel = c.level, mistakes = c.mistakes, opponentEngine = c.engine) } }
                onDismiss()
                shell.open("practice/$id")
            }) { Text("Play") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
