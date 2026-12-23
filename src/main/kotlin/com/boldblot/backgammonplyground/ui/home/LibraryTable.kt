package com.boldblot.backgammonplyground.ui.home

import com.boldblot.backgammonplyground.ui.components.dateText
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.data.LibraryView
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus
import com.boldblot.backgammonplyground.ui.components.RowSelection
import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.components.Tooltip
import com.boldblot.backgammonplyground.ui.components.fmt
import com.boldblot.backgammonplyground.ui.components.listKeys
import com.boldblot.backgammonplyground.ui.components.rowPointer
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.game.AnalysisProgress
import java.util.Date

/** The columns of the Match Library's table, each sortable with a click on its heading. */
enum class LibraryColumn(val title: String, val width: Int) {
    DATE("Date", 100), PLAYED("Played", 100), MATCH("Match", 90), OPPONENT("Opponent", 160), RESULT("Result", 100), SCORE("Score", 60), GAMES("Games", 60), PR("PR", 60),
    FAVOURITE("Favourite", 80), ANALYSIS("Analysis", 110), STATS("Statistics", 90),
}

private const val MIN_COLUMN = 40

/** A column as the table shows it: hidden ones keep their place and width. */
data class LibraryColumnState(val column: LibraryColumn, val width: Int = column.width, val shown: Boolean = true)

/** The columns from their stored form ([ListPrefs.columns][com.boldblot.backgammonplyground.ListPrefs]); ones it doesn't name go last. */
fun libraryColumns(text: String): List<LibraryColumnState> {
    val stored = text.split(',').mapNotNull { e ->
        val name = e.removePrefix("-").substringBefore(':')
        val c = LibraryColumn.entries.firstOrNull { it.name == name } ?: return@mapNotNull null
        LibraryColumnState(c, e.substringAfter(':', "").toIntOrNull()?.coerceAtLeast(MIN_COLUMN) ?: c.width, !e.startsWith("-"))
    }.distinctBy { it.column }
    val all = (stored + LibraryColumn.entries.filter { c -> stored.none { it.column == c } }.map { LibraryColumnState(it) }).toMutableList()
    // Stored before there was a Played column (0.7.1): it comes beside Date.
    if (stored.isNotEmpty() && stored.none { it.column == LibraryColumn.PLAYED }) {
        val played = all.removeAt(all.indexOfFirst { it.column == LibraryColumn.PLAYED })
        all.add(all.indexOfFirst { it.column == LibraryColumn.DATE } + 1, played)
    }
    return all
}

fun encodeColumns(columns: List<LibraryColumnState>): String =
    columns.joinToString(",") { (if (it.shown) "" else "-") + "${it.column.name}:${it.width}" }

internal fun libraryPr(m: MatchEntity): Double? = LibraryView.pr(m.humanPerformance)

internal fun libraryDate(m: MatchEntity): String = dateText(m.startedAt)

/** The day the match was played: a match of one's own has it from its start, an imported one from its file, where the file says it. */
internal fun libraryPlayed(m: MatchEntity): Long? = if (m.imported) m.playedAt else m.startedAt

/** The level most of a match's decisions were analyzed at ("3-ply, fast"), or the program a file's analysis came from. */
internal fun analysisLevel(games: List<com.boldblot.backgammonplyground.core.GameState>): String? {
    val checked = games.flatMap { it.decisions }.mapNotNull { it.checker }
    if (checked.isEmpty()) return null
    if (checked.count { it.imported } * 2 > checked.size) return "XG"
    val levels = checked.mapNotNull { a -> a.candidates.firstOrNull()?.plies }.groupingBy { it }.eachCount()
    return levels.maxByOrNull { it.value }?.let { com.boldblot.backgammonplyground.core.Depth.of(it.key).label() }
}

internal fun libraryResult(m: MatchEntity): String = when {
    m.status == MatchStatus.IN_PROGRESS -> "in progress"
    m.status == MatchStatus.ABANDONED -> "abandoned"
    m.length == 0 -> "session ${if (m.humanScore >= m.cpuScore) "+" else ""}${m.humanScore - m.cpuScore}"
    Opponent.isWatched(m.cpuLevel) && m.winner != null ->
        Opponent.watchedNames(m.cpuLevel)!!.let { if (m.winner == 0) it.first else it.second } + " won"
    m.winner == 0 -> "won"
    // Lost before the opponent reached the match length: the match was resigned.
    m.winner == 1 && !m.imported && m.cpuScore < m.length -> "resigned"
    else -> "lost"
}

