package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.KeyHandler
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.CpuLevel
import com.boldblot.backgammonplyground.core.EngineKind
import com.boldblot.backgammonplyground.core.MatchRules
import com.boldblot.backgammonplyground.core.MatchState
import com.boldblot.backgammonplyground.core.MistakeRate
import com.boldblot.backgammonplyground.core.PerformanceTotals
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.data.AppJson
import com.boldblot.backgammonplyground.data.GameChoices
import com.boldblot.backgammonplyground.data.GamePreset
import com.boldblot.backgammonplyground.data.GamePresets
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.components.rowPointer
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.AssistChip
import com.boldblot.backgammonplyground.ui.controls.Button
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import com.boldblot.backgammonplyground.ui.controls.TextButton
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.positions.dueQueue
import com.boldblot.backgammonplyground.ui.positions.quizPositions
import com.boldblot.backgammonplyground.ui.theme.BrandRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.boldblot.backgammonplyground.ui.components.dateText
import com.boldblot.backgammonplyground.ui.components.dateTimeText

/** Recent matches shown on the Start page. */
private const val RECENT = 20

/** What the Study block counts; [due] and [fresh] are null without spaced repetition. */
private data class StudyCounts(val due: Int?, val fresh: Int?, val errors: Int)

/** A dialog about one saved preset, or about saving a new one ([index] null). */
private data class NameRequest(val index: Int?, val suggestion: String)

/**
 * What the app opens on: the unfinished match if there is one, the new game options with the saved presets, the recent
 * matches and what there is to study. The new game choices are remembered in the settings when a game starts.
 */
