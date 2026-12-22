package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.BackHandler
import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.CubeState
import com.boldblot.backgammonplyground.core.Labels
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.ErrorPill
import com.boldblot.backgammonplyground.ui.components.LabelTags
import com.boldblot.backgammonplyground.ui.components.RowSelection
import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.components.SplitLine
import com.boldblot.backgammonplyground.ui.components.ToolButton
import com.boldblot.backgammonplyground.ui.components.listKeys
import com.boldblot.backgammonplyground.ui.components.rowPointer
import com.boldblot.backgammonplyground.ui.controls.AssistChip
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import com.boldblot.backgammonplyground.ui.controls.TextButton
import com.boldblot.backgammonplyground.ui.shell.ShellState

/** One position of a list of My positions, as the table and the tiles show it. */
class PosEntry(
    val id: Long, val board: Board, val dice: List<DiceView>, val cube: CubeState, val offered: Boolean,
    /** The move or the cube action. */
    val title: String,
    val error: String?, val severity: Severity, val score: String, val labels: List<String>, val date: Long,
)

/** The filter of the list on show, for the sidebar: its choices are those of the lists' filter menus. */
class FilterSpec(
    val keys: List<String>, val selected: Set<String>, val quiz: Boolean, val count: (Set<String>) -> Int, val total: Int,
    val onChange: (Set<String>) -> Unit,
)

/** What the list on the right shares with the sidebar. */
class PositionsChrome {
    var filter by mutableStateOf<FilterSpec?>(null)
    val drag = PositionDrag()
}

/** "2–3 to 5", "Unlimited", with the cube when it was turned. */
internal fun scoreText(matchLength: Int, score: IntArray, crawford: Boolean, cube: Int): String =
    (if (matchLength == 0) "Unlimited" else "${score[0]}–${score[1]} to $matchLength" + if (crawford) ", Crawford" else "") +
        if (cube > 1) " · cube $cube" else ""

