package com.boldblot.backgammonplyground.ui.home

import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ArrowDropDown
import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import androidx.compose.material3.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.filled.DoneAll
import com.boldblot.backgammonplyground.ui.components.rowPointer

import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.showMessage
import com.boldblot.backgammonplyground.ui.components.GAME_SEARCH_NOTE
import com.boldblot.backgammonplyground.ui.components.CubeDepthPicker
import com.boldblot.backgammonplyground.ui.components.CheckerDepthPicker
import androidx.compose.runtime.produceState
import com.boldblot.backgammonplyground.ui.components.errWithUnit
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.core.MatchFileRead
import com.boldblot.backgammonplyground.ui.positions.libraryAverageError
import com.boldblot.backgammonplyground.core.NewErrors
import com.boldblot.backgammonplyground.AppLog
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Folder
import com.boldblot.backgammonplyground.generated.resources.bold_blot_logo_dark
import com.boldblot.backgammonplyground.generated.resources.bold_blot_logo_light
import androidx.compose.ui.platform.LocalUriHandler
import com.boldblot.backgammonplyground.ui.review.MatFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import com.boldblot.backgammonplyground.data.SRS_SCALE_MAX
import com.boldblot.backgammonplyground.data.SRS_SCALE_MIN
import com.boldblot.backgammonplyground.data.SRS_SCALE_STEP
import com.boldblot.backgammonplyground.data.SRS_TIME_MIN
import com.boldblot.backgammonplyground.data.fitSrsTimes
import com.boldblot.backgammonplyground.data.SRS_RETENTION_MAX
import com.boldblot.backgammonplyground.data.SRS_RETENTION_MIN
import com.boldblot.backgammonplyground.data.LibraryFilter
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.LibraryAdd
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.Button
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Scaffold
import com.boldblot.backgammonplyground.ui.controls.Switch
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.key
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.EngineKind
import com.boldblot.backgammonplyground.core.MoveFilter
import com.boldblot.backgammonplyground.core.PureTdNet
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.Labels
import com.boldblot.backgammonplyground.core.AutoLabel
import com.boldblot.backgammonplyground.core.LabelGroup
import com.boldblot.backgammonplyground.data.CategoryCount
import com.boldblot.backgammonplyground.core.MatImport
import com.boldblot.backgammonplyground.data.GameKey
import com.boldblot.backgammonplyground.ui.components.LabelFilterButton
import com.boldblot.backgammonplyground.core.PerformanceTotals
import com.boldblot.backgammonplyground.data.AnalysisTiming
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.data.AutoFinishDepth
import com.boldblot.backgammonplyground.data.ErrorsMode
import com.boldblot.backgammonplyground.data.ErrorsSort
import com.boldblot.backgammonplyground.data.IntuitionDepth
import com.boldblot.backgammonplyground.data.AnimationSpeed
import com.boldblot.backgammonplyground.data.AppJson
import com.boldblot.backgammonplyground.data.AutoFinishSpeed
import com.boldblot.backgammonplyground.data.BackgroundPriority
import com.boldblot.backgammonplyground.data.BlunderSort
import com.boldblot.backgammonplyground.data.CpuArrows
import com.boldblot.backgammonplyground.data.FeedbackLevel
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus
import com.boldblot.backgammonplyground.data.MeterMode
import com.boldblot.backgammonplyground.data.ErrorUnit
import com.boldblot.backgammonplyground.data.QuickCubeCheck
import com.boldblot.backgammonplyground.core.XgImport
import com.boldblot.backgammonplyground.data.QuizCorrect
import com.boldblot.backgammonplyground.data.QuizNeutral
import com.boldblot.backgammonplyground.data.SavedBlunder
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.data.gpuSetting
import com.boldblot.backgammonplyground.data.TrainingMode
import com.boldblot.backgammonplyground.engine.EngineService
import com.boldblot.backgammonplyground.ui.components.EngineChips
import com.boldblot.backgammonplyground.ui.components.engineChoice
import com.boldblot.backgammonplyground.ui.components.fmt
import androidx.compose.foundation.text.KeyboardOptions
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.ui.text.input.KeyboardType
import com.boldblot.backgammonplyground.ui.review.keepBlunder
import com.boldblot.backgammonplyground.core.Player
import androidx.compose.material.icons.filled.Check
import kotlinx.coroutines.launch
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.boldblot.backgammonplyground.data.LibraryView

/** The user manual on the website. */
const val MANUAL_URL = "https://boldblot.com/plyground/manual/"

