package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.TextButton
import com.boldblot.backgammonplyground.ui.controls.dangerColors
import kotlinx.coroutines.launch

/** The kinds "Clear data" offers, in the order they are cleared. */
internal val CLEAR_DATA_KINDS = listOf(ClearKind.GAME_RECORDS, ClearKind.STATISTICS, ClearKind.MATCHES, ClearKind.BLUNDERS, ClearKind.POSITIONS)

private fun ClearKind.noun(): String = when (this) {
    ClearKind.GAME_RECORDS -> "game records"
    ClearKind.STATISTICS -> "statistics"
    ClearKind.MATCHES -> "matches"
    ClearKind.BLUNDERS -> "New errors"
    ClearKind.POSITIONS -> "positions"
    ClearKind.OBSOLETE -> "analyses"
}

/** What the red button of "Clear data" says for the kinds ticked. */
internal fun clearButtonText(ticked: Set<ClearKind>): String {
    val kinds = CLEAR_DATA_KINDS.filter { it in ticked }
    return when (kinds.size) {
        0 -> "Clear"
        1 -> kinds[0].button.let { if (kinds[0] == ClearKind.BLUNDERS) "Clear New errors" else it }
        else -> "Clear " + kinds.dropLast(1).joinToString(", ") { it.noun() } + " and " + kinds.last().noun()
    }
}

/** Every kind of data that can be cleared, one checkbox each with how much there is; nothing is ticked at first. */
@Composable
internal fun ClearDataDialog(app: PlyGroundApp, onDismiss: () -> Unit) {
    var ticked by remember { mutableStateOf(emptySet<ClearKind>()) }
    var days by remember { mutableStateOf<Int?>(null) }
    val counts by produceState<Map<ClearKind, Int>>(emptyMap(), days) {
        val (records, inStats, matches) = app.repository.clearCounts(days)
        value = mapOf(
            ClearKind.GAME_RECORDS to records, ClearKind.STATISTICS to inStats, ClearKind.MATCHES to matches,
            ClearKind.BLUNDERS to app.repository.blunderCount(), ClearKind.POSITIONS to app.positions.countAll(),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss, enterConfirms = false,
        title = { Text("Clear data") },
        text = {
            Column(Modifier.desktopVerticalScroll(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                CLEAR_DATA_KINDS.forEach { k ->
                    val name = k.title.substringBefore(" (")
                    CheckRow(k in ticked, onChange = { on -> ticked = if (on) ticked + k else ticked - k }) {
                        Text(name + counts[k]?.let { " ($it)" }.orEmpty())
                        Text(k.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (k == ClearKind.GAME_RECORDS && k in ticked) Column(Modifier.padding(start = 30.dp)) {
                        listOf(null to "All finished matches", 30 to "Matches older than 30 days", 90 to "Matches older than 90 days")
                            .forEach { (d, label) -> Radio(label, days == d) { days = d } }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = ticked.isNotEmpty(), colors = dangerColors(),
                onClick = {
                    val kinds = CLEAR_DATA_KINDS.filter { it in ticked }
                    val age = days
                    onDismiss()
                    AppLog.i("Clear data: ${kinds.joinToString { it.name }}")
                    app.appScope.launch { kinds.forEach { it.run(app, age) } }
                },
            ) { Text(clearButtonText(ticked)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
