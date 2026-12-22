package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.data.LibraryFilter
import com.boldblot.backgammonplyground.data.LibraryKind
import com.boldblot.backgammonplyground.data.LibraryOutcome
import com.boldblot.backgammonplyground.data.LibraryPeriod
import com.boldblot.backgammonplyground.data.LibraryView
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import com.boldblot.backgammonplyground.ui.controls.TextButton

/**
 * The row above the Match Library's table: the search box and the filter's lists (within a list any of the ticked,
 * across lists all of them). The table changes at once. [all]: the library's matches, whose lengths and opponents are
 * offered.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryFilterRow(
    all: List<MatchEntity>, filter: LibraryFilter, onFilter: (LibraryFilter) -> Unit,
    search: String, onSearch: (String) -> Unit, searchFocus: FocusRequester,
) {
    val lengths = remember(all) { all.map { it.length }.filter { it > 0 }.distinct().sorted() }
    val opponents = remember(all) { all.map { Opponent.name(it.cpuLevel) }.distinct().sorted() }
    fun <T> Set<T>.toggled(o: T): Set<T> = if (o in this) this - o else this + o
    fun summary(title: String, chosen: List<String>): String = when {
        chosen.isEmpty() -> title
        chosen.size <= 2 -> "$title: ${chosen.joinToString(", ")}"
        else -> "$title: ${chosen.size} chosen"
    }
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = search, onValueChange = onSearch, singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.width(200.dp).height(30.dp).focusRequester(searchFocus)
                .onPreviewKeyEvent { e -> if (e.type == KeyEventType.KeyDown && e.key == Key.Escape && search.isNotEmpty()) { onSearch(""); true } else false }
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
            decorationBox = { field ->
                Box(Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                    if (search.isEmpty()) Text("Search (Ctrl+F)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    field()
                }
            },
        )
        FilterList(summary("Result", filter.outcomes.map { it.label }), filter.outcomes.isNotEmpty()) {
            LibraryOutcome.entries.forEach { o -> Tick(o.label, o in filter.outcomes) { onFilter(filter.copy(outcomes = filter.outcomes.toggled(o))) } }
        }
        FilterList(summary("Length", filter.lengths.sorted().map { "$it-pt" }), filter.lengths.isNotEmpty()) {
            lengths.forEach { l -> Tick("$l-pt", l in filter.lengths) { onFilter(filter.copy(lengths = filter.lengths.toggled(l))) } }
        }
        FilterList(summary("Opponent", filter.opponents.map(Opponent::shown)), filter.opponents.isNotEmpty()) {
            opponents.forEach { o -> Tick(Opponent.shown(o), o in filter.opponents) { onFilter(filter.copy(opponents = filter.opponents.toggled(o))) } }
        }
        FilterList(summary("PR", filter.grades.toList()), filter.grades.isNotEmpty()) {
            LibraryView.GRADES.forEach { g -> Tick(g, g in filter.grades) { onFilter(filter.copy(grades = filter.grades.toggled(g))) } }
        }
        val more = filter.kinds.map { it.label } + listOfNotNull(
            "Favourites".takeIf { filter.favourites }, filter.analyzed?.let { if (it) "Analyzed" else "Not analyzed" },
            filter.period.label.takeIf { filter.period != LibraryPeriod.ANY },
        )
        FilterList(if (more.isEmpty()) "More…" else summary("More", more), more.isNotEmpty()) {
            LibraryKind.entries.forEach { k -> Tick(k.label, k in filter.kinds) { onFilter(filter.copy(kinds = filter.kinds.toggled(k))) } }
            HorizontalDivider()
            Tick("★ Favourites only", filter.favourites) { onFilter(filter.copy(favourites = !filter.favourites)) }
            listOf(true to "Analyzed", false to "Not analyzed").forEach { (v, label) ->
                Tick(label, filter.analyzed == v) { onFilter(filter.copy(analyzed = if (filter.analyzed == v) null else v)) }
            }
            HorizontalDivider()
            LibraryPeriod.entries.forEach { p -> Tick(p.label, filter.period == p) { onFilter(filter.copy(period = p)) } }
        }
        if (filter.active || search.isNotEmpty()) TextButton(onClick = { onSearch(""); onFilter(LibraryFilter.NONE) }) { Text("Clear") }
    }
}

@Composable
private fun FilterList(text: String, active: Boolean, content: @Composable ColumnScope.() -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilterChip(selected = active, onClick = { open = true }, label = { Text("$text ▾", maxLines = 1, overflow = TextOverflow.Ellipsis) })
        DropdownMenu(open, onDismissRequest = { open = false }) { content() }
    }
}

@Composable
private fun Tick(text: String, on: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text) }, leadingIcon = { Row { Checkbox(checked = on, onCheckedChange = null) } }, onClick = onClick)
}
