package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.ui.components.DeepDiveIcon
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.home.HistoryScreen
import com.boldblot.backgammonplyground.ui.positions.PositionsBrowser
import com.boldblot.backgammonplyground.ui.stats.StatsScreen
import com.boldblot.backgammonplyground.ui.stats.StatsViewModel
import kotlinx.coroutines.launch

private val TabKind.icon: ImageVector?
    get() = when (this) {
        TabKind.PLAY, TabKind.PRACTICE -> Icons.Default.PlayArrow
        TabKind.LIBRARY, TabKind.SET -> Icons.AutoMirrored.Filled.LibraryBooks
        TabKind.POSITIONS, TabKind.POSITION -> Icons.Default.Folder
        TabKind.STATISTICS -> Icons.Default.BarChart
        TabKind.MATCH, TabKind.TRANSCRIPTION -> Icons.Default.History
        TabKind.ANALYZE -> Icons.Default.Edit
        TabKind.QUIZ -> Icons.Default.Bolt
        TabKind.DEEP_DIVE -> null
    }

/** The tabs of the main window. A middle click closes one, the right button has a menu; many tabs share the width. */
@Composable
fun TabStrip(shell: ShellState) {
    val tabs = shell.tabs
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth().height(34.dp).tabLine(MaterialTheme.colorScheme.outline).padding(start = 6.dp, end = 6.dp, top = 3.dp), verticalAlignment = Alignment.Bottom) {
            // Names are cut only where the row is full, the longest first.
            androidx.compose.ui.layout.Layout(
                { tabs.list.forEach { tab -> androidx.compose.runtime.key(tab.key) { TabHandle(tab, shell) } } }, Modifier.weight(1f).fillMaxHeight(),
            ) { measurables, constraints ->
                val height = constraints.maxHeight
                val widths = tabWidths(measurables.map { it.maxIntrinsicWidth(height) }, constraints.maxWidth)
                val placed = measurables.mapIndexed { i, m -> m.measure(androidx.compose.ui.unit.Constraints.fixed(widths[i], height)) }
                layout(constraints.maxWidth, height) {
                    var x = 0
                    placed.forEach { it.place(x, 0); x += it.width }
                }
            }
            ToolbarArrow(shell)
        }
    }
}

/** The small arrow at the right end: it folds the toolbar away and brings it back; the right button chooses how it looks. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ToolbarArrow(shell: ShellState) {
    var menu by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(22.dp).clip(RoundedCornerShape(4.dp)).clickable { shell.toggleToolbar() }
                .onPointerEvent(PointerEventType.Press) { e -> if (e.button == PointerButton.Secondary) menu = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (shell.toolbarVisible) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                if (shell.toolbarVisible) "Hide the toolbar" else "Show the toolbar", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(menu, onDismissRequest = { menu = false }, atPointer = true) {
            fun tick(on: Boolean): (@Composable () -> Unit)? = if (on) ({ Icon(Icons.Default.Check, "chosen", Modifier.size(16.dp)) }) else null
            for (i in com.boldblot.backgammonplyground.ToolbarIcons.entries) {
                DropdownMenuItem(text = { Text("${i.label} icons") }, trailingIcon = tick(shell.toolbarIcons == i), onClick = { menu = false; shell.toolbarLook(icons = i) })
            }
            DropdownMenuItem(text = { Text("Names beside the icons") }, trailingIcon = tick(shell.toolbarNames), onClick = { menu = false; shell.toolbarLook(names = !shell.toolbarNames) })
        }
    }
}

/** The line a row of tabs stands on; the tab in front covers it. */
internal fun Modifier.tabLine(color: androidx.compose.ui.graphics.Color): Modifier = drawBehind {
    val y = size.height - 0.5.dp.toPx()
    drawLine(color, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.dp.toPx())
}