/** A choice of a list; its description is shown only while it is selected. */
@Composable
private fun LevelRow(label: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            // The first sentence in view; the rest behind "?".
            if (selected) HelpText(description.substringBefore(". ").removeSuffix(".") + ".", description)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    app: PlyGroundApp, shell: com.boldblot.backgammonplyground.ui.shell.ShellState,
    /** An imported match's games, for the background analysis, with the levels chosen for the players (null: as in Preferences). */
    onImported: (List<GameKey>, List<Pair<Int, Int>?>?) -> Unit,
    /** Per match: decisions of its games still in the background analysis (a bar under its row). */
    analysisProgress: Map<Long, com.boldblot.backgammonplyground.ui.game.AnalysisProgress> = emptyMap(),
) {
    // Matches or Sets (series of positions imported together); a set sent by another app opens Sets.
    var setsShown by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var importingSet by remember { mutableStateOf(false) }
    val pendingSet by app.pendingSet.collectAsState()
    LaunchedEffect(pendingSet != null) { if (pendingSet != null) setsShown = true }
    var matches by remember { mutableStateOf<List<MatchEntity>?>(null) }
    // Kept while another tab is on show: the search, the selected matches, the order and the place in the list.
    val kept = com.boldblot.backgammonplyground.ui.shell.rememberInTab("library") { LibraryKept() }
    var search by kept.search
    val searchFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val listFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    // Exactly one match asked for (dropped or File → Import): it is opened once imported.
    var openImported by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<List<MatchEntity>>(emptyList()) }
    var summaryOf by remember { mutableStateOf<MatchEntity?>(null) }
    var summaryRaise by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var detailsOf by remember { mutableStateOf<MatchEntity?>(null) }
    // Counts changes of details, some of which the match's row does not show.
    var detailsSaved by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var clear by remember { mutableStateOf<ClearKind?>(null) }
    var selection by kept.selection
    var exporting by remember { mutableStateOf(false) }
    var sortBy by kept.sortBy
    var ascending by kept.ascending
    val settings by app.settings.settings.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    // Importing match files (.mat or .xg): picked here or from the File menu (several at once), dropped, or opened with PlyGround.
    // [queue]: one file with its dialog; [batch]: several files, in one dialog.
    var queue by remember { mutableStateOf<List<MatchFileRead>>(emptyList()) }
    var batch by remember { mutableStateOf<List<MatchFileRead>?>(null) }
    var importError by remember { mutableStateOf<String?>(null) }
    var importDone by remember { mutableStateOf<String?>(null) }
    /** Files read for import: one goes to its own dialog, several to one dialog together. */
    fun startImport(files: List<MatchFileRead>, failed: List<String>) {
        if (failed.isNotEmpty()) {
            importError = if (files.isEmpty() && failed.size == 1) failed.single().substringAfter(": ")
            else "${failed.size} of ${files.size + failed.size} files could not be read:\n" + failed.joinToString("\n")
        }
        openImported = files.size == 1 && failed.isEmpty()
        when {
            files.size > 1 -> batch = files
            else -> queue = files
        }
    }
    val pendingMatches by app.pendingMatches.collectAsState()
    LaunchedEffect(pendingMatches) {
        pendingMatches?.let { files ->
            // Taking the files restarts this effect, so the reading runs in the screen's scope, not the effect's.
            app.pendingMatches.value = null
            scope.launch {
                val read = withContext(Dispatchers.Default) {
                    files.map { (name, bytes) ->
                        MatchFileRead.read(name, bytes).recoverCatching { throw IllegalStateException("$name: ${it.message ?: "The file could not be read."}") }
                    }
                }
                startImport(read.mapNotNull { it.getOrNull() }, read.mapNotNull { it.exceptionOrNull()?.message })
            }
        }
    }
    val matchPicker = remember { com.boldblot.backgammonplyground.FileLauncher<Unit> {
        com.boldblot.backgammonplyground.FileDialogs.openMany("Import matches (.mat or .xg)", com.boldblot.backgammonplyground.FileTypes.MATCHES).takeIf { it.isNotEmpty() }?.let(app::openFiles)
    } }
    suspend fun reload() {
        val list = app.repository.history()
        matches = list
        selection = selection.keepOnly(list.map { it.id })
    }
    // Also when coming back to this window: a game may have ended meanwhile.
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) { if (focused) reload() }
    // A match deleted here, or in the summary, leaves the list at once and comes back with Undo.
    val undoable by app.deletions.waiting.collectAsState()
    LaunchedEffect(undoable) { reload() }
    // File → Export matches: says how, here, where the selection is made.
    LaunchedEffect(shell.exportMatches) {
        if (shell.exportMatches) {
            shell.exportMatches = false
            showMessage("Select matches in the Match Library, then click Export.")
        }
    }
    /** The selected matches as .mat files (matches whose records were cleared have none). */
    suspend fun selectedFiles(): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        MatFiles.unique(
            matches.orEmpty().filter { it.id in selection.selected }.sortedBy { it.startedAt }.mapNotNull { m ->
                app.repository.games(m.id).takeIf { g -> g.isNotEmpty() && g.none { it.second.start != null } }?.let { MatFiles.matchFile(m, it, playerName = settings?.playerName ?: "Player", humanFirst = settings?.meFirstInFiles ?: true) }
            },
        )
    }
    val folderPicker = com.boldblot.backgammonplyground.rememberPickFolder("Save .mat files to a folder") { dir ->
        if (!exporting) {
            exporting = true
            scope.launch {
                try {
                    val files = selectedFiles()
                    val n = withContext(Dispatchers.IO) { MatFiles.saveToFolder(dir, files) }
                    showMessage("Saved $n of ${files.size} matches.")
                } finally {
                    exporting = false
                }
            }
        }
    }
    val libFilter = LibraryFilter.decode(settings?.libraryFilter ?: "")
    val list = matches?.filter { libFilter.passes(it) && LibraryView.found(search, Opponent.displayName(it.cpuLevel), it.length, libraryDate(it) + " " + libraryPlayed(it)?.let { d -> com.boldblot.backgammonplyground.ui.components.dateText(d) }.orEmpty()) }
        ?.let { librarySorted(it, sortBy, ascending) }
    val columns = libraryColumns(shell.lists.columns)
    val order = list.orEmpty().map { it.id }
    com.boldblot.backgammonplyground.BackHandler(enabled = selection.selected.isNotEmpty()) {
        selection = com.boldblot.backgammonplyground.ui.components.RowSelection()
    }
    val find = Modifier.onPreviewKeyEvent { e ->
        val ctrlF = !setsShown && e.type == KeyEventType.KeyDown && e.isCtrlPressed && e.key == Key.F
        if (ctrlF) searchFocus.requestFocus()
        ctrlF
    }
    // Ctrl+Z brings back what was deleted; a text field with the focus takes the key first.
    val undo = Modifier.onKeyEvent { e ->
        val ctrlZ = undoable.isNotEmpty() && e.type == KeyEventType.KeyDown && e.isCtrlPressed && e.key == Key.Z
        if (ctrlZ) scope.launch { app.deletions.undo() }
        ctrlZ
    }
    Column(Modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).then(find).then(undo)) {
        // The main toolbar has an Import button of its own.
        val alone = com.boldblot.backgammonplyground.ui.shell.LocalTab.current == null || !shell.toolbarVisible
        com.boldblot.backgammonplyground.ui.shell.ViewTools {
                // Matches, or Sets (series of positions imported together).
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.AutoMirrored.Filled.LibraryBooks, "Matches", selected = !setsShown) { setsShown = false }
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.Folder, "Sets", selected = setsShown) { setsShown = true }
                androidx.compose.material3.VerticalDivider(Modifier.padding(horizontal = 4.dp).height(24.dp))
                if (setsShown) {
                    com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.FileOpen, "Import a set…") { importingSet = true }
                    Spacer(Modifier.weight(1f))
                } else {
                if (alone) com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.FileOpen, "Import…") { matchPicker.launch(Unit) }
                val n = selection.selected.size
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.Folder, if (n > 0) "Export $n…" else "Export…", enabled = n > 0 && !exporting) { folderPicker.launch(Unit) }
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.DoneAll, "Select all", enabled = order.isNotEmpty()) {
                    selection = com.boldblot.backgammonplyground.ui.components.RowSelection(order.toSet())
                }
                var menu by remember { mutableStateOf(false) }
                Box {
                    com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.DeleteSweep, "Clear…", enabled = !list.isNullOrEmpty()) { menu = true }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) {
                        // Wider than a menu's usual most, so that each choice stands on one line.
                        val wide = 360.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
                        for (k in listOf(ClearKind.GAME_RECORDS, ClearKind.STATISTICS, ClearKind.MATCHES)) {
                            DropdownMenuItem(text = { Text(k.title, maxLines = 1) }, modifier = Modifier.width(wide), onClick = { menu = false; clear = k })
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                if (list != null) {
                    val max = settings?.libraryMax ?: 100
                    Text(
                        "${list.size}" + (if (libFilter.active || search.isNotBlank()) " of ${matches?.size ?: 0} shown" else if (max > 0) " of $max" else " (no limit)"),
                        modifier = Modifier.padding(end = 8.dp), style = MaterialTheme.typography.labelMedium,
                        color = if (max in 1 until list.size) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                com.boldblot.backgammonplyground.ui.controls.FilterChip(
                    selected = shell.lists.libraryPreview, onClick = { shell.lists { it.copy(libraryPreview = !it.libraryPreview) } }, label = { Text("Preview") },
                )
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.Tune, "Library limit…") {
                    shell.openPreferences(SettingsGroup.DATA)
                }
                }
        }
        if (setsShown) {
            // A set opens on the main board, like a folder's list.
            com.boldblot.backgammonplyground.ui.sets.SetsPane(app, importingSet, { importingSet = false }, { id -> shell.open("sets/$id") }, Modifier.weight(1f).fillMaxWidth())
            return@Column
        }
        LibraryFilterRow(
            matches.orEmpty(), libFilter,
            onFilter = { f -> scope.launch { app.settings.update { it.copy(libraryFilter = if (f.active) f.encode() else "") } } },
            search = search, onSearch = { search = it }, searchFocus = searchFocus,
        )
        HorizontalDivider()
        val actions = MatchActions(
            open = { m -> shell.open("review/${m.id}?game=1") },
            transcribe = { m -> shell.transcribe(matchId = m.id) },
            summary = { m -> com.boldblot.backgammonplyground.AppLog.i("Match library summary opened: match=${m.id}"); summaryOf = m; summaryRaise++ },
            quiz = { m -> shell.open("gamequizmenu?match=${m.id}") },
            level = { m -> kept.levels.getOrPut(m.id to m.humanPerformance) { withContext(Dispatchers.IO) { runCatching { analysisLevel(app.repository.games(m.id).map { it.second }) }.getOrNull() } ?: "yes" } },
            favourite = { rows, on -> scope.launch { rows.forEach { app.repository.setFavourite(it.id, on) }; reload() } },
            stats = { rows, on -> scope.launch { rows.forEach { app.repository.setInStats(it.id, on) }; reload() } },
            delete = { toDelete = it },
            details = { m -> detailsOf = m },
        )
        val table: @Composable (Modifier) -> Unit = { m ->
            if (list != null && matches.isNullOrEmpty()) Column(m.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Nothing yet: what fills the library.
                Text("Matches you play or import are kept here.", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.boldblot.backgammonplyground.ui.controls.Button(onClick = { matchPicker.launch(Unit) }) { Text("Import matches…") }
                    com.boldblot.backgammonplyground.ui.controls.OutlinedButton(onClick = shell::newGame) { Text("New game") }
                }
            }
            else if (list != null && list.isEmpty()) Text("No match passes the filter.", m.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else if (list != null) LibraryTable(
                list, columns, onColumns = { c, save -> shell.lists(save) { it.copy(columns = encodeColumns(c)) } },
                sortBy = sortBy, ascending = ascending,
                onSort = { c -> if (sortBy == c) ascending = !ascending else { sortBy = c; ascending = c == LibraryColumn.MATCH || c == LibraryColumn.OPPONENT } },
                state = kept.scroll, selection = selection, onSelect = { selection = it }, focus = listFocus, progress = analysisProgress, actions = actions, modifier = m,
            )
        }
        val preview: @Composable () -> Unit = {
            val id = selection.cursor?.takeIf { it in selection.selected } ?: selection.selected.firstOrNull()
            val m = list?.firstOrNull { it.id == id }
            val s = settings
            if (m != null && s != null) androidx.compose.runtime.key(m.id, detailsSaved) {
                LibraryPreview(app, m, s, onDetails = { detailsOf = m }) { game, decision -> shell.open("review/${m.id}?game=$game&decision=$decision") }
            } else Text("Select a match to see it here.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val prefs = shell.lists
            // Beside the table, or under it where the window is narrow.
            val beside = maxWidth >= 1000.dp
            val most = (if (beside) maxWidth - 420.dp else maxHeight - 140.dp).value.toInt().coerceAtLeast(160)
            val size = (if (beside) prefs.libraryPreviewWidth else prefs.libraryPreviewHeight).coerceIn(160, most)
            fun drag(d: Float) = shell.lists(save = false) {
                val to = (size - d.toInt()).coerceIn(160, most)
                if (beside) it.copy(libraryPreviewWidth = to) else it.copy(libraryPreviewHeight = to)
            }
            val line: @Composable () -> Unit = {
                com.boldblot.backgammonplyground.ui.components.SplitLine(vertical = beside, onDrag = ::drag, onEnd = { shell.lists { it } })
            }
            when {
                !prefs.libraryPreview -> table(Modifier.fillMaxSize())
                beside -> Row(Modifier.fillMaxSize()) {
                    table(Modifier.weight(1f).fillMaxHeight())
                    line()
                    Box(Modifier.width(size.dp).fillMaxHeight()) { preview() }
                }
                else -> Column(Modifier.fillMaxSize()) {
                    table(Modifier.weight(1f).fillMaxWidth())
                    line()
                    Box(Modifier.height(size.dp).fillMaxWidth()) { preview() }
                }
            }
        }
    }
        undoable.lastOrNull()?.let { d ->
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Row(Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (d.ids.size == 1) "Match deleted." else "${d.ids.size} matches deleted.", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { scope.launch { app.deletions.undo() } }) { Text("Undo (Ctrl+Z)") }
                }
            }
        }
    }
    /** Replays and stores [f] with [you] as the player (-1: neither); the games' keys go to the background analysis. */
    suspend fun importFile(f: MatchFileRead, you: Int, both: Boolean, levels: List<Pair<Int, Int>?>? = null, open: Boolean = false): MatImport.ImportedMatch {
        // Neither: the first player takes the user's place on the board.
        val watched = you < 0
        val side = if (watched) 0 else you
        val im = withContext(Dispatchers.Default) {
            MatImport.replay(f.match, side, skipBad = f.xg != null).let { im -> if (f.xg != null) XgImport.withAnalysis(im, f.xg, side) else im }
        }
        f.xg?.let {
            val plays = im.games.flatMap { g -> g.state.decisions.mapNotNull { d -> d.checker } }
            val rollers = plays.sumOf { a -> a.candidates.count { c -> XgImport.rollerDots(c, a) != null } }
            val book = plays.sumOf { a -> a.candidates.count { c -> XgImport.isBook(c, a) } }
            val rolled = plays.sumOf { a -> a.candidates.count { c -> XgImport.isRollout(c, a) } }
            com.boldblot.backgammonplyground.AppLog.i("Import: .xg analysis, $rollers plays evaluated by XG's Rollers, $book from its opening book, $rolled rolled out")
        }
        if (watched) AppLog.i("Import: neither player (watched) ${im.names[0]} vs ${im.names[1]}, both players' mistakes: $both")
        val keys = app.repository.importMatch(im, both, withAnalysis = f.xg != null, minError = settings?.newErrorsMin ?: 0f, watched = watched)
        onImported(keys, levels)
        if (open) keys.firstOrNull()?.let { shell.open(com.boldblot.backgammonplyground.ui.shell.plainReview(it.matchId)) }
        return im
    }
    if (importError == null) queue.firstOrNull()?.let { f ->
        val parsed = f.match
        val storedProfiles = remember(settings?.playerProfilesJson) {
            com.boldblot.backgammonplyground.core.Profiles.decode(settings?.playerProfilesJson.orEmpty())
        }
        val (defaultIdx, matchedMe) = remember(parsed.names, storedProfiles, settings?.playerName, settings?.meFirstInFiles) {
            com.boldblot.backgammonplyground.core.Profiles.pickDefaultIndex(
                parsed.names, storedProfiles, settings?.playerName ?: "Player",
                if (settings?.meFirstInFiles == true) 0 else 1,
            )
        }
        LaunchedEffect(f.name, defaultIdx) {
            AppLog.i("Import: single-file default side=$defaultIdx (me profile match=$matchedMe)")
        }
        MatchImportDialog(
            parsed, defaultYou = defaultIdx, analyzed = f.xg != null,
            fileName = f.name.takeIf { queue.size > 1 },
            onDismiss = { queue = queue.drop(1) }, settings = settings,
        ) { you, both, levels ->
            queue = queue.drop(1)
            val open = openImported
            scope.launch {
                runCatching { importFile(f, you, both, levels, open) }
                    .onSuccess { im ->
                        reload()
                        val games = "${im.games.size} game${if (im.games.size == 1) "" else "s"}"
                        val waiting = im.games.sumOf { g -> g.state.decisions.count { it.pending } }
                        showMessage(
                            when {
                                f.xg == null -> "Imported $games; analyzing in the background."
                                waiting == 0 -> "Imported $games with eXtreme Gammon's analysis."
                                else -> "Imported $games with eXtreme Gammon's analysis; $waiting decision${if (waiting == 1) "" else "s"} without one ${if (waiting == 1) "is" else "are"} analyzed in the background."
                            } + im.skipped.joinToString("") { (n, why) -> " Game $n was left out: $why" },
                        )
                    }
                    .onFailure { importError = it.message ?: "The match could not be read." }
            }
        }
    }
    if (importError == null) batch?.let { files ->
        val storedProfiles = remember(settings?.playerProfilesJson) {
            com.boldblot.backgammonplyground.core.Profiles.decode(settings?.playerProfilesJson.orEmpty())
        }
        val s = settings ?: return@let
        // Who the user is in each file: their name, or a player all the files share, or the usual column.
        val defaults = remember(files, storedProfiles, s.playerName) {
            val common = MatchFileRead.commonNames(files)
            val column = if (s.meFirstInFiles) 0 else 1
            val name = if (common.isEmpty()) null else
                com.boldblot.backgammonplyground.core.Profiles.pickDefaultName(common, files.first().match.names.getOrNull(column), storedProfiles, s.playerName).first
            files.map { f ->
                f.match.names.indexOf(name).takeIf { name != null && it >= 0 }
                    ?: com.boldblot.backgammonplyground.core.Profiles.pickDefaultIndex(f.match.names, storedProfiles, s.playerName, column).first
            }
        }
        MatchesImportDialog(files, defaults, onDismiss = { batch = null }, settings = s) { sides, both, levels ->
            batch = null
            scope.launch {
                val done = mutableListOf<Pair<MatchFileRead, MatImport.ImportedMatch>>()
                val failed = mutableListOf<String>()
                files.forEachIndexed { i, f ->
                    // The levels are for "you" and the other player; [levels] is in that order.
                    runCatching { importFile(f, sides[i], both, levels) }
                        .onSuccess { done += f to it }
                        .onFailure { failed += "${f.name}: ${it.message ?: "The match could not be read."}" }
                }
                AppLog.i("Import: ${done.size} of ${files.size} files imported together")
                reload()
                importDone = MatchFileRead.summary(done, failed)
            }
        }
    }
    importDone?.let { msg ->
        AlertDialog(
            onDismissRequest = { importDone = null },
            title = { Text("Matches imported") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = { importDone = null }) { Text("OK") } },
        )
    }
    importError?.let { msg ->
        AlertDialog(
            onDismissRequest = { importError = null },
            title = { Text("Import failed") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = { importError = null }) { Text("OK") } },
        )
    }
    clear?.let { kind ->
        ClearDialog(kind, onDismiss = { clear = null }) { days ->
            clear = null
            scope.launch {
                kind.run(app, days)
                reload()
            }
        }
    }
    detailsOf?.let { m ->
        MatchDetailsDialog(
            app, m, settings?.playerName ?: "Player",
            onSaved = { detailsSaved++; scope.launch { reload() } }, onDismiss = { detailsOf = null },
        )
    }
    summaryOf?.let { m ->
        com.boldblot.backgammonplyground.ui.review.SavedSummaryDialog(
            app, m.id, gameNumber = null, startWithMatch = true, onDismiss = { summaryOf = null },
            onQuiz = { summaryOf = null; shell.open("gamequizmenu?match=${m.id}") },
            raise = summaryRaise, onBack = { summaryOf = null; shell.summaryOf = m.id; shell.open(com.boldblot.backgammonplyground.ui.shell.plainReview(m.id)) },
        )
    }
    toDelete.takeIf { it.isNotEmpty() }?.let { rows ->
        com.boldblot.backgammonplyground.ui.review.DeleteMatchDialog(
            app, rows.first().id, count = rows.size, undo = true, onDismiss = { toDelete = emptyList() },
            onConfirm = { errors ->
                toDelete = emptyList()
                app.deletions.add(rows.map { it.id }, errors)
            },
        ) {}
    }
}

/** What the Match Library keeps while another tab is on show. */
class LibraryKept {
    val search = mutableStateOf("")
    val selection = mutableStateOf(com.boldblot.backgammonplyground.ui.components.RowSelection<Long>())
    val sortBy = mutableStateOf(LibraryColumn.DATE)
    val ascending = mutableStateOf(false)
    val scroll = androidx.compose.foundation.lazy.LazyListState()
    /** The analysis levels read so far, by match and its performance (which changes when it is analyzed again). */
    val levels = java.util.concurrent.ConcurrentHashMap<Pair<Long, String?>, String>()
}

/** The folder errors are saved into, as a small list; the choice is the one of Preferences → My positions → Sort into. */
@Composable
internal fun FolderChoice(sort: ErrorsSort, onChange: (ErrorsSort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        com.boldblot.backgammonplyground.ui.controls.OutlinedButton(onClick = { open = true }, contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 10.dp, end = 4.dp)) {
            Text("Folder: " + folderName(sort), maxLines = 1)
            Icon(Icons.Default.ArrowDropDown, "Choose the folder", Modifier.size(20.dp))
        }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            listOf(ErrorsSort.SPLIT, ErrorsSort.NO_FOLDER).forEach { v ->
                DropdownMenuItem(
                    text = { Text(folderName(v)) }, trailingIcon = if (v == sort) ({ Icon(Icons.Default.Check, "chosen", Modifier.size(16.dp)) }) else null,
                    onClick = { open = false; onChange(v) },
                )
            }
        }
    }
}

private fun folderName(sort: ErrorsSort) = if (sort == ErrorsSort.SPLIT) "Checker and Cube" else "none"

/**
 * New errors (from My positions): the errors from games, to go through, delete the ones not worth
 * keeping and add the rest to My positions, which takes them off this list. Long-press selects
 * several to delete.
 */
