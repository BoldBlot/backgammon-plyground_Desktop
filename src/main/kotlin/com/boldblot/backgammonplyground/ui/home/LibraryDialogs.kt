package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.collectAsState
import com.boldblot.backgammonplyground.ui.controls.Button
import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import com.boldblot.backgammonplyground.showMessage
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.AutoLabel
import com.boldblot.backgammonplyground.core.Labels
import com.boldblot.backgammonplyground.core.MatImport
import com.boldblot.backgammonplyground.data.SavedBlunder
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.ui.review.ReanalyzeDialog
import com.boldblot.backgammonplyground.ui.review.ReanalyzeRequest
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** True if [text] looks like a .mat match file (rather than a positions file). */
fun looksLikeMatch(text: String): Boolean =
    Regex("""^\s*\d+\s+point\s+match""", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE)).containsMatchIn(text) &&
        Regex("""^\s*Game\s+\d+""", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE)).containsMatchIn(text)

private const val NEITHER = "Neither (I'm watching)"

/** Whose mistakes an import puts in New errors; with [watched] there are no "my" mistakes. */
@Composable
private fun ErrorChoice(watched: Boolean, both: Boolean, onChange: (Boolean) -> Unit) {
    Text("Add to New errors", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(ChipGapH)) {
        FilterChip(selected = !both, onClick = { onChange(false) }, label = { Text(if (watched) "None" else "My mistakes") })
        FilterChip(selected = both, onClick = { onChange(true) }, label = { Text("Both players' mistakes") })
    }
}

/**
 * Importing a .mat file into the Match Library: which of the two players is "you", and whose
 * mistakes go to New errors. [onImport] gets the column chosen (0 = the first player) and
 * whether the opponent's mistakes go on the list too.
 */
