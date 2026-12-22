package com.boldblot.backgammonplyground.ui.home

import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.boldblot.backgammonplyground.ui.controls.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.BuildConfig
import com.boldblot.backgammonplyground.PlyGroundApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** A starting depth by how long the player will wait: checker play and cube decisions (4-ply checker play is research only). */
private data class WaitChoice(val title: String, val note: String, val checkerPlies: Int, val cubePlies: Int)

private val WAIT_CHOICES = listOf(
    WaitChoice("Zero wait", "1-ply: the network alone. Instant, the least accurate.", 1, 1),
    WaitChoice("Almost zero wait", "2-ply: looks one roll ahead.", 2, 2),
    WaitChoice("Minimum wait", "3-ply: two rolls ahead. Strong, with a short wait on most computers.", 3, 3),
    WaitChoice("Put me on hold", "4-ply cube decisions, 3-ply checker play: the most accurate. A cube decision can take several seconds.", 3, 4),
)

/**
 * Shown once: when it has never been shown (a new install, or the app's data cleared); updates go
 * straight to the home screen. About opens it any time. What a ply is, and a starting
 * depth picked by how long the player will wait. The card matching the current depths is selected
 * (on a new install the defaults: Put me on hold), and Continue applies the card selected. The buttons stay at the
 * bottom; Enter continues to the speed test.
 */
@Composable
fun WelcomeScreen(app: PlyGroundApp, newInstall: Boolean, onSpeedTest: () -> Unit, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    var chosen by remember { mutableStateOf<AnalysisBudget?>(null) }
    LaunchedEffect(Unit) { chosen = AnalysisBudget.of(app.settings.settings.first().analysisBudget) }
    fun finish(then: () -> Unit) = scope.launch {
        val b = chosen
        app.settings.update { it.copy(welcomeSeen = BuildConfig.VERSION_NAME, analysisBudget = b?.ms ?: it.analysisBudget, budgetAsked = true) }
        com.boldblot.backgammonplyground.AppLog.i("Welcome: analysis budget ${b?.ms} ms")
        then()
    }
    val root = remember { FocusRequester() }
    var skipFocused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { runCatching { root.requestFocus() } }
    Scaffold { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().onPreviewKeyEvent { e ->
                // Skip keeps Enter while it has the focus.
                val enter = (e.key == Key.Enter || e.key == Key.NumPadEnter) && !skipFocused
                if (enter && e.type == KeyEventType.KeyDown) finish(onSpeedTest)
                enter
            }.focusRequester(root).focusable().padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(Modifier.weight(1f).fillMaxWidth().desktopVerticalScroll(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val body = MaterialTheme.typography.bodyMedium
                Text(
                    if (newInstall) "Welcome to Backgammon PlyGround" else "Backgammon PlyGround ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    "PlyGround analyzes your games with a backgammon engine: every move and cube decision gets an " +
                        "equity, and mistakes are shown as you play or in the review.",
                    style = body,
                )
                Text("What is a ply?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "How far ahead the engine looks. At 1-ply it judges each move by the position right after it, " +
                        "with its neural network alone. 2-ply also tries every roll your opponent could throw and their " +
                        "best reply; each further ply looks one more roll ahead. Deeper analysis is stronger but much " +
                        "slower.",
                    style = body,
                )
                Text("How long may an analysis take?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Longer analysis is more accurate. After this, a speed test (a few minutes) finds the best analysis that fits on this computer.", style = body)
                for (age in AnalysisBudget.entries) {
                    val selected = chosen == age
                    OutlinedCard(
                        onClick = { chosen = age },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        colors = if (selected) CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        else CardDefaults.outlinedCardColors(),
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = null)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(age.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(age.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Text(if (chosen != null) "Continue uses the one selected." else "If you don't choose, your analysis settings stay as they are.", style = body)
                Text(
                    "You'll see this screen once. To read it again or run the speed test, use the " +
                        "Help menu. You can change the depths any time in Preferences → Analysis.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val settings by app.settings.settings.collectAsState(initial = null)
                val done = settings?.let(::speedTestLine)
                if (done != null) Text(done, style = MaterialTheme.typography.bodySmall)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                OutlinedButton(onClick = { finish(onDone) }, modifier = Modifier.onFocusChanged { skipFocused = it.isFocused }) { Text("Skip") }
                Button(onClick = { finish(onSpeedTest) }) { Text("Continue to the speed test") }
            }
        }
    }
}
