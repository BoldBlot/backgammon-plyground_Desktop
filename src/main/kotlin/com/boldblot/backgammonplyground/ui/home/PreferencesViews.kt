package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import com.boldblot.backgammonplyground.ui.components.Tooltip
import com.boldblot.backgammonplyground.ui.controls.Checkbox
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import kotlinx.coroutines.delay

/** The setting the search went to; a new one each time, so that going to the same setting again shows it again. */
class PrefTarget(val pref: Pref)

/** Where the search went, and which settings are on the page now. */
class PrefShown(val target: PrefTarget?, private val present: MutableSet<Pref>) {
    fun add(p: Pref) { present.add(p) }
    fun remove(p: Pref) { present.remove(p) }

    /** The setting to show for [target]: itself, or what it is under when the page doesn't show it now. */
    fun toShow(): Pref? = generateSequence(target?.pref) { it.under }.firstOrNull { it in present }
}

val LocalPrefShown = staticCompositionLocalOf<PrefShown?> { null }

/** The place of [pref] on its page: the search scrolls here and lights it for a moment. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Anchor(pref: Pref, content: @Composable ColumnScope.() -> Unit) {
    val shown = LocalPrefShown.current
    val requester = remember { BringIntoViewRequester() }
    var lit by remember { mutableStateOf(false) }
    DisposableEffect(shown, pref) {
        shown?.add(pref)
        onDispose { shown?.remove(pref) }
    }
    LaunchedEffect(shown?.target) {
        lit = false
        if (shown?.target == null) return@LaunchedEffect
        // Once the page is laid out and every setting on it is known.
        withFrameNanos {}
        withFrameNanos {}
        if (shown.toShow() === pref) {
            requester.bringIntoView()
            lit = true
            delay(2000)
            lit = false
        }
    }
    Column(
        Modifier.fillMaxWidth().bringIntoViewRequester(requester)
            .background(if (lit) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent, RoundedCornerShape(6.dp)),
        content = content,
    )
}

/** The small "?" with the full text: in a tooltip on pointing, and on a click in a box that stays until dismissed. */
@Composable
private fun MoreButton(text: String) {
    var open by remember { mutableStateOf(false) }
    Box {
        Tooltip(text) {
            Box(
                Modifier.padding(horizontal = 6.dp).size(22.dp).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable { open = true }.semantics { contentDescription = "More about this setting" },
                contentAlignment = Alignment.Center,
            ) { Text("?", style = MaterialTheme.typography.labelMedium) }
        }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            Text(text, Modifier.widthIn(max = 420.dp).padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** The line of help under a setting, with its "?" when there is more to say. */
@Composable
fun HelpText(help: String, more: String? = null, modifier: Modifier = Modifier) {
    if (help.isEmpty() && more == null) return
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (help.isNotEmpty()) Text(help, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (more != null && more != help) MoreButton(more)
    }
}

/** A checkbox at the left with its label beside it; the whole row switches. */
@Composable
fun CheckRow(value: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value, enabled = enabled, role = Role.Checkbox, onValueChange = onChange).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = value, onCheckedChange = null, enabled = enabled, modifier = Modifier.padding(end = 10.dp))
        Column(Modifier.weight(1f), content = content)
    }
}

/** An on or off setting with its help under the label. */
@Composable
fun Toggle(pref: Pref, value: Boolean, enabled: Boolean = true, help: String = pref.help, more: String? = pref.more, onChange: (Boolean) -> Unit) {
    Anchor(pref) {
        CheckRow(value, enabled, onChange) {
            Text(pref.name, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HelpText(help, more, Modifier.padding(start = 30.dp))
    }
}

/** A label and a row of chips, one per choice, with the setting's help under them. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Chips(
    pref: Pref, options: List<T>, selected: T, name: (T) -> String, enabled: Boolean = true,
    help: String = pref.help, more: String? = pref.more, onPick: (T) -> Unit,
) {
    Anchor(pref) {
        Text(
            pref.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp),
            color = if (enabled) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
            options.forEach { o -> FilterChip(selected = selected == o, onClick = { onPick(o) }, enabled = enabled, label = { Text(name(o)) }) }
        }
        HelpText(help, more)
    }
}