/**
 * A list of My positions: the [toolbar] with the view's switches, the active filters, the positions as a table or as
 * tiles, and the [preview] of the position the selection is on.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PositionsList(
    shell: ShellState, settings: Settings, entries: List<PosEntry>?, filtered: Boolean, empty: String,
    selection: RowSelection<Long>, onSelect: (RowSelection<Long>) -> Unit,
    onOpen: (Long) -> Unit, onDelete: (Set<Long>) -> Unit,
    /** What the right button offers for these positions. */
    menu: @Composable ColumnScope.(ids: Set<Long>, close: () -> Unit) -> Unit,
    filter: FilterSpec?, sort: @Composable () -> Unit, actions: @Composable RowScope.() -> Unit,
    drag: PositionDrag? = null, note: (@Composable () -> Unit)? = null,
    preview: @Composable (id: Long, number: String) -> Unit,
) {
    val prefs = shell.lists
    val order = entries.orEmpty().map { it.id }
    val focus = remember { FocusRequester() }
    BackHandler(enabled = selection.selected.isNotEmpty()) { onSelect(RowSelection()) }
    Column(Modifier.fillMaxSize()) {
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp), itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            actions()
            Spacer(Modifier.weight(1f))
            sort()
            FilterChip(selected = !prefs.tiles, onClick = { shell.lists { it.copy(tiles = false) } }, label = { Text("Table") })
            FilterChip(selected = prefs.tiles, onClick = { shell.lists { it.copy(tiles = true) } }, label = { Text("Tiles") })
            if (prefs.tiles) Slider(
                value = prefs.tileSize.toFloat(), onValueChange = { v -> shell.lists(save = false) { it.copy(tileSize = v.toInt()) } },
                onValueChangeFinished = { shell.lists { it } }, valueRange = 120f..320f, modifier = Modifier.width(130.dp).height(32.dp),
            )
            FilterChip(selected = prefs.preview, onClick = { shell.lists { it.copy(preview = !it.preview) } }, label = { Text("Preview") })
        }
        if (filter != null && filter.selected.isNotEmpty()) FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            filter.selected.sorted().forEach { k ->
                AssistChip(
                    onClick = { filter.onChange(filter.selected - k) }, label = { Text(filterTitle(k)) },
                    trailingIcon = { Icon(Icons.Default.Close, "Remove", Modifier.size(16.dp)) },
                )
            }
            TextButton(onClick = { filter.onChange(emptySet()) }) { Text("Clear all") }
        }
        note?.invoke()
        HorizontalDivider()
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val most = (maxWidth - 360.dp).value.toInt().coerceAtLeast(260)
            val width = prefs.previewWidth.coerceIn(260, most)
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    when {
                        entries == null -> ListLoading(Modifier.fillMaxSize())
                        entries.isEmpty() -> EmptyListText(empty, filtered = filtered)
                        else -> {
                            LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
                            val press: (Long, Boolean, Boolean) -> Unit = { id, ctrl, shift ->
                                runCatching { focus.requestFocus() }
                                onSelect(selection.press(id, order, ctrl, shift))
                            }
                            if (prefs.tiles) Tiles(shell, settings, entries, focus, selection, onSelect, press, onOpen, onDelete, menu, drag)
                            else Table(settings, entries, focus, selection, onSelect, press, onOpen, onDelete, menu, drag)
                        }
                    }
                }
                if (prefs.preview) {
                    SplitLine(vertical = true, onDrag = { d -> shell.lists(save = false) { it.copy(previewWidth = (width - d.toInt()).coerceIn(260, most)) } }, onEnd = { shell.lists { it } })
                    Box(Modifier.width(width.dp).fillMaxHeight()) {
                        val id = selection.cursor?.takeIf { it in selection.selected } ?: selection.selected.firstOrNull()
                        val at = order.indexOf(id)
                        if (id != null && at >= 0) androidx.compose.runtime.key(id) { preview(id, "Position ${at + 1} of ${order.size}") }
                        else Text("Select a position to see it here.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun filterTitle(key: String): String =
    com.boldblot.backgammonplyground.core.QuizFilter.entries.firstOrNull { it.key == key }?.title ?: Labels.title(key)

/** A row or tile: pressed, double-clicked, right-clicked and dragged. */
@Composable
private fun Cell(
    e: PosEntry, modifier: Modifier, selection: RowSelection<Long>, press: (Long, Boolean, Boolean) -> Unit, onOpen: (Long) -> Unit,
    menu: @Composable ColumnScope.(Set<Long>, () -> Unit) -> Unit, drag: PositionDrag?, content: @Composable () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val on = e.id in selection.selected
    // A press on one of several selected rows keeps them all, so that they can be dragged; let go in place it selects the row.
    var alone by remember { mutableStateOf(false) }
    Box(
        modifier.background(if (on) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent)
            .rowPointer(
                onPress = { ctrl, shift ->
                    if (drag != null && !ctrl && !shift && on && selection.selected.size > 1) alone = true else press(e.id, ctrl, shift)
                },
                onOpen = { onOpen(e.id) }, onMenu = { open = true },
            )
            .dragSource(
                drag, start = { alone = false; drag?.positions = selection.targets(e.id) },
                click = { if (alone) { alone = false; press(e.id, false, false) } },
            ),
    ) {
        content()
        DropdownMenu(open, onDismissRequest = { open = false }, atPointer = true) { menu(selection.targets(e.id)) { open = false } }
    }
}

@Composable
private fun SmallBoard(e: PosEntry, settings: Settings, modifier: Modifier) {
    BoardView(
        board = e.board, modifier = modifier, colors = boardColorsFor(settings), mirrored = settings.mirrorBoard, dice = e.dice,
        cube = e.cube, cubeOffered = e.offered, showNumbers = false,
    )
}

@Composable
private fun Table(
    settings: Settings, entries: List<PosEntry>, focus: FocusRequester, selection: RowSelection<Long>, onSelect: (RowSelection<Long>) -> Unit,
    press: (Long, Boolean, Boolean) -> Unit, onOpen: (Long) -> Unit, onDelete: (Set<Long>) -> Unit,
    menu: @Composable ColumnScope.(Set<Long>, () -> Unit) -> Unit, drag: PositionDrag?,
) {
    val state = rememberLazyListState()
    val order = entries.map { it.id }
    LaunchedEffect(selection.cursor) {
        val i = order.indexOf(selection.cursor)
        val seen = state.layoutInfo.visibleItemsInfo
        if (i >= 0 && seen.isNotEmpty() && (i <= seen.first().index || i >= seen.last().index)) {
            state.scrollToItem(if (i <= seen.first().index) i else (i - seen.size + 2).coerceAtLeast(0))
        }
    }
    val small = MaterialTheme.typography.bodySmall
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            val head = MaterialTheme.typography.labelMedium
            Spacer(Modifier.width(72.dp))
            Text("Move or cube action", Modifier.weight(1.4f), style = head, maxLines = 1)
            Text("Error", Modifier.width(80.dp), style = head, maxLines = 1)
            Text("Score", Modifier.width(120.dp), style = head, maxLines = 1)
            Text("Labels", Modifier.weight(1f), style = head, maxLines = 1)
            Text("Date", Modifier.width(100.dp), style = head, maxLines = 1)
        }
        HorizontalDivider()
        ScrollingLazyColumn(
            Modifier.weight(1f).fillMaxWidth().listKeys(
                focus, order, selection, onSelect, onOpen, onDelete, name = { id -> entries.firstOrNull { it.id == id }?.title.orEmpty() },
                page = { (state.layoutInfo.visibleItemsInfo.size - 1).coerceAtLeast(1) },
            ),
            state,
        ) {
            items(entries, key = { it.id }) { e ->
                Cell(e, Modifier.fillMaxWidth(), selection, press, onOpen, menu, drag) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmallBoard(e, settings, Modifier.width(64.dp).height(46.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(e.title, Modifier.weight(1.4f).padding(end = 6.dp), style = small, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Box(Modifier.width(80.dp)) { e.error?.let { ErrorPill(it, e.severity, mono = true) } }
                        Text(e.score, Modifier.width(120.dp).padding(end = 6.dp), style = small, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Box(Modifier.weight(1f).height(46.dp), contentAlignment = Alignment.CenterStart) { LabelTags(e.labels) }
                        Text(dateText(e.date), Modifier.width(100.dp), style = small, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun Tiles(
    shell: ShellState, settings: Settings, entries: List<PosEntry>, focus: FocusRequester, selection: RowSelection<Long>,
    onSelect: (RowSelection<Long>) -> Unit, press: (Long, Boolean, Boolean) -> Unit, onOpen: (Long) -> Unit, onDelete: (Set<Long>) -> Unit,
    menu: @Composable ColumnScope.(Set<Long>, () -> Unit) -> Unit, drag: PositionDrag?,
) {
    val state = rememberLazyGridState()
    val order = entries.map { it.id }
    val size = shell.lists.tileSize
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = (maxWidth.value / (size + 8)).toInt().coerceAtLeast(1)
        LaunchedEffect(selection.cursor, columns) {
            val i = order.indexOf(selection.cursor)
            val seen = state.layoutInfo.visibleItemsInfo
            if (i >= 0 && seen.isNotEmpty() && (i < seen.first().index || i >= seen.last().index)) state.scrollToItem(i)
        }
        LazyVerticalGrid(
            GridCells.Fixed(columns), state = state,
            modifier = Modifier.fillMaxSize().listKeys(
                focus, order, selection, onSelect, onOpen, onDelete, name = { id -> entries.firstOrNull { it.id == id }?.title.orEmpty() },
                page = { state.layoutInfo.visibleItemsInfo.size.coerceAtLeast(columns) }, columns = columns,
            ),
        ) {
            items(entries, key = { it.id }) { e ->
                val on = e.id in selection.selected
                Cell(
                    e, Modifier.padding(4.dp).border(1.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp)),
                    selection, press, onOpen, menu, drag,
                ) {
                    Column(Modifier.fillMaxWidth().padding(4.dp)) {
                        SmallBoard(e, settings, Modifier.fillMaxWidth().aspectRatio(1.38f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(e.title, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            e.error?.let { ErrorPill(it, e.severity, mono = true) }
                        }
                    }
                }
            }
        }
    }
}

/** The ⋮ button of a list's toolbar, with the actions on the whole list. */
@Composable
fun MoreButton(content: @Composable ColumnScope.(close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        ToolButton(Icons.Default.MoreVert, "More", iconOnly = true) { open = true }
        DropdownMenu(open, onDismissRequest = { open = false }) { content { open = false } }
    }
}

/** The filter section of My positions' sidebar, folded or not. */
@Composable
fun FilterSection(spec: FilterSpec, open: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    var typing by remember { mutableStateOf(false) }
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().rowPointer(onPress = { _, _ -> onToggle() }).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (open) "▾ " else "▸ ", style = MaterialTheme.typography.titleSmall)
            Text(
                if (spec.selected.isEmpty()) "Filter" else "Filter (${spec.count(spec.selected)} of ${spec.total})",
                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
            )
        }
        if (open) FilterChoices(spec) { typing = true }
    }
    if (typing) com.boldblot.backgammonplyground.ui.components.IdDialog(onDismiss = { typing = false }) { id ->
        typing = false
        spec.onChange(spec.selected + Labels.idKey(id))
    }
}

@Composable
private fun FilterChoices(spec: FilterSpec, onTypeId: () -> Unit) {
    val counts = remember(spec) {
        (spec.keys + if (spec.quiz) com.boldblot.backgammonplyground.core.QuizFilter.entries.map { it.key } else emptyList())
            .associateWith { spec.count(spec.selected + it) }
    }
    @Composable
    fun Heading(text: String) = Text(
        text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 2.dp),
    )
    @Composable
    fun Choice(key: String, title: String, count: Int?) {
        val on = key in spec.selected
        Row(
            Modifier.fillMaxWidth().rowPointer(onPress = { _, _ -> spec.onChange(if (on) spec.selected - key else spec.selected + key) })
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.material3.Checkbox(checked = on, onCheckedChange = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            count?.let { Text("$it", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
    if (spec.quiz) {
        Heading("ID#")
        spec.selected.filter { Labels.isId(it) }.sorted().forEach { Choice(it, Labels.title(it), null) }
        TextButton(onClick = onTypeId) { Text("Add an ID…") }
    }
    spec.keys.groupBy { Labels.group(it) }.forEach { (group, keys) ->
        Heading(group.title)
        keys.forEach { Choice(it, Labels.title(it), counts[it]) }
    }
    if (spec.quiz) com.boldblot.backgammonplyground.core.QuizFilter.entries.groupBy { it.group }.forEach { (group, filters) ->
        Heading(group.title)
        filters.forEach { Choice(it.key, it.title, counts[it.key]) }
    }
}