@Composable
fun MatchImportDialog(
    match: MatImport.ParsedMatch, defaultYou: Int = 1,
    /** From an .xg file: the match comes with eXtreme Gammon's analysis. */
    analyzed: Boolean = false,
    /** Of several files picked whose players differ: the file's name, shown in the dialog (one dialog per file). */
    fileName: String? = null,
    onDismiss: () -> Unit, settings: Settings? = null,
    /** The player chosen, whose mistakes, and the levels chosen for the two sides of the board (null: as in Preferences). */
    onImport: (you: Int, both: Boolean, levels: List<Pair<Int, Int>?>?) -> Unit,
) {
    var you by remember(match) { mutableIntStateOf(defaultYou) }
    var both by remember(match) { mutableStateOf(false) }
    // By the file's player: what was chosen for them.
    var levels by remember(match) { mutableStateOf(listOf<ReanalyzeRequest?>(null, null)) }
    // Each file player's decisions to analyze, for the time it takes.
    val decisions by produceState<List<List<DecisionKind>>?>(null, match) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                val all = MatImport.replay(match, 0, skipBad = analyzed).games.flatMap { it.state.decisions }.filter { it.pending }
                listOf(Player.HUMAN, Player.CPU).map { p -> all.filter { it.player == p }.map { it.kind } }
            }.getOrNull()
        }
    }
    val r = match.rules
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import match") },
        text = {
            Column {
                fileName?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
                Text(
                    (if (r.isMoney) "Unlimited session" else "${r.length}-point match") +
                        " · ${match.games.size} game${if (match.games.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text("Which player are you?", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
                (match.names.mapIndexed { i, name -> i to name } + (-1 to NEITHER)).forEach { (i, name) ->
                    // Switching to or from Neither changes what "not both" means, so the choice starts over.
                    fun pick() { if ((i < 0) != (you < 0)) both = false; you = i }
                    Row(Modifier.fillMaxWidth().clickable { pick() }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = you == i, onClick = { pick() })
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 6.dp))
                        Text(name)
                    }
                }
                ErrorChoice(watched = you < 0, both = both) { both = it }
                if (settings != null) LevelChoice(
                    settings, !r.isMoney, match.names, levels, { i, l -> levels = levels.mapIndexed { k, old -> if (k == i) l else old } },
                    decisions?.takeIf { !analyzed },
                )
                Text(
                    (if (analyzed) "The match comes with the analysis in the .xg file (eXtreme Gammon); decisions the file has none for " +
                        "are analyzed in the background. Analyze again replaces it, and the file's analysis can be restored. "
                    else "The match is analyzed in the background, at the depths in Preferences → Analysis; its PR and mistakes fill in as it goes. ") +
                        if (you < 0) "It is kept out of your statistics and rating, and nothing in it counts as yours."
                        else "It is left out of your statistics and rating (its menu can count it). " +
                            "The opponent's mistakes are shown from their side and labelled Opponent's.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        },
        confirmButton = {
            // The importer's side of the board first; neither: the first player takes it.
            val order = if (you == 1) listOf(1, 0) else listOf(0, 1)
            Button(onClick = { onImport(you, both, chosenLevels(levels, order)) }) { Text("Import") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

private fun chosenLevels(levels: List<ReanalyzeRequest?>, order: List<Int>): List<Pair<Int, Int>?>? =
    order.map { i -> levels[i]?.let { it.checker.code to it.cube.code } }.takeIf { list -> list.any { it != null } }

/**
 * The analysis level of each player's decisions, for this import only, and about how long the analysis takes by the
 * speed test's times. [decisions]: each player's decisions waiting (null: no estimate).
 */
@Composable
private fun LevelChoice(
    s: Settings, match: Boolean, names: List<String>, levels: List<ReanalyzeRequest?>, onChange: (Int, ReanalyzeRequest?) -> Unit,
    decisions: List<List<DecisionKind>>?,
) {
    var picking by remember { mutableStateOf<Int?>(null) }
    Text("Analysis level", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    var millis: Double? = 0.0
    names.forEachIndexed { i, name ->
        val checker = levels[i]?.checker ?: s.checkerDepth(match)
        val cube = levels[i]?.cube ?: s.cubeDepth(match)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$name: ${checker.label()}, cube ${cube.label(cube = true)}" + if (levels[i] == null) " (Preferences)" else "",
                Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = { picking = i }) { Text("Change…") }
        }
        decisions?.getOrNull(i)?.forEach { kind ->
            val cubeDecision = kind != DecisionKind.CHECKER
            val e = estimateTime(s, if (cubeDecision) cube else checker, cubeDecision, match)
            millis = millis?.let { sum -> e?.let { sum + (it.bestMs + it.worstMs) / 2 } }
        }
    }
    val count = decisions?.sumOf { it.size } ?: 0
    val time = millis
    if (count > 0 && time != null) Text(
        "$count decisions: ${com.boldblot.backgammonplyground.ui.components.aboutTime(time)}",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    picking?.let { i ->
        val own = decisions?.getOrNull(i)?.let { list ->
            com.boldblot.backgammonplyground.ui.components.LevelCounts(list.count { it == DecisionKind.CHECKER }, list.count { it != DecisionKind.CHECKER })
        }
        ReanalyzeDialog(
            s, gameNumber = null, onDismiss = { picking = null }, title = "Analysis level: ${names[i]}", confirm = "OK", match = match,
            counts = { own },
            onStart = { picking = null; onChange(i, it) },
        )
    }
}

/**
 * Importing several match files at once: a list of them, each with who "you" are in it ([defaults]: the index in the file's names, -1:
 * neither), then whose mistakes go to New errors and the levels, for all of them. [onImport] gets the choices in the files' order.
 */
@Composable
fun MatchesImportDialog(
    files: List<com.boldblot.backgammonplyground.core.MatchFileRead>, defaults: List<Int>, onDismiss: () -> Unit, settings: Settings,
    /** The levels are for "you" and for the other player, in that order (null: as in Preferences). */
    onImport: (sides: List<Int>, both: Boolean, levels: List<Pair<Int, Int>?>?) -> Unit,
) {
    var sides by remember(files) { mutableStateOf(defaults) }
    var both by remember { mutableStateOf(false) }
    var levels by remember { mutableStateOf(listOf<ReanalyzeRequest?>(null, null)) }
    val watched = sides.all { it < 0 }
    val xg = files.count { it.xg != null }
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import ${files.size} matches") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Which player are you?", style = MaterialTheme.typography.titleSmall)
                // A long list scrolls by itself, so that the choices under it stay in sight.
                Column(Modifier.fillMaxWidth().padding(top = 4.dp).heightIn(max = 260.dp).verticalScroll(rememberScrollState())) {
                    files.forEachIndexed { i, f ->
                        val r = f.match.rules
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(f.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                Text(
                                    f.match.names.joinToString(" – ") + (if (r.isMoney) " · money" else " · ${r.length} pt") + " · ${f.match.games.size} game${if (f.match.games.size == 1) "" else "s"}",
                                    style = MaterialTheme.typography.bodySmall, color = grey, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            }
                            SidePicker(f.match.names, sides[i]) { side ->
                                val was = sides
                                // A name picked in one file is picked in the others that have it.
                                val name = f.match.names.getOrNull(side)
                                sides = was.mapIndexed { k, old -> if (k == i) side else if (name != null) files[k].match.names.indexOf(name).takeIf { it >= 0 } ?: old else old }
                                if (sides.all { it < 0 } != was.all { it < 0 }) both = false
                            }
                        }
                    }
                }
                ErrorChoice(watched = watched, both = both) { both = it }
                LevelChoice(
                    settings, files.any { !it.match.rules.isMoney }, if (watched) listOf("First player", "Second player") else listOf("You", "Opponent"),
                    levels, { i, l -> levels = levels.mapIndexed { k, old -> if (k == i) l else old } }, null,
                )
                Text(
                    (if (xg > 0) "Matches from .xg files come with the analysis in the file (eXtreme Gammon); " +
                        "the rest, and decisions without one, are analyzed in the background. "
                    else "The matches are analyzed in the background. ") +
                        "They are left out of your statistics and rating (each match's menu can count it).",
                    style = MaterialTheme.typography.bodySmall, color = grey, modifier = Modifier.padding(top = 12.dp),
                )
            }
        },
        confirmButton = { Button(onClick = { onImport(sides, both, chosenLevels(levels, listOf(0, 1))) }) { Text("Import ${files.size}") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** Who the user is in a file, as a small list: its players, or neither (-1). */
@Composable
private fun SidePicker(names: List<String>, side: Int, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        com.boldblot.backgammonplyground.ui.controls.OutlinedButton(
            onClick = { open = true }, contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 10.dp, end = 4.dp),
        ) {
            Text(names.getOrNull(side) ?: NEITHER, maxLines = 1)
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.ArrowDropDown, "Choose who you are")
        }
        com.boldblot.backgammonplyground.ui.controls.DropdownMenu(open, onDismissRequest = { open = false }) {
            (names.mapIndexed { i, n -> i to n } + (-1 to NEITHER)).forEach { (i, n) ->
                com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem(text = { Text(n) }, onClick = { open = false; onPick(i) })
            }
        }
    }
}

