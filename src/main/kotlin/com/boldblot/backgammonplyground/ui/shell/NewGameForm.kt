package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.CpuLevel
import com.boldblot.backgammonplyground.core.Elo
import com.boldblot.backgammonplyground.core.MatchRules
import com.boldblot.backgammonplyground.core.MistakeRate
import com.boldblot.backgammonplyground.data.GameChoices
import com.boldblot.backgammonplyground.ui.components.EngineChips
import com.boldblot.backgammonplyground.ui.components.FOUR_PLY_CHECKER_NOTE
import com.boldblot.backgammonplyground.ui.components.PlyChips
import com.boldblot.backgammonplyground.ui.components.engineChoice
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.IconButton
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.Switch

/** Match lengths offered in the list (any other length can be typed). */
private val LENGTHS = listOf(0, 1, 3, 5, 7, 9, 11, 13, 15, 17, 21, 25)

/** Longest match that can be typed in. */
private const val MAX_LENGTH = 99

/** The form's choices, and which of its lists is open (Enter is not a Start while one is). */
class NewGameState(initial: GameChoices) {
    var choices by mutableStateOf(initial)
    /** The Custom opponent is chosen, even when its rates are those of a preset. */
    var custom by mutableStateOf(MistakeRate.presets.none { it.rate == initial.mistakes })
    var menu by mutableStateOf<String?>(null)
}

/** One entry of the opponent list: its name, a short name for presets, its details and how to choose it. */
private class OpponentOption(val label: String, val short: String, val detail: String, val selected: Boolean, val choose: () -> Unit)

private fun opponents(state: NewGameState): List<OpponentOption> {
    val c = state.choices
    fun level(l: CpuLevel, label: String, short: String, detail: String) =
        OpponentOption(label, short, detail, c.level == l) { state.choices = state.choices.copy(level = l) }
    val customOn = c.level == CpuLevel.MISTAKES && (state.custom || MistakeRate.presets.none { it.rate == c.mistakes })
    return listOf(
        level(CpuLevel.NEW_BEST, CpuLevel.NEW_BEST.label, CpuLevel.NEW_BEST.label, "Matches with PureTD: T-Roller 48 · otherwise as PR <1"),
        level(CpuLevel.MAXIMUM, "PR <1 · World champion", "World champion", "Checker 3-ply, all moves, cube 3-ply · no mistakes"),
        level(CpuLevel.STRONG, "PR <2 · World class", "World class", "Checker 2-ply, all moves, cube 2-ply · no mistakes · faster"),
    ) + MistakeRate.presets.map { p ->
        OpponentOption("${p.name} · ${p.description}", p.description, p.rate.settingsText, c.level == CpuLevel.MISTAKES && c.mistakes == p.rate && !state.custom) {
            state.choices = state.choices.copy(level = CpuLevel.MISTAKES, mistakes = p.rate)
            state.custom = false
        }
    } + OpponentOption("Custom", "Custom", c.mistakes.settingsText, customOn) {
        state.choices = state.choices.copy(level = CpuLevel.MISTAKES)
        state.custom = true
    }
}

/** The name suggested for a preset of the choices shown: "7-point vs Expert". */
fun presetName(state: NewGameState): String {
    val n = state.choices.length
    val who = opponents(state).firstOrNull { it.selected }?.short ?: "Custom"
    return (if (n == 0) "Money" else "$n-point") + " vs $who"
}

