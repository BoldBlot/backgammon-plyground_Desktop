package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import kotlinx.coroutines.launch

/** A row of a right-click menu that runs one of the view's commands. */
class CommandMenuItem(val cmd: Cmd, val text: String, val keys: String? = null)

private val COPY_XGID = CommandMenuItem(Cmd.COPY_XGID, "Copy XGID", "Ctrl+Shift+C")
private val SAVE_POSITION = CommandMenuItem(Cmd.SAVE_POSITION, "Save to My positions…")
private val DEEP_DIVE = CommandMenuItem(Cmd.DEEP_DIVE, "Deep dive…")
private val PLAY_FROM = CommandMenuItem(Cmd.PLAY_FROM, "Play from here…", "Ctrl+P")
private val ANALYZE_ONE = CommandMenuItem(Cmd.ANALYZE_ONE, "Analyze this decision deeper…")
private val QUEUE_ONE = CommandMenuItem(Cmd.QUEUE_ONE, "Add to the analysis queue…")

private val BOARD_MENU = listOf(
    CommandMenuItem(Cmd.COPY_POSITION, "Copy position", "Ctrl+C"), COPY_XGID,
    CommandMenuItem(Cmd.COPY_BOARD, "Copy board picture"), CommandMenuItem(Cmd.SAVE_BOARD, "Save board picture…"), null,
    SAVE_POSITION, DEEP_DIVE, PLAY_FROM, null,
)
private val REVIEW_BOARD_MENU = BOARD_MENU + ANALYZE_ONE + QUEUE_ONE + null + CommandMenuItem(Cmd.SWAP_PLAYERS, "Swap players")

/** What a row of the review's decision list offers. */
val DECISION_MENU = listOf(COPY_XGID, null, SAVE_POSITION, DEEP_DIVE, PLAY_FROM, null, ANALYZE_ONE, QUEUE_ONE)

/** The rows of a menu of commands, a null being a line between two groups; one the view doesn't offer now is greyed out. */
@Composable
fun CommandMenuItems(commands: CommandBoard, items: List<CommandMenuItem?>, close: () -> Unit) {
    for (item in items) {
        if (item == null) { com.boldblot.backgammonplyground.ui.controls.MenuDivider(); continue }
        DropdownMenuItem(
            text = { Text(item.text) }, keys = item.keys, enabled = commands.enabled(item.cmd),
            trailingIcon = if (commands[item.cmd]?.checked == true) ({ Icon(Icons.Default.Check, "On") }) else null,
            onClick = { close(); commands.run(item.cmd) },
        )
    }
}

/**
 * The right button's menu of a board that only shows a position: [board] passes onRightClick to its BoardView. For a board
 * in a [review], with what can be done with a decision. Not for boards where the right button takes back or places checkers.
 */
@Composable
fun BoardMenu(review: Boolean = false, board: @Composable (onRightClick: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val commands = LocalCommands.current
    board { open = true }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }, atPointer = true) {
        CommandMenuItems(commands, if (review) REVIEW_BOARD_MENU else BOARD_MENU) { open = false }
        val app = LocalShell.current.app
        val s by app.settings.settings.collectAsState(initial = Settings())
        DropdownMenuItem(
            text = { Text("Home boards on the left") }, trailingIcon = if (s.mirrorBoard) ({ Icon(Icons.Default.Check, "On") }) else null,
            onClick = { open = false; app.appScope.launch { app.settings.update { it.copy(mirrorBoard = !it.mirrorBoard) } } },
        )
    }
}