internal fun librarySorted(list: List<MatchEntity>, column: LibraryColumn, ascending: Boolean): List<MatchEntity> {
    val sorted = when (column) {
        LibraryColumn.DATE -> list.sortedBy { it.startedAt }
        LibraryColumn.PLAYED -> list.sortedBy { libraryPlayed(it) ?: 0L }
        LibraryColumn.MATCH -> list.sortedBy { it.length }
        LibraryColumn.OPPONENT -> list.sortedBy { Opponent.displayName(it.cpuLevel) }
        LibraryColumn.RESULT -> list.sortedBy { libraryResult(it) }
        LibraryColumn.SCORE -> list.sortedBy { it.humanScore - it.cpuScore }
        LibraryColumn.GAMES -> list.sortedBy { it.games }
        LibraryColumn.PR -> list.sortedBy { libraryPr(it) ?: Double.MAX_VALUE }
        LibraryColumn.FAVOURITE -> list.sortedBy { it.favourite }
        LibraryColumn.ANALYSIS -> list.sortedBy { libraryPr(it) != null }
        LibraryColumn.STATS -> list.sortedBy { it.inStats }
    }
    return if (ascending) sorted else sorted.reversed()
}

/** What the right button of a match offers. */
class MatchActions(
    val open: (MatchEntity) -> Unit, val transcribe: (MatchEntity) -> Unit, val summary: (MatchEntity) -> Unit, val quiz: (MatchEntity) -> Unit,
    /** The level a match was analyzed at (read from its games, so not at once). */ val level: suspend (MatchEntity) -> String?,
    val favourite: (List<MatchEntity>, Boolean) -> Unit, val stats: (List<MatchEntity>, Boolean) -> Unit, val delete: (List<MatchEntity>) -> Unit,
    val details: (MatchEntity) -> Unit,
)