/** Length, rules and opponent of a new game, in compact rows. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewGameForm(state: NewGameState) {
    val c = state.choices
    fun change(f: (GameChoices) -> GameChoices) { state.choices = f(state.choices) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LengthRow(state)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Check("Doubling cube", c.useCube) { v -> change { it.copy(useCube = v) } }
            if (c.length == 0) {
                Check("Jacoby", c.jacoby, c.useCube) { v -> change { it.copy(jacoby = v) } }
                Check("Beavers", c.beavers, c.useCube) { v -> change { it.copy(beavers = v) } }
                Check("Raccoons", c.raccoons, c.useCube && c.beavers) { v -> change { it.copy(raccoons = v) } }
                Row(Modifier.heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Automatic doubles", Modifier.padding(end = 8.dp), style = MaterialTheme.typography.bodyMedium)
                    fun name(n: Int) = when (n) { 0 -> "Off"; MatchRules.AUTO_DOUBLES_NO_LIMIT -> "No limit"; else -> "$n" }
                    Box {
                        OutlinedButton(onClick = { state.menu = "auto" }, enabled = c.useCube) {
                            Text(name(c.autoDoubles))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(state.menu == "auto", onDismissRequest = { state.menu = null }) {
                            for (n in listOf(0, 1, 2, 3, MatchRules.AUTO_DOUBLES_NO_LIMIT)) {
                                DropdownMenuItem(text = { Text(name(n)) }, onClick = { state.menu = null; change { it.copy(autoDoubles = n) } })
                            }
                        }
                    }
                }
            } else Check("Crawford rule", c.crawford, c.useCube) { v -> change { it.copy(crawford = v) } }
        }
        if (engineChoice) EngineChips(c.engine, { e -> change { it.copy(engine = e) } })
        OpponentRows(state)
    }
}

/** − and +, the box a length can be typed in, and the list of the usual ones. */
@Composable
private fun LengthRow(state: NewGameState) {
    val length = state.choices.length
    fun set(n: Int) { state.choices = state.choices.copy(length = n) }
    val shown = if (length == 0) "Money" else "$length"
    // What was typed stays as typed (also empty) until the box loses the focus or the length changes elsewhere.
    var typed by remember(length) { mutableStateOf(shown) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Length", Modifier.width(80.dp), style = MaterialTheme.typography.bodyMedium)
        IconButton(onClick = { set((length - 1).coerceAtLeast(0)) }, enabled = length > 0) { Icon(Icons.Default.Remove, "Shorter") }
        BasicTextField(
            value = typed,
            onValueChange = { t ->
                typed = t.filter(Char::isDigit).trimStart('0').take(2)
                typed.toIntOrNull()?.takeIf { it in 1..MAX_LENGTH }?.let(::set)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.width(72.dp).onFocusChanged { if (!it.isFocused) typed = shown },
            decorationBox = { field ->
                Box(
                    Modifier.height(32.dp).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) { field() }
            },
        )
        IconButton(onClick = { set((length + 1).coerceAtMost(MAX_LENGTH)) }, enabled = length < MAX_LENGTH) { Icon(Icons.Default.Add, "Longer") }
        Box {
            IconButton(onClick = { state.menu = "length" }) { Icon(Icons.Default.ArrowDropDown, "Usual lengths") }
            DropdownMenu(state.menu == "length", onDismissRequest = { state.menu = null }) {
                LENGTHS.forEach { n ->
                    DropdownMenuItem(text = { Text(if (n == 0) "Money" else "$n") }, onClick = { state.menu = null; set(n); typed = if (n == 0) "Money" else "$n" })
                }
            }
        }
    }
}

/** The opponent's list button, the details of the chosen one, and the Custom sliders. */
@Composable
internal fun OpponentRows(state: NewGameState) {
    val options = opponents(state)
    val chosen = options.firstOrNull { it.selected }
    val c = state.choices
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Opponent", Modifier.width(80.dp), style = MaterialTheme.typography.bodyMedium)
            Box {
                OutlinedButton(onClick = { state.menu = "opponent" }) {
                    Text(chosen?.label.orEmpty(), maxLines = 1)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(state.menu == "opponent", onDismissRequest = { state.menu = null }) {
                    options.forEach { o -> DropdownMenuItem(text = { Text(o.label) }, onClick = { state.menu = null; o.choose() }) }
                }
            }
        }
        Text(chosen?.detail.orEmpty(), Modifier.padding(top = 4.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (c.level == CpuLevel.MISTAKES) {
            Text(
                "About PR %.1f, rating about %.0f (estimates).".format(c.mistakes.estimatedPr, Elo.cpuRating(c.level, c.mistakes)),
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (chosen?.label == "Custom") CustomSliders(c.mistakes) { state.choices = state.choices.copy(mistakes = it) }
}

@Composable
private fun CustomSliders(mistakes: MistakeRate, change: (MistakeRate) -> Unit) {
    Column(Modifier.padding(horizontal = 8.dp)) {
        Text("Errors: ${MistakeRate.pct(mistakes.errors)} of decisions", style = MaterialTheme.typography.bodySmall)
        Slider(value = mistakes.errors * 100, valueRange = 0f..50f, steps = 49, onValueChange = { change(mistakes.copy(errors = Math.round(it) / 100f)) })
        Text("Blunders: ${MistakeRate.pct(mistakes.blunders)} of decisions", style = MaterialTheme.typography.bodySmall)
        Slider(value = mistakes.blunders * 100, valueRange = 0f..25f, steps = 49, onValueChange = { change(mistakes.copy(blunders = Math.round(it * 2) / 200f)) })
        Text("Largest mistake: %.2f equity".format(mistakes.maxMistake), style = MaterialTheme.typography.bodySmall)
        Slider(value = mistakes.maxMistake, valueRange = 0.10f..0.60f, steps = 9, onValueChange = { change(mistakes.copy(maxMistake = Math.round(it * 20) / 20f)) })
        Text("Checker play depth", style = MaterialTheme.typography.bodySmall)
        PlyChips(mistakes.checkerPlies, { change(mistakes.copy(checkerPlies = it)) })
        if (mistakes.checkerPlies == 4) {
            Text(FOUR_PLY_CHECKER_NOTE, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
        }
        Text("Cube depth", style = MaterialTheme.typography.bodySmall)
        PlyChips(mistakes.cubePlies, { change(mistakes.copy(cubePlies = it)) })
        Text(
            "It picks its mistakes from its own analysis at these depths: shallower is faster, and makes a few more small errors of its own.",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A checkbox and its label; the whole of it switches. */
@Composable
private fun Check(label: String, value: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.heightIn(min = 28.dp).toggleable(value, enabled = enabled, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Switch(checked = value, onCheckedChange = null, enabled = enabled, modifier = Modifier.padding(end = 8.dp))
        Text(
            label, style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
