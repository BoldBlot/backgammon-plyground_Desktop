package com.boldblot.backgammonplyground.ui.positions

import com.boldblot.backgammonplyground.data.QuizVerdict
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
import com.boldblot.backgammonplyground.ui.shell.PositionsPane
import androidx.compose.foundation.layout.widthIn

/** One position of a list of My positions, as the table and the tiles show it. */
class PosEntry(
    val id: Long, val board: Board, val dice: List<DiceView>, val cube: CubeState, val offered: Boolean,
    /** The move or the cube action. */
    val title: String,
    val error: String?, val severity: Severity, val score: String, val labels: List<String>, val date: Long,
    /** Where it comes from, the note, and the last answer in a quiz (with its [verdict]'s colour); empty or null: nothing to say. */
    val about: String = "", val note: String = "", val quiz: String? = null, val verdict: QuizVerdict = QuizVerdict.NEUTRAL,
    /** How often it was right, neutral and missed; null: never asked. */
    val counts: QuizCounts? = null,
    /** The folders it is in, by id and name. */
    val folders: List<Pair<Long, String>> = emptyList(),
)

/** Quiz answers to a position so far. */
data class QuizCounts(val right: Int, val neutral: Int, val missed: Int) {
    val balance: Int get() = right - missed
    /** "+2", "0", "-1", as everywhere else. */
    val balanceText: String get() = if (balance > 0) "+$balance" else "$balance"
}

/** What a list of My positions keeps while another tab, or another list, is on show. */
class ListKept {
    val selection = mutableStateOf(RowSelection<Long>())
    val rows = androidx.compose.foundation.lazy.LazyListState()
    val tiles = androidx.compose.foundation.lazy.grid.LazyGridState()
    /** What is typed to filter by opponent, in the lists that know it. */
    val opponent = mutableStateOf("")
}

/** The filter of the list on show, for the sidebar: its choices are those of the lists' filter menus. */
class FilterSpec(
    val keys: List<String>, val selected: Set<String>, val quiz: Boolean, val count: (Set<String>) -> Int, val total: Int,
    val onChange: (Set<String>) -> Unit,
)

