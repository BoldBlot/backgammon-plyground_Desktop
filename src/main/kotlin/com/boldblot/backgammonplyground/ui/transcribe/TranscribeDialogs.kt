package com.boldblot.backgammonplyground.ui.transcribe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.Button
import androidx.compose.material3.Checkbox
import com.boldblot.backgammonplyground.ui.controls.FilledTonalButton
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.FileDialogs
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Transcript
import com.boldblot.backgammonplyground.data.TranscriptStore
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.shell.ShellState

/** File → Transcribe video: without the video, with it, or the transcription left unsaved. */
@Composable
fun TranscribeStart(shell: ShellState) {
    val draft = remember { TranscriptStore().draft(null)?.takeIf { it.turnCount > 0 || it.files.isNotEmpty() } }
    fun open(files: List<String>?, video: Boolean) {
        shell.transcribeAsk = false
        shell.transcribe(files = files, withVideo = video)
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Enter a match turn by turn, saved to the Match Library for review and analysis.", style = MaterialTheme.typography.bodyMedium)
        if (draft != null) {
            Button(onClick = { open(null, draft.files.isNotEmpty()) }, modifier = Modifier.fillMaxWidth()) {
                Text("Continue: ${draft.names[0]} vs ${draft.names[1]}, ${draft.turnCount} turns")
            }
            Text("Starting a new one replaces this unsaved transcription.", style = MaterialTheme.typography.labelMedium)
        }
        FilledTonalButton(onClick = {
            val files = FileDialogs.openMany("The match's video (one file or several)", com.boldblot.backgammonplyground.FileTypes.VIDEO).sortedBy { it.name }.map { it.path }
            if (files.isNotEmpty()) open(files, true)
        }, modifier = Modifier.fillMaxWidth()) { Text("Basic video…") }
        Text(
            "The video plays beside the board, and each turn remembers where it ends in it.",
            style = MaterialTheme.typography.labelMedium,
        )
        FilledTonalButton(onClick = { open(emptyList(), false) }, modifier = Modifier.fillMaxWidth()) { Text("No video") }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { shell.transcribeAsk = false }) { Text("Cancel") }
        }
    }
}

/** Who played, to how many points, and which of them is the user. */
@Composable
fun DetailsDialog(t: Transcript, blundersBoth: Boolean, onDone: (Transcript, Boolean) -> Unit, onDismiss: () -> Unit) {
    var bottom by remember { mutableStateOf(t.names[0]) }
    var top by remember { mutableStateOf(t.names[1]) }
    var you by remember { mutableStateOf(t.you) }
    var length by remember { mutableStateOf(t.length.toString()) }
    var crawford by remember { mutableStateOf(t.crawford) }
    var jacoby by remember { mutableStateOf(t.jacoby) }
    var beavers by remember { mutableStateOf(t.beavers) }
    var event by remember { mutableStateOf(t.event) }
    var date by remember { mutableStateOf(t.date) }
    var both by remember { mutableStateOf(blundersBoth) }
    val points = length.toIntOrNull()?.takeIf { it in 0..99 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Match details") },
        text = {
            Column(Modifier.desktopVerticalScroll(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(bottom, { bottom = it }, label = { Text("Player at the bottom of the board") }, singleLine = true)
                OutlinedTextField(top, { top = it }, label = { Text("Player at the top") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("You are")
                    listOf(Player.HUMAN to "Bottom", Player.CPU to "Top", -1 to "Neither").forEach { (v, label) ->
                        Spacer(Modifier.width(6.dp))
                        FilterChip(selected = you == v, onClick = { you = v }, label = { Text(label) })
                    }
                }
                OutlinedTextField(
                    length, { length = it.filter(Char::isDigit).take(2) }, label = { Text("Match length (0: money game)") },
                    singleLine = true, isError = points == null,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (points == 0) {
                        Checkbox(jacoby, { jacoby = it })
                        Text("Jacoby rule")
                        Spacer(Modifier.width(12.dp))
                        Checkbox(beavers, { beavers = it })
                        Text("Beavers")
                    } else {
                        Checkbox(crawford, { crawford = it })
                        Text("Crawford rule")
                    }
                }
                OutlinedTextField(event, { event = it }, label = { Text("Event") }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text("Date") }, singleLine = true)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(both, { both = it })
                    Text(if (you < 0) "Both players' mistakes go to New errors" else "The opponent's mistakes go to New errors too")
                }
            }
        },
        confirmButton = {
            TextButton(enabled = points != null, onClick = {
                onDone(
                    t.copy(
                        names = listOf(bottom.trim().ifEmpty { "Bottom" }, top.trim().ifEmpty { "Top" }), you = you,
                        length = points ?: t.length, crawford = crawford, jacoby = jacoby, beavers = beavers, event = event.trim(), date = date.trim(),
                    ),
                    both,
                )
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