@Composable
fun StartScreen(
    app: PlyGroundApp, gameVm: GameViewModel, hasMatch: Boolean, onContinue: () -> Unit,
    onStart: (MatchRules, CpuLevel, MistakeRate?, EngineKind) -> Unit,
) {
    val shell = LocalShell.current
    val settings by app.settings.settings.collectAsState(initial = null)
    val s = settings ?: return
    val game by gameVm.state.collectAsState()
    val match = game.match?.takeIf { hasMatch }
    val stored = GameChoices.of(s)
    val form = remember(stored) { NewGameState(stored) }
    val presets = remember(s.gamePresets) { GamePresets.decode(s.gamePresets) }
    val scope = rememberCoroutineScope()

    // Choices waiting for "Replace the current match?".
    var replace by remember { mutableStateOf<GameChoices?>(null) }
    var discard by remember { mutableStateOf(false) }
    var naming by remember { mutableStateOf<NameRequest?>(null) }

    fun start(c: GameChoices) {
        scope.launch {
            app.settings.update { c.remembered(it) }
            onStart(c.rules(), c.level, c.mistakes, c.engine)
        }
    }
    fun ask(c: GameChoices) { if (hasMatch) replace = c else start(c) }
    fun changePresets(f: (List<GamePreset>) -> List<GamePreset>) {
        scope.launch { app.settings.update { it.copy(gamePresets = GamePresets.encode(f(GamePresets.decode(it.gamePresets)))) } }
    }

    // Enter presses the red button: Continue, or Start with the choices shown.
    KeyHandler(
        enabled = replace == null && !discard && naming == null && form.menu == null,
        help = listOf("Enter" to if (hasMatch) "Continue match" else "Start the game"),
    ) { e ->
        if (e.type != KeyEventType.KeyDown || (e.key != Key.Enter && e.key != Key.NumPadEnter)) return@KeyHandler false
        if (hasMatch) onContinue() else start(form.choices)
        true
    }

    // Matches and positions can change in other windows, so both lists are read again when this one gets the focus.
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    var deleted by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { app.deletions.waiting.collect { deleted++ } }
    var recent by remember { mutableStateOf<List<MatchEntity>?>(null) }
    LaunchedEffect(focused, deleted, hasMatch, shell.recent) {
        recent = withContext(Dispatchers.IO) { app.repository.recentMatches(shell.recent, RECENT) }
    }
    var study by remember { mutableStateOf<StudyCounts?>(null) }
    LaunchedEffect(focused, deleted, hasMatch, s.srsEnabled, s.srsNewPerDay, s.srsRetentionPct) {
        study = withContext(Dispatchers.IO) {
            val q = if (s.srsEnabled) dueQueue(app, quizPositions(app, emptyList()), s) else null
            StudyCounts(q?.due?.size, q?.fresh?.size, app.repository.blunderCount())
        }
    }

    val red = ButtonDefaults.buttonColors(containerColor = BrandRed, contentColor = Color.White)
    val continueBlock: @Composable () -> Unit = {
        match?.let { ContinueCard(it, red, onContinue) { discard = true } }
    }
    val newGame: @Composable () -> Unit = {
        Card("New game") {
            NewGameForm(form)
            if (presets.isNotEmpty()) PresetChips(presets, form, onPlay = { ask(it.choices) }, onRename = { naming = NameRequest(it, presets[it].name) }) { i ->
                changePresets { list -> list.filterIndexed { n, _ -> n != i } }
            }
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { ask(form.choices) }, colors = if (hasMatch) ButtonDefaults.buttonColors() else red) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Start")
                }
                TextButton(onClick = { naming = NameRequest(null, presetName(form)) }, enabled = presets.size < GamePresets.MAX) { Text("Save as preset…") }
            }
        }
    }
    val recentBlock: @Composable (Int) -> Unit = { n -> RecentCard(shell, recent?.take(n)) }
    val studyBlock: @Composable () -> Unit = { StudyCard(shell, study) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val two = maxWidth >= 900.dp
        // As many recent matches as the page has room for beside the new game, over the study block.
        val rows = ((maxHeight - 300.dp - if (match != null) 120.dp else 0.dp) / 28.dp).toInt().coerceIn(5, RECENT)
        Box(Modifier.fillMaxSize().desktopVerticalScroll(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 1100.dp).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                continueBlock()
                if (two) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) { newGame() }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) { recentBlock(rows); studyBlock() }
                } else {
                    newGame()
                    recentBlock(5)
                    studyBlock()
                }
            }
        }
    }

    replace?.let { c ->
        AlertDialog(
            onDismissRequest = { replace = null },
            title = { Text("Replace the current match?") },
            text = { Text("The match in progress will be abandoned. Its finished games stay in your statistics.") },
            confirmButton = { TextButton(onClick = { replace = null; start(c) }) { Text("Start new") } },
            dismissButton = { TextButton(onClick = { replace = null }) { Text("Cancel") } },
        )
    }
    if (discard) {
        AlertDialog(
            onDismissRequest = { discard = false },
            title = { Text("Discard this match?") },
            text = { Text("The match in progress will be abandoned. Its finished games stay in your statistics.") },
            confirmButton = { TextButton(onClick = { discard = false; gameVm.abandonMatch() }) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { discard = false }) { Text("Cancel") } },
        )
    }
    naming?.let { request ->
        NameDialog(request, onDismiss = { naming = null }) { name ->
            naming = null
            val i = request.index
            val choices = form.choices
            changePresets { list ->
                // Saving under a name that is taken replaces that preset.
                if (i != null) list.mapIndexed { n, p -> if (n == i) p.copy(name = name) else p }
                else if (list.any { it.name == name }) list.map { if (it.name == name) GamePreset(name, choices) else it }
                else list + GamePreset(name, choices)
            }
        }
    }
}