/** What the list on the right shares with the sidebar. */
class PositionsChrome {
    var filter by mutableStateOf<FilterSpec?>(null)
    val drag = PositionDrag()
    /** The list on show keeps errors not saved yet: what is dropped on a folder ([Long], its name) is saved there. */
    var saveTo: ((Set<Long>, Long, String) -> Unit)? = null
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
    kept: ListKept, onOpen: (Long) -> Unit, onDelete: (Set<Long>) -> Unit,
    /** What the right button offers for these positions. */
    menu: @Composable ColumnScope.(ids: Set<Long>, close: () -> Unit) -> Unit,
    /** Under the text of an empty list: what to do next. */
    next: (@Composable () -> Unit)? = null,
    filter: FilterSpec?, sort: @Composable () -> Unit, actions: @Composable RowScope.() -> Unit,
    drag: PositionDrag? = null, note: (@Composable () -> Unit)? = null,
    /** False while something else, such as a filter being typed, is to keep the keyboard. */
    focusList: () -> Boolean = { true },
    preview: @Composable (id: Long, number: String) -> Unit,
) {
    val prefs = shell.lists
    val selection = kept.selection.value
    val onSelect: (RowSelection<Long>) -> Unit = { kept.selection.value = it }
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
            FilterChip(selected = !prefs.tiles, onClick = { shell.lists { it.copy(tiles = false) } }, label = { Text("List") })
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
                        entries.isEmpty() -> Column {
                            EmptyListText(empty, filtered = filtered)
                            if (!filtered) next?.let { Box(Modifier.padding(horizontal = 24.dp)) { it() } }
                        }
                        else -> {
                            LaunchedEffect(Unit) { if (focusList()) runCatching { focus.requestFocus() } }
                            val press: (Long, Boolean, Boolean) -> Unit = { id, ctrl, shift ->
                                runCatching { focus.requestFocus() }
                                onSelect(selection.press(id, order, ctrl, shift))
                            }
                            if (prefs.tiles) Tiles(kept.tiles, shell, settings, entries, focus, selection, onSelect, press, onOpen, onDelete, menu, drag)
                            else Rows(kept.rows, shell, settings, entries, focus, selection, onSelect, press, onOpen, onDelete, menu, drag)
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
                onOpen = { onOpen(e.id) }, onMenu = { if (!on) press(e.id, false, false); open = true },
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

/** "Last quiz: right · balance +2 · 3 right · 1 neutral · 1 missed", each number in its answer's colour. */
@Composable
private fun QuizLine(e: PosEntry, style: androidx.compose.ui.text.TextStyle) {
    if (e.quiz == null && e.counts == null) return
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val colours = QuizVerdict.entries.associateWith { verdictColor(it) }
    val text = androidx.compose.ui.text.buildAnnotatedString {
        fun part(t: String, c: androidx.compose.ui.graphics.Color) {
            if (length > 0) append(" · ")
            pushStyle(androidx.compose.ui.text.SpanStyle(color = c)); append(t); pop()
        }
        e.quiz?.let { part(it, colours.getValue(e.verdict)) }
        e.counts?.let { n ->
            part("balance ${n.balanceText}", grey)
            part("${n.right} right", if (n.right > 0) colours.getValue(QuizVerdict.RIGHT) else grey)
            part("${n.neutral} neutral", if (n.neutral > 0) colours.getValue(QuizVerdict.NEUTRAL) else grey)
            part("${n.missed} missed", if (n.missed > 0) colours.getValue(QuizVerdict.WRONG) else grey)
        }
    }
    Text(text, style = style, color = grey, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun SmallBoard(e: PosEntry, settings: Settings, modifier: Modifier) {
    BoardView(
        board = e.board, modifier = modifier, colors = boardColorsFor(settings), mirrored = settings.mirrorBoard, dice = e.dice,
        cube = e.cube, cubeOffered = e.offered, showNumbers = false,
    )
}

/** The list as in the phone app: a board to look at, the play and its numbers beside it, and all the labels in a row beneath. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Rows(
    state: androidx.compose.foundation.lazy.LazyListState, shell: ShellState,
    settings: Settings, entries: List<PosEntry>, focus: FocusRequester, selection: RowSelection<Long>, onSelect: (RowSelection<Long>) -> Unit,
    press: (Long, Boolean, Boolean) -> Unit, onOpen: (Long) -> Unit, onDelete: (Set<Long>) -> Unit,
    menu: @Composable ColumnScope.(Set<Long>, () -> Unit) -> Unit, drag: PositionDrag?,
) {
    val order = entries.map { it.id }
    LaunchedEffect(selection.cursor) {
        val i = order.indexOf(selection.cursor)
        val info = state.layoutInfo
        // The row whole in the window: a click on one half hidden brings it in, any other stays where it is.
        val row = info.visibleItemsInfo.firstOrNull { it.index == i }
        when {
            i < 0 || info.visibleItemsInfo.isEmpty() -> {}
            row == null && i > info.visibleItemsInfo.last().index -> {
                val fit = (info.viewportSize.height / info.visibleItemsInfo.first().size.coerceAtLeast(1)).coerceAtLeast(1)
                state.scrollToItem((i - fit + 1).coerceAtLeast(0))
            }
            row == null || row.offset < 0 -> state.scrollToItem(i)
            row.offset + row.size > info.viewportEndOffset -> state.scroll { scrollBy((row.offset + row.size - info.viewportEndOffset).toFloat()) }
        }
    }
    val small = MaterialTheme.typography.bodySmall
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val openFolder: (Long) -> Unit = { shell.openPositions(PositionsPane.Folder(it)) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
    // The folders beside the text, at the top right; where the list is narrow, on a line of their own above.
    val beside = maxWidth >= 520.dp
    val foldersWidth = ((maxWidth - 190.dp) * 0.45f).coerceAtMost(420.dp)
    ScrollingLazyColumn(
        Modifier.fillMaxSize().listKeys(
            focus, order, selection, onSelect, onOpen, onDelete, name = { id -> entries.firstOrNull { it.id == id }?.title.orEmpty() },
            page = { (state.layoutInfo.visibleItemsInfo.size - 1).coerceAtLeast(1) },
        ),
        state,
    ) {
        items(entries, key = { it.id }) { e ->
            Cell(e, Modifier.fillMaxWidth(), selection, press, onOpen, menu, drag) {
                Column(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!beside && e.folders.isNotEmpty()) FolderChips(e.folders, openFolder, Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth()) {
                            SmallBoard(e, settings, Modifier.width(160.dp).aspectRatio(1.38f))
                            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(e.title, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    e.error?.let { Box(Modifier.padding(start = 10.dp)) { ErrorPill(it, e.severity, mono = true) } }
                                }
                                Text(e.score, style = small, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(listOf(e.about, dateText(e.date)).filter { it.isNotBlank() }.joinToString(" · "), style = small, color = grey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                QuizLine(e, small)
                                if (e.note.isNotBlank()) Text(e.note.replace('\n', ' '), style = small, color = grey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (beside && e.folders.isNotEmpty()) FolderChips(e.folders, openFolder, Modifier.padding(start = 12.dp).widthIn(max = foldersWidth))
                        }
                        LabelTags(e.labels)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
    }
}

@Composable
private fun Tiles(
    state: androidx.compose.foundation.lazy.grid.LazyGridState, shell: ShellState, settings: Settings, entries: List<PosEntry>, focus: FocusRequester, selection: RowSelection<Long>,
    onSelect: (RowSelection<Long>) -> Unit, press: (Long, Boolean, Boolean) -> Unit, onOpen: (Long) -> Unit, onDelete: (Set<Long>) -> Unit,
    menu: @Composable ColumnScope.(Set<Long>, () -> Unit) -> Unit, drag: PositionDrag?,
) {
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
