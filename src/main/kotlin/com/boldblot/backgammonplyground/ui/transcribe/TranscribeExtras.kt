package com.boldblot.backgammonplyground.ui.transcribe

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.foundation.layout.width
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.FilledTonalButton
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.Dice
import com.boldblot.backgammonplyground.core.FreePlay
import com.boldblot.backgammonplyground.core.MoveNotation
import com.boldblot.backgammonplyground.core.Phase
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.WinType
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.eq

/** What the Transcription menu does while the transcription view is open. */
class TranscriptionMenu(
    enabled: Boolean,
    mirrored: Boolean = false,
    val setMirrored: (Boolean) -> Unit = {},
    val run: (TAction) -> Unit,
) {
    var enabled by mutableStateOf(enabled)
    var mirrored by mutableStateOf(mirrored)
    /** The actions that can't be taken now. */
    var unavailable by mutableStateOf(emptySet<TAction>())
    /** What "Save" is called: a match saved before is saved again. */
    var saveLabel by mutableStateOf(TAction.SAVE.label)

    fun can(a: TAction): Boolean = enabled && a !in unavailable
    fun label(a: TAction): String = if (a == TAction.SAVE) saveLabel else a.label
}

/** The dialog the state asks for, if any. */
@Composable
fun TranscribeAsked(vm: TranscribeViewModel, st: TranscribeState) {
    when (st.dialog) {
        TDialog.ILLEGAL -> IllegalDialog(vm)
        TDialog.TAKE_BACK -> TakeBackDialog(vm, st)
        TDialog.RESIGN -> ResignDialog(vm, st)
        TDialog.FAN -> FanDialog(vm, st)
        TDialog.SCORE -> ScoreDialog("Change score", "Change", st, st.gameReplay?.score ?: listOf(0, 0), vm::setScore) { vm.ask(null) }
        TDialog.NEXT_GAME -> ScoreDialog("Start next game", "Start", st, st.replay.score, vm::startNextGame) { vm.ask(null) }
        null -> {}
    }
}

@Composable
private fun IllegalDialog(vm: TranscribeViewModel) {
    var text by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf<String?>(null) }
    val focus = remember { FocusRequester() }
    fun done() { problem = vm.illegal(text) }
    AlertDialog(
        onDismissRequest = { vm.ask(null) },
        title = { Text("Enter illegal move") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("The checkers as they were moved, for example 8/5 6/5 24/23 (bar or 25, off or 0). The dice are not enforced.")
                OutlinedTextField(
                    text, { text = it; problem = null }, singleLine = true, isError = problem != null,
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).onPreviewKeyEvent { e ->
                        if (e.type == KeyEventType.KeyDown && (e.key == Key.Enter || e.key == Key.NumPadEnter)) { done(); true } else false
                    },
                )
                problem?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = ::done) { Text("OK") } },
        dismissButton = { TextButton(onClick = { vm.ask(null) }) { Text("Cancel") } },
    )
    LaunchedEffect(Unit) { focus.requestFocus() }
}