/** The Match Library's table: the header's columns can be resized, moved and chosen; the rows take the list keys. */
@Composable
fun LibraryTable(
    list: List<MatchEntity>, columns: List<LibraryColumnState>, onColumns: (List<LibraryColumnState>, save: Boolean) -> Unit,
    sortBy: LibraryColumn, ascending: Boolean, onSort: (LibraryColumn) -> Unit,
    selection: RowSelection<Long>, onSelect: (RowSelection<Long>) -> Unit, focus: FocusRequester,
    progress: Map<Long, AnalysisProgress>, actions: MatchActions, modifier: Modifier = Modifier,
    state: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
) {
    val order = list.map { it.id }
    LaunchedEffect(selection.cursor) {
        val i = order.indexOf(selection.cursor)
        val seen = state.layoutInfo.visibleItemsInfo
        if (i >= 0 && seen.isNotEmpty() && (i <= seen.first().index || i >= seen.last().index)) {
            state.scrollToItem(if (i <= seen.first().index) i else (i - seen.size + 2).coerceAtLeast(0))
        }
    }
    BoxWithConstraints(modifier) {
        // Once, when the table is shown: rows coming back while something is typed in the search box leave it the keys.
        LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
        val shown = columns.filter { it.shown }
        val used = shown.sumOf { it.width } + 24
        // Room to spare goes to the match and opponent columns' first, so that the table fills the width.
        val spare = (maxWidth.value.toInt() - used).coerceAtLeast(0)
        val flexible = shown.firstOrNull { it.column == LibraryColumn.OPPONENT } ?: shown.firstOrNull { it.column == LibraryColumn.MATCH } ?: shown.lastOrNull()
        val widths = shown.associate { it.column to it.width + if (it === flexible) spare else 0 }
        Column(Modifier.horizontalScroll(rememberScrollState()).width((used + spare).dp).fillMaxHeight()) {
            Header(columns, widths, onColumns, sortBy, ascending, onSort)
            HorizontalDivider()
            run {
                ScrollingLazyColumn(
                    Modifier.weight(1f).width((used + spare).dp).listKeys(
                        focus, order, selection, onSelect,
                        onOpen = { id -> list.firstOrNull { it.id == id }?.let(actions.open) },
                        onDelete = { ids -> actions.delete(list.filter { it.id in ids }) },
                        name = { id -> list.firstOrNull { it.id == id }?.let { Opponent.displayName(it.cpuLevel) }.orEmpty() },
                        page = { (state.layoutInfo.visibleItemsInfo.size - 1).coerceAtLeast(1) },
                    ),
                    state,
                ) {
                    items(list, key = { it.id }) { m ->
                        MatchRow(
                            m, shown, widths, selected = m.id in selection.selected, progress = progress[m.id],
                            onPress = { ctrl, shift -> runCatching { focus.requestFocus() }; onSelect(selection.press(m.id, order, ctrl, shift)) },
                            // Only rows on show: one the filter hides is not acted on unseen.
                            targets = { selection.targets(m.id).let { ids -> list.filter { it.id in ids } } },
                            actions = actions,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Header(
    columns: List<LibraryColumnState>, widths: Map<LibraryColumn, Int>, onColumns: (List<LibraryColumnState>, save: Boolean) -> Unit,
    sortBy: LibraryColumn, ascending: Boolean, onSort: (LibraryColumn) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val now by rememberUpdatedState(columns)
    val nowWidths by rememberUpdatedState(widths)
    val change by rememberUpdatedState(onColumns)
    val density = LocalDensity.current.density
    Row(
        Modifier.padding(horizontal = 12.dp).onPointerEvent(PointerEventType.Press) { e -> if (e.button == PointerButton.Secondary) menu = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        columns.filter { it.shown }.forEach { c ->
            androidx.compose.runtime.key(c.column) {
                Row(Modifier.width(widths.getValue(c.column).dp).height(34.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        c.column.title + if (sortBy == c.column) (if (ascending) " ▲" else " ▼") else "",
                        style = MaterialTheme.typography.labelMedium, fontWeight = if (sortBy == c.column) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).clickable { onSort(c.column) }.pointerInput(c.column) {
                            // Dragged along the header: the column goes where it is let go.
                            var moved = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { moved = 0f },
                                onDragEnd = { change(movedColumn(now, c.column, moved / density, nowWidths), true) },
                            ) { e, dx -> e.consume(); moved += dx }
                        }.padding(vertical = 8.dp),
                    )
                    Box(
                        Modifier.width(7.dp).fillMaxHeight().pointerHoverIcon(PointerIcon(java.awt.Cursor(java.awt.Cursor.E_RESIZE_CURSOR)))
                            .pointerInput(c.column) {
                                var width = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { width = now.first { it.column == c.column }.width.toFloat() },
                                    onDragEnd = { change(now, true) },
                                ) { e, dx ->
                                    e.consume()
                                    width += dx / density
                                    change(now.map { if (it.column == c.column) it.copy(width = width.toInt().coerceIn(MIN_COLUMN, 600)) else it }, false)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) { Box(Modifier.width(1.dp).height(18.dp).background(MaterialTheme.colorScheme.outlineVariant)) }
                }
            }
        }
        DropdownMenu(menu, onDismissRequest = { menu = false }, atPointer = true) {
            columns.forEach { c ->
                DropdownMenuItem(
                    text = { Text(c.column.title) }, leadingIcon = { Checkbox(checked = c.shown, onCheckedChange = null) },
                    // The last column on show stays.
                    enabled = !c.shown || columns.count { it.shown } > 1,
                    onClick = { onColumns(columns.map { if (it.column == c.column) it.copy(shown = !it.shown) else it }, true) },
                )
            }
            DropdownMenuItem(text = { Text("Usual columns") }, onClick = { menu = false; onColumns(libraryColumns(""), true) })
        }
    }
}

/** [columns] with [column] dragged [by] dp along the header: it passes each column whose middle it goes beyond. */
fun movedColumn(columns: List<LibraryColumnState>, column: LibraryColumn, by: Float, widths: Map<LibraryColumn, Int>): List<LibraryColumnState> {
    val shown = columns.filter { it.shown }
    val from = shown.indexOfFirst { it.column == column }
    if (from < 0) return columns
    var to = from
    var passed = 0f
    val step = if (by > 0) 1 else -1
    while (to + step in shown.indices) {
        val w = widths[shown[to + step].column] ?: shown[to + step].width
        if (kotlin.math.abs(by) <= passed + w / 2f) break
        passed += w
        to += step
    }
    if (to == from) return columns
    val list = columns.toMutableList()
    val at = list.indexOfFirst { it.column == shown[to].column }
    val moved = list.removeAt(list.indexOfFirst { it.column == column })
    list.add(at, moved)
    return list
}

@Composable
private fun MatchRow(
    m: MatchEntity, columns: List<LibraryColumnState>, widths: Map<LibraryColumn, Int>, selected: Boolean,
    onPress: (ctrl: Boolean, shift: Boolean) -> Unit, targets: () -> List<MatchEntity>, actions: MatchActions, progress: AnalysisProgress?,
) {
    var menu by remember { mutableStateOf(false) }
    val small = MaterialTheme.typography.bodySmall
    val watched = Opponent.isWatched(m.cpuLevel)
    Box {
        Row(
            Modifier.background(if (selected) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent)
                .rowPointer(
                    onPress = onPress, onOpen = { actions.open(m) },
                    // The menu acts on the row it opens on: that row is selected first, unless it is part of the selection already.
                    onMenu = { if (!selected) onPress(false, false); menu = true },
                )
                .padding(horizontal = 12.dp).height(34.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            columns.forEach { c ->
                Box(Modifier.width(widths.getValue(c.column).dp).padding(end = 6.dp), contentAlignment = Alignment.CenterStart) {
                    @Composable
                    fun Plain(text: String) = Text(text, style = small, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    when (c.column) {
                        LibraryColumn.DATE -> Tooltip((if (m.imported) "Imported " else "Played ") + com.boldblot.backgammonplyground.ui.components.dateTimeText(m.startedAt)) { Plain(libraryDate(m)) }
                        LibraryColumn.PLAYED -> Plain(libraryPlayed(m)?.let(::dateText).orEmpty())
                        LibraryColumn.MATCH -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Plain(if (m.length == 0) "Money" else "${m.length} pt")
                            if (m.imported) Tooltip("Imported from a file") {
                                Icon(Icons.Default.FileOpen, "Imported from a file", Modifier.padding(start = 6.dp).size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        LibraryColumn.OPPONENT -> {
                            val name = Opponent.displayName(m.cpuLevel)
                            var cut by remember(name) { mutableStateOf(false) }
                            val text: @Composable () -> Unit = {
                                Text(name, style = small, maxLines = 1, overflow = TextOverflow.Ellipsis, onTextLayout = { cut = it.hasVisualOverflow })
                            }
                            if (cut) Tooltip(name) { text() } else text()
                        }
                        LibraryColumn.RESULT -> Plain(libraryResult(m))
                        LibraryColumn.SCORE -> Plain("${m.humanScore}-${m.cpuScore}")
                        LibraryColumn.GAMES -> Plain("${m.games}")
                        LibraryColumn.PR -> Plain(libraryPr(m)?.let { fmt(it) } ?: "")
                        LibraryColumn.FAVOURITE -> Icon(
                            if (m.favourite) Icons.Default.Star else Icons.Default.StarBorder, if (m.favourite) "Remove the star" else "Favourite",
                            Modifier.size(20.dp).clickable { actions.favourite(listOf(m), !m.favourite) },
                            tint = if (m.favourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LibraryColumn.ANALYSIS -> if (progress != null) {
                            Column {
                                Text("${progress.total - progress.left} of ${progress.total}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                LinearProgressIndicator(progress = { (progress.total - progress.left).toFloat() / progress.total }, modifier = Modifier.width(70.dp))
                            }
                        } else {
                            val level by androidx.compose.runtime.produceState<String?>(null, m) { value = if (libraryPr(m) == null) "none" else actions.level(m) }
                            level?.let { Plain(it) }
                        }
                        // A match between two others never counts in the user's statistics.
                        LibraryColumn.STATS -> Checkbox(
                            checked = m.inStats && !watched, enabled = !watched, onCheckedChange = { actions.stats(listOf(m), it) },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        DropdownMenu(menu, onDismissRequest = { menu = false }, atPointer = true) {
            MatchMenu(m, if (menu) targets() else emptyList(), actions) { menu = false }
        }
    }
}

/** What to open, to study, to mark, and Delete by itself at the end. */
@Composable
private fun ColumnScope.MatchMenu(m: MatchEntity, rows: List<MatchEntity>, actions: MatchActions, close: () -> Unit) {
    val line: @Composable () -> Unit = { com.boldblot.backgammonplyground.ui.controls.MenuDivider() }
    DropdownMenuItem(text = { Text("Review") }, onClick = { close(); actions.open(m) })
    if (m.imported) DropdownMenuItem(text = { Text("Transcription view") }, onClick = { close(); actions.transcribe(m) })
    DropdownMenuItem(text = { Text("Summary") }, onClick = { close(); actions.summary(m) })
    DropdownMenuItem(text = { Text("Match details…") }, onClick = { close(); actions.details(m) })
    DropdownMenuItem(text = { Text("Quiz this match…") }, onClick = { close(); actions.quiz(m) })
    line()
    // The rest applies to the whole selection when this row is part of it.
    val many = if (rows.size > 1) " (${rows.size})" else ""
    val starred = rows.isNotEmpty() && rows.all { it.favourite }
    DropdownMenuItem(text = { Text((if (starred) "Remove the star" else "Favourite") + many) }, onClick = { close(); actions.favourite(rows, !starred) })
    val countable = rows.filterNot { Opponent.isWatched(it.cpuLevel) }
    if (countable.isNotEmpty()) {
        val counted = countable.all { it.inStats }
        DropdownMenuItem(
            text = { Text((if (counted) "Exclude from statistics" else "Count in statistics") + if (countable.size > 1) " (${countable.size})" else "") },
            onClick = { close(); actions.stats(countable, !counted) },
        )
    }
    line()
    DropdownMenuItem(text = { Text("Delete$many") }, onClick = { close(); actions.delete(rows) })
}