@Composable
fun NewErrorsScreen(
    app: PlyGroundApp, shell: com.boldblot.backgammonplyground.ui.shell.ShellState, chrome: com.boldblot.backgammonplyground.ui.positions.PositionsChrome,
    refreshKey: Int = 0, onChanged: () -> Unit = {}, onOpen: (Long) -> Unit,
    /** New Marked: the positions marked while playing. */ marked: Boolean = false,
) {
    var errors by remember { mutableStateOf<List<SavedBlunder>?>(null) }
    val kept = com.boldblot.backgammonplyground.ui.shell.rememberInTab(if (marked) "marked" else "errors") { com.boldblot.backgammonplyground.ui.positions.ListKept() }
    var selection by kept.selection
    var clear by remember { mutableStateOf<ClearKind?>(null) }
    // Errors to delete, waiting for the confirmation: the selection, or (all) what the list shows.
    var discard by remember { mutableStateOf<Pair<List<Long>, Boolean>?>(null) }
    // What Save to My positions files: the list shown, or the selection.
    var adding by remember { mutableStateOf<List<SavedBlunder>?>(null) }
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }
    val settings by app.settings.settings.collectAsState(initial = null)
    val sort = settings?.blunderSort ?: BlunderSort.BIGGEST
    // The filter (labels turned off in Settings are left out) and what passes it.
    val filter = settings?.let { it.visible(it.blunderFilter) } ?: emptySet()
    var opponent by kept.opponent
    var typingOpponent by remember { mutableStateOf(false) }
    val ofOpponent = errors?.filter { com.boldblot.backgammonplyground.core.Opponent.nameMatches(it.entity.cpuLevel, opponent) }
    val shown = ofOpponent?.filter { filter.isEmpty() || Labels.matches(it.labels, filter) }
    // Some errors are out of sight: Discard all is for those listed only.
    val narrowed = filter.isNotEmpty() || opponent.isNotBlank()
    val scope = rememberCoroutineScope()
    val filterKeys = settings?.labelKeys.orEmpty().filterNot { Labels.isMine(it) || Labels.isQuizDerived(it) }
    val unit = com.boldblot.backgammonplyground.ui.components.LocalErrorUnit.current
    suspend fun reload() {
        errors = app.repository.blunders(sort, marked = marked)
        selection = selection.keepOnly(errors.orEmpty().map { it.entity.id })
    }
    LaunchedEffect(sort, refreshKey) { reload() }
    val s = settings ?: return com.boldblot.backgammonplyground.ui.positions.ListLoading(Modifier.fillMaxSize())
    val entries = remember(shown, s, unit) {
        shown?.map { b ->
            val d = b.decision
            // As in My positions: the player who decides at the bottom, with the dice.
            val sp = com.boldblot.backgammonplyground.core.StudyPosition.of(d, b.entity.matchLength, true)
            val cube = com.boldblot.backgammonplyground.ui.components.decisionCube(d)
            com.boldblot.backgammonplyground.ui.positions.PosEntry(
                b.entity.id, sp?.board ?: d.board,
                listOfNotNull((sp?.dice ?: d.dice)?.let { com.boldblot.backgammonplyground.ui.board.DiceView(if (sp != null) Player.HUMAN else d.player, it.highFirst) }),
                sp?.setup?.cube ?: cube.first, sp?.doubled ?: cube.second,
                (d.dice?.let { "$it  " } ?: "") + com.boldblot.backgammonplyground.ui.components.describeAction(d.kind, d.board, d.player, d.move),
                com.boldblot.backgammonplyground.ui.components.err(-b.entity.error / XgRules.errorFactor(b.entity.matchLength), unit), XgRules.severity(b.entity.error),
                com.boldblot.backgammonplyground.ui.positions.scoreText(b.entity.matchLength, d.score.toList().toIntArray(), d.crawford, cube.first.value),
                s.visible(b.labels).toList(), b.entity.playedAt,
                about = "vs " + com.boldblot.backgammonplyground.core.Opponent.displayName(b.entity.cpuLevel),
            )
        }
    }
    val spec = remember(errors, s, opponent) {
        ofOpponent?.takeIf { !errors.isNullOrEmpty() }?.let { all ->
            com.boldblot.backgammonplyground.ui.positions.FilterSpec(
                filterKeys, filter, quiz = false, count = { f -> all.count { f.isEmpty() || Labels.matches(it.labels, f) } }, total = all.size,
            ) { f -> scope.launch { app.settings.update { it.copy(blunderFilter = f) } } }
        }
    }
    androidx.compose.runtime.DisposableEffect(spec) {
        chrome.filter = spec
        onDispose { if (chrome.filter === spec) chrome.filter = null }
    }
    fun rows(ids: Set<Long>) = shown.orEmpty().filter { it.entity.id in ids }
    /** The errors picked go at once to the folder chosen beside the button; all of the list only after a question. */
    fun save(rows: List<SavedBlunder>, folder: Pair<Long, String>? = null) = saveErrors(app, rows, s.errorsSort == ErrorsSort.SPLIT, folder) {
        selection = com.boldblot.backgammonplyground.ui.components.RowSelection()
        scope.launch { reload(); onChanged() }
    }
    // Dragged to a folder of the tree: saved there.
    androidx.compose.runtime.SideEffect { chrome.saveTo = { ids, folder, name -> save(rows(ids), folder to name) } }
    fun delete(asked: Set<Long>) {
        val ids = rows(asked).mapTo(HashSet()) { it.entity.id }
        val only = rows(ids).singleOrNull()
        if (only == null) { if (ids.isNotEmpty()) discard = ids.toList() to false; return }
        scope.launch {
            app.repository.removeBlunder(only.entity.id)
            reload(); onChanged()
            com.boldblot.backgammonplyground.ui.positions.offerUndo(scope, snackbar, if (marked) "Position deleted." else "Error deleted.") {
                app.repository.restoreBlunder(only.entity); reload(); onChanged()
            }
        }
    }
    // Only what the filters show of the selection is acted on.
    val chosen = remember(selection, shown) { rows(selection.selected).mapTo(HashSet()) { it.entity.id } }
    val what = if (marked) "position" else "error"
    Box(Modifier.fillMaxSize()) {
        com.boldblot.backgammonplyground.ui.positions.PositionsList(
            shell, s, entries, filtered = narrowed, empty = if (marked) "No marked positions." else "No new errors.",
            kept = kept, onOpen = onOpen, onDelete = ::delete,
            menu = { ids, close ->
                val many = if (ids.size > 1) " (${ids.size})" else ""
                DropdownMenuItem(text = { Text("Open") }, onClick = { close(); onOpen(ids.first()) })
                DropdownMenuItem(text = { Text("Save to My positions$many") }, onClick = { close(); save(rows(ids)) })
                com.boldblot.backgammonplyground.ui.controls.MenuDivider()
                DropdownMenuItem(text = { Text("Delete$many") }, onClick = { close(); delete(ids) })
                DropdownMenuItem(text = { Text("Discard all…") }, onClick = {
                    close()
                    if (!narrowed && !marked) clear = ClearKind.BLUNDERS else discard = shown.orEmpty().map { it.entity.id } to true
                })
            },
            filter = spec,
            sort = {
                com.boldblot.backgammonplyground.ui.positions.SortChip(BlunderSort.entries, sort, { it.label }, chip = { it.short }, onSelect = { o ->
                    scope.launch { app.settings.update { it.copy(blunderSort = o) } }
                })
            },
            actions = {
                Text(
                    (if (marked) "New Marked" else "New errors") + (shown?.let { " (${it.size})" } ?: ""),
                    style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 6.dp),
                )
                OpponentField(opponent, { opponent = it }, Modifier.onFocusChanged { typingOpponent = it.hasFocus })
                com.boldblot.backgammonplyground.ui.controls.Button(
                    onClick = { if (chosen.isEmpty()) adding = shown else save(rows(chosen)) }, enabled = !shown.isNullOrEmpty(),
                ) { Text(if (chosen.isEmpty()) "Save all…" else "Save ${chosen.size}") }
                FolderChoice(s.errorsSort) { v -> scope.launch { app.settings.update { it.copy(errorsSort = v) } } }
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.Delete, "Delete", enabled = chosen.isNotEmpty()) { delete(chosen) }
                if (!shown.isNullOrEmpty()) com.boldblot.backgammonplyground.ui.positions.MoreButton { close ->
                    // What the list shows (with a filter on, only the errors that pass it).
                    DropdownMenuItem(text = { Text("Discard all…") }, onClick = {
                        close()
                        if (!narrowed && !marked) clear = ClearKind.BLUNDERS else discard = shown.map { it.entity.id } to true
                    })
                }
            },
            drag = chrome.drag, focusList = { !typingOpponent },
        ) { id, number ->
            val b = shown?.firstOrNull { it.entity.id == id } ?: return@PositionsList
            val d = b.decision
            val sp = com.boldblot.backgammonplyground.core.StudyPosition.of(d, b.entity.matchLength, true)
            if (sp == null) Text("This position cannot be shown here; open it.", Modifier.padding(16.dp))
            else com.boldblot.backgammonplyground.ui.positions.PositionPreview(
                s, number, sp, com.boldblot.backgammonplyground.core.PositionAnalysis(checker = d.checker, cube = d.cubeEval),
                com.boldblot.backgammonplyground.core.MyAnswer.played(d), null,
            ) { _ ->
                com.boldblot.backgammonplyground.ui.components.LabelTags(s.visible(b.labels))
                Text(
                    "${com.boldblot.backgammonplyground.core.Opponent.displayName(b.entity.cpuLevel)} · " +
                        com.boldblot.backgammonplyground.ui.positions.dateText(b.entity.playedAt),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        androidx.compose.material3.SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
    discard?.let { (ids, all) ->
        val n = ids.size
        AlertDialog(
            onDismissRequest = { discard = null },
            title = { Text("Delete $n $what${if (n == 1) "" else "s"}?") },
            text = {
                Text(
                    if (marked) "The ${if (all) "listed" else "selected"} positions are removed from New Marked. This cannot be undone."
                    else if (!all) "The selected errors are removed from New errors. This cannot be undone."
                    else "The errors the filter shows are removed from New errors; the others stay. This cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    discard = null
                    selection = com.boldblot.backgammonplyground.ui.components.RowSelection()
                    scope.launch {
                        app.repository.removeBlunders(ids)
                        reload()
                        onChanged()
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { discard = null }) { Text("Cancel") } },
        )
    }
    clear?.let { kind ->
        ClearDialog(kind, onDismiss = { clear = null }) { days ->
            clear = null
            scope.launch {
                kind.run(app, days)
                reload()
                onChanged()
            }
        }
    }
    adding?.let { add ->
        AddErrorsDialog(app, add, onDismiss = { adding = null }) {
            selection = com.boldblot.backgammonplyground.ui.components.RowSelection()
            scope.launch { reload(); onChanged() }
        }
    }
}

/** The opponent's name to filter a list by, with a cross that empties it. */
@Composable
internal fun OpponentField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    com.boldblot.backgammonplyground.ui.controls.OutlinedTextField(
        value, onChange, modifier.width(180.dp).padding(horizontal = 4.dp), singleLine = true, placeholder = { Text("Opponent") },
        trailingIcon = if (value.isEmpty()) null else ({
            androidx.compose.material3.Icon(Icons.Default.Close, "Clear the opponent filter", Modifier.clickable { onChange("") }.padding(4.dp).size(16.dp))
        }),
    )
}

/** Settings → Deep dive. */
@Composable
private fun LearningSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    var table by remember { mutableStateOf(false) }
    Toggle(Prefs.learningButton, s.learningButton) { v -> update { it.copy(learningButton = v) } }
    Chips(Prefs.tempDepth, listOf(1, 2, 3), s.tempDepth, { "$it-ply" }) { v -> update { it.copy(tempDepth = v) } }
    Chips(Prefs.tempJoker, listOf(0.2f, 0.3f, 0.4f), s.tempJoker, { "%.3f".format(java.util.Locale.US, it) }) { v -> update { it.copy(tempJoker = v) } }
    Text("Temperature map colours", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
    com.boldblot.backgammonplyground.ui.learning.HeatLegend(s, Modifier.padding(vertical = 4.dp))
    Chips(Prefs.tempSteps, listOf(1, 2, 3), s.tempSteps, { "$it" }) { v -> update { it.copy(tempSteps = v) } }
    val three = { v: Float -> "%.2f".format(java.util.Locale.US, v) }
    if (s.tempSteps >= 2) Chips(Prefs.tempPale, listOf(0.05f, 0.1f, 0.15f), s.tempPale, three) { v -> update { it.copy(tempPale = v) } }
    if (s.tempSteps >= 3) Chips(Prefs.tempDark, listOf(0.5f, 0.6f, 0.8f), s.tempDark, three) { v -> update { it.copy(tempDark = v) } }
    Chips(
        Prefs.tempPalette, com.boldblot.backgammonplyground.ui.learning.HeatPalette.entries.toList(), com.boldblot.backgammonplyground.ui.learning.HeatPalette.of(s), { it.label },
    ) { v -> update { it.copy(tempPalette = v.ordinal) } }
    Toggle(Prefs.tempNumbers, s.tempNumbers) { v -> update { it.copy(tempNumbers = v) } }
    Chips(Prefs.practiceAllRolls, listOf(false, true), s.practiceAllRolls, { if (it) "Every roll" else "Jokers and anti-jokers" }) { v -> update { it.copy(practiceAllRolls = v) } }
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    Anchor(Prefs.metTable) {
        TextButton(onClick = { shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(null, false) }) { Text(Prefs.metTable.name) }
    }
}

@Composable
private fun DeepDiveSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    Toggle(Prefs.deepDiveAutoBest, s.deepDiveAutoBest) { v -> update { it.copy(deepDiveAutoBest = v) } }
    Chips(Prefs.deepDiveInitial, listOf(0, 1, 2, 3), s.deepDiveInitial, { listOf("Off", "1-ply", "2-ply", "3-ply fast")[it] }) { n -> update { it.copy(deepDiveInitial = n) } }
    Anchor(Prefs.deepDiveClose) {
        Text("${Prefs.deepDiveClose.name}: within ${"%.3f".format(java.util.Locale.US, s.deepDiveClose)}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        Slider(value = s.deepDiveClose, valueRange = 0.005f..0.1f, steps = 18, onValueChange = { v -> update { it.copy(deepDiveClose = (Math.round(v * 200) / 200f).coerceIn(0.005f, 0.1f)) } })
        HelpText(Prefs.deepDiveClose.help, Prefs.deepDiveClose.more)
    }
    com.boldblot.backgammonplyground.ui.deepdive.DiveColourSettings(s, update)
}

/** The Preferences dialog: the search and the pages on the left, the page chosen on the right. */
@Composable
fun PreferencesContent(app: PlyGroundApp, shell: com.boldblot.backgammonplyground.ui.shell.ShellState) {
    val settings by app.settings.settings.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    var clearData by remember { mutableStateOf(false) }
    var restoring by remember { mutableStateOf<SettingsGroup?>(null) }
    var query by remember { mutableStateOf("") }
    var cursor by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var target by remember { mutableStateOf<PrefTarget?>(null) }
    val present = remember { mutableSetOf<Pref>() }
    val shown = remember(target) { PrefShown(target, present) }
    val root = remember { androidx.compose.ui.focus.FocusRequester() }
    val searchFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    fun update(f: (Settings) -> Settings) = scope.launch { app.settings.update(f) }
    val s = settings ?: return
    val group = shell.preferencesGroup
    val found = searchPrefs(query)
    fun go(p: Pref) {
        shell.preferencesGroup = p.page
        target = PrefTarget(p)
    }
    LaunchedEffect(shell.preference) { shell.preference?.let { shell.preference = null; go(it) } }
    // So that Ctrl+F works before anything is clicked.
    LaunchedEffect(Unit) { runCatching { root.requestFocus() } }
    Row(
        Modifier.fillMaxSize().onPreviewKeyEvent { e ->
            val find = e.type == KeyEventType.KeyDown && e.isCtrlPressed && e.key == Key.F
            if (find) searchFocus.requestFocus()
            find
        }.focusRequester(root).focusable(),
    ) {
        Column(Modifier.width(250.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it; cursor = 0 }, singleLine = true,
                placeholder = { Text("Search (Ctrl+F)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp).focusRequester(searchFocus).onPreviewKeyEvent { e ->
                    val down = e.type == KeyEventType.KeyDown
                    when (e.key) {
                        Key.Enter, Key.NumPadEnter -> { if (down) found.getOrNull(cursor)?.let(::go); true }
                        Key.DirectionDown -> { if (down) cursor = (cursor + 1).coerceAtMost((found.size - 1).coerceAtLeast(0)); true }
                        Key.DirectionUp -> { if (down) cursor = (cursor - 1).coerceAtLeast(0); true }
                        // Esc empties the search first; with it empty it closes the dialog.
                        Key.Escape -> if (query.isEmpty()) false else { if (down) query = ""; true }
                        else -> false
                    }
                },
            )
            Column(Modifier.weight(1f).desktopVerticalScroll().padding(bottom = 6.dp)) {
                if (query.isBlank()) SettingsGroup.entries.forEach { g ->
                    Text(
                        g.title, style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.fillMaxWidth()
                            .background(if (g == group) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                            .clickable { shell.preferencesGroup = g; target = null }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                } else {
                    if (found.isEmpty()) Text("No setting found.", Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    found.forEachIndexed { i, p ->
                        Column(
                            Modifier.fillMaxWidth()
                                .background(if (i == cursor) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                                .clickable { cursor = i; go(p) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(p.name, style = MaterialTheme.typography.bodyMedium)
                            Text(p.page.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        androidx.compose.material3.VerticalDivider()
        androidx.compose.runtime.key(group) {
            Column(Modifier.weight(1f).fillMaxHeight().desktopVerticalScroll().padding(16.dp)) {
                Text(group.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
                val onSpeedTest = { shell.speedTestOpen = true }
                androidx.compose.runtime.CompositionLocalProvider(LocalPrefShown provides shown) {
                    when (group) {
                        SettingsGroup.TRAINING -> TrainingSettings(s, ::update)
                        SettingsGroup.ANALYSIS -> AnalysisSettings(app, s, ::update, onSpeedTest)
                        SettingsGroup.ENGINE -> EngineSettings(s, ::update)
                        SettingsGroup.PLAY -> PlaySettings(s, ::update)
                        SettingsGroup.DISPLAY -> DisplaySettings(s, ::update)
                        SettingsGroup.QUIZ -> QuizSettings(app, s, ::update)
                        SettingsGroup.FSRS_QUIZ -> FsrsQuizSettings(s, ::update)
                        SettingsGroup.POSITIONS -> PositionsSettings(app, s, ::update)
                        SettingsGroup.DEEP_DIVE -> DeepDiveSettings(s, ::update)
                        SettingsGroup.LEARNING -> LearningSettings(s, ::update)
                        SettingsGroup.DATA -> DataSettings(app, s, ::update) { clearData = true }
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                OutlinedButton(onClick = { restoring = group }) { Text("Restore defaults") }
            }
        }
    }
    if (clearData) ClearDataDialog(app) { clearData = false }
    restoring?.let { page ->
        AlertDialog(
            onDismissRequest = { restoring = null },
            title = { Text("Restore the defaults of ${page.title}?") },
            text = {
                Text(
                    "The settings on the ${page.title} page go back to what a new installation has. Other pages stay as they are, and so do " +
                        "your name, matches, positions, labels, boards, limits on how much is kept, files, folders and the sync with your phone.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    restoring = null
                    AppLog.i("Preferences: defaults restored on ${page.name}")
                    update { restoreDefaults(page, it) }
                    if (page == SettingsGroup.DISPLAY) {
                        val d = com.boldblot.backgammonplyground.ViewPrefs.Saved()
                        if (shell.toolbarIcons != d.toolbarIcons || shell.toolbarNames != d.toolbarNames) shell.toolbarLook(d.toolbarIcons, d.toolbarNames)
                    }
                }) { Text("Restore defaults") }
            },
            dismissButton = { TextButton(onClick = { restoring = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Note(text: String) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun TrainingSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    Anchor(Prefs.trainingMode) {
        Header("Training mode")
        TrainingMode.entries.forEach { t ->
            LevelRow(t.label, t.description, s.trainingMode == t) { update { it.copy(trainingMode = t) } }
        }
    }
    val during = s.trainingMode != TrainingMode.AFTER_GAME
    Anchor(Prefs.feedback) {
        Header(Prefs.feedback.name)
        FeedbackLevel.entries.forEach { f -> Radio(f.label, s.feedback == f, enabled = during) { update { it.copy(feedback = f) } } }
        HelpText(Prefs.feedback.help, Prefs.feedback.more)
    }
    if (during && s.feedback == FeedbackLevel.CUSTOM) {
        val mEq = Math.round(s.feedbackCustomError * 1000)
        Text("Minimum error: $mEq mEq", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        Slider(
            value = s.feedbackCustomError,
            valueRange = 0.005f..0.300f,
            steps = 58,
            onValueChange = { v ->
                val snapped = (Math.round(v * 200) / 200f).coerceIn(0.005f, 0.300f)
                update { it.copy(feedbackCustomError = snapped) }
            },
            onValueChangeFinished = { AppLog.i("Training: custom feedback threshold = ${Math.round(s.feedbackCustomError * 1000)} mEq") },
        )
        Text(
            "Inaccuracy > 0 · Error ≥ ${(XgRules.ERROR_THRESHOLD * 1000).toInt()} mEq · Blunder ≥ ${(XgRules.BLUNDER_THRESHOLD * 1000).toInt()} mEq",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (s.trainingMode == TrainingMode.IMMEDIATE) {
        Toggle(Prefs.pauseOnMistake, s.pauseOnMistake) { v -> update { it.copy(pauseOnMistake = v) } }
        Chips(Prefs.intuitionDepth, IntuitionDepth.entries, s.intuitionDepth, { it.label }) { v -> update { it.copy(intuitionDepth = v) } }
    }
    if (during && !s.quietPlay && Depth.of(s.playCubeCode).plies >= 3) {
        Chips(Prefs.quickCubeCheck, QuickCubeCheck.entries, s.quickCubeCheck, { it.label }) { v -> update { it.copy(quickCubeCheck = v) } }
    }
    if (during) {
        Toggle(Prefs.bestMoveArrows, s.bestMoveArrows) { v -> update { it.copy(bestMoveArrows = v) } }
    }
    if (!during) Note("After the match, the review lists your errors and blunders.")
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Anchor(Prefs.analysisTiming) {
        Header(Prefs.analysisTiming.name)
        if (s.quietPlay) {
            AnalysisTiming.entries.forEach { t ->
                LevelRow(t.label, t.description, s.analysisTiming == t) { update { it.copy(analysisTiming = t) } }
            }
        }
        HelpText(
            if (s.quietPlay) "Applies while nothing is shown during play." else "Your decisions are analyzed as you play, to show your mistakes.",
            Prefs.analysisTiming.more,
        )
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Header("After each game")
    Toggle(Prefs.gameSummary, s.gameSummary) { v -> update { it.copy(gameSummary = v) } }
}

/** A value with − and + buttons, for the FSRS Quiz page. */
@Composable
private fun SrsStepper(label: String, value: String, enabled: Boolean = true, canLess: Boolean, canMore: Boolean, onLess: () -> Unit, onMore: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(onClick = onLess, enabled = enabled && canLess) { Icon(Icons.Default.Remove, "Less") }
        Text(value, style = MaterialTheme.typography.titleMedium, color = if (enabled) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant)
        IconButton(onClick = onMore, enabled = enabled && canMore) { Icon(Icons.Default.Add, "More") }
    }
}

/**
 * The Easy | Good | Hard time bar of Settings → FSRS Quiz (0.11.4): two thumbs on one scale, 1 s up to [Settings.srsTimeScaleSec] (a ± row sets
 * that maximum). The values are saved when a thumb is let go.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SrsTimeBar(s: Settings, enabled: Boolean, update: (f: (Settings) -> Settings) -> Unit) {
    val scale = s.srsTimeScaleSec
    var easy by remember(s.srsEasyUnderSec, scale) { mutableIntStateOf(s.srsEasyUnderSec) }
    var hard by remember(s.srsHardOverSec, scale) { mutableIntStateOf(s.srsHardOverSec) }
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    SrsStepper(
        "Bar goes up to", "$scale s", enabled, scale > SRS_SCALE_MIN, scale < SRS_SCALE_MAX,
        { setScale(s, scale - SRS_SCALE_STEP, update) },
        { setScale(s, scale + SRS_SCALE_STEP, update) },
    )
    Text(
        "Right in under $easy s: Easy  ·  $easy–$hard s: Good  ·  over $hard s: Hard", Modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.bodyMedium, color = if (enabled) Color.Unspecified else dim,
    )
    RangeSlider(
        value = easy.toFloat()..hard.toFloat(),
        onValueChange = { r ->
            var e = Math.round(r.start); var h = Math.round(r.endInclusive)
            if (h <= e) { if (e != easy) e = h - 1 else h = e + 1 }
            if (e < SRS_TIME_MIN) { e = SRS_TIME_MIN; h = e + 1 }
            if (h > scale) { h = scale; e = h - 1 }
            easy = e; hard = h
        },
        onValueChangeFinished = {
            val (e, h, sc) = fitSrsTimes(easy, hard, scale)
            if (e != s.srsEasyUnderSec || h != s.srsHardOverSec) {
                AppLog.i("FSRS time bar: Easy under ${s.srsEasyUnderSec} s -> $e s, Hard over ${s.srsHardOverSec} s -> $h s (bar to $sc s)")
                update { it.copy(srsEasyUnderSec = e, srsHardOverSec = h, srsTimeScaleSec = sc) }
            }
        },
        valueRange = SRS_TIME_MIN.toFloat()..scale.toFloat(), steps = scale - SRS_TIME_MIN - 1, enabled = enabled,
    )
    // The three bands under the bar, sized like the bar (the thumbs sit 10 dp in from each end).
    val span = (scale - SRS_TIME_MIN).toFloat()
    val bands = listOf(
        Triple("Easy", (easy - SRS_TIME_MIN) / span, MaterialTheme.colorScheme.tertiaryContainer),
        Triple("Good", (hard - easy) / span, MaterialTheme.colorScheme.secondaryContainer),
        Triple("Hard", (scale - hard) / span, MaterialTheme.colorScheme.errorContainer),
    )
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        bands.forEach { (name, share, colour) ->
            if (share > 0f) Box(
                Modifier.weight(share).height(24.dp).background(if (enabled) colour else colour.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) { if (share >= 0.12f) Text(name, style = MaterialTheme.typography.labelSmall, color = if (enabled) Color.Unspecified else dim, maxLines = 1) }
        }
    }
}

/** Sets the bar's maximum (a lower one cuts Hard, and Easy with it, to fit). */
private fun setScale(s: Settings, scale: Int, update: (f: (Settings) -> Settings) -> Unit) {
    val (e, h, sc) = fitSrsTimes(s.srsEasyUnderSec, s.srsHardOverSec, scale.coerceIn(SRS_SCALE_MIN, SRS_SCALE_MAX), raiseScale = false)
    AppLog.i("FSRS time bar: bar to ${s.srsTimeScaleSec} s -> $sc s, Easy $e s, Hard $h s")
    update { it.copy(srsEasyUnderSec = e, srsHardOverSec = h, srsTimeScaleSec = sc) }
}

/**
 * Settings → FSRS Quiz (0.11.0): the Due order of the quiz, how often positions come back, and how an answer is graded.
 * The grade is worked out when the answer is given and kept with it, so a change here affects only the answers to come.
 */
@Composable
private fun FsrsQuizSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    val on = s.srsEnabled
    Toggle(Prefs.srsEnabled, on) { v -> update { it.copy(srsEnabled = v) } }
    Header("How often positions come back")
    Chips(
        Prefs.srsPreset, com.boldblot.backgammonplyground.data.ReviewIntensity.entries,
        com.boldblot.backgammonplyground.data.ReviewIntensity.entries.firstOrNull { it.percent == s.srsRetentionPct }, { it?.label ?: "" }, enabled = on,
    ) { v -> update { it.copy(srsRetentionPct = v?.percent ?: it.srsRetentionPct) } }
    Anchor(Prefs.srsRetention) {
        SrsStepper(
            Prefs.srsRetention.name, "${s.srsRetentionPct}%", on,
            s.srsRetentionPct > SRS_RETENTION_MIN, s.srsRetentionPct < SRS_RETENTION_MAX,
            { update { it.copy(srsRetentionPct = (it.srsRetentionPct - 1).coerceAtLeast(SRS_RETENTION_MIN)) } },
            { update { it.copy(srsRetentionPct = (it.srsRetentionPct + 1).coerceAtMost(SRS_RETENTION_MAX)) } },
        )
        HelpText(Prefs.srsRetention.help, Prefs.srsRetention.more)
    }
    Chips(Prefs.srsNewPerDay, listOf(5, 10, 20, 0), s.srsNewPerDay, { if (it == 0) "No limit" else it.toString() }, enabled = on) { v -> update { it.copy(srsNewPerDay = v) } }
    Header("Quick quiz")
    Toggle(Prefs.srsAlignQuick, s.srsAlignQuick, enabled = on) { v -> update { it.copy(srsAlignQuick = v) } }
    Chips(
        Prefs.srsQuickLimit, com.boldblot.backgammonplyground.ui.positions.QuizSpec.SIZES, s.srsQuickLimit,
        { com.boldblot.backgammonplyground.ui.positions.QuizSpec.sizeLabel(it) }, enabled = on && s.srsAlignQuick,
    ) { v ->
        AppLog.i("Setting: positions per quick quiz = ${com.boldblot.backgammonplyground.ui.positions.QuizSpec.sizeLabel(v)}")
        update { it.copy(srsQuickLimit = v) }
    }
    Toggle(Prefs.srsQuickColours, s.srsQuickColours, enabled = on && s.srsAlignQuick) { v -> update { it.copy(srsQuickColours = v, srsQuickCount = false) } }
    Header("Score")
    Toggle(Prefs.srsCountRepeats, s.srsCountRepeats) { v ->
        AppLog.i("Setting: count repeats in the quiz score = $v")
        update { it.copy(srsCountRepeats = v) }
    }
    Anchor(Prefs.grading) {
        Header(Prefs.grading.name)
        HelpText(Prefs.grading.help, Prefs.grading.more)
    }
    Toggle(Prefs.srsUseTime, s.srsUseTime, enabled = on) { v -> update { it.copy(srsUseTime = v) } }
    val timed = on && s.srsUseTime
    Anchor(Prefs.srsTimeBar) {
        SrsTimeBar(s, timed, update)
        HelpText(Prefs.srsTimeBar.help, Prefs.srsTimeBar.more)
    }
    Chips(
        Prefs.srsNeutralGrade, listOf(com.boldblot.backgammonplyground.core.Fsrs.Rating.AGAIN, com.boldblot.backgammonplyground.core.Fsrs.Rating.HARD, com.boldblot.backgammonplyground.core.Fsrs.Rating.GOOD),
        s.srsNeutralGrade, { it.label }, enabled = on,
    ) { v -> update { it.copy(srsNeutralGrade = v) } }
    Header("Mastered")
    Chips(Prefs.srsMasteredDays, listOf(60, 90, 120, 180), s.srsMasteredDays, { "$it days" }, enabled = on) { v -> update { it.copy(srsMasteredDays = v) } }
    Header("Recurring trouble")
    Chips(Prefs.srsLeechLapses, listOf(3, 4, 5, 6, 0), s.srsLeechLapses, { if (it == 0) "Off" else "$it times" }, enabled = on) { v -> update { it.copy(srsLeechLapses = v) } }
    Header("Board")
    Toggle(Prefs.srsFlip, s.srsFlip, enabled = on) { v -> update { it.copy(srsFlip = v) } }
}

/** Settings → Quiz: what counts as a right answer, the cube questions, repeating missed positions, Learned. */
@Composable
private fun QuizSettings(app: PlyGroundApp, s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    val scope = rememberCoroutineScope()
    val unit = LocalErrorUnit.current
    val custom = s.trainingPlan == com.boldblot.backgammonplyground.data.TrainingPlan.CUSTOM
    Header("Right answers")
    if (!custom) Anchor(Prefs.quizCorrect) {
        HelpText(
            "The level for a right answer follows the training plan.",
            "The level for a right answer follows the training plan (Preferences → My positions → New errors). Choose Custom there to set it here.",
        )
    }
    if (custom) {
        Chips(Prefs.quizCorrect, QuizCorrect.entries, s.quizCorrect, { it.label }) { v -> update { it.copy(quizCorrect = v) } }
        when (s.quizCorrect) {
            QuizCorrect.NOT_ERROR -> Note("Anything within ${errWithUnit(XgRules.ERROR_THRESHOLD.toDouble(), unit)} of the best play.")
            QuizCorrect.BEST_ONLY -> Note("Only the best play.")
            QuizCorrect.FIXED -> QuizFixedLevel(s.quizFixedError, "An answer costing up to this much is right.", unit) { v -> update { it.copy(quizFixedError = v) } }
            QuizCorrect.ADAPTIVE -> QuizAdaptiveLevel(app, s.quizAdaptiveRatio, "right", unit) { v -> update { it.copy(quizAdaptiveRatio = v) } }
        }
    }
    // The neutral level stays free under a training plan: the plan sets the right level only.
    Chips(Prefs.quizNeutral, QuizNeutral.entries, s.quizNeutral, { it.label }) { v -> update { it.copy(quizNeutral = v) } }
    when (s.quizNeutral) {
        QuizNeutral.NOT_ERROR -> Note("Not right, but within ${errWithUnit(XgRules.ERROR_THRESHOLD.toDouble(), unit)} of the best play.")
        QuizNeutral.NOT_BLUNDER -> Note("Not right, but within ${errWithUnit(XgRules.BLUNDER_THRESHOLD.toDouble(), unit)} of the best play: only a blunder is missed.")
        QuizNeutral.FIXED -> QuizFixedLevel(s.quizNeutralFixedError, "An answer that is not right and costs up to this much is neutral.", unit) { v -> update { it.copy(quizNeutralFixedError = v) } }
        QuizNeutral.ADAPTIVE -> QuizAdaptiveLevel(app, s.quizNeutralAdaptiveRatio, "neutral", unit) { v -> update { it.copy(quizNeutralAdaptiveRatio = v) } }
    }
    Chips(Prefs.quizMyCube, com.boldblot.backgammonplyground.data.QuizMyCube.entries, s.quizMyCube, { it.label }) { v -> update { it.copy(quizMyCube = v) } }
    Chips(Prefs.quizTheirCube, com.boldblot.backgammonplyground.data.QuizTheirCube.entries, s.quizTheirCube, { it.label }) { v -> update { it.copy(quizTheirCube = v) } }
    Note(
        when (s.quizTheirCube) {
            com.boldblot.backgammonplyground.data.QuizTheirCube.TAKE_PASS -> "Take or pass (or beaver)."
            com.boldblot.backgammonplyground.data.QuizTheirCube.THEN_DOUBLE -> "After take or pass you also judge the double; both parts must be right."
            com.boldblot.backgammonplyground.data.QuizTheirCube.FLIP -> "The board turns and you give the doubler's full decision."
        },
    )
    Toggle(Prefs.quizLabels, s.quizLabels) { v -> update { it.copy(quizLabels = v) } }
    Toggle(Prefs.quizRepeat, s.quizRepeat) { v -> update { it.copy(quizRepeat = v) } }
    Toggle(Prefs.quizAutoDelete, s.quizAutoDelete) { v -> update { it.copy(quizAutoDelete = v) } }
    // A lower threshold: offer to go through the positions now (otherwise each is checked at its next answer).
    var lowerTo by remember { mutableStateOf<Int?>(null) }
    Chips(Prefs.quizDeleteAt, listOf(2, 3, 4, 5, 10), s.quizDeleteAt, { "+$it" }, enabled = s.quizAutoDelete && !s.srsEnabled) { v ->
        if (v < s.quizDeleteAt) lowerTo = v
        update { it.copy(quizDeleteAt = v) }
    }
    lowerTo?.let { v ->
        val waiting by produceState<Int?>(null, v) { value = app.positions.atBalance(v).size }
        AlertDialog(
            onDismissRequest = { lowerTo = null },
            title = { Text("Go through My positions now?") },
            text = {
                Text(
                    (waiting?.let { n -> if (n == 0) "No position is at +$v or more yet. " else "$n position${if (n == 1) " is" else "s are"} at +$v or more. " } ?: "") +
                        (if (s.quizLearned) "Move them to Learned now? " else "Learned is off, so they would be deleted from My positions. Delete them now? ") +
                        "If not, each one is checked after the next time you answer it.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    lowerTo = null
                    scope.launch { app.positions.settleAtBalance(v, s.quizLearned, s.learnedKeep) }
                }, enabled = (waiting ?: 0) > 0) { Text(if (s.quizLearned) "Move to Learned" else "Delete them") }
            },
            dismissButton = { TextButton(onClick = { lowerTo = null }) { Text("Not now") } },
        )
    }
    HelpText(
        when {
            s.srsEnabled && s.quizAutoDelete -> "A mastered position " + (if (s.quizLearned) "moves to Learned." else "is deleted from My positions.")
            !s.quizAutoDelete -> "Off: positions stay in My positions however often you answer them right."
            s.quizLearned -> "At +${s.quizDeleteAt} a position moves to Learned."
            else -> "At +${s.quizDeleteAt} a position is deleted from My positions and all its folders."
        },
        when {
            s.srsEnabled && s.quizAutoDelete -> "FSRS Quiz decides: a position " + (if (s.quizLearned) "moves to Learned" else "is deleted from My positions") +
                " when it is mastered (Settings → FSRS Quiz), not by its balance."
            s.quizAutoDelete && s.quizLearned -> "A position whose balance reaches +${s.quizDeleteAt} after a right answer moves to Learned (My positions → Learned): " +
                "out of the quiz and the folders, until you put it back."
            s.quizAutoDelete -> "A position whose balance reaches +${s.quizDeleteAt} after a right answer is deleted from My positions and all its folders."
            else -> null
        },
    )
    Toggle(Prefs.quizLearned, s.quizLearned, enabled = s.quizAutoDelete) { v -> update { it.copy(quizLearned = v) } }
    Chips(Prefs.learnedKeep, listOf(20, 50, 100, 200, 500), s.learnedKeep, { it.toString() }, enabled = s.quizAutoDelete && s.quizLearned) { v ->
        update { it.copy(learnedKeep = v) }
        scope.launch { app.positions.trimLearned(v) }
    }
    HelpText(
        if (s.quizLearned) "Learned keeps the newest ${s.learnedKeep}; older ones are deleted." else "Off: learned positions are deleted at once.",
        "Learned is a bin for the positions the quiz has taught you: you can still put them back. It keeps the newest ${s.learnedKeep}; " +
            "older ones are deleted. Off: learned positions are deleted at once.",
    )
    Header("Analysis in the quiz")
    Toggle(Prefs.quizReanalyze, s.quizReanalyze) { v -> update { it.copy(quizReanalyze = v) } }
    Toggle(Prefs.quizOwnDepths, s.quizOwnDepths) { v -> update { it.copy(quizOwnDepths = v) } }
    if (s.quizOwnDepths) {
        Text("Unlimited games", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
        Text("Checker play depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CheckerDepthPicker(s.quizCheckerDepth(false), false) { d -> update { it.copy(quizChecker = d.code) } }
        Text("Cube decision depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CubeDepthPicker(s.quizCubeDepth(false), false) { d -> update { it.copy(quizCube = d.code) } }
        Text("Match play", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
        val games = s.analysisEngine == EngineKind.PURETD
        Text("Checker play depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CheckerDepthPicker(s.quizCheckerDepth(true), games) { d -> update { it.copy(quizMatchChecker = d.code) } }
        Text("Cube decision depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CubeDepthPicker(s.quizCubeDepth(true), games) { d -> update { it.copy(quizMatchCube = d.code) } }
        if (games) Note(GAME_SEARCH_NOTE)
    }
    Toggle(Prefs.quizKeepForeign, s.quizKeepForeign, enabled = s.quizReanalyze) { v -> update { it.copy(quizKeepForeign = v) } }
    Chips(Prefs.quizLookAhead, listOf(0, 1, 2, 3, 5, 10), s.quizLookAhead, { if (it == 0) "Off" else "$it" }) { v ->
        com.boldblot.backgammonplyground.AppLog.i("Setting: quiz look-ahead = $v cards")
        update { it.copy(quizLookAhead = v) }
    }
    if (s.quizLookAhead > 0) {
        Toggle(Prefs.quizAnswerFirst, s.quizAnswerFirst) { v ->
            com.boldblot.backgammonplyground.AppLog.i("Setting: quiz answer goes first = $v")
            update { it.copy(quizAnswerFirst = v) }
        }
    }
    Anchor(Prefs.quickQuiz) {
        Header(Prefs.quickQuiz.name)
        HelpText(Prefs.quickQuiz.help, Prefs.quickQuiz.more)
    }
}

/** Preferences → My positions: New errors (with the training plan), the labels (automatic ones on or off, the player's own) and the autofilters. */
@Composable
private fun PositionsSettings(app: PlyGroundApp, s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    val scope = rememberCoroutineScope()
    val unit = LocalErrorUnit.current
    val custom = s.trainingPlan == com.boldblot.backgammonplyground.data.TrainingPlan.CUSTOM
    Anchor(Prefs.positionsMax) {
        Header("Limit")
        val presets = listOf(500, 1000, 2000, 5000, 10000, 0)
        var customLimitDialog by remember { mutableStateOf(false) }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(presets) { v ->
                FilterChip(
                    selected = s.positionsMax == v,
                    onClick = {
                        com.boldblot.backgammonplyground.AppLog.i("Setting: My positions limit = $v")
                        update { it.copy(positionsMax = v) }
                    },
                    label = { Text(if (v == 0) "Unlimited" else v.toString()) },
                )
            }
            item {
                FilterChip(
                    selected = s.positionsMax !in presets,
                    onClick = { customLimitDialog = true },
                    label = { Text(if (s.positionsMax !in presets) "Custom (${s.positionsMax})…" else "Custom…") },
                )
            }
    }
    if (customLimitDialog) {
        var text by remember { mutableStateOf(if (s.positionsMax >= 100) s.positionsMax.toString() else "1000") }
        val parsed = text.toIntOrNull()
        val valid = parsed != null && parsed >= 100
        AlertDialog(
            onDismissRequest = { customLimitDialog = false },
            title = { Text("Custom positions limit") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit).take(7) },
                    label = { Text("Maximum positions (at least 100)") },
                    isError = !valid,
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = valid,
                    onClick = {
                        customLimitDialog = false
                        val v = parsed!!
                        AppLog.i("Setting: My positions custom limit = $v")
                        update { it.copy(positionsMax = v) }
                    },
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { customLimitDialog = false }) { Text("Cancel") } },
        )
    }
    HelpText(Prefs.positionsMax.help, Prefs.positionsMax.more)
    }
    Header("New errors")
    Chips(Prefs.trainingPlan, com.boldblot.backgammonplyground.data.TrainingPlan.entries, s.trainingPlan, { it.label }) { v -> update { it.withPlan(v) } }
    HelpText(
        if (s.trainingPlan.level != null) "The plan sets the level for New errors and the quiz." else "Set the level for New errors and the quiz separately, below.",
        s.trainingPlan.level?.let { level ->
            val l = errWithUnit(level.toDouble(), unit)
            "Mistakes of at least $l are kept for My positions, and a quiz answer costing up to $l counts as right."
        },
    )
    // A plan fixes the level: only the methods that use it as it is.
    val methods = if (custom) ErrorsMode.entries else listOf(ErrorsMode.MANUAL, ErrorsMode.AUTOMATIC)
    Chips(Prefs.errorsMode, methods, s.errorsMode, { it.label }) { v -> update { it.copy(errorsMode = v) } }
    // The minimum, in the error unit of Preferences → Display: up to 0.5, only enormous blunders.
    if (custom) Anchor(Prefs.errorMin) {
        Text(
            "Minimum error: ${errWithUnit(s.errorMin.toDouble(), unit)}" + when {
                s.errorMin <= XgRules.ERROR_THRESHOLD + 0.0001f -> " (every error)"
                s.errorMin <= XgRules.BLUNDER_THRESHOLD + 0.0001f && s.errorMin >= XgRules.BLUNDER_THRESHOLD - 0.0001f -> " (blunders)"
                else -> ""
            },
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp),
        )
        Slider(
            value = s.errorMin, valueRange = NewErrors.MIN_ERROR..NewErrors.MAX_ERROR, steps = 95,
            onValueChange = { v -> update { it.copy(errorMin = (Math.round(v * 200) / 200f).coerceIn(NewErrors.MIN_ERROR, NewErrors.MAX_ERROR)) } },
        )
    }
    when (s.errorsMode) {
        ErrorsMode.MANUAL -> HelpText(
            "Manual: errors wait in New errors until you add them.",
            "Manual: errors of at least the minimum go to New errors (the button next to Quiz). Go through them there " +
                "and add the ones you keep to My positions.",
        )
        ErrorsMode.AUTOMATIC -> Note("Errors of at least the minimum go straight to My positions, sorted as set below.")
        ErrorsMode.ADAPTIVE -> {
            val average by produceState<Float?>(null, s.errorsMode, s.averageBasis) { value = libraryAverageError(app) }
            Anchor(Prefs.adaptiveRatio) {
                Text(
                    "${Prefs.adaptiveRatio.name}: ${Math.round(s.adaptiveRatio * 100)}%",
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp),
                )
            }
            Slider(
                value = s.adaptiveRatio, valueRange = 0.5f..1.5f, steps = 19,
                onValueChange = { v -> update { it.copy(adaptiveRatio = Math.round(v * 20) / 20f) } },
            )
            val now = NewErrors.adaptiveThreshold(s.errorMin, s.adaptiveRatio, average)
            HelpText(
                "Experimental; bar now: ${errWithUnit(now.toDouble(), unit)}.",
                "Experimental. An error goes straight to My positions when it costs more than ${Math.round(s.adaptiveRatio * 100)}% " +
                    "of the average error in My positions, and at least the minimum. As the library fills with bigger " +
                    "errors, the bar rises. Library average now: " +
                    (average?.let { errWithUnit(it.toDouble(), unit) } ?: "no errors yet") + " · bar now: ${errWithUnit(now.toDouble(), unit)}.",
            )
        }
        ErrorsMode.TOP_X -> {
            Chips(Prefs.topX, listOf(1, 2, 3, 5, 10), s.topX, { "$it" }) { v -> update { it.copy(topX = v) } }
            HelpText(
                "Each match's ${s.topX} biggest errors go to My positions.",
                "At the end of each match (an unlimited session: when you end it) its ${s.topX} biggest errors of at least the " +
                    "minimum go to My positions, checker and cube together.",
            )
        }
    }
    Toggle(Prefs.fileMarked, s.fileMarked) { v -> update { it.copy(fileMarked = v) } }
    HelpText(
        if (s.fileMarked) "A position you mark while playing is filed like any other once analyzed." else "Positions you mark while playing wait in New Marked until you add them.",
        if (s.fileMarked) "A position you mark while playing goes through the automatic filing too once it is analyzed (your " +
            "automatic folders and the method above); one that is filed leaves New Marked, keeping its Marked label." else null,
    )
    if (s.errorsMode != ErrorsMode.MANUAL) {
        Chips(Prefs.errorsSort, ErrorsSort.entries, s.errorsSort, { it.label }) { v -> update { it.copy(errorsSort = v) } }
        Chips(Prefs.excludedKeep, listOf(20, 50, 100, 200), s.excludedKeep, { "$it" }) { v -> update { it.copy(excludedKeep = v) } }
    }
    Note("Your autofilters (below) take the errors they match in both cases.")
    Chips(Prefs.averageBasis, com.boldblot.backgammonplyground.core.AverageBasis.entries, s.averageBasis, { it.label }) { v -> update { it.copy(averageBasis = v) } }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Anchor(Prefs.autoLabels) {
        Header(Prefs.autoLabels.name)
        HelpText(Prefs.autoLabels.help, Prefs.autoLabels.more)
    }
    AutoLabel.entries.groupBy { it.group }.forEach { (group, labels) ->
        Text(group.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
        labels.forEach { l ->
            val on = l.name !in s.labelsOff
            CheckRow(on, onChange = { v -> update { it.copy(labelsOff = if (v) it.labelsOff - l.name else it.labelsOff + l.name) } }) {
                Text(l.title)
                Text(l.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Anchor(Prefs.myLabels) {
        Header(Prefs.myLabels.name)
        HelpText(Prefs.myLabels.help, Prefs.myLabels.more)
    }
    var renaming by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf<String?>(null) }
    s.myLabels.forEach { name ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(name, Modifier.weight(1f))
            IconButton(onClick = { renaming = name }) { Icon(Icons.Default.Edit, "Rename $name") }
            IconButton(onClick = { deleting = name }) { Icon(Icons.Default.Delete, "Delete $name") }
        }
    }
    var newLabel by remember { mutableStateOf("") }
    fun taken(n: String) = s.myLabels.any { it.equals(n, ignoreCase = true) } || AutoLabel.entries.any { it.title.equals(n, ignoreCase = true) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = newLabel, onValueChange = { newLabel = it.replace("\n", "").take(30) }, singleLine = true,
            label = { Text("New label") }, modifier = Modifier.weight(1f),
        )
        IconButton(onClick = {
            val n = newLabel.trim()
            if (n.isNotEmpty() && !taken(n)) update { it.copy(myLabels = it.myLabels + n) }
            newLabel = ""
        }, enabled = newLabel.isNotBlank() && !taken(newLabel.trim())) { Icon(Icons.Default.Add, "Add label") }
    }
    renaming?.let { old ->
        var text by remember(old) { mutableStateOf(old) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text("Rename label") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it.replace("\n", "").take(30) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val n = text.trim()
                    renaming = null
                    if (n.isNotEmpty() && n != old && !taken(n)) {
                        update { it.copy(myLabels = it.myLabels.map { l -> if (l == old) n else l }) }
                        scope.launch { app.positions.renameLabel(old, n) }
                    }
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("Cancel") } },
        )
    }
    deleting?.let { name ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete \u201c$name\u201d?") },
            text = { Text("The label is taken off every position that has it. The positions stay.") },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    update { it.copy(myLabels = it.myLabels - name) }
                    scope.launch { app.positions.deleteLabel(name) }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Anchor(Prefs.autofilters) {
        Header(Prefs.autofilters.name)
        HelpText(Prefs.autofilters.help, Prefs.autofilters.more)
    }
    var filters by remember { mutableStateOf<List<CategoryCount>>(emptyList()) }
    suspend fun reload() { filters = app.positions.categories().filter { it.filter != null && !app.positions.isSortFolder(it.filter) && it.filter != com.boldblot.backgammonplyground.data.PositionsRepository.FAVOURITES } }
    LaunchedEffect(Unit) { reload() }
    var ending by remember { mutableStateOf<CategoryCount?>(null) }
    filters.forEach { c ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                CheckRow(c.autoAdd, onChange = { v -> scope.launch { app.positions.setAutoAdd(c.id, v); reload() } }) {
                    Text(c.name)
                    Text(
                        "${autofilterText(Labels.decode(c.filter.orEmpty()))} · ${c.count} position${if (c.count == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = { ending = c }) { Icon(Icons.Default.Delete, "Delete autofilter ${c.name}") }
        }
    }
    var adding by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { adding = true }, modifier = Modifier.padding(top = 4.dp)) {
        Icon(Icons.Default.Add, null)
        Spacer(Modifier.width(6.dp))
        Text("New autofilter")
    }
    if (adding) {
        NewAutofilterDialog(s, onDismiss = { adding = false }) { name, filter ->
            adding = false
            scope.launch { app.positions.addAutofilter(name, filter); reload() }
        }
    }
    ending?.let { c ->
        AlertDialog(
            onDismissRequest = { ending = null },
            title = { Text("Delete autofilter \u201c${c.name}\u201d?") },
            text = { Text("The folder and its positions stay; it just stops collecting new errors.") },
            confirmButton = {
                TextButton(onClick = {
                    ending = null
                    scope.launch { app.positions.removeAutofilter(c.id); reload() }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { ending = null }) { Text("Cancel") } },
        )
    }
}

/** "Blunders · Checker · Contact or Race · Hit", what an autofilter asks for; "Every new error" without conditions. */
private fun autofilterText(filter: Set<String>): String {
    if (filter.isEmpty()) return "Every new error"
    return Labels.sorted(filter).groupBy { Labels.group(it) }.entries.joinToString(" · ") { (g, keys) ->
        when {
            g == LabelGroup.SIZE && keys.size > 1 -> "Errors and blunders"
            g == LabelGroup.SIZE -> if (keys.single() == AutoLabel.BLUNDER.name) "Blunders" else "Errors"
            else -> keys.joinToString(if (g.allOf) " and " else " or ") { Labels.title(it) }
        }
    }
}

/** Error levels an autofilter can ask for (the Size labels it gets). */
private enum class AutofilterLevel(val label: String, val keys: Set<String>) {
    ANY("Any", emptySet()),
    ERRORS("Errors and blunders", setOf(AutoLabel.ERROR.name, AutoLabel.BLUNDER.name)),
    BLUNDERS("Blunders only", setOf(AutoLabel.BLUNDER.name)),
}

/** Name, error level and labels of a new autofilter; every condition must be met. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewAutofilterDialog(s: Settings, onDismiss: () -> Unit, onAdd: (name: String, filter: Set<String>) -> Unit) {
    var name by remember { mutableStateOf("") }
    var level by remember { mutableStateOf(AutofilterLevel.ANY) }
    var picked by remember { mutableStateOf(emptySet<String>()) }
    val filter = level.keys + picked
    val container = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
    val landscape = container.width > container.height
    val scroll = rememberScrollState()
    val chipColors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = !landscape),
        modifier = if (landscape) Modifier.fillMaxWidth(0.95f) else Modifier,
        title = { Text("New autofilter") },
        text = {
            Column(Modifier.desktopVerticalScroll()) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it.replace("\n", "").take(40) }, singleLine = true,
                    label = { Text("Folder name") }, modifier = Modifier.fillMaxWidth(),
                )
                Text("Error level", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
                    AutofilterLevel.entries.forEach { l ->
                        FilterChip(selected = level == l, onClick = { level = l }, colors = chipColors, label = { Text(l.label) })
                    }
                }
                s.labelKeys.filter { Labels.group(it) != LabelGroup.SIZE && !Labels.isQuizDerived(it) }.groupBy { Labels.group(it) }.forEach { (g, keys) ->
                    Text(g.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
                        keys.forEach { k ->
                            FilterChip(
                                selected = k in picked, colors = chipColors, label = { Text(Labels.title(k)) },
                                onClick = { picked = if (k in picked) picked - k else picked + k },
                            )
                        }
                    }
                }
                Text(
                    "Takes: ${autofilterText(filter)}. Only errors that reach New errors count (Add to New errors, above).",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(name.trim(), filter) }, enabled = name.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )

}

@Composable
private fun AnalysisSettings(app: PlyGroundApp, s: Settings, update: (f: (Settings) -> Settings) -> Unit, onSpeedTest: () -> Unit) {
    Anchor(Prefs.engine) {
        if (engineChoice) {
            Text("Engine", style = MaterialTheme.typography.bodyMedium)
            EngineChips(s.analysisEngine, { e -> update { it.copy(analysisEngine = e) } }, Modifier.padding(vertical = 4.dp))
        }
        HelpText(Prefs.engine.help, Prefs.engine.more)
    }
    Text("Unlimited games", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
    Anchor(Prefs.checkerDepth) {
        Text("Checker play depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CheckerDepthPicker(s.checkerDepth, false) { d -> update { it.copy(checkerPlies = d.plies, moveFilter = d.filter) } }
        DepthEstimateBox(app, s, s.checkerDepth, cube = false, match = false)
    }
    Anchor(Prefs.cubeDepth) {
        Text("Cube decision depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CubeDepthPicker(s.cubeDepth, false) { d -> update { it.copy(cubePlies = d.plies, cubeFast = d.filter == MoveFilter.FAST) } }
        DepthEstimateBox(app, s, s.cubeDepth, cube = true, match = false)
        HelpText(Prefs.cubeDepth.help, Prefs.cubeDepth.more)
    }
    Text("Match play", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    val games = s.analysisEngine == EngineKind.PURETD
    Anchor(Prefs.matchChecker) {
        Text("Checker play depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CheckerDepthPicker(s.checkerDepth(true), games) { d -> update { it.copy(matchChecker = d.code) } }
        DepthEstimateBox(app, s, s.checkerDepth(true), cube = false, match = true)
    }
    Anchor(Prefs.matchCube) {
        Text("Cube decision depth", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        CubeDepthPicker(s.cubeDepth(true), games) { d -> update { it.copy(matchCube = d.code) } }
        DepthEstimateBox(app, s, s.cubeDepth(true), cube = true, match = true)
        if (games) HelpText("T-Roller plays short games for the closest decisions.", GAME_SEARCH_NOTE)
    }
    Toggle(Prefs.gamesOnErrorsOnly, s.gamesOnErrorsOnly) { v -> update { it.copy(gamesOnErrorsOnly = v) } }
    if (s.gamesOnErrorsOnly) {
        Text(
            "Only if the second play is within ${"%.3f".format(java.util.Locale.US, s.gamesGap)}",
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp),
        )
        Slider(
            value = s.gamesGap, valueRange = 0.001f..0.1f, steps = 98,
            onValueChange = { v -> update { it.copy(gamesGap = (Math.round(v * 1000) / 1000f).coerceIn(0.001f, 0.1f)) } },
        )
    }
    Toggle(Prefs.chancesBars, s.chancesBars) { v -> update { it.copy(chancesBars = v) } }
    Toggle(Prefs.playsOpen, s.playsOpen) { v -> update { it.copy(playsOpen = v) } }
    Toggle(Prefs.showCubeSpread, s.showCubeSpread) { v -> update { it.copy(showCubeSpread = v) } }
    Text("Races", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    Chips(Prefs.raceDepth, Depth.RACE_DEPTHS, s.raceDepth, { "$it-ply" }) { n -> update { it.copy(raceDepth = n) } }
    Text("Long searches", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    LimitPicker(Prefs.analysisLimit, s.analysisLimit) { n -> update { it.copy(analysisLimit = n) } }
    LimitPicker(Prefs.playLimit, s.playLimit) { n -> update { it.copy(playLimit = n) } }
    Anchor(Prefs.speedTest) {
        OutlinedButton(onClick = onSpeedTest, modifier = Modifier.padding(top = 4.dp)) { Text(Prefs.speedTest.name) }
        speedTestLine(s)?.let { Note(it) }
    }
    Toggle(Prefs.cpuAnalysis, s.cpuAnalysis) { v -> update { it.copy(cpuAnalysis = v) } }
}

/** Seconds before a long search offers to stop: 5, 10, 15 or 30, or any other number typed in. */
@Composable
private fun LimitPicker(pref: Pref, value: Int, onPick: (Int) -> Unit) {
    val choices = listOf(5, 10, 15, 30)
    Chips(pref, choices, value, { "$it s" }, onPick = onPick)
    var text by remember(value) { mutableStateOf(if (value in choices) "" else value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = { t ->
            text = t.filter { it.isDigit() }.take(4)
            text.toIntOrNull()?.takeIf { it in 1..3600 }?.let(onPick)
        },
        label = { Text("Other (seconds)") }, singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

/** 1, 2, 4, … up to [cores], and [cores] itself. */
private fun threadChoices(cores: Int): List<Int> =
    (generateSequence(1) { it * 2 }.takeWhile { it < cores }.toList() + cores).distinct()

/** Background analysis threads when it has the GPU during a game: the largest choice up to half the cores. */
internal fun recommendedBackgroundThreads(cores: Int): Int = threadChoices(cores).filter { it <= (cores / 2).coerceAtLeast(1) }.max()

/**
 * The phone's cores by top speed, fastest first ("2 at 4.5 GHz, 6 at 3.5 GHz"), read from the
 * kernel's cpufreq files (any app may read them); null where the phone hides them.
 */
private fun coreSpeeds(cores: Int): String? = runCatching<String?> {
    val khz = (0 until cores).map { i ->
        java.io.File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq").readText().trim().toLong()
    }
    if (khz.any { it <= 0 }) return null
    khz.groupingBy { it }.eachCount().entries.sortedByDescending { it.key }
        .joinToString(", ") { (f, n) -> "$n at ${"%.1f".format(java.util.Locale.ROOT, f / 1_000_000.0)} GHz" }
}.getOrNull()

/**
 * Advanced engine settings: how the game's searches and the background analysis (a second copy of
 * PureTD) share the phone's cores.
 */
@Composable
private fun EngineSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    val cores = remember { Runtime.getRuntime().availableProcessors() }
    val speeds = remember { coreSpeeds(cores) }
    Anchor(Prefs.engineIntro) { HelpText(Prefs.engineIntro.help, Prefs.engineIntro.more) }
    Text(
        "This computer: $cores cores" + (speeds?.let { " ($it)" } ?: "") + ".",
        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp),
    )
    val unlocked = s.analysisEngine.current == EngineKind.PURETD
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Toggle(Prefs.slowModes, s.slowModes) { v ->
        com.boldblot.backgammonplyground.AppLog.i("Setting: slow analysis modes ${if (v) "on" else "off"}")
        update { it.copy(slowModes = v) }
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Chips(Prefs.puretdNet, PureTdNet.entries, s.puretdNet, { it.label }) { v -> update { it.copy(puretdNet = v) } }
    HelpText(
        if (s.puretdNet == PureTdNet.COMPACT) "About 1.9 times faster, but weaker in full games." else "The strongest network.",
        s.puretdNet.note + " " + Prefs.puretdNet.more,
    )
    Toggle(Prefs.cubefulCheckers, s.cubefulCheckers) { v -> update { it.copy(cubefulCheckers = v) } }
    val choices = threadChoices(cores)
    fun shown(n: Int, background: Boolean) =
        if (n > 0) n.coerceAtMost(cores) else if (background) EngineService.defaultBackgroundThreads(cores) else cores
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Chips(Prefs.gameThreads, choices, shown(s.gameThreads, false), { if (it == cores) "$it (all)" else "$it" }, enabled = unlocked) { n ->
        com.boldblot.backgammonplyground.AppLog.i("Setting: threads during a game = $n of $cores")
        update { it.copy(gameThreads = if (n == cores) 0 else n) }
    }
    Chips(Prefs.backgroundThreads, choices, shown(s.backgroundThreads, true), { if (it == cores) "$it (all)" else "$it" }, enabled = unlocked) { n ->
        update { it.copy(backgroundThreads = if (n == EngineService.defaultBackgroundThreads(cores)) 0 else n) }
    }
    HelpText("Default: ${EngineService.defaultBackgroundThreads(cores)}.", Prefs.backgroundThreads.more)
    Toggle(Prefs.analyzeDuringPlay, s.analyzeDuringPlay, enabled = unlocked) { v -> update { it.copy(analyzeDuringPlay = v) } }
    Chips(Prefs.backgroundPriority, BackgroundPriority.entries, s.backgroundPriority, { it.label }, enabled = unlocked) { v ->
        update { it.copy(backgroundPriority = v) }
    }
    Text("Fast search (approximate)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp))
    Toggle(Prefs.smallNet, s.smallNet) { v ->
        com.boldblot.backgammonplyground.AppLog.i("Setting: fast search (small network) = $v")
        update { it.copy(smallNet = v) }
    }
    Text("Fast T-Roller (approximate)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp))
    Toggle(Prefs.fastTRoller, s.fastTRoller) { v ->
        com.boldblot.backgammonplyground.AppLog.i("Setting: fast T-Roller = $v")
        update { it.copy(fastTRoller = v) }
    }
    GpuGamesSettings(s, update)
}

/**
 * T-Roller's games on the GPU (experimental): the GPU check, its report, and the switch (only after a passing check for this
 * app version, net, Android build and phone).
 */
@Composable
private fun GpuGamesSettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    val app = com.boldblot.backgammonplyground.LocalApp.current ?: return
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<String?>(null) }
    val setting = s.gpuSetting()
    val checked = com.boldblot.backgammonplyground.data.gpuCheckValid(s.gpuCheck.substringAfter('|', ""), s.puretdNet, s.gpuCheck.substringBefore('|'))
    Anchor(Prefs.gpuCheck) {
        Text(Prefs.gpuCheck.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp))
        HelpText(Prefs.gpuCheck.help, Prefs.gpuCheck.more)
    }
    Text(
        when {
            setting != null -> "Last check: passed (fma ${if (setting.fma) "on" else "off"}, tile ${setting.tile})."
            checked -> "Last check: no exact or faster setting on this computer; the games stay on the processor."
            s.gpuCheck.isNotEmpty() -> "The last check was for other GPU code, network or computer: run it again."
            else -> "Not checked yet."
        },
        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp),
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Button(enabled = !running, onClick = {
            running = true
            scope.launch {
                com.boldblot.backgammonplyground.AppLog.i("GPU check started (net ${s.puretdNet.name})")
                val t0 = (System.nanoTime() / 1_000_000)
                val r = app.engine.gpuCheck()
                val last = r.trim().lines().lastOrNull().orEmpty()
                val best = Regex("BEST fma=(\\d) tile=(\\d+)").find(last)
                val result = (if (best != null) "${best.groupValues[1]} ${best.groupValues[2]}" else "none") + "|" + com.boldblot.backgammonplyground.data.gpuCheckKey(s.puretdNet)
                runCatching { app.gpuCheckFile.writeText(r) }
                com.boldblot.backgammonplyground.AppLog.i("GPU check done in ${(System.nanoTime() / 1_000_000) - t0} ms: $last")
                update { it.copy(gpuCheck = result, gpuGames = it.gpuGames && best != null) }
                report = r
                running = false
            }
        }) { Text(if (running) "Checking…" else "Run GPU check") }
        if (running) androidx.compose.material3.CircularProgressIndicator(Modifier.padding(start = 12.dp).size(20.dp), strokeWidth = 2.dp)
        else if (app.gpuCheckFile.exists()) TextButton(onClick = { report = runCatching { app.gpuCheckFile.readText() }.getOrNull() }) { Text("Show report") }
    }
    Toggle(Prefs.gpuGames, s.gpuGames && setting != null, enabled = setting != null) { v -> update { it.copy(gpuGames = v) } }
    if (s.smallNet) Note("Not used while Fast search is on.")
    if (s.gpuGames && setting != null) {
        Anchor(Prefs.gpuLoad) {
            Text("GPU load limit: ${s.gpuLoad}%", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            Slider(
                value = s.gpuLoad.toFloat(), valueRange = 30f..100f, steps = 13,
                onValueChange = { v -> update { it.copy(gpuLoad = (Math.round(v / 5) * 5).coerceIn(30, 100)) } },
                onValueChangeFinished = { com.boldblot.backgammonplyground.AppLog.i("Setting: GPU load limit ${s.gpuLoad}%") },
            )
            HelpText(Prefs.gpuLoad.help, Prefs.gpuLoad.more)
        }
        Toggle(Prefs.gpuBackground, s.gpuBackground) { v ->
            com.boldblot.backgammonplyground.AppLog.i("Setting: GPU to the background analysis during a game = $v")
            update { it.copy(gpuBackground = v) }
        }
        if (s.gpuBackground) {
            val cores = app.engine.cores
            val rec = recommendedBackgroundThreads(cores)
            val now = if (s.backgroundThreads > 0) s.backgroundThreads.coerceAtMost(cores) else EngineService.defaultBackgroundThreads(cores)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    "Recommended background analysis threads with the GPU: $rec of $cores (now $now).",
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f),
                )
                TextButton(enabled = now != rec, onClick = {
                    com.boldblot.backgammonplyground.AppLog.i("Setting: background analysis threads set to the GPU recommendation $rec of $cores")
                    update { it.copy(backgroundThreads = if (rec == EngineService.defaultBackgroundThreads(cores)) 0 else rec) }
                }) { Text("Use it") }
            }
            HelpText("Half the cores: the GPU plays the games.", "Half the cores: the GPU plays the games, so the background analysis needs fewer threads, and the game keeps the rest.")
        }
    }
    report?.let { r ->
        AlertDialog(
            onDismissRequest = { report = null },
            title = { Text("GPU check") },
            text = { Text(r, style = MaterialTheme.typography.bodySmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace), modifier = Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { report = null }) { Text("Close") } },
        )
    }
}

@Composable
private fun PlaySettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    Toggle(Prefs.autoRoll, s.autoRoll) { v -> update { it.copy(autoRoll = v) } }
    Toggle(Prefs.autoConfirm, s.autoConfirm) { v -> update { it.copy(autoConfirm = v) } }
    if (s.autoConfirm) Chips(Prefs.confirmDelay, listOf(0, 500, 1000, 2000), s.confirmDelayMs, { if (it == 0) "No" else "${it / 1000.0} s" }) { v -> update { it.copy(confirmDelayMs = v) } }
    Toggle(Prefs.confirmClickAnywhere, s.confirmClickAnywhere) { v -> update { it.copy(confirmClickAnywhere = v) } }
    Toggle(Prefs.autoForced, s.autoForced) { v -> update { it.copy(autoForced = v) } }
    Toggle(Prefs.autoBearOff, s.autoBearOff) { v -> update { it.copy(autoBearOff = v) } }
    Toggle(Prefs.confirmDouble, s.confirmDouble) { v -> update { it.copy(confirmDouble = v) } }
    Toggle(Prefs.confirmPass, s.confirmPass) { v -> update { it.copy(confirmPass = v) } }
    Toggle(Prefs.manualDice, s.manualDice) { v -> update { it.copy(manualDice = v) } }
    if (s.manualDice) {
        Toggle(Prefs.manualDiceStats, s.manualDiceStats) { v -> update { it.copy(manualDiceStats = v) } }
    }
    Chips(Prefs.autoFinishDepth, AutoFinishDepth.entries, s.autoFinishDepth, { it.label }) { v -> update { it.copy(autoFinishDepth = v) } }
    Chips(Prefs.autoFinishSpeed, AutoFinishSpeed.entries, s.autoFinishSpeed, { it.label }) { a -> update { it.copy(autoFinishSpeed = a) } }
}

@Composable
private fun DisplaySettings(s: Settings, update: (f: (Settings) -> Settings) -> Unit) {
    Toggle(Prefs.pastPositions, s.pastPositions) { v -> update { it.copy(pastPositions = v) } }
    Toggle(Prefs.showPlayedBest, s.showPlayedBest) { v ->
        AppLog.i("Display: showPlayedBest=$v")
        update { it.copy(showPlayedBest = v) }
    }
    Toggle(Prefs.scoreAway, s.scoreAway) { v -> update { it.copy(scoreAway = v) } }
    Chips(Prefs.namesScale, listOf(100, 120, 150, 200, 250), s.namesScale, { "$it%" }) { v -> update { it.copy(namesScale = v) } }
    Toggle(Prefs.showPips, s.showPips) { v -> update { it.copy(showPips = v) } }
    Chips(Prefs.shareDark, listOf(false, true), s.shareDark, { if (it) "Dark" else "Light" }) { v -> update { it.copy(shareDark = v) } }
    Chips(Prefs.meter, MeterMode.entries, s.meter, { it.label }) { v -> update { it.copy(meter = v) } }
    Chips(Prefs.cpuArrows, CpuArrows.entries, s.cpuArrows, { it.label }) { v -> update { it.copy(cpuArrows = v) } }
    Chips(Prefs.animation, AnimationSpeed.entries, s.animation, { it.label }) { a -> update { it.copy(animation = a) } }
    Toggle(Prefs.crawfordSign, s.crawfordSign) { v -> update { it.copy(crawfordSign = v) } }
    Chips(Prefs.appTheme, com.boldblot.backgammonplyground.data.AppTheme.entries, s.appTheme, { it.label }) { v -> update { it.copy(appTheme = v) } }
    Chips(Prefs.controlSize, com.boldblot.backgammonplyground.data.ControlSize.entries, s.controlSize, { it.label }) { v -> update { it.copy(controlSize = v) } }
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    Chips(Prefs.toolbarIcons, com.boldblot.backgammonplyground.ToolbarIcons.entries, shell.toolbarIcons, { it.label }) { v -> shell.toolbarLook(icons = v) }
    Toggle(Prefs.toolbarNames, shell.toolbarNames) { v -> shell.toolbarLook(names = v) }
    Chips(Prefs.goodLuck, com.boldblot.backgammonplyground.data.GoodLuck.entries, s.goodLuck, { it.label }) { v -> update { it.copy(goodLuck = v) } }
    Chips(Prefs.badLuck, com.boldblot.backgammonplyground.data.BadLuck.entries, s.badLuck, { it.label }) { v -> update { it.copy(badLuck = v) } }
    Toggle(Prefs.luckFromMySide, s.luckFromMySide) { v -> update { it.copy(luckFromMySide = v) } }
    SeverityColourSettings(s, update)
    Toggle(Prefs.severityRows, s.severityRows) { v -> update { it.copy(severityRows = v) } }
    Chips(Prefs.errorUnit, ErrorUnit.entries, s.errorUnit, { it.label }) { v -> update { it.copy(errorUnit = v) } }
    Toggle(Prefs.shareChances, s.shareChances) { v -> update { it.copy(shareChances = v) } }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Header("Board")
    BoardSettings(s) { f -> update(f) }
}

@Composable
private fun DataSettings(app: PlyGroundApp, s: Settings, update: (f: (Settings) -> Settings) -> Unit, onClear: () -> Unit) {
    Header("Name and exported files")
    var name by remember { mutableStateOf(s.playerName) }
    Anchor(Prefs.playerName) {
        OutlinedTextField(
            value = name,
            onValueChange = { v -> name = v.take(30); update { it.copy(playerName = name) } },
            label = { Text(Prefs.playerName.name) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        HelpText(Prefs.playerName.help, Prefs.playerName.more)
    }
    Toggle(Prefs.meFirstInFiles, s.meFirstInFiles) { v -> update { it.copy(meFirstInFiles = v) } }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Header("Match Library")
    var limit by remember { mutableStateOf(s.libraryMax.toString()) }
    val count by produceState(0, s.libraryMax) { value = app.repository.history().size }
    Anchor(Prefs.libraryMax) {
        OutlinedTextField(
            value = limit,
            onValueChange = { v ->
                limit = v.filter { it.isDigit() }.take(6)
                update { it.copy(libraryMax = limit.toIntOrNull() ?: 0) }
            },
            label = { Text(Prefs.libraryMax.name) },
            supportingText = { Text("Now ${count} game${if (count == 1) "" else "s"} in the library.") },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        HelpText(Prefs.libraryMax.help, Prefs.libraryMax.more)
    }
    val max = limit.toIntOrNull() ?: 0
    if (limit.isNotEmpty() && (max == 0 || max > 1000)) {
        Text(
            "Storing too many games may cause unexpected behaviour if it runs out of memory space.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
        )
    }
    if (max in 1 until count) {
        Note("The library holds $count games, more than this limit: the oldest ${count - max} are deleted when the next game is saved.")
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Header("Data")
    Anchor(Prefs.clearData) {
        OutlinedButton(onClick = onClear, modifier = Modifier.padding(vertical = 2.dp)) {
            Icon(Icons.Default.DeleteSweep, null)
            Spacer(Modifier.width(6.dp))
            Text("Clear data…")
        }
    }
    var marking by remember { mutableStateOf(false) }
    Anchor(Prefs.obsolete) {
        OutlinedButton(onClick = { marking = true }, modifier = Modifier.padding(vertical = 2.dp)) {
            Icon(Icons.Default.Refresh, null)
            Spacer(Modifier.width(6.dp))
            Text(ClearKind.OBSOLETE.title)
        }
    }
    if (marking) {
        ClearDialog(ClearKind.OBSOLETE, onDismiss = { marking = false }) { days ->
            marking = false
            app.appScope.launch { ClearKind.OBSOLETE.run(app, days) }
        }
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Header("Problems")
    Anchor(Prefs.errorReport) {
        OutlinedButton(onClick = { AppLog.sendReport().let { showMessage("Log saved to ${it.path}") } }) { Text(Prefs.errorReport.name) }
        HelpText(Prefs.errorReport.help, Prefs.errorReport.more)
    }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Header("Debug")
    Toggle(Prefs.analysisIndicator, s.analysisIndicator) { v -> update { it.copy(analysisIndicator = v) } }
    com.boldblot.backgammonplyground.ui.components.AnalysisNowSection(app)
}

/** The "clear" actions, offered in Settings and in the Match Library. */
internal enum class ClearKind(val title: String, val button: String, val question: String, val text: String) {
    GAME_RECORDS(
        "Clear game records (keep statistics)", "Clear game records", "Clear game records?",
        "The move-by-move records of finished matches are deleted: those matches leave the Match Library and can no longer " +
            "be reviewed or exported. Their results, your statistics and rating, and your blunder list are kept. " +
            "This cannot be undone.",
    ),
    STATISTICS(
        "Clear statistics (keep games)", "Clear statistics", "Clear statistics?",
        "Statistics and rating start again from zero. Finished matches stay in the Match Library for review, marked " +
            "\"not in statistics\"; a match can be counted again from its menu there. The match in progress still counts.",
    ),
    MATCHES(
        "Delete all matches (games and statistics)", "Delete all matches", "Delete all matches?",
        "All finished matches and games will be deleted, and with them your statistics and rating. " +
            "The match in progress and New errors are kept. This cannot be undone.",
    ),
    BLUNDERS(
        "Clear New errors", "Clear all", "Clear New errors?",
        "All new errors will be removed. Positions you added to My positions, your matches and statistics are kept. This cannot be undone.",
    ),
    POSITIONS(
        "Delete all positions (My positions)", "Delete all positions", "Delete all positions?",
        "Every position in My positions will be deleted, with its analysis, notes, your answers and quiz counts. Folders, " +
            "autofilters and labels stay, empty; your matches, statistics and New errors are kept. This cannot be undone.",
    ),
    OBSOLETE(
        "Mark all analyses obsolete", "Mark all obsolete", "Mark all analyses obsolete?",
        "Every analysis in My positions, New errors and New Marked gets \"(obsolete)\" after its label. Nothing is analyzed " +
            "now: the quiz analyzes a position again the next time it shows it, at the quiz standard, and you can analyze one " +
            "again from its screen. Analyses read from XG or GNU files stay as they are. The app does this by itself after " +
            "an update that changes the searches.",
    );

    /** [olderThanDays]: for game records, null = all. */
    suspend fun run(app: PlyGroundApp, olderThanDays: Int?) = when (this) {
        GAME_RECORDS -> app.repository.clearGameRecords(olderThanDays)
        STATISTICS -> app.repository.clearStatistics()
        MATCHES -> app.repository.clearMatchHistory()
        BLUNDERS -> app.repository.clearBlunders()
        POSITIONS -> app.positions.removeAll()
        OBSOLETE -> app.positions.markAllObsolete() + app.repository.markBlundersObsolete()
    }
}

@Composable
private fun ClearDialog(kind: ClearKind, onDismiss: () -> Unit, onConfirm: (olderThanDays: Int?) -> Unit) {
    var days by remember { mutableStateOf<Int?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(kind.question) },
        text = {
            Column {
                Text(kind.text)
                if (kind == ClearKind.GAME_RECORDS) {
                    Spacer(Modifier.height(8.dp))
                    listOf(null to "All finished matches", 30 to "Matches older than 30 days", 90 to "Matches older than 90 days")
                        .forEach { (d, label) -> Radio(label, days == d) { days = d } }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(days) }) { Text(kind.button.substringBefore(' ').let { if (it == "Delete" || it == "Mark") it else "Clear" }) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun Header(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))

@Composable
internal fun Radio(label: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick, enabled = enabled)
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onSpeedTest: () -> Unit = {}, onWelcome: () -> Unit = {},
    /** The last speed test ([speedTestLine]), if one was run. */
    speedTest: String? = null,
) {
        Column(Modifier.fillMaxSize().desktopVerticalScroll().padding(16.dp)) {
            // The company logo, in the version made for the theme's background (brand kit), with clear space around it.
            androidx.compose.foundation.Image(
                painter = org.jetbrains.compose.resources.painterResource(
                    if (com.boldblot.backgammonplyground.ui.theme.isDarkTheme()) com.boldblot.backgammonplyground.generated.resources.Res.drawable.bold_blot_logo_dark
                    else com.boldblot.backgammonplyground.generated.resources.Res.drawable.bold_blot_logo_light,
                ),
                contentDescription = "Bold Blot Software",
                modifier = Modifier.padding(vertical = 16.dp).width(240.dp),
            )
            Text("Backgammon PlyGround", style = MaterialTheme.typography.titleLarge)
            Text(
                "Version ${com.boldblot.backgammonplyground.BuildConfig.VERSION_NAME} · PureTD ${com.boldblot.backgammonplyground.BuildConfig.PURETD_VERSION}",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            val uri = LocalUriHandler.current
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { uri.openUri(MANUAL_URL) }) { Text("Manual (boldblot.com)") }
                OutlinedButton(onClick = onWelcome) { Text("Welcome screen") }
                OutlinedButton(onClick = { AppLog.sendReport().let { showMessage("Log saved to ${it.path}") } }) { Text("Send error report") }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Send error report opens your email app with a message to ${AppLog.SUPPORT_EMAIL}, your settings and the app's log attached. " +
                    "Nothing is sent until you send the email.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "PureTD by Alexander Strehl plays and analyzes: its neural networks and move generator, with Bold Blot's " +
                    "own search, bear-off database and cube handling, and the Kazaross XG2 match equity table. " +
                    "Licences and notices below.",
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Performance Rating (PR) and the error/blunder categories follow the definitions published in the " +
                    "eXtreme Gammon 2 documentation. eXtreme Gammon is a trademark of GameSite 2000 Ltd.; this app is " +
                    "not affiliated with it.",
            )
            Spacer(Modifier.height(8.dp))
            Text("Dice are generated with Java's SecureRandom.")
            Spacer(Modifier.height(16.dp))
            Text("PureTD", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "PureTD backgammon engine by Alexander Strehl (github.com/alexstrehl/puretd). " +
                    "Copyright © 2026 Alex Strehl, MIT licence: permission is hereby " +
                    "granted, free of charge, to any person obtaining a copy of this software and associated " +
                    "documentation files (the \"Software\"), to deal in the Software without restriction, including " +
                    "without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, " +
                    "and/or sell copies of the Software, and to permit persons to whom the Software is furnished to " +
                    "do so, subject to the following conditions: the above copyright notice and this permission " +
                    "notice shall be included in all copies or substantial portions of the Software. THE SOFTWARE IS " +
                    "PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED " +
                    "TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO " +
                    "EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER " +
                    "LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN " +
                    "CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(16.dp))
            Text("QR code generator", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "QR Code generator library (nayuki.io/page/qr-code-generator-library). Copyright © Project Nayuki, " +
                    "MIT licence, with the same terms as above.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(16.dp))
            Text("Match equity table", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "The Kazaross XG2 match equity table, as distributed with GNU Backgammon:\n" +
                    "Copyright (C) 2011 Neil Kazaross\n" +
                    "Table rolled up to 9 point match by eXtreme Gammon. Then uses R/K MET which was rolled up to 15 " +
                    "and extrapolated to 25 points\n" +
                    "Transcribed for use by GNUbg by Michael Petch <mpetch@capp-sysware.com>\n" +
                    "Copying and distribution of this file, with or without modification, are permitted in any medium " +
                    "without royalty provided the copyright notice and this notice are preserved. This file is offered " +
                    "as-is, without any warranty.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSpeedTest) { Text("Engine speed test") }
            speedTest?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp)) }
            Spacer(Modifier.height(16.dp))
            Text(
                "Backgammon PlyGround is made by Bold Blot (boldblot.com, support@boldblot.com), free software under " +
                    "the GNU Affero General Public License, version 3 or later, with an additional term under its " +
                    "section 7(b): modified versions and works based on it must show \"Based on Backgammon PlyGround " +
                    "by Mateusz Tunkiel (boldblot.com)\" in their About screen or wherever their credits are shown. Source " +
                    "code at github.com/BoldBlot/backgammon-plyground_Desktop. Titles use the Archivo " +
                    "typeface, copyright The Archivo Project Authors, under the SIL Open Font License 1.1 (included " +
                    "in the app as licenses/archivo-OFL.txt). The spaced repetition scheduler (FSRS) is a Kotlin version of " +
                    "py-fsrs by the Open Spaced Repetition project, Copyright (c) 2022 Open Spaced Repetition, under the MIT " +
                    "licence (licenses/py-fsrs-MIT.txt). QR codes are read with ZXing and ZXing Android " +
                    "Embedded (Apache License 2.0). The videos of Transcribe video are played by libmpv, a separate " +
                    "library you can replace, built from mpv, FFmpeg and libplacebo (GNU Lesser General Public " +
                    "License 2.1 or later, with no GPL code) and dav1d (BSD 2-Clause); the notices and the licence " +
                    "texts come with the package (native/mpv in the AppImage, the native folder of the Windows " +
                    "package), and the .deb uses your system's libmpv.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
}

/** The slider of a fixed quiz level (right or neutral answers). */
@Composable
private fun QuizFixedLevel(value: Float, note: String, unit: com.boldblot.backgammonplyground.data.ErrorUnit, onChange: (Float) -> Unit) {
    Text("Fixed level: ${errWithUnit(value.toDouble(), unit)}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
    Slider(
        value = value, valueRange = NewErrors.MIN_ERROR..NewErrors.MAX_ERROR, steps = 95,
        onValueChange = { v -> onChange((Math.round(v * 200) / 200f).coerceIn(NewErrors.MIN_ERROR, NewErrors.MAX_ERROR)) },
    )
    Note(note)
}

/** The slider of an adaptive quiz level: a share of the library's average error; an answer up to it is [what] ("right", "neutral"). */
@Composable
private fun QuizAdaptiveLevel(app: PlyGroundApp, ratio: Float, what: String, unit: com.boldblot.backgammonplyground.data.ErrorUnit, onChange: (Float) -> Unit) {
    val average by produceState<Float?>(null) { value = libraryAverageError(app) }
    Text("Share of the library's average: ${Math.round(ratio * 100)}%", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
    Slider(
        value = ratio, valueRange = 0.1f..1.5f, steps = 27,
        onValueChange = { v -> onChange((Math.round(v * 20) / 20f).coerceIn(0.1f, 1.5f)) },
    )
    val now = NewErrors.adaptiveThreshold(NewErrors.MIN_ERROR, ratio, average)
    HelpText(
        "Level now: ${errWithUnit(now.toDouble(), unit)}.",
        "An answer is $what when it costs up to this share of the average error in My positions, and never less than " +
            "${errWithUnit(NewErrors.MIN_ERROR.toDouble(), unit)}. Library average now: " +
            (average?.let { errWithUnit(it.toDouble(), unit) } ?: "no errors yet") + " · level now: ${errWithUnit(now.toDouble(), unit)}.",
    )
}

/**
 * Beside a depth picker: the time of one analysis at [depth] on this computer (best to worst reference position) from the speed
 * test, or a tap to run it; and the average gap to the top search (T-Roller 288) on the real-match benchmark, in mEq.
 */
@Composable
private fun DepthEstimateBox(app: PlyGroundApp, s: Settings, depth: com.boldblot.backgammonplyground.core.Depth, cube: Boolean, match: Boolean) {
    val t = estimateTime(s, depth, cube, match)
    val gap = com.boldblot.backgammonplyground.core.DepthAccuracy.gap(depth, cube, match)
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var timing by androidx.compose.runtime.remember(depth.code, cube, match) { androidx.compose.runtime.mutableStateOf(false) }
    var failed by androidx.compose.runtime.remember(depth.code, cube, match) { androidx.compose.runtime.mutableStateOf(false) }
    // A tap times this level alone (the three reference positions) and keeps the result.
    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(enabled = !timing) {
            timing = true; failed = false
            scope.launch {
                try { timeDepth(app, depth, cube, match) }
                catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (e: Exception) { failed = true; AppLog.error("Speed test, one level failed", e) }
                finally { timing = false }
            }
        },
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                when {
                    timing -> "Timing this level on this computer…"
                    failed -> "The timing failed: click to try again"
                    t != null && !t.estimated -> "${formatMs(t.bestMs)} – ${formatMs(t.worstMs)} per analysis on this computer (click to time again)"
                    t != null -> "≈ ${formatMs(t.bestMs)} – ${formatMs(t.worstMs)} per analysis (estimated): click to time this level"
                    else -> "Time per analysis: click to time this level"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (t == null || t.estimated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            if (timing) com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 2.dp))
            if (gap != null) Text(
                when {
                    !match && gap.mEq < 0.005 -> "Reference depth (4-ply)"
                    !match -> (if (gap.estimated) "≈ " else "") + "+%.2f mEq per decision vs 4-ply".format(java.util.Locale.US, gap.mEq)
                    gap.mEq < 0.005 -> "The top search (benchmark of real-match positions)"
                    else -> (if (gap.estimated) "≈ " else "") + "+%.2f mEq per decision against the top search (T-Roller 288) on hard real-match positions".format(java.util.Locale.US, gap.mEq)
                },
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
