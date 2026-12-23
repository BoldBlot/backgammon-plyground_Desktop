package com.boldblot.backgammonplyground.ui.review

import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import com.boldblot.backgammonplyground.ui.controls.Switch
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
import androidx.compose.ui.window.DialogProperties
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.core.EngineKind
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.components.AnalysisLevelPicker

/** What "Analyze again" was asked to do. */
data class ReanalyzeRequest(
    val engine: EngineKind,
    val checker: Depth,
    val cube: Depth,
    /** The whole match rather than the game shown. */
    val wholeMatch: Boolean = false,
    /** The computer's decisions too. */
    val cpu: Boolean = true,
)

/**
 * Engine and depths for analyzing again, starting from the analysis settings. [gameNumber]
 * (game review only) offers this game or the whole match, and the computer's decisions.
 */
@Composable
fun ReanalyzeDialog(
    settings: Settings, gameNumber: Int?, onDismiss: () -> Unit,
    /** The computer's decisions are on by default: as in the settings, or because some of them were never analyzed. */
    cpuDefault: Boolean = settings.cpuAnalysis,
    title: String = "Analyze again",
    confirm: String = "Analyze",
    /** Said under the depths when the choice of game and match isn't offered. */
    note: String? = null,
    /** A match position or game: the match depths in Settings to start from, and the searches by played-out games on offer. */
    match: Boolean = false,
    /** The whole match (from the game quiz's menu): no game to pick, the computer's decisions on offer. */
    wholeMatch: Boolean = false,
    /** Evaluating one move shows the checker play depth only, one cube decision the cube depth only. */
    showChecker: Boolean = true,
    showCube: Boolean = true,
    /** One decision, of this kind: only its own depth is asked for. */
    only: DecisionKind? = null,
    /** The decisions the choice of game, match and computer covers, to say how long they take. */
    counts: ((ReanalyzeRequest) -> com.boldblot.backgammonplyground.ui.components.LevelCounts?)? = null,
    onStart: (ReanalyzeRequest) -> Unit,
) {
    @Suppress("NAME_SHADOWING") val showChecker = showChecker && (only == null || only == DecisionKind.CHECKER)
    @Suppress("NAME_SHADOWING") val showCube = showCube && (only == null || only != DecisionKind.CHECKER)
    val landscape = true   // the desktop dialog is wide: Android's two-column form
    var r by remember { mutableStateOf(ReanalyzeRequest(settings.analysisEngine, settings.checkerDepth(match), settings.cubeDepth(match), wholeMatch = wholeMatch, cpu = cpuDefault)) }
    // The options below the depths: this game or the match, the computer's decisions.
    val options: @Composable () -> Unit = {
        if (gameNumber != null || wholeMatch) {
            Spacer(Modifier.height(if (landscape) 4.dp else 10.dp))
            if (gameNumber != null) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((whole, label) in listOf(false to "Game $gameNumber", true to "Whole match"))
                    FilterChip(selected = r.wholeMatch == whole, onClick = { r = r.copy(wholeMatch = whole) }, label = { Text(label, maxLines = 1) })
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Switch(r.cpu, { r = r.copy(cpu = it) }, modifier = Modifier.padding(end = 10.dp))
                Text("The computer's decisions too", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "The new analysis replaces the old one, in the review and in your statistics.",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        // Wider than the default, so that four depth buttons fit across (two columns on the desktop).
        modifier = if (showChecker && showCube) Modifier.fillMaxWidth(0.94f).widthIn(max = 760.dp) else Modifier.width(460.dp),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = null,
        text = {
            Column(Modifier.desktopVerticalScroll()) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
                AnalysisLevelPicker(
                    engine = r.engine, onEngine = { r = r.copy(engine = it) },
                    checker = r.checker, cube = r.cube, onChange = { c, cube -> r = r.copy(checker = c, cube = cube) }, match = match,
                    landscape = landscape, extra = if (landscape) options else null,
                    showChecker = showChecker, showCube = showCube, counts = counts?.invoke(r),
                )
                if (note != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = { TextButton(onClick = { onStart(r) }) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
