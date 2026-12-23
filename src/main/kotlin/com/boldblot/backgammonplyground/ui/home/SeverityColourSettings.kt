package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.data.SeverityPalette
import com.boldblot.backgammonplyground.ui.components.ErrorPill
import com.boldblot.backgammonplyground.ui.components.errText
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import com.boldblot.backgammonplyground.ui.deepdive.ColourDialog
import com.boldblot.backgammonplyground.ui.theme.SeverityColours

private val LEVELS = listOf(Severity.INACCURACY to -0.018f, Severity.ERROR to -0.052f, Severity.BLUNDER to -0.134f)

/** Preferences → Display: the colours of inaccuracies, errors and blunders, with an example of each; in Custom a click changes one. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeverityColourSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    val colours = SeverityColours.of(s.severityPalette, s.severityCustom)
    val custom = s.severityPalette == SeverityPalette.CUSTOM
    var editing by remember { mutableStateOf<Int?>(null) }
    Anchor(Prefs.severityPalette) {
        Text(Prefs.severityPalette.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (p in SeverityPalette.entries) FilterChip(
                selected = s.severityPalette == p,
                onClick = {
                    AppLog.i("Display: colours of mistakes ${p.name}")
                    // Custom starts from the colours shown now.
                    update { it.copy(severityPalette = p, severityCustom = if (p == SeverityPalette.CUSTOM && it.severityCustom.isBlank()) SeverityColours.encode(colours.chosen) else it.severityCustom) }
                },
                label = { Text(p.label) },
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 4.dp)) {
            LEVELS.forEachIndexed { i, (level, example) ->
                Row(
                    if (custom) Modifier.clickable { editing = i } else Modifier,
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(Modifier.size(20.dp).background(colours.chosen[i], CircleShape).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                    Text(level.label, style = MaterialTheme.typography.bodyMedium)
                    ErrorPill(errText(example), level, style = MaterialTheme.typography.bodySmall, mono = true)
                }
            }
        }
        Column {
            Text(
                s.severityPalette.note + if (custom) " Click one to change it." else "",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HelpText(Prefs.severityPalette.help, Prefs.severityPalette.more)
        }
    }
    editing?.let { i ->
        ColourDialog(LEVELS[i].first.label, colours.chosen[i], onDismiss = { editing = null }) { picked ->
            editing = null
            AppLog.i("Display: custom colour of ${LEVELS[i].first.name}")
            update { it.copy(severityCustom = SeverityColours.encode(colours.chosen.toMutableList().also { l -> l[i] = picked })) }
        }
    }
}