/** A quiet block of the page: a title, a thin border and small corners. */
@Composable
private fun Card(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(title, Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContinueCard(m: MatchState, red: androidx.compose.material3.ButtonColors, onContinue: () -> Unit, onDiscard: () -> Unit) {
    Card("Continue") {
        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column {
                val length = if (m.rules.isMoney) "money game" else "${m.rules.length}-point match"
                Text("${m.opponentLabel} · $length", style = MaterialTheme.typography.bodyMedium)
                val started = dateTimeText(m.startedAt)
                Text(
                    "Score ${m.score[Player.HUMAN]}–${m.score[Player.CPU]} · game ${m.gameNumber} · started $started",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onContinue, colors = red) { Text("Continue") }
                OutlinedButton(onClick = onDiscard) { Text("Discard…") }
            }
        }
    }
}

/** The saved presets: a click starts that game, the right button renames or deletes. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetChips(presets: List<GamePreset>, form: NewGameState, onPlay: (GamePreset) -> Unit, onRename: (Int) -> Unit, onDelete: (Int) -> Unit) {
    FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        presets.forEachIndexed { i, p ->
            Box(Modifier.rowPointer(onPress = { _, _ -> }, onMenu = { form.menu = "preset$i" })) {
                AssistChip(onClick = { onPlay(p) }, label = { Text(p.name, maxLines = 1) })
                DropdownMenu(form.menu == "preset$i", onDismissRequest = { form.menu = null }, atPointer = true) {
                    DropdownMenuItem(text = { Text("Rename…") }, onClick = { form.menu = null; onRename(i) })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { form.menu = null; onDelete(i) })
                }
            }
        }
    }
}

@Composable
private fun NameDialog(request: NameRequest, onDismiss: () -> Unit, onName: (String) -> Unit) {
    var name by remember { mutableStateOf(TextFieldValue(request.suggestion, TextRange(0, request.suggestion.length))) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (request.index == null) "Save as preset" else "Rename preset") },
        text = { OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onName(name.text.trim()) }, enabled = name.text.isNotBlank()) { Text(if (request.index == null) "Save" else "Rename") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun RecentCard(shell: ShellState, matches: List<MatchEntity>?) {
    Card("Recent matches") {
        if (matches == null) return@Card
        if (matches.isEmpty()) {
            Text("No matches yet.", style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = { importMatch(shell) }, modifier = Modifier.padding(top = 6.dp)) { Text("Import matches…") }
            return@Card
        }
        matches.forEach { m ->
            Row(
                Modifier.fillMaxWidth().clickable { shell.open(plainReview(m.id)) }.heightIn(min = 28.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val pr = m.humanPerformance?.let { runCatching { AppJson.decodeFromString<PerformanceTotals>(it) }.getOrNull() }?.pr
                val style = MaterialTheme.typography.bodyMedium
                val quiet = MaterialTheme.colorScheme.onSurfaceVariant
                Text(matchTitle(m), Modifier.weight(1f), style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${m.humanScore}–${m.cpuScore}", Modifier.width(48.dp), style = style, textAlign = TextAlign.End, maxLines = 1)
                Text(pr?.let { "PR %.1f".format(it) }.orEmpty(), Modifier.width(64.dp), style = style, color = quiet, textAlign = TextAlign.End, maxLines = 1)
                Text(dateText(m.startedAt), Modifier.width(100.dp), style = style, color = quiet, textAlign = TextAlign.End, maxLines = 1)
            }
        }
        Link("Match Library") { shell.libraryOpen = true }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyCard(shell: ShellState, counts: StudyCounts?) {
    Card("Study") {
        if (counts?.due != null) {
            Text("${counts.due} due for review · ${counts.fresh} new today", style = MaterialTheme.typography.bodyMedium)
        }
        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedButton(onClick = { shell.quickQuiz() }) { Text("Quick quiz") }
            OutlinedButton(onClick = { shell.quizSetup = QuizSetup() }) { Text("Quiz…") }
        }
        Link("New errors" + (counts?.let { " (${it.errors})" } ?: "")) { shell.openPositions(PositionsPane.Errors) }
        Link("My positions") { shell.openPositions(PositionsPane.Folder(null)) }
    }
}

/** A line of a block that leads somewhere else. */
@Composable
private fun Link(label: String, onClick: () -> Unit) {
    // At the edge of the block's text, with an arrow.
    TextButton(onClick = onClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(end = 6.dp)) {
        Text(label)
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp))
    }
}