/** A tab's edge: left, top and right, and below too unless it is [open], in front. */
internal fun Modifier.tabEdge(color: androidx.compose.ui.graphics.Color, corner: androidx.compose.ui.unit.Dp, open: Boolean): Modifier = drawWithContent {
    drawContent()
    val w = 1.dp.toPx()
    val h = w / 2
    val r = corner.toPx()
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(h, size.height)
        lineTo(h, r)
        quadraticTo(h, h, r, h)
        lineTo(size.width - r, h)
        quadraticTo(size.width - h, h, size.width - h, r)
        lineTo(size.width - h, size.height)
        if (!open) { moveTo(0f, size.height - h); lineTo(size.width, size.height - h) }
    }
    drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(w))
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TabHandle(tab: WorkTab, shell: ShellState) {
    val tabs = shell.tabs
    val on = tabs.current == tab.key
    val closable = tab.kind != TabKind.PLAY
    val mouse = remember { MutableInteractionSource() }
    val hovered by mouse.collectIsHoveredAsState()
    var menu by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var clicked by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
    Box(Modifier.padding(end = 2.dp)) {
        Row(
            Modifier.fillMaxHeight().clip(shape).hoverable(mouse)
                .background(if (on) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceContainerHigh)
                .tabEdge(MaterialTheme.colorScheme.outline, 6.dp, open = on)
                .clickable {
                    tabs.select(tab.key)
                    // A double-click renames; the first click has gone to the tab at once.
                    val now = System.currentTimeMillis()
                    if (closable && now - clicked < 400) renaming = true
                    clicked = now
                }
                .onPointerEvent(PointerEventType.Press) { e ->
                    if (e.button == PointerButton.Tertiary && closable) tabs.close(tab.key)
                    if (e.button == PointerButton.Secondary) menu = true
                }
                // Wide enough that the × of a tab pointed at leaves most of it to click.
                .widthIn(min = if (closable) 110.dp else 0.dp).padding(start = 10.dp, end = if (closable && on) 4.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ink = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            val icon = tab.kind.icon
            if (icon != null) Icon(icon, null, Modifier.size(16.dp), tint = ink) else DeepDiveIcon(null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                tab.label, Modifier.weight(1f, fill = false), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelMedium, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
            )
            if (closable && on) CloseTab(tab, tabs, ink)
        }
        // Where the pointer rests the × covers the end of the name, so that no tab moves; not at once, or a click meant to open the tab closes it.
        var rested by remember { mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(hovered, on) { rested = false; if (hovered && !on) { kotlinx.coroutines.delay(600); rested = true } }
        if (closable && !on && rested) Box(
            Modifier.align(Alignment.CenterEnd).hoverable(mouse).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(end = 2.dp),
        ) { CloseTab(tab, tabs, MaterialTheme.colorScheme.onSurfaceVariant) }
        if (renaming) RenameTab(tab) { renaming = false }
        DropdownMenu(menu, onDismissRequest = { menu = false }, atPointer = true) {
            val place = shell.placeOf(tab.kind)
            if (place != null) DropdownMenuItem(text = { Text("Open in its own window") }, onClick = { menu = false; place.toWindow() })
            if (closable) DropdownMenuItem(text = { Text("Rename…") }, onClick = { menu = false; renaming = true })
            if (closable) DropdownMenuItem(text = { Text("Close") }, keys = "Ctrl+W", onClick = { menu = false; tabs.close(tab.key) })
            DropdownMenuItem(text = { Text("Close the other tabs") }, enabled = tabs.list.any { it.kind != TabKind.PLAY && it.key != tab.key }, onClick = { menu = false; tabs.closeOthers(tab.key) })
        }
    }
}

@Composable
private fun CloseTab(tab: WorkTab, tabs: WorkTabs, ink: androidx.compose.ui.graphics.Color) = Box(
    Modifier.padding(start = 4.dp).size(20.dp).clip(RoundedCornerShape(4.dp)).clickable { tabs.close(tab.key) }, contentAlignment = Alignment.Center,
) { Icon(Icons.Default.Close, "Close ${tab.label}", Modifier.size(14.dp), tint = ink) }

/** A name for the tab alone: what is in it keeps its own. */
@Composable
private fun RenameTab(tab: WorkTab, onDone: () -> Unit) {
    var text by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(tab.label, androidx.compose.ui.text.TextRange(0, tab.label.length))) }
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    fun save() { tab.name = text.text.trim().takeIf { it.isNotEmpty() && it != tab.title }; onDone() }
    com.boldblot.backgammonplyground.ui.controls.AlertDialog(
        onDismissRequest = onDone,
        title = { Text("Rename the tab") },
        text = {
            androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                com.boldblot.backgammonplyground.ui.controls.OutlinedTextField(
                    text, { text = it }, Modifier.fillMaxWidth().focusRequester(focus), singleLine = true,
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { save() }),
                )
                Text(
                    "Only the tab: a match keeps its name in the library. Empty: the usual name.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { com.boldblot.backgammonplyground.ui.controls.Button(onClick = ::save) { Text("Rename") } },
        dismissButton = { com.boldblot.backgammonplyground.ui.controls.TextButton(onClick = onDone) { Text("Cancel") } },
    )
    androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}

/** One of the three lists, in a tab or in a window of its own. */
@Composable
fun ListView(kind: TabKind, app: PlyGroundApp, shell: ShellState, gameVm: GameViewModel) {
    when (kind) {
        TabKind.LIBRARY -> {
            val progress by gameVm.analysisProgress.collectAsState()
            HistoryScreen(app, shell, onImported = gameVm::queueAnalysis, analysisProgress = progress)
        }
        TabKind.POSITIONS -> PositionsBrowser(app, shell)
        else -> {
            val vm: StatsViewModel = viewModel { StatsViewModel(app) }
            StatsScreen(
                vm, app, quizFirst = shell.statisticsQuiz,
                onOpenFolder = { id -> shell.openPositions(PositionsPane.Folder(id)) },
                onOpenLabel = shell::openLabel,
                onOpenMatch = { id -> shell.open(plainReview(id)) },
            )
        }
    }
}
