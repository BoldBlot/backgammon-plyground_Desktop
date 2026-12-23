package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.TranscriptStore
import com.boldblot.backgammonplyground.data.parsePlayedDate
import com.boldblot.backgammonplyground.data.playedAtOn
import com.boldblot.backgammonplyground.ui.components.dateText
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.Button
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import com.boldblot.backgammonplyground.ui.controls.TextButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Longest name that can be typed. */
private const val NAME_MAX = 40

/**
 * Who played a match of the library and when, with what else is known of it. Names and date of an imported match can be
 * changed; [onSaved] runs after they were.
 */
@Composable
fun MatchDetailsDialog(app: PlyGroundApp, m: MatchEntity, playerName: String, onSaved: () -> Unit, onDismiss: () -> Unit) {
    val watched = Opponent.watchedNames(m.cpuLevel)
    val scope = rememberCoroutineScope()
    var loaded by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf(watched?.first ?: playerName.ifBlank { "Player" }) }
    LaunchedEffect(m.id) {
        if (m.imported && watched == null) {
            val games = withContext(Dispatchers.IO) { app.repository.games(m.id) }
            games.firstNotNullOfOrNull { it.second.importedPlayer }?.let { userName = it }
        }
        loaded = true
    }
    if (!loaded) return
    val otherName = watched?.second ?: Opponent.displayName(m.cpuLevel)
    val canRenameFirst = m.imported && watched != null
    var first by remember { mutableStateOf(userName) }
    var second by remember { mutableStateOf(otherName) }
    val oldDate = libraryPlayed(m)?.let { dateText(it) }.orEmpty()
    var date by remember { mutableStateOf(oldDate) }
    val parsed = parsePlayedDate(date)
    // A date already stored is not questioned.
    val dateWrong = if (date.trim() == oldDate) null else parsed.exceptionOrNull()?.message
    val namesBlank = m.imported && (first.isBlank() || second.isBlank())
    var saving by remember { mutableStateOf(false) }
    fun save() {
        saving = true
        val newFirst = first.trim().takeIf { canRenameFirst && it != userName }
        val newSecond = second.trim().takeIf { it != otherName }
        val newDate = date.trim().takeIf { it != oldDate }
        val playedAt = if (newDate == null) m.playedAt else playedAtOn(parsed.getOrNull(), m.playedAt)
        scope.launch {
            if (newFirst != null || newSecond != null || newDate != null) {
                app.repository.updateMatchDetails(m.id, newFirst, newSecond, playedAt)
                withContext(Dispatchers.IO) {
                    runCatching { TranscriptStore().setDetails(m.id, newFirst, newSecond, newDate) }
                        .onFailure { AppLog.error("Transcript of match ${m.id}", it) }
                }
                AppLog.i("Match details changed: match=${m.id}")
                onSaved()
            }
            onDismiss()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Match details") },
        text = {
            Column(Modifier.desktopVerticalScroll(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val labels = if (watched != null) "First player" to "Second player" else "Player" to "Opponent"
                if (canRenameFirst) OutlinedTextField(first, { first = it.take(NAME_MAX) }, Modifier.fillMaxWidth(), label = { Text(labels.first) }, singleLine = true)
                else Fact(labels.first, first)
                if (m.imported) OutlinedTextField(second, { second = it.take(NAME_MAX) }, Modifier.fillMaxWidth(), label = { Text(labels.second) }, singleLine = true)
                else Fact(labels.second, second)
                if (m.imported) OutlinedTextField(
                    date, { date = it.take(10) }, Modifier.width(200.dp), label = { Text("Played (YYYY-MM-DD)") },
                    placeholder = { Text("unknown") }, singleLine = true, isError = dateWrong != null,
                ) else Fact("Played", oldDate)
                dateWrong?.let { Note(it, error = true) }
                if (namesBlank) Note("Each player needs a name.", error = true)
                if (!m.imported) Note("Played here against the computer, so the names and date are fixed.")
                else Note("Changes stay on this computer: a sync doesn't take them to the phone.")
                Fact("Length", if (m.length == 0) "money game" else "${m.length} points")
                Fact("Result", "${libraryResult(m)}, ${m.humanScore}-${m.cpuScore}")
                Fact("Source", if (m.imported) "imported" else "played here")
                Fact("Added", dateText(m.startedAt))
            }
        },
        confirmButton = {
            if (m.imported) Button(enabled = !saving && dateWrong == null && !namesBlank, onClick = ::save) { Text("Save") }
            else Button(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = if (m.imported) ({ TextButton(onClick = onDismiss) { Text("Cancel") } }) else null,
    )
}

/** A line that can only be read: what it is, then its value. */
@Composable
private fun Fact(name: String, value: String) = Row(Modifier.fillMaxWidth()) {
    Text(name, Modifier.width(110.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun Note(text: String, error: Boolean = false) = Text(
    text, style = MaterialTheme.typography.bodyMedium,
    color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
)
