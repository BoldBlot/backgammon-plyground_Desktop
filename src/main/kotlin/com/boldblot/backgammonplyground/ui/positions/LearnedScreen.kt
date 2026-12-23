package com.boldblot.backgammonplyground.ui.positions


import androidx.compose.material.icons.automirrored.filled.HelpOutline

import androidx.compose.runtime.saveable.rememberSaveable


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.data.SavedPosition
import androidx.compose.foundation.layout.Box
import com.boldblot.backgammonplyground.ui.components.LabelTags
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.RowSelection
import com.boldblot.backgammonplyground.ui.components.ToolButton
import kotlinx.coroutines.launch

/**
 * Learned (from My positions): the positions the quiz moved out once their balance reached the threshold.
 * They are out of the quiz and the folders, like a bin: put one back and it returns to its folders; the
 * newest [com.boldblot.backgammonplyground.data.Settings.learnedKeep] are kept, older ones are deleted.
 */
@Composable
fun LearnedScreen(
    app: PlyGroundApp, shell: com.boldblot.backgammonplyground.ui.shell.ShellState, chrome: PositionsChrome,
    refreshKey: Int = 0, onChanged: () -> Unit = {}, onOpen: (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by app.settings.settings.collectAsState(initial = null)
    var refresh by remember { mutableIntStateOf(0) }
    var all by remember { mutableStateOf<List<SavedPosition>?>(null) }
    // Positions to delete, waiting for the confirmation.
    var deleteIds by remember { mutableStateOf<List<Long>?>(null) }
    // Positions to put back, waiting for the answer about their counters.
    var putBack by remember { mutableStateOf<List<Long>?>(null) }
    val kept = com.boldblot.backgammonplyground.ui.shell.rememberInTab("learned") { ListKept() }
    var selection by kept.selection
    var help by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }
    val unit = LocalErrorUnit.current
    LaunchedEffect(refresh, refreshKey) {
        all = app.positions.learned()
        selection = selection.keepOnly(all.orEmpty().map { it.id })
    }
    val s = settings ?: return ListLoading(Modifier.fillMaxSize())
    val filter = s.learnedFilter
    // The list as filtered (Settings.learnedFilter) and sorted (Settings.learnedSort), as in the folders.
    val list = remember(all, s) {
        all?.filter { passesFilter(it, filter, s) }?.let { l ->
            s.learnedSort.sort(
                l, error = { sp -> sp.played?.let { answerError(sp.position, sp.analysis, it) } }, balance = { it.quizBalance },
                answered = { it.entity.quizRight + it.entity.quizWrong + it.entity.quizNeutral > 0 },
                grade = { it.srsGrade?.n },
            )
        }
    }
    val entries = remember(list, s, unit) { list?.map { entryOf(it, s, unit) } }
    val spec = remember(all, s) {
        all?.takeIf { it.isNotEmpty() }?.let { shown ->
            FilterSpec(s.labelKeys, filter, quiz = true, count = { f -> shown.count { passesFilter(it, f, s) } }, total = shown.size) { f ->
                scope.launch { app.settings.update { it.copy(learnedFilter = f) } }
            }
        }
    }
    androidx.compose.runtime.DisposableEffect(spec) {
        chrome.filter = spec
        onDispose { if (chrome.filter === spec) chrome.filter = null }
    }
    fun open(id: Long) { BrowseList.ids = list.orEmpty().map { it.id }; onOpen(id) }
    fun delete(ids: Set<Long>) {
        val only = ids.singleOrNull()
        if (only == null) { if (ids.isNotEmpty()) deleteIds = ids.toList(); return }
        scope.launch {
            val d = app.positions.removeForUndo(only)
            refresh++; onChanged()
            if (d != null) offerUndo(scope, snackbar, "Position deleted.") { app.positions.restore(d); refresh++; onChanged() }
        }
    }
    val chosen = selection.selected
    Box(Modifier.fillMaxSize()) {
        PositionsList(
            shell, s, entries, filtered = !all.isNullOrEmpty(), empty = "Nothing learned yet.",
            kept = kept, onOpen = ::open, onDelete = ::delete,
            menu = { ids, close ->
                val many = if (ids.size > 1) " (${ids.size})" else ""
                DropdownMenuItem(text = { Text("Open") }, onClick = { close(); open(ids.first()) })
                DropdownMenuItem(text = { Text("Put back$many") }, onClick = { close(); putBack = ids.toList() })
                com.boldblot.backgammonplyground.ui.controls.MenuDivider()
                DropdownMenuItem(text = { Text("Delete$many") }, onClick = { close(); delete(ids) })
            },
            filter = spec,
            sort = {
                SortChip(com.boldblot.backgammonplyground.data.PositionsSort.entries, s.learnedSort, { it.label }, chip = { it.short }, onSelect = { o ->
                    scope.launch { app.settings.update { it.copy(learnedSort = o) } }
                })
            },
            actions = {
                Text("Learned" + (list?.let { " (${it.size})" } ?: ""), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 6.dp))
                ToolButton(Icons.AutoMirrored.Filled.Undo, "Put back", enabled = chosen.isNotEmpty()) { putBack = chosen.toList() }
                ToolButton(Icons.Default.Delete, "Delete", enabled = chosen.isNotEmpty()) { delete(chosen) }
                if (!list.isNullOrEmpty()) MoreButton { close ->
                    // What the list shows: everything, or what passes the filter.
                    DropdownMenuItem(text = { Text(if (filter.isEmpty()) "Put all back" else "Put ${list.size} back") }, onClick = { close(); putBack = list.map { it.id } })
                    DropdownMenuItem(text = { Text(if (filter.isEmpty()) "Delete all" else "Delete ${list.size}") }, onClick = { close(); deleteIds = list.map { it.id } })
                }
                ToolButton(Icons.AutoMirrored.Filled.HelpOutline, "Help", iconOnly = true, selected = help) { help = !help }
            },
            note = if (!help) null else ({
                Text(
                    "Positions you learned in the quiz (Settings → Quiz → Move to Learned). They are out of the quiz " +
                        "and the folders; put one back to have it asked again. The newest ${s.learnedKeep} are kept, older ones are deleted.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp),
                )
            }),
        ) { id, number ->
            val p = list?.firstOrNull { it.id == id } ?: return@PositionsList
            PositionPreview(s, number, p.position, p.analysis, p.played, p.answer) { show ->
                LabelTags(s.visible(p.labels))
                if (p.entity.note.isNotBlank()) Text(p.entity.note, style = MaterialTheme.typography.bodyMedium)
                Text(
                    listOfNotNull(p.entity.source.ifBlank { null }, dateText(p.entity.savedAt).ifBlank { null }).joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                QuizHistory(p, show)
            }
        }
        androidx.compose.material3.SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
    putBack?.let { ids ->
        PutBackDialog(ids.size, onDismiss = { putBack = null }) { reset ->
            putBack = null
            selection = RowSelection()
            scope.launch { app.positions.unlearn(ids, reset); refresh++; onChanged() }
        }
    }
    deleteIds?.let { ids ->
        val n = ids.size
        AlertDialog(
            onDismissRequest = { deleteIds = null },
            title = { Text("Delete $n learned position${if (n == 1) "" else "s"}?") },
            text = { Text("They are deleted for good.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteIds = null
                    selection = RowSelection()
                    scope.launch { ids.forEach { app.positions.remove(it) }; refresh++; onChanged() }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteIds = null }) { Text("Cancel") } },
        )
    }
}

/**
 * Asked when positions leave Learned: whether their quiz counters (right, missed, balance) start again from zero,
 * or stay as they were (a position already one answer from Learned again would go back at once).
 */
@Composable
fun PutBackDialog(count: Int, onDismiss: () -> Unit, onChoose: (resetCounters: Boolean) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (count == 1) "Put back in My positions?" else "Put $count positions back in My positions?") },
        text = {
            Text(
                "Reset the counters of right and missed answers and the balance? Reset: ${if (count == 1) "it starts" else "they start"} " +
                    "again from zero. Keep: ${if (count == 1) "it keeps" else "they keep"} the counts ${if (count == 1) "it" else "they"} had.",
            )
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = { onChoose(true) }) { Text("Reset counters") }
                TextButton(onClick = { onChoose(false) }) { Text("Keep counters") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