/**
 * New errors' Save: [errors] are copied to My positions with their labels, sorted into the Checker and Cube folders ([split]) or into no
 * folder, and leave New errors. [onAdded] runs once they are gone from the list.
 */
fun saveErrors(app: PlyGroundApp, errors: List<SavedBlunder>, split: Boolean, /** This folder instead: its id and name. */ folder: Pair<Long, String>? = null, onAdded: () -> Unit) {
    if (errors.isEmpty()) return
    app.appScope.launch {
        val jacoby: suspend (Long) -> Boolean = { m -> app.repository.match(m)?.jacoby ?: true }
        val filed = if (folder != null) app.positions.addBlunders(errors, folder.first, jacoby) else app.positions.fileErrors(errors, split, jacoby)
        val added = filed.added
        val max = app.settings.settings.first().positionsMax
        val text = when {
            filed.refused.isNotEmpty() ->
                "Saved $added. ${com.boldblot.backgammonplyground.data.PositionsRepository.fullText(max)} The other ${filed.refused.size} stay in New errors."

            added == 0 -> "All of them were already there."
            folder != null -> "Saved $added to \u201c${folder.second}\u201d."
            split -> "Saved $added to Checker and Cube."
            else -> "Saved $added to My positions."
        }
        app.repository.removeBlunders(errors.map { it.entity.id }.filterNot { it in filed.refused })
        withContext(Dispatchers.Main) {
            showMessage(text)
            onAdded()
        }
    }
}

/** Before all of a list is saved ([saveErrors]): how many, and the folder, which is remembered. */
@Composable
fun AddErrorsDialog(app: PlyGroundApp, errors: List<SavedBlunder>, onDismiss: () -> Unit, onAdded: () -> Unit) {
    val settings by app.settings.settings.collectAsState(initial = null)
    val sort = settings?.errorsSort ?: return
    val cube = errors.count { AutoLabel.CUBE.name in it.labels }
    val n = errors.size
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save $n position${if (n == 1) "" else "s"} to My positions") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FolderChoice(sort) { v -> app.appScope.launch { app.settings.update { it.copy(errorsSort = v) } } }
                Text(
                    (if (sort == com.boldblot.backgammonplyground.data.ErrorsSort.SPLIT) "${n - cube} go to the Checker folder and $cube to the Cube folder. " else "") +
                        "Positions already there are skipped; each one keeps its labels and leaves this list.",
                )
            }
        },
        confirmButton = {
            Button(onClick = { onDismiss(); saveErrors(app, errors, sort == com.boldblot.backgammonplyground.data.ErrorsSort.SPLIT, onAdded = onAdded) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