@Composable
private fun TakeBackDialog(vm: TranscribeViewModel, st: TranscribeState) {
    val t = st.transcript
    val g = t.games.indexOfLast { it.turns.isNotEmpty() }
    val what = when {
        t.resigned != null -> "${t.names[t.resigned]} giving up the match"
        g < 0 -> null
        else -> "game ${t.number(g)}, ${t.names[t.games[g].turns.last().player]}: ${turnText(st, g, t.games[g].turns.lastIndex)}"
    }
    AlertDialog(
        onDismissRequest = { vm.ask(null) },
        title = { Text("Take back the last turn") },
        text = { Text(what?.let { "Take back $it?" } ?: "Nothing has been entered yet.") },
        confirmButton = {
            TextButton(enabled = what != null, onClick = { vm.ask(null); vm.takeBackTurn() }) { Text("Take back") }
        },
        dismissButton = { TextButton(onClick = { vm.ask(null) }) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResignDialog(vm: TranscribeViewModel, st: TranscribeState) {
    val t = st.transcript
    var who by remember { mutableStateOf(st.at?.let { st.roller ?: if (it.phase == Phase.DOUBLED) it.responder else it.turn } ?: Player.HUMAN) }
    fun game(type: WinType) { vm.ask(null); vm.resign(who, type) }
    AlertDialog(
        onDismissRequest = { vm.ask(null) },
        title = { Text("Resign") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (p in listOf(Player.HUMAN, Player.CPU)) FilterChip(selected = who == p, onClick = { who = p }, label = { Text(t.names[p]) })
                }
                Text("resigns")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(onClick = { game(WinType.SINGLE) }) { Text("A single game") }
                    FilledTonalButton(onClick = { game(WinType.GAMMON) }) { Text("A gammon") }
                    FilledTonalButton(onClick = { game(WinType.BACKGAMMON) }) { Text("A backgammon") }
                    if (t.length > 0) FilledTonalButton(onClick = { vm.ask(null); vm.resignMatch(who) }) { Text("The whole match") }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = { vm.ask(null) }) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FanDialog(vm: TranscribeViewModel, st: TranscribeState) {
    val s = st.at ?: return
    AlertDialog(
        onDismissRequest = { vm.ask(null) },
        title = { Text("${st.transcript.names[s.turn]} fans") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("The roll that did not come in:")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (d: Dice in FreePlay.fanRolls(s.board, s.turn)) FilledTonalButton(onClick = { vm.fan(d) }) { Text("$d") }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = { vm.ask(null) }) { Text("Cancel") } },
    )
}

@Composable
private fun ScoreDialog(title: String, action: String, st: TranscribeState, from: List<Int>, onDone: (List<Int>) -> Unit, onDismiss: () -> Unit) {
    val t = st.transcript
    var bottom by remember { mutableStateOf(from[0].toString()) }
    var top by remember { mutableStateOf(from[1].toString()) }
    // In a match both are short of the match length.
    fun points(text: String) = text.toIntOrNull()?.takeIf { it >= 0 && (t.length == 0 || it < t.length) }
    val score = points(bottom)?.let { a -> points(top)?.let { b -> listOf(a, b) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("The score before the game.")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(bottom, { bottom = it.filter(Char::isDigit).take(3) }, label = { Text(t.names[0]) }, singleLine = true, modifier = Modifier.width(160.dp))
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(top, { top = it.filter(Char::isDigit).take(3) }, label = { Text(t.names[1]) }, singleLine = true, modifier = Modifier.width(160.dp))
                }
            }
        },
        confirmButton = { TextButton(enabled = score != null, onClick = { onDone(score!!) }) { Text(action) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** The analysis asked for with H, in the side panel. A double-click on a play puts it on the board. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HintBox(vm: TranscribeViewModel, hint: Hint) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp).background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(hint.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (hint.busy) CircularProgressIndicator(Modifier.width(18.dp), strokeWidth = 2.dp)
            TextButton(onClick = vm::closeHint) { Text("Close") }
        }
        hint.problem?.let { Text(it) }
        hint.checker?.let { list ->
            if (list.all { it.move.isEmpty }) Text("No legal play.")
            else {
                val best = list.first().equity
                for ((i, c) in list.withIndex()) {
                    Row(Modifier.fillMaxWidth().combinedClickable(onDoubleClick = { vm.playHint(c.move) }, onClick = {}).padding(vertical = 2.dp)) {
                        Text("${i + 1}. " + MoveNotation.format(hint.board, hint.player, c.move), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(eq(c.equity) + if (i > 0) "  (${eq(c.equity - best)})" else "", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Text("Double-click a play to put it on the board.", style = MaterialTheme.typography.labelMedium)
            }
        }
        hint.cube?.let { c ->
            for ((label, value) in listOf("No double" to c.noDouble, "Double, take" to c.doubleTake, "Double, pass" to c.doublePass)) {
                Row(Modifier.fillMaxWidth()) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(eq(value), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Text(
                if (!c.cubeAvailable) "The cube cannot be turned." else
                    (if (c.shouldDouble) "Double" else "No double") + ", " + (if (c.shouldTake) "take" else "pass"),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** One player's line of the broadcast banner: name, score, dice when it is their roll, and the cube when it is theirs. */
@Composable
fun Banner(st: TranscribeState, player: Int, dice: List<Int>?, toPlay: Boolean) {
    val t = st.transcript
    val s = st.at
    val score = st.gameReplay?.score ?: st.replay.score
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        val colors = boardColorsFor(st.settings)
        Box(Modifier.size(18.dp).background(if (player == Player.HUMAN) colors.human else colors.cpu, CircleShape))
        if (toPlay) Icon(Icons.Default.Casino, "To play", Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
        Text(t.names[player], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
        dice?.let { Text(it.joinToString("  "), style = MaterialTheme.typography.headlineSmall) }
        if (s != null && s.cube.owner == player) Text("Cube ${s.cube.value}", style = MaterialTheme.typography.titleMedium)
        Text(if (t.length == 0) "${score[player]}" else "${score[player]} / ${t.length}", style = MaterialTheme.typography.headlineSmall)
    }
}
