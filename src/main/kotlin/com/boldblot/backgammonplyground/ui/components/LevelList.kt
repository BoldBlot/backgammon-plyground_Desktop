package com.boldblot.backgammonplyground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.LocalApp
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.ui.controls.LocalControls
import com.boldblot.backgammonplyground.ui.home.estimateTime

/** "about 0.4 s", "about 3 s", "about 2 min", "about 1.5 h". */
fun aboutTime(ms: Double): String = "about " + when {
    ms < 950 -> "%.1f s".format(java.util.Locale.ROOT, (ms / 1000).coerceAtLeast(0.1))
    ms < 90_000 -> "${Math.round(ms / 1000)} s"
    ms < 5_400_000 -> "${Math.round(ms / 60_000)} min"
    else -> "%.1f h".format(java.util.Locale.ROOT, ms / 3_600_000)
}

/** What a level costs: one decision's time, or with [decisions] to analyze (in [what], e.g. "this match") all of them. */
fun levelTimeText(ms: Double, decisions: Int?, what: String = "this match"): String =
    if (decisions == null || decisions <= 0) "${aboutTime(ms)} a decision" else "${aboutTime(ms * decisions)} for $what"

/** How many decisions a choice of level is for, where that is known: checker plays, cube decisions and what they are of. */
data class LevelCounts(val checker: Int, val cube: Int, val what: String = "this match")

/** The time at [depth] from the speed test (the middle of the reference positions); null without a measurement. */
@Composable
fun levelTime(depth: Depth, cube: Boolean, match: Boolean, counts: LevelCounts? = null): String? {
    val app = LocalApp.current ?: return null
    val settings by app.settings.settings.collectAsState(initial = null)
    val e = settings?.let { estimateTime(it, depth, cube, match) } ?: return null
    return levelTimeText((e.bestMs + e.worstMs) / 2, counts?.let { if (cube) it.cube else it.checker }, counts?.what ?: "")
}

/** A level's name and, where there is one, its time: a row of [LevelList] and of the menus that offer levels. */
@Composable
fun LevelLabel(name: String, time: String?, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(name, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        Spacer(Modifier.weight(1f))
        if (time != null) Text(time, Modifier.padding(start = 16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

/** The choice of an analysis level: a row for each, the chosen one marked. */
@Composable
fun <T> LevelList(levels: List<T>, selected: T?, name: (T) -> String, time: @Composable (T) -> String?, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val controls = LocalControls.current
    Column(modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, controls.shape).clip(controls.shape)) {
        levels.forEach { level ->
            val on = level == selected
            Row(
                Modifier.fillMaxWidth().heightIn(min = controls.menuRow)
                    .background(if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent)
                    .selectable(on, role = Role.RadioButton) { onSelect(level) }.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (on) Icon(Icons.Default.Check, null, Modifier.size(16.dp)) else Spacer(Modifier.size(16.dp))
                LevelLabel(name(level), time(level), Modifier.weight(1f).padding(start = 8.dp))
            }
        }
    }
}
