package com.boldblot.backgammonplyground.ui.positions

import com.boldblot.backgammonplyground.ui.learning.TempMapPanel
import com.boldblot.backgammonplyground.ui.learning.TempRequest
import com.boldblot.backgammonplyground.ui.learning.afterScene
import com.boldblot.backgammonplyground.ui.learning.beforeScene
import com.boldblot.backgammonplyground.ui.components.CubeSituation
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material.icons.filled.Remove
import androidx.compose.ui.graphics.Color
import com.boldblot.backgammonplyground.data.QuizVerdict
import com.boldblot.backgammonplyground.engine.Waiting
import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import androidx.compose.runtime.key
import androidx.compose.material3.CardDefaults
import com.boldblot.backgammonplyground.core.Board
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Upload
import androidx.compose.foundation.background
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material3.VerticalDivider
import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.showMessage
import androidx.compose.material.icons.filled.Refresh
import com.boldblot.backgammonplyground.ui.review.ReanalyzeDialog
import com.boldblot.backgammonplyground.ui.review.ReanalyzeRequest
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import com.boldblot.backgammonplyground.core.Fsrs
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.core.UNKNOWN_ENGINE
import com.boldblot.backgammonplyground.ui.position.PositionIdImportDialog
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.err
import com.boldblot.backgammonplyground.data.ErrorUnit
import com.boldblot.backgammonplyground.ui.components.errWithUnit
import com.boldblot.backgammonplyground.ui.review.BoardCapture
import com.boldblot.backgammonplyground.ui.review.ReviewView
import com.boldblot.backgammonplyground.ui.review.ReviewViewChips
import com.boldblot.backgammonplyground.ui.review.ShareCommands
import com.boldblot.backgammonplyground.ui.components.rowPointer
import com.boldblot.backgammonplyground.ui.components.ToolButton
import com.boldblot.backgammonplyground.ui.shell.BoardAndPanel
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.PositionsPane
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand
import com.boldblot.backgammonplyground.ui.review.rememberBoardCapture
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import com.boldblot.backgammonplyground.BackHandler
import com.boldblot.backgammonplyground.LocalLandscape
import androidx.compose.foundation.combinedClickable
import com.boldblot.backgammonplyground.ui.components.RowSelection
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.Label
import com.boldblot.backgammonplyground.core.Labels
import com.boldblot.backgammonplyground.core.Move
import com.boldblot.backgammonplyground.ui.components.LabelFilterButton
import com.boldblot.backgammonplyground.ui.components.LabelTags
import com.boldblot.backgammonplyground.ui.components.trendStyle
import com.boldblot.backgammonplyground.ui.components.scrollbar
import com.boldblot.backgammonplyground.ui.components.LabelsDialog
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.boldblot.backgammonplyground.ui.controls.FilledTonalButton
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.MoveGenerator
import com.boldblot.backgammonplyground.core.MoveNotation
import com.boldblot.backgammonplyground.core.MyAnswer
import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.core.StudyPosition
import com.boldblot.backgammonplyground.data.CategoryCount
import com.boldblot.backgammonplyground.data.ErrorsMode
import com.boldblot.backgammonplyground.data.ImportPreview
import com.boldblot.backgammonplyground.data.PositionsRepository.Companion.UNCATEGORIZED
import com.boldblot.backgammonplyground.data.SavedPosition
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.ui.board.ArrowColors
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.arrowsFor
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.CandidateList
import com.boldblot.backgammonplyground.ui.components.CubeTable
import com.boldblot.backgammonplyground.ui.components.SeverityBadge
import com.boldblot.backgammonplyground.ui.components.eq
import com.boldblot.backgammonplyground.ui.components.fmt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import com.boldblot.backgammonplyground.ui.board.BoardWithNames
import com.boldblot.backgammonplyground.ui.board.TurnMark
import com.boldblot.backgammonplyground.ui.board.LocalPlayerName
import com.boldblot.backgammonplyground.ui.board.positionNames
import com.boldblot.backgammonplyground.ui.learning.TempMode

/** A My positions screen title (one line). */
@Composable
internal fun Title(text: String) {
    Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** What My positions can import (Import a file…, or a file opened with PlyGround). */
private const val IMPORT_FORMATS =
    "Import a file… reads a text file with one position per line (as Export… writes it), or a positions file " +
        "from an earlier PlyGround (.plyground.json). Each line: an XGID (XGID=…) or a GNU Backgammon Position ID, with its Match ID " +
        "if it has one (4HPwATDgc/ABMA:cAkAAAAAAAAA). Lines that are not positions are skipped."

// ---- My positions: categories and quiz ------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PositionsBrowser(app: PlyGroundApp, shell: com.boldblot.backgammonplyground.ui.shell.ShellState) {
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    var categories by remember { mutableStateOf<List<CategoryCount>?>(null) }
    var uncategorized by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var help by rememberSaveable { mutableStateOf(false) }
    var newCategory by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<CategoryCount?>(null) }
    var deleting by remember { mutableStateOf<CategoryCount?>(null) }
    var analyzingFolder by remember { mutableStateOf<CategoryCount?>(null) }
    val folderRun by FolderAnalysis.progress.collectAsState()
    val folderSettings by app.settings.settings.collectAsState(initial = Settings())
    var exporting by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf<ImportPreview?>(null) }
    // The text of a plain list of IDs being imported: it can become a set (Match Library → Sets) instead.
    var importingText by remember { mutableStateOf<String?>(null) }
    var importingId by remember { mutableStateOf(false) }
    var savingImported by remember { mutableStateOf<StudyPosition?>(null) }
    val chrome = remember { PositionsChrome() }
    // Back in this window after working on the main board: the counts and the lists may be out of date.
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) { if (focused) refresh++ }
    LaunchedEffect(refresh) {
        categories = app.positions.categories()
        uncategorized = app.positions.uncategorizedCount()
        total = app.positions.positions(null).size
    }
    // File → Export positions.
    LaunchedEffect(shell.exportPositions) {
        if (shell.exportPositions) {
            shell.exportPositions = false
            exporting = true
        }
    }
    // A file opened with PlyGround (from another app) or picked with Import.
    val pending by app.pendingImport.collectAsState()
    LaunchedEffect(pending) {
        val text = pending ?: return@LaunchedEffect
        app.pendingImport.value = null
        runCatching { app.positions.preview(text) }
            .onSuccess { importing = it }
            .onFailure { showMessage((it.message ?: "Could not read that file.") + " " + IMPORT_FORMATS) }
    }
    val pick = com.boldblot.backgammonplyground.rememberOpenFile("Import positions", com.boldblot.backgammonplyground.FileTypes.POSITIONS) { file ->
        app.pendingImport.value = runCatching { file.readText() }.getOrNull()
    }
    val pane = shell.positionsPane
    val newErrors by produceState(0, refresh) { value = app.repository.blunderCount() }
    val newMarked by produceState(0, refresh) { value = app.repository.markedCount() }
    val learned by produceState(0, refresh) { value = app.positions.learned().size }
    val average by produceState<Float?>(null, refresh, total) { value = libraryAverageError(app) }
    var origin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.localToWindow(androidx.compose.ui.geometry.Offset.Zero) }) {
    Column(Modifier.fillMaxSize()) {
        // The quiz has its button beside the name of the list.
        com.boldblot.backgammonplyground.ui.shell.ViewTools {
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.Add, "New folder") { newCategory = true }
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.FileOpen, "Import a file…") { pick.launch(Unit) }
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.ContentPaste, "Import XGID…") { importingId = true }
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.Default.Upload, "Export…", enabled = total > 0) { exporting = true }
                Spacer(Modifier.weight(1f))
                com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.AutoMirrored.Filled.HelpOutline, "Help", selected = help) { help = !help }
        }
        if (help) {
            Text(
                "Save positions from New errors, a game review or Set up position (\"Save to My positions\"), or import a file, then quiz yourself on them. " +
                    "Click a position to select it (Ctrl or Shift for several), double-click to open it on the main board. " + IMPORT_FORMATS,
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(10.dp),
            )
            HorizontalDivider()
        }
        Row(Modifier.weight(1f).fillMaxWidth()) {
            // The tree.
            Column(Modifier.width(260.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.weight(1f).desktopVerticalScroll().padding(vertical = 4.dp)) {
                    val cats = categories
                    fun folder(id: Long?) { shell.positionsPane = PositionsPane.Folder(id) }
                    TreeRow("All positions", total, Icons.AutoMirrored.Filled.LibraryBooks, pane == PositionsPane.Folder(null), onClick = { folder(null) })
                    chrome.drag.targets.keys.retainAll(cats.orEmpty().map { it.id }.toSet())
                    chrome.drag.onDrop = { to ->
                        val ids = chrome.drag.positions
                        val moved = chrome.drag.folder
                        val copy = chrome.drag.copy
                        val from = (pane as? PositionsPane.Folder)?.id
                        scope.launch {
                            val list = categories.orEmpty()
                            val target = list.firstOrNull { it.id == to } ?: return@launch
                            if (moved != null) {
                                app.positions.moveCategory(moved, list.indexOfFirst { it.id == to } - list.indexOfFirst { it.id == moved })
                            } else if (ids.isNotEmpty() && (pane == PositionsPane.Errors || pane == PositionsPane.Marked)) {
                                chrome.saveTo?.invoke(ids, to, target.name)
                                return@launch
                            } else if (ids.isNotEmpty() && to != from) {
                                if (copy) app.positions.addToFolders(ids, listOf(to)) else app.positions.moveToFolders(ids, from, listOf(to))
                                com.boldblot.backgammonplyground.AppLog.i("My positions: ${if (copy) "copied" else "moved"} ${ids.size} from folder $from to $to")
                                showMessage("${if (copy) "Copied" else if (from == null) "Added" else "Moved"} ${ids.size} to \u201c${target.name}\u201d.")
                            }
                            refresh++
                        }
                    }
                    cats?.forEachIndexed { i, c ->
                        val favourites = c.filter == com.boldblot.backgammonplyground.data.PositionsRepository.FAVOURITES
                        TreeRow(
                            c.name, c.count, if (favourites) Icons.Default.Star else Icons.Default.Folder, pane == PositionsPane.Folder(c.id), onClick = { folder(c.id) },
                            modifier = chrome.drag.target(c.id).dragSource(chrome.drag, start = { chrome.drag.folder = c.id }),
                            over = chrome.drag.over == c.id,
                        ) { close ->
                            if (!favourites) DropdownMenuItem(text = { Text("Rename") }, onClick = { close(); renaming = c })
                            DropdownMenuItem(
                                text = { Text("Analyze again") }, enabled = folderRun == null && c.count > 0,
                                onClick = { close(); analyzingFolder = c },
                            )
                            if (i > 0) DropdownMenuItem(text = { Text("Move up") }, onClick = { close(); scope.launch { app.positions.moveCategory(c.id, -1); refresh++ } })
                            if (i < cats.lastIndex) DropdownMenuItem(text = { Text("Move down") }, onClick = { close(); scope.launch { app.positions.moveCategory(c.id, 1); refresh++ } })
                            if (!favourites) DropdownMenuItem(text = { Text("Delete") }, onClick = { close(); deleting = c })
                        }
                    }
                    if (uncategorized > 0) TreeRow("No folder", uncategorized, Icons.Default.FolderOff, pane == PositionsPane.Folder(UNCATEGORIZED), onClick = { folder(UNCATEGORIZED) })
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    // The errors from games, waiting to be added to a folder or deleted. With the automatic
                    // methods: the errors they left out (the newest ones), to add by hand.
                    TreeRow("New errors", newErrors, Icons.Default.Inbox, pane == PositionsPane.Errors, onClick = { shell.positionsPane = PositionsPane.Errors })
                    // The positions marked while playing, waiting to be added to a folder or deleted.
                    TreeRow("New Marked", newMarked, com.boldblot.backgammonplyground.ui.components.BlotIcon, pane == PositionsPane.Marked, onClick = { shell.positionsPane = PositionsPane.Marked })
                    // The quiz's learned positions, a bin they can be put back from.
                    TreeRow("Learned", learned, Icons.Default.TaskAlt, pane == PositionsPane.Learned, onClick = { shell.positionsPane = PositionsPane.Learned })
                    chrome.filter?.let { spec ->
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        FilterSection(spec, shell.lists.filtersOpen, onToggle = { shell.lists { it.copy(filtersOpen = !it.filtersOpen) } })
                    }
                }
                if (folderSettings.positionsMax in 1..total) Surface(
                    color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(
                            "My positions is full: $total of ${folderSettings.positionsMax}. New errors, saved positions and imports " +
                                "are not added until you delete some or raise the limit. Before you raise it, check the free disk space.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        TextButton(onClick = { shell.openPreferences(com.boldblot.backgammonplyground.ui.home.SettingsGroup.POSITIONS) }) { Text("Raise the limit") }
                    }
                }
                // The average of the errors the saved positions were played with (those from games, whose play is known).
                average?.let {
                    Text(
                        "Average error of saved positions: ${errWithUnit(it.toDouble(), LocalErrorUnit.current)}",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
            VerticalDivider()
            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (pane) {
                    is PositionsPane.Folder -> key(pane.id) {
                        CategoryPositionsScreen(
                            app, shell, chrome, pane.id, newErrors = newErrors, refreshKey = refresh, onChanged = { refresh++ },
                            onOpen = { p -> shell.open("positions/item/$p") },
                            onQuiz = { ids, filter -> shell.quizSetup = com.boldblot.backgammonplyground.ui.shell.QuizSetup(ids, filter) },
                        )
                    }
                    PositionsPane.Errors -> key("errors") {
                        com.boldblot.backgammonplyground.ui.home.NewErrorsScreen(app, shell, chrome, refreshKey = refresh, onChanged = { refresh++ }, onOpen = { id -> shell.open("blunder/$id") })
                    }
                    PositionsPane.Marked -> key("marked") {
                        com.boldblot.backgammonplyground.ui.home.NewErrorsScreen(app, shell, chrome, refreshKey = refresh, onChanged = { refresh++ }, onOpen = { id -> shell.open("blunder/$id?marked=true") }, marked = true)
                    }
                    PositionsPane.Learned -> key("learned") {
                        LearnedScreen(app, shell, chrome, refreshKey = refresh, onChanged = { refresh++ }, onOpen = { p -> shell.open("positions/item/$p") })
                    }
                }
            }
        }
    }
        // What is dragged goes with the pointer, and says what letting go does.
        chrome.drag.at?.let { at ->
            val names = categories.orEmpty().associate { it.id to it.name }
            val text = chrome.drag.text(names, from = (pane as? PositionsPane.Folder)?.id != null, errors = pane == PositionsPane.Errors || pane == PositionsPane.Marked)
            Surface(
                Modifier.offset { androidx.compose.ui.unit.IntOffset((at.x - origin.x).toInt() + 14, (at.y - origin.y).toInt() + 10) },
                color = if (chrome.drag.over != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.inverseSurface,
                shape = MaterialTheme.shapes.small, shadowElevation = 4.dp,
            ) { Text(text, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, maxLines = 1) }
        }
    }
    analyzingFolder?.let { c ->
        ReanalyzeDialog(folderSettings, gameNumber = null, onDismiss = { analyzingFolder = null }, match = true, onStart = { r ->
            analyzingFolder = null
            FolderAnalysis.start(app, c.id, c.name, r.engine, r.checker, r.cube)
        })
    }
    if (newCategory) {
        NameDialog("New folder", "") { name ->
            newCategory = false
            if (!name.isNullOrBlank()) scope.launch { app.positions.createCategory(name); refresh++ }
        }
    }
    renaming?.let { c ->
        NameDialog("Rename folder", c.name) { name ->
            renaming = null
            if (!name.isNullOrBlank()) scope.launch { app.positions.renameCategory(c.id, name); refresh++ }
        }
    }
    deleting?.let { c ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete \"${c.name}\"?") },
            text = { Text("Its positions stay in My positions (in their other folders, or in none).") },
            confirmButton = { TextButton(onClick = { deleting = null; scope.launch { app.positions.deleteCategory(c.id); refresh++ } }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
    if (exporting) {
        ExportDialog(categories.orEmpty(), uncategorized, onDismiss = { exporting = false }) { ids ->
            exporting = false
            scope.launch {
                val text = app.positions.export(ids)
                val names = categories.orEmpty().filter { it.id in ids }.map { it.name }
                sharePositions(if (names.size == 1) names.single() else "My positions", text)
            }
        }
    }
    // An XGID or GNU ID typed or pasted: saved like a position from Analyze Position (analyzed after saving).
    if (importingId) {
        PositionIdImportDialog(onDismiss = { importingId = false }) { text ->
            runCatching { StudyPosition.parse(text) }.fold(
                onSuccess = { savingImported = it; null },
                onFailure = { it.message ?: "Could not read that position." },
            )
        }
    }
    savingImported?.let { SaveToPositionsDialog(app, it, "Imported XGID", onSaved = { refresh++ }) { savingImported = null } }
    importing?.let { preview ->
        val asSet = importingText?.let { text -> { importing = null; app.pendingSet.value = com.boldblot.backgammonplyground.PendingSet(text) } }
        ImportDialog(preview, onDismiss = { importing = null }, onAsSet = asSet) { cats, other ->
            importing = null
            scope.launch {
                val (added, refused) = app.positions.import(preview, cats, other)
                val full = if (refused == 0) "" else
                    " $refused left out: ${com.boldblot.backgammonplyground.data.PositionsRepository.fullText(app.settings.settings.first().positionsMax)}"
                showMessage("Imported $added new position${if (added == 1) "" else "s"}.$full")
                refresh++
            }
        }
    }
}

/** A row of the tree on the left of the My positions window; [menu] is what the right button offers. */
@Composable
private fun TreeRow(
    name: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Something is dragged over it. */
    over: Boolean = false,
    menu: (@Composable (close: () -> Unit) -> Unit)? = null,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier.fillMaxWidth()
                .background(
                    if (over) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    else if (selected) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                )
                .rowPointer(onPress = { _, _ -> onClick() }, onMenu = { if (menu != null) { onClick(); open = true } })
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$count", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (menu != null) DropdownMenu(open, onDismissRequest = { open = false }, atPointer = true) { menu { open = false } }
    }
}

@Composable
private fun NameDialog(title: String, initial: String, onDone: (String?) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = { onDone(null) },
        title = { Text(title) },
        text = { OutlinedTextField(value = name, onValueChange = { name = it.take(40) }, singleLine = true, label = { Text("Name") }) },
        confirmButton = { TextButton(onClick = { onDone(name) }, enabled = name.isNotBlank()) { Text("OK") } },
        dismissButton = { TextButton(onClick = { onDone(null) }) { Text("Cancel") } },
    )
}

@Composable
private fun ExportDialog(categories: List<CategoryCount>, uncategorized: Int, onDismiss: () -> Unit, onExport: (List<Long>) -> Unit) {
    var chosen by remember { mutableStateOf(categories.filter { it.count > 0 }.map { it.id }.toSet()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export positions") },
        text = {
            Column(Modifier.desktopVerticalScroll()) {
                Text(
                    "A text file with the positions, one XGID per line (no analysis, notes or answers). " +
                        "PlyGround, XG and other programs read it.",
                    style = MaterialTheme.typography.bodySmall,
                )
                categories.filter { it.count > 0 }.forEach { c ->
                    CheckRow("${c.name} (${c.count})", c.id in chosen) { chosen = if (c.id in chosen) chosen - c.id else chosen + c.id }
                }
                if (uncategorized > 0) {
                    CheckRow("No folder ($uncategorized)", UNCATEGORIZED in chosen) {
                        chosen = if (UNCATEGORIZED in chosen) chosen - UNCATEGORIZED else chosen + UNCATEGORIZED
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onExport(chosen.toList()) }, enabled = chosen.isNotEmpty()) { Text("Export") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun ImportDialog(
    preview: ImportPreview, onDismiss: () -> Unit,
    /** A plain list of IDs: make a set of it in the Match Library instead (null: a positions file). */
    onAsSet: (() -> Unit)? = null,
    onImport: (Set<String>, String?) -> Unit,
) {
    var chosen by remember { mutableStateOf(preview.categories.toSet()) }
    var other by remember { mutableStateOf("Imported") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import positions") },
        text = {
            Column(Modifier.desktopVerticalScroll()) {
                Text(
                    "${preview.positions.size} position${if (preview.positions.size == 1) "" else "s"}" +
                        (if (preview.skipped > 0) " (${preview.skipped} line${if (preview.skipped == 1) "" else "s"} could not be read)" else "") +
                        ". Positions you already have are not added again.",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (preview.categories.isNotEmpty()) {
                    Text("Folders to import:", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                    preview.categories.forEach { c ->
                        val n = preview.positions.count { c in it.categories }
                        CheckRow("$c ($n)", c in chosen) { chosen = if (c in chosen) chosen - c else chosen + c }
                    }
                }
                if (preview.uncategorized > 0) {
                    OutlinedTextField(
                        value = other, onValueChange = { other = it.take(40) }, singleLine = true,
                        label = { Text("Folder for the ${preview.uncategorized} without one") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onImport(chosen, other.takeIf { it.isNotBlank() }) }, enabled = preview.positions.isNotEmpty()) { Text("Import") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                if (onAsSet != null) TextButton(onClick = onAsSet, enabled = preview.positions.isNotEmpty()) { Text("Make a set") }
            }
        },
    )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox) { onToggle() }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

/** Asks where to save exported positions ([text]: one XGID per line), and writes them. */
fun sharePositions(name: String, text: String) {
    val clean = name.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifEmpty { "Positions" }
    val file = com.boldblot.backgammonplyground.FileDialogs.save("Export $name", "$clean XGIDs.txt") ?: return
    file.writeText(text)
    showMessage("Saved ${file.name}.")
}

// ---- a category's positions --------------------------------------------------------------------

@Composable
fun CategoryPositionsScreen(
    app: PlyGroundApp, shell: com.boldblot.backgammonplyground.ui.shell.ShellState, chrome: PositionsChrome, categoryId: Long?,
    /** The errors waiting in New errors, which an empty list points to. */ newErrors: Int = 0,
    refreshKey: Int = 0, onChanged: () -> Unit = {}, onOpen: (Long) -> Unit, onQuiz: (List<Long>, Set<String>) -> Unit,
) {
    var all by remember { mutableStateOf<List<SavedPosition>?>(null) }
    /** The folders of each position, for its row. */
    var folders by remember { mutableStateOf<Map<Long, List<Pair<Long, String>>>>(emptyMap()) }
    var name by remember { mutableStateOf("") }
    val settings by app.settings.settings.collectAsState(initial = Settings())
    val scope = rememberCoroutineScope()
    val kept = com.boldblot.backgammonplyground.ui.shell.rememberInTab("folder-$categoryId") { ListKept() }
    var selection by kept.selection
    // Positions to delete, waiting for the confirmation.
    var deleteIds by remember { mutableStateOf<List<Long>?>(null) }
    // Positions waiting for the folder(s) to go to: (move, ids); move = out of this folder, otherwise a copy.
    var transfer by remember { mutableStateOf<Pair<Boolean, List<Long>>?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }
    val filter = settings.positionsFilter
    val unit = LocalErrorUnit.current
    // A real folder (not All positions or No folder) can let positions go.
    val folder = categoryId?.takeIf { it != UNCATEGORIZED }
    LaunchedEffect(categoryId, reload, refreshKey) {
        name = when (categoryId) {
            null -> "All positions"
            UNCATEGORIZED -> "No folder"
            else -> app.positions.categories().firstOrNull { it.id == categoryId }?.name ?: ""
        }
        folders = foldersByPosition(app.positions.folderLinks(), app.positions.categories().map { it.id })
        all = app.positions.positions(categoryId)
        selection = selection.keepOnly(all.orEmpty().map { it.id })
    }
    // Whom they were played against is looked up in the library, once a name is typed; [opponents] null: not yet.
    var opponent by kept.opponent
    var typingOpponent by remember { mutableStateOf(false) }
    val byOpponent = opponent.isNotBlank()
    var opponents by remember(all) { mutableStateOf<Map<Pair<String, Boolean>, Set<String>>?>(null) }
    LaunchedEffect(all, byOpponent) {
        val saved = all
        if (byOpponent && saved != null && opponents == null) opponents = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            app.repository.opponentsOf(saved.mapTo(HashSet()) { it.position.xgid to it.position.doubled })
        }
    }
    val ofOpponent = remember(all, opponents, opponent) {
        if (!byOpponent) all
        else opponents?.let { known ->
            all?.filter { p -> known[p.position.xgid to p.position.doubled].orEmpty().any { com.boldblot.backgammonplyground.core.Opponent.nameMatches(it, opponent) } }
        }
    }
    val list = remember(ofOpponent, filter, settings) {
        ofOpponent?.filter { passesFilter(it, filter, settings) }?.let { l ->
            // Newest is the stored order; Biggest puts the largest error made in the game first, positions without one last
            // (newest first); the balance orders go by quiz answers right minus missed, positions never answered last.
            settings.positionsSort.sort(
                l, error = { sp -> sp.played?.let { answerError(sp.position, sp.analysis, it) } }, balance = { it.quizBalance },
                answered = { it.entity.quizRight + it.entity.quizWrong + it.entity.quizNeutral > 0 },
                grade = { it.srsGrade?.n },
            )
        }
    }
    val entries = remember(list, settings, unit, folders) { list?.map { entryOf(it, settings, unit, folders[it.id].orEmpty()) } }
    val spec = remember(all, ofOpponent, settings) {
        ofOpponent?.takeIf { !all.isNullOrEmpty() }?.let { shown ->
            FilterSpec(
                settings.labelKeys, filter.filterTo(LinkedHashSet()) { it in settings.labelKeys || Labels.isId(it) || com.boldblot.backgammonplyground.core.QuizFilter.entries.any { q -> q.key == it } },
                quiz = true, count = { f -> shown.count { passesFilter(it, f, settings) } }, total = shown.size,
            ) { f -> scope.launch { app.settings.update { it.copy(positionsFilter = f) } } }
        }
    }
    androidx.compose.runtime.DisposableEffect(spec) {
        chrome.filter = spec
        onDispose { if (chrome.filter === spec) chrome.filter = null }
    }
    fun open(id: Long) { BrowseList.ids = list.orEmpty().map { it.id }; onOpen(id) }
    /** One position goes at once, with Undo; several are asked about. */
    fun delete(ids: Set<Long>) {
        val only = ids.singleOrNull()
        if (only == null) { if (ids.isNotEmpty()) deleteIds = ids.toList(); return }
        scope.launch {
            val d = app.positions.removeForUndo(only)
            reload++; onChanged()
            if (d != null) offerUndo(scope, snackbar, "Position deleted.") { app.positions.restore(d); reload++; onChanged() }
        }
    }
    fun removeFromFolder(ids: Set<Long>) {
        val from = folder ?: return
        selection = RowSelection()
        scope.launch {
            app.positions.removeFromFolder(ids, from)
            reload++; onChanged()
            com.boldblot.backgammonplyground.showMessage("Removed ${ids.size} from \u201c$name\u201d.")
        }
    }
    // Only what the filters show of the selection is acted on.
    val chosen = remember(selection, list) { val here = list.orEmpty().mapTo(HashSet()) { it.id }; selection.selected.filterTo(LinkedHashSet()) { it in here } }
    Box(Modifier.fillMaxSize()) {
        PositionsList(
            shell, settings, entries, filtered = !all.isNullOrEmpty() && !byOpponent, empty = if (byOpponent) "No positions here from a match in the library against \u201c${opponent.trim()}\u201d." else "No positions here yet.",
            next = if (byOpponent) null else ({
                if (newErrors > 0) com.boldblot.backgammonplyground.ui.controls.Button(onClick = { shell.positionsPane = com.boldblot.backgammonplyground.ui.shell.PositionsPane.Errors }) {
                    Text(if (newErrors == 1) "1 new error to look at" else "$newErrors new errors to look at")
                } else Text("Play or review a match: its errors come to New errors, and any position can be saved from its menu.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }),
            kept = kept, onOpen = ::open, onDelete = ::delete,
            menu = { ids, close ->
                val many = if (ids.size > 1) " (${ids.size})" else ""
                DropdownMenuItem(text = { Text("Open") }, onClick = { close(); open(ids.first()) })
                com.boldblot.backgammonplyground.ui.controls.MenuDivider()
                DropdownMenuItem(text = { Text("Move to folder…$many") }, onClick = { close(); transfer = true to ids.toList() })
                DropdownMenuItem(text = { Text("Copy to folder…$many") }, onClick = { close(); transfer = false to ids.toList() })
                if (folder != null) DropdownMenuItem(text = { Text("Remove from folder$many") }, onClick = { close(); removeFromFolder(ids) })
                com.boldblot.backgammonplyground.ui.controls.MenuDivider()
                DropdownMenuItem(text = { Text("Delete$many") }, onClick = { close(); delete(ids) })
            },
            filter = spec,
            sort = {
                SortChip(com.boldblot.backgammonplyground.data.PositionsSort.entries, settings.positionsSort, { it.label }, chip = { it.short }, onSelect = { o ->
                    scope.launch { app.settings.update { it.copy(positionsSort = o) } }
                })
            },
            actions = {
                Text(
                    name + (list?.let { " (${it.size})" } ?: ""), style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                com.boldblot.backgammonplyground.ui.home.OpponentField(opponent, { opponent = it }, Modifier.onFocusChanged { typingOpponent = it.hasFocus })
                // A quiz takes a folder and its labels; it knows no opponents.
                ToolButton(Icons.Default.School, "Quiz", enabled = !list.isNullOrEmpty() && !byOpponent) { onQuiz(listOfNotNull(categoryId), filter) }
                ToolButton(Icons.AutoMirrored.Filled.DriveFileMove, "Move", enabled = chosen.isNotEmpty()) { transfer = true to chosen.toList() }
                ToolButton(Icons.Default.FolderCopy, "Copy", enabled = chosen.isNotEmpty()) { transfer = false to chosen.toList() }
                ToolButton(Icons.Default.Delete, "Delete", enabled = chosen.isNotEmpty()) { delete(chosen) }
                if (folder != null) ToolButton(Icons.Default.FolderOff, "Remove from folder", enabled = chosen.isNotEmpty()) { removeFromFolder(chosen) }
            },
            drag = chrome.drag, focusList = { !typingOpponent },
        ) { id, number ->
            val p = list?.firstOrNull { it.id == id } ?: return@PositionsList
            PositionPreview(
                settings, number, p.position, p.analysis, p.played, p.answer,
                // In the list its row has them.
                top = if (!shell.lists.tiles) null else ({ FolderNames(app, p.id, list, onOpen = { shell.openPositions(PositionsPane.Folder(it)) }) }),
            ) { show ->
                LabelTags(settings.visible(p.labels))
                if (p.entity.note.isNotBlank()) Text(p.entity.note, style = MaterialTheme.typography.bodyMedium)
                Text(
                    listOfNotNull(p.entity.source.ifBlank { null }, dateText(p.entity.savedAt).ifBlank { null }).joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                QuizHistory(p, show)
                nextReview(app, p.id, settings)?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        androidx.compose.material3.SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
    transfer?.let { (move, ids) ->
        CategoriesDialog(
            app, initial = emptySet(), positionId = null, exclude = folder,
            title = "${if (move) "Move" else "Copy"} ${ids.size} to folder", onDismiss = { transfer = null },
        ) { to, _ ->
            transfer = null
            if (to.isEmpty()) return@CategoriesDialog
            selection = RowSelection()
            scope.launch {
                if (move) app.positions.moveToFolders(ids, folder, to) else app.positions.addToFolders(ids, to)
                reload++; onChanged()
                val names = app.positions.categories().filter { it.id in to }.joinToString { "\u201c${it.name}\u201d" }
                com.boldblot.backgammonplyground.AppLog.i("My positions: ${if (move) "moved" else "copied"} ${ids.size} from folder $folder to $to")
                com.boldblot.backgammonplyground.showMessage("${if (!move) "Copied" else if (folder == null) "Added" else "Moved"} ${ids.size} to $names.")
            }
        }
    }
    deleteIds?.let { ids ->
        val n = ids.size
        AlertDialog(
            onDismissRequest = { deleteIds = null },
            title = { Text("Delete $n position${if (n == 1) "" else "s"}?") },
            text = { Text("They leave My positions and all their folders. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteIds = null
                    selection = RowSelection()
                    scope.launch {
                        ids.forEach { app.positions.remove(it) }
                        reload++
                        onChanged()
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteIds = null }) { Text("Cancel") } },
        )
    }
}

/** "Next review: …" by the FSRS schedule; null for a position never answered. */
@Composable
internal fun nextReview(app: PlyGroundApp, id: Long, settings: Settings): String? {
    val text by produceState<String?>(null, id, settings.srsRetention) {
        val zone = java.time.ZoneId.systemDefault()
        value = app.positions.srsStates()[id]?.let { st ->
            val day = Fsrs.dueDay(st, settings.srsRetention, zone)
            if (!day.isAfter(java.time.LocalDate.now(zone))) "Next review: due now"
            else "Next review: " + com.boldblot.backgammonplyground.ui.components.dateText(day)
        }
    }
    return text
}

internal fun dateText(at: Long): String = if (at <= 0) "" else com.boldblot.backgammonplyground.ui.components.dateText(at)

/** A saved position as a row of the table or a tile. */
internal fun entryOf(p: SavedPosition, settings: Settings, unit: ErrorUnit, folders: List<Pair<Long, String>> = emptyList()): PosEntry {
    val sp = p.position
    val s = sp.setup
    val error = p.played?.let { answerError(sp, p.analysis, it) }?.takeIf { it >= 0.0005f * factorOf(sp) }
    val title = (sp.dice?.let { "$it  " } ?: "") + when {
        p.played != null -> answerText(sp, p.played!!)
        sp.dice != null -> "To play"
        sp.doubled -> "You are doubled"
        else -> "Cube decision"
    }
    return PosEntry(
        p.id, sp.board, listOfNotNull(sp.dice?.let { DiceView(Player.HUMAN, it.highFirst) }), s.cube, sp.doubled, title,
        error?.let { err(-it / factorOf(sp), unit) }, XgRules.severity(error ?: 0f),
        scoreText(s.matchLength, s.score.toList().toIntArray(), s.crawford, s.cube.value), settings.visible(p.labels).toList(), p.entity.savedAt,
        about = p.entity.source, note = p.entity.note,
        quiz = p.entity.lastRight?.let { "Last quiz: " + lastQuizText(p) + lastAnswerErrorText(p, unit) }, verdict = lastVerdict(p),
        counts = QuizCounts(p.entity.quizRight, p.entity.quizNeutral, p.entity.quizWrong).takeIf { it.right + it.neutral + it.missed > 0 },
        folders = folders,
    )
}

/**
 * A saved position in a list (the template of every list of My positions, see [ListRow]): the play and its error,
 * the match and the opponent, the score and the cube, the date saved; then the note, my answer, the labels and the
 * quiz lines.
 */
@Composable
internal fun PositionRow(
    p: SavedPosition, settings: Settings,
    /** Selecting: null = not selecting; else whether this row is selected (a checkbox shows). */
    selection: Boolean? = null,
    onLongClick: (() -> Unit)? = null,
    /** In a quiz's results: the verdict on the last answer to it (a green check, a grey dash or a red X on the right). */
    quizAnswer: QuizVerdict? = null,
    /** Small buttons in the bottom right corner (Learned: put back, delete; a folder: delete). */
    actions: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)? = null,
    /** A line after the note (a set's: the analysis's best answer). */
    extra: String? = null,
    /** What the right button offers. */
    menu: (@Composable androidx.compose.foundation.layout.ColumnScope.(close: () -> Unit) -> Unit)? = null,
    onClick: () -> Unit,
) {
    val sp = p.position
    val s = sp.setup
    val unit = LocalErrorUnit.current
    val colors = boardColorsFor(settings)
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val small = MaterialTheme.typography.bodySmall
    val played = p.played
    val error = played?.let { answerError(sp, p.analysis, it) }
    val title = (sp.dice?.let { "$it  " } ?: "") + when {
        played != null -> answerText(sp, played)
        sp.dice != null -> "To play"
        sp.doubled -> "You are doubled"
        else -> "Cube decision"
    }
    ListRow(
        selected = selection, onClick = onClick, onLongClick = onLongClick, menu = menu,
        board = { m ->
            BoardView(
                board = sp.board, modifier = m, colors = colors,
                mirrored = settings.mirrorBoard, dice = listOfNotNull(sp.dice?.let { DiceView(Player.HUMAN, it.highFirst) }),
                cube = s.cube, cubeOffered = sp.doubled, showNumbers = false,
            )
        },
        title = title,
        pill = error?.takeIf { it >= 0.0005f * factorOf(sp) }?.let { e ->
            { com.boldblot.backgammonplyground.ui.components.ErrorPill(err(-e / factorOf(sp), unit), XgRules.severity(e), mono = true) }
        },
        trailing = quizAnswer?.let { v ->
            {
                Icon(
                    when (v) { QuizVerdict.RIGHT -> Icons.Default.Check; QuizVerdict.NEUTRAL -> Icons.Default.Remove; QuizVerdict.WRONG -> Icons.Default.Close },
                    when (v) { QuizVerdict.RIGHT -> "Right"; QuizVerdict.NEUTRAL -> "Neutral"; QuizVerdict.WRONG -> "Missed" },
                    Modifier.padding(start = 6.dp).size(28.dp), tint = verdictColor(v),
                )
            }
        },
        actions = actions,
        // The tags under the board, across the row.
        footer = settings.visible(p.labels).takeIf { it.isNotEmpty() }?.let { tags -> { LabelTags(tags) } },
    ) {
        val match = s.matchLength != 0
        Text(
            if (match) "${s.matchLength}-pt match" else "Unlimited",
            style = small, color = grey, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        val cube = when {
            s.cube.value == 1 -> "cube 1"
            s.cube.centred -> "cube ${s.cube.value} in the middle"
            s.cube.owner == Player.HUMAN -> "you own the cube at ${s.cube.value}"
            else -> "the opponent owns the cube at ${s.cube.value}"
        }
        com.boldblot.backgammonplyground.ui.components.ScoreText(
            "", s.score.toList().takeIf { match }, (if (match && s.crawford) "Crawford · " else "") + cube, colors,
            style = small, color = grey, maxLines = 1, matchLength = s.matchLength,
        )
        if (p.entity.savedAt > 0) Text(com.boldblot.backgammonplyground.ui.components.dateText(p.entity.savedAt), style = small, color = grey, maxLines = 1)
        if (p.entity.note.isNotBlank()) {
            Text(p.entity.note, style = small, maxLines = 2, overflow = TextOverflow.Ellipsis, color = grey)
        }
        extra?.let { Text(it, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        p.answer?.let { Text("My answer: ${answerText(sp, it)}", style = MaterialTheme.typography.labelSmall) }
        p.entity.lastRight?.let {
            Text(
                "Last quiz: " + (p.lastAnswer?.let { a -> "${answerText(sp, a)} · " } ?: "") + lastQuizText(p) + lastAnswerErrorText(p, unit),
                style = MaterialTheme.typography.labelSmall, color = verdictColor(lastVerdict(p)),
            )
        }
        if (p.entity.quizRight + p.entity.quizWrong + p.entity.quizNeutral > 0) {
            Text("Quiz: ${quizCountText(p)}", style = MaterialTheme.typography.labelSmall, color = grey)
        }
    }
}

// ---- one position --------------------------------------------------------------------------------

/**
 * What the Temperature map is about on a position's own screen: before its roll, and after the play selected in
 * the analysis (else the one played in the game). [p] is turned so that the player who decides is at the bottom.
 */
private fun detailRequest(p: SavedPosition, selected: Int?, source: String, mode: TempMode): TempRequest {
    val sp = p.position
    val move = sp.dice?.let { p.analysis?.checker?.candidates?.getOrNull(selected ?: -1)?.move ?: p.played?.move }
    return TempRequest(
        beforeScene(sp.board, sp.ctx(), sp.dice, names = false), move?.let { afterScene(sp.board, sp.ctx(), it, names = false) },
        "Before roll", source, startAfter = true, mode = mode,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PositionDetailScreen(
    app: PlyGroundApp, id: Long, onBack: () -> Unit, onSettings: () -> Unit = {},
    /** Opens another position of the list this one was opened from ([BrowseList]) in its place. */
    onStep: ((Long) -> Unit)? = null,
    /** A position of this set of the Match Library ([id] is its card id): no folders, labels or answers of My positions. */
    setId: Long? = null,
) {
    val scope = rememberCoroutineScope()
    val settings by app.settings.settings.collectAsState(initial = Settings())
    var refresh by remember { mutableIntStateOf(0) }
    var p by remember { mutableStateOf<SavedPosition?>(null) }
    var selected by remember { mutableStateOf<Int?>(0) }
    var analyzing by remember { mutableStateOf(false) }
    var noting by remember { mutableStateOf(false) }
    var answering by remember { mutableStateOf(false) }
    var settingPlayed by remember { mutableStateOf(false) }
    var filing by remember { mutableStateOf(false) }
    var puttingBack by remember { mutableStateOf(false) }
    var labelling by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    var reanalyzing by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }
    val capture = rememberBoardCapture()
    var savingToMine by remember { mutableStateOf(false) }
    val inSet = setId != null
    LaunchedEffect(id, refresh) { p = if (setId != null) app.sets.cards(setId).firstOrNull { it.id == id } else app.positions.position(id) }
    /** Analyzes the position with [r]'s engine and depths, or as in Settings → Analysis without [r]. */
    fun analyze(r: ReanalyzeRequest? = null) {
        val cur = p ?: return
        analyzing = true
        scope.launch {
            val s = app.settings.settings.first()
            runCatching {
                if (r == null) analyzePosition(app, cur.position, s, Waiting.ANALYSIS, keep = keepMoves(cur))
                else analyzePosition(app, cur.position, r.engine, r.checker, r.cube, Waiting.ANALYSIS, keep = keepMoves(cur))
            }
                .onSuccess { if (setId != null) app.sets.setAnalysis(cur.id, it) else app.positions.setAnalysis(cur.id, it); refresh++ }
                .onFailure { com.boldblot.backgammonplyground.showMessage("Analysis failed: ${it.message}") }
            analyzing = false
        }
    }
    // The play marked (played in the game, else my answer) is the one selected, its arrows on the board.
    LaunchedEffect(p?.analysis, p?.played, p?.answer) {
        val cur = p ?: return@LaunchedEffect
        val ch = cur.analysis?.checker ?: return@LaunchedEffect
        val m = cur.played?.move ?: cur.answer?.move ?: return@LaunchedEffect
        val target = cur.position.board.applyMove(Player.HUMAN, m)
        ch.candidates.indexOfFirst { cur.position.board.applyMove(Player.HUMAN, it.move) == target }.takeIf { it >= 0 }?.let { selected = it }
    }
    /** A play just set (played or my answer) that the analysis has not searched as deeply as the best: analyze again with it. */
    fun deepen(ans: MyAnswer?) {
        val cur = p ?: return
        val m = ans?.move ?: return
        val ch = cur.analysis?.checker ?: return
        // [p] holds the answer just saved, so the new analysis keeps both plays.
        if (ch.candidates.isNotEmpty() && !searchedDeeply(cur.position, ch, m) && !analyzing) analyze()
    }
    /** Deep dive of this position, as from the bar. */
    fun dive() {
        p?.let { cur ->
            val req = com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest.preset(cur.position, cur.analysis, cur.played, cur.lastAnswer)
            if (req != null) app.pendingDeepDive.value = req
            else com.boldblot.backgammonplyground.showMessage("Analyzing the position; try again when it is done.")
        }
    }
    var view by remember { mutableStateOf(ReviewView.ARROWS) }
    // Learning tools: the practice takes the side panel (stepping to another position closes it); the Temperature map has a window.
    val temp = com.boldblot.backgammonplyground.ui.learning.rememberTempMap(app)
    LaunchedEffect(id) { temp.close() }
    val workTab = com.boldblot.backgammonplyground.ui.shell.LocalTab.current
    LaunchedEffect(id, p?.id) {
        if (workTab?.kind != com.boldblot.backgammonplyground.ui.shell.TabKind.POSITION) return@LaunchedEffect
        p?.takeIf { it.id == id }?.let { workTab.title = com.boldblot.backgammonplyground.ui.shell.positionTitle(it.position) }
        workTab.place = "positions/item/$id"
    }
    val source = if (setId != null) "set card $id" else "my positions, position $id"
    com.boldblot.backgammonplyground.ui.learning.RegisterLearning(
        temp, settings.tempDepth,
        p?.let { detailRequest(it, selected, source, TempMode.MAP) }, p?.let { detailRequest(it, selected, source, TempMode.PRACTICE) },
        p?.let { detailRequest(it, selected, source, TempMode.HITS) },
    )
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    RegisterCommand(Cmd.MET_TABLE, enabled = p != null) {
        p?.position?.setup?.let { s ->
            val away = if (s.matchLength > 0) (s.matchLength - s.score[Player.HUMAN]) to (s.matchLength - s.score[Player.CPU]) else null
            shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(away, postCrawford = away != null && !s.crawford && minOf(away.first, away.second) == 1)
        }
    }
    // A position saved without analysis (an import) is analyzed when opened.
    LaunchedEffect(p?.id, p?.analysis == null) { if (p != null && p?.analysis == null && !analyzing) analyze() }
    RegisterCommand(Cmd.ANALYZE_AGAIN, enabled = p != null && !analyzing) { reanalyzing = true }
    RegisterCommand(Cmd.DEEP_DIVE, enabled = p != null) { dive() }
    // Only a set's position is not in My positions already.
    if (inSet) RegisterCommand(Cmd.SAVE_POSITION, enabled = p != null) { savingToMine = true }
    run {
        val cur = p ?: return
        // What was played in the game and my answer, each marked at its error level.
        ShareCommands(
            PositionIds.toXgid(cur.position.setup.copy(doubled = cur.position.doubled)),
            com.boldblot.backgammonplyground.ui.review.PositionShare.title(cur.position, com.boldblot.backgammonplyground.ui.components.LocalScoreAway.current),
            cur.analysis?.let { com.boldblot.backgammonplyground.ui.review.PositionShare.marked(cur.position, it, cur.played, cur.answer) }.orEmpty(),
            capture,
            analysisLabel = cur.analysis?.let { a -> a.label.ifBlank { a.checker?.label ?: a.cube?.label ?: "" } }?.ifBlank { null },
            noAnalysis = {
                showMessage("Analyzing the position; save it again when it is done.")
                if (!analyzing) analyze()
            },
        )
        val sp = cur.position
        val a = cur.analysis
        val colors = boardColorsFor(settings)
        // The play selected, for After (the board after it) and the played / best bar.
        val selMove = a?.checker?.candidates?.getOrNull(selected ?: -1)?.move
        val after = view.after && selMove != null
        val shown = if (after) sp.board.applyMove(Player.HUMAN, selMove!!) else sp.board
        // The selected play's arrows take the colour of its error level, as in the review.
        val arrows = a?.checker?.let { ch ->
            ch.candidates.getOrNull(selected ?: -1)?.let {
                arrowsFor(Player.HUMAN, it.move, ArrowColors.forSeverity(XgRules.severity((ch.bestEquity - it.equity) * factorOf(sp))))
            }
        }.orEmpty()
            val board: @Composable (Modifier) -> Unit = { m ->
                val study = temp.board().takeIf { temp.shown }
                BoardWithNames(positionNames(LocalPlayerName.current), sp.setup.matchLength, sp.setup.score, colors, TurnMark(Player.HUMAN, sp.doubled).takeIf { !after }) {
                    com.boldblot.backgammonplyground.ui.shell.BoardMenu { onRightClick -> if (study != null) BoardView(
                        // The Temperature map's position, or a roll's play, in place of the saved one.
                        board = study.board, modifier = m.then(capture.modifier), colors = colors, mirrored = settings.mirrorBoard,
                        dice = listOfNotNull(study.dice), cube = study.cube, crawford = study.crawford, crawfordSign = settings.crawfordSign,
                        dmp = study.dmp, pips = listOf(study.board.pipCount(Player.HUMAN), study.board.pipCount(Player.CPU)), onRightClick = onRightClick,
                    ) else BoardView(
                        board = shown, modifier = m.then(capture.modifier), colors = colors, mirrored = settings.mirrorBoard,
                        dice = listOfNotNull(sp.dice?.takeIf { !after }?.let { DiceView(Player.HUMAN, it.highFirst) }),
                        cube = sp.setup.cube, cubeOffered = sp.doubled,
                        pips = listOf(shown.pipCount(Player.HUMAN), shown.pipCount(Player.CPU)),
                        arrows = if (view.arrows) arrows else emptyList(), arrowsAfter = after, onRightClick = onRightClick,
                    ) }
                }
            }
            val favourite by produceState(false, cur.id, refresh) { value = if (inSet) false else app.positions.isFavourite(cur.id) }
            val learned = cur.entity.learnedAt != null
            // The played move and the best (side by side), as in New errors.
            val ch0 = a?.checker
            val playedIdx = cur.played?.move?.let { m -> ch0?.candidates?.indexOfFirst { runCatching { sp.board.applyMove(Player.HUMAN, it.move) == sp.board.applyMove(Player.HUMAN, m) }.getOrDefault(false) } }?.takeIf { it >= 0 }
            val playedErr = playedIdx?.let { i -> ch0?.let { ((it.candidates.first().equity - it.candidates[i].equity) * factorOf(sp)).toFloat() } }
            /** A tap on a play's line shows it on the board (selected in the analysis), as a tap in the list does. */
            fun show(m: Move?) {
                val ch = a?.checker ?: return
                val target = m?.let { sp.board.applyMove(Player.HUMAN, it) } ?: return
                val i = ch.candidates.indexOfFirst { sp.board.applyMove(Player.HUMAN, it.move) == target }
                if (i >= 0) selected = i else com.boldblot.backgammonplyground.showMessage("That play is not in the analysis.")
            }
            val playedBest: @Composable () -> Unit = {
                if (settings.showPlayedBest && ch0 != null && ch0.candidates.isNotEmpty()) {
                    val best = ch0.candidates.first()
                    val pc = playedIdx?.let { ch0.candidates[it] }
                    com.boldblot.backgammonplyground.ui.components.PlayedBestBar(
                        playedText = pc?.let { com.boldblot.backgammonplyground.core.MoveNotation.format(sp.board, Player.HUMAN, it.move) } ?: "not known",
                        playedError = playedErr, playedSeverity = playedErr?.let { XgRules.severity(it) } ?: com.boldblot.backgammonplyground.core.Severity.NONE,
                        bestText = com.boldblot.backgammonplyground.core.MoveNotation.format(sp.board, Player.HUMAN, best.move), bestEquity = best.equity.toFloat(),
                        modifier = Modifier.padding(top = 4.dp),
                        onPlayed = playedIdx?.let { i -> { selected = i } }, onBest = { selected = 0 },
                    )
                }
            }
            val learnedToggle = {
                if (learned) puttingBack = true else {
                    scope.launch { app.positions.learn(cur.id, settings.learnedKeep); refresh++ }
                    com.boldblot.backgammonplyground.showMessage("Moved to Learned")
                }
            }
            // A set's position is not in My positions: it has nothing to learn or delete.
            if (!inSet) {
                // Learned: on for the positions in Learned. Turning it on sends the position there (out of the quiz and
                // the folder counts); turning it off puts it back in My positions, in the folders it was in.
                RegisterCommand(Cmd.LEARNED, enabled = !favourite, checked = learned) { learnedToggle() }
                RegisterCommand(Cmd.DELETE_POSITION) { removing = true }
            }
            // Under the board what changes the board: the view and ‹ n / N ›.
            val underBoard: @Composable () -> Unit = {
                FlowRow(
                    Modifier.fillMaxWidth(), itemVerticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChipGapH, Alignment.CenterHorizontally),
                ) {
                    ReviewViewChips(view, selMove != null, { view = it }, null)
                    val at = BrowseList.ids.indexOf(id)
                    if (at >= 0 && onStep != null) Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onStep(BrowseList.ids[at - 1]) }, enabled = at > 0) { Icon(Icons.AutoMirrored.Filled.NavigateBefore, "Previous") }
                        Text("${at + 1} / ${BrowseList.ids.size}", style = MaterialTheme.typography.titleSmall)
                        IconButton(onClick = { onStep(BrowseList.ids[at + 1]) }, enabled = at < BrowseList.ids.size - 1) { Icon(Icons.AutoMirrored.Filled.NavigateNext, "Next") }
                    }
                }
            }
            // The details, in New errors' order: what was played, the context, the analysis; then what My positions adds.
            val details: @Composable () -> Unit = {
                // As New errors' "You: …": the move played and its error first.
                if (cur.played != null) Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Played: ${answerText(sp, cur.played!!)}" + (sp.dice?.let { "  ($it)" } ?: ""), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    if (playedErr != null) com.boldblot.backgammonplyground.ui.components.SeverityBadge(XgRules.severity(playedErr), playedErr, factor = factorOf(sp))
                }
                ContextText(sp, colors, style = MaterialTheme.typography.labelMedium)
                Text(
                    listOfNotNull(cur.entity.source.ifBlank { null }, a?.label?.ifBlank { null }).joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                QuizHistory(cur, ::show)
                // Chips on one line (they wrap to a second row only with a very large font).
                if (!inSet) FlowRow(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
                    FilterChip(
                        selected = false, onClick = { answering = true }, enabled = a != null,
                        leadingIcon = { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) },
                        label = { Text("Set my answer", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = false, onClick = { noting = true },
                        leadingIcon = { Icon(Icons.Default.Edit, null, Modifier.size(18.dp)) },
                        label = { Text("Note", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = false, onClick = { filing = true },
                        leadingIcon = { Icon(Icons.Default.Folder, null, Modifier.size(18.dp)) },
                        label = { Text("Folders", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = false, onClick = { labelling = true },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Label, null, Modifier.size(18.dp)) },
                        label = { Text("Labels", maxLines = 1, softWrap = false) },
                    )
                    // The star: in Favourites, which keeps it out of Learned.
                    FilterChip(
                        selected = favourite,
                        onClick = { scope.launch { app.positions.setFavourite(cur.id, !favourite); refresh++ } },
                        leadingIcon = { Icon(if (favourite) Icons.Default.Star else Icons.Default.StarBorder, null, Modifier.size(18.dp)) },
                        label = { Text("Favourite", maxLines = 1, softWrap = false) },
                    )
                    // A new position from this one: Analyze Position with it set up; this one stays as it is.
                    FilterChip(
                        selected = false,
                        onClick = {
                            val xgid = PositionIds.toXgid(cur.position.setup.copy(doubled = cur.position.doubled))
                            com.boldblot.backgammonplyground.AppLog.i("My positions: modify position ${cur.id}, $xgid")
                            app.pendingAnalyze.value = xgid
                        },
                        leadingIcon = { Icon(Icons.Default.Edit, null, Modifier.size(18.dp)) },
                        label = { Text("Modify position", maxLines = 1, softWrap = false) },
                    )
                }
                if (!inSet) LabelTags(settings.visible(cur.labels), Modifier.padding(bottom = 4.dp)) { labelling = true }
            }
            // Plays picked together for Evaluate; Esc drops them.
            val picked = remember(cur.id) { com.boldblot.backgammonplyground.ui.components.PickedPlays() }
            com.boldblot.backgammonplyground.BackHandler(enabled = picked.rows.selected.isNotEmpty()) { picked.clear() }
            fun evaluate(r: ReanalyzeRequest, moves: List<Move>) {
                val pa = a ?: return
                val ch = pa.checker ?: return
                if (analyzing || moves.isEmpty()) return
                analyzing = true
                scope.launch {
                    runCatching {
                        val new = evaluateMoves(app, r.engine, sp.board, Player.HUMAN, sp.ctx(), ch, moves, r.checker)
                        if (new == null) com.boldblot.backgammonplyground.showMessage("Stopped.")
                        else if (setId != null) app.sets.setAnalysis(cur.id, pa.copy(checker = new)) else app.positions.setAnalysis(cur.id, pa.copy(checker = new))
                    }.onFailure { com.boldblot.backgammonplyground.showMessage("Evaluation failed: ${it.message}") }
                    analyzing = false
                    selected = null
                    refresh++
                }
            }
            val analysisTab: @Composable () -> Unit = {
                when {
                    a?.checker != null -> {
                        if (a.checker.candidates.isEmpty()) Text("No legal move with this roll.")
                        fun indexOf(m: Move) = a.checker.candidates.indexOfFirst { sp.board.applyMove(Player.HUMAN, it.move) == sp.board.applyMove(Player.HUMAN, m) }
                        val mine = cur.answer?.move?.let(::indexOf)
                        val played = cur.played?.move?.let(::indexOf)
                        val several = picked.moves(a.checker)
                        com.boldblot.backgammonplyground.ui.components.EvaluateLine(several.size, !analyzing, settings, sp.setup.matchLength > 0) { evaluate(it, several) }
                        CandidateList(
                            board = sp.board, player = Player.HUMAN, analysis = a.checker, factor = factorOf(sp),
                            highlightIndex = played?.takeIf { it >= 0 }, maxRows = 10, selectedIndex = selected, detailed = true,
                            moverColor = colors.human, opponentColor = colors.cpu, moverRim = colors.humanRim, opponentRim = colors.cpuRim,
                            onSelect = { i, _ -> picked.click(a.checker, i, selected); selected = if (selected == i) null else i },
                            marked = picked.indices(a.checker),
                            onMultiSelect = { i, ctrl, shift, listed -> selected = if (picked.press(a.checker, i, ctrl, shift, listed, selected)) i else null },
                            onLevel = { i, level -> evaluate(com.boldblot.backgammonplyground.ui.components.levelRequest(settings, sp.setup.matchLength > 0, level), picked.targets(a.checker, i)) },
                            levels = com.boldblot.backgammonplyground.ui.components.evaluationLevels(sp.setup.matchLength > 0 && settings.analysisEngine.current == com.boldblot.backgammonplyground.core.EngineKind.PURETD),
                            checkIndex = mine?.takeIf { it >= 0 }, playedLabel = "played",
                            onDeepen = { _, c ->
                                if (c.plies == a.checker.candidates.first().plies) com.boldblot.backgammonplyground.showMessage("That play is already searched to full depth.")
                                else if (!analyzing) {
                                    analyzing = true
                                    scope.launch {
                                        runCatching {
                                            val new = deepenMove(app, null, sp.board, Player.HUMAN, sp.ctx(), sp.dice!!, a.checker, c.move, settings.cubeDepth(sp.setup.matchLength > 0).code)
                                            val pa = a.copy(checker = new)
                                            if (setId != null) app.sets.setAnalysis(cur.id, pa) else app.positions.setAnalysis(cur.id, pa)
                                        }.onFailure { com.boldblot.backgammonplyground.showMessage("Analysis failed: ${it.message}") }
                                        analyzing = false
                                        refresh++
                                    }
                                }
                            },
                        )
                    }
                    a?.cube != null -> CubeTable(a.cube, if (sp.doubled) DecisionKind.TAKE else null, factorOf(sp), sp.beavers, mine = cur.answer?.cube, played = cur.played?.cube, colors = colors, rollerHuman = !sp.doubled, mineAnswer = cur.answer?.expect, playedAnswer = cur.played?.expect, situation = CubeSituation(sp.board, sp.ctx()))
                }
                Spacer(Modifier.height(6.dp))
                // What was played in the game (set by hand when the position came without it).
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Played in the game: " + (cur.played?.let { answerWithError(sp, a, it, LocalErrorUnit.current) } ?: "not known"),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).clickable(enabled = cur.played?.move != null) { show(cur.played?.move) },
                    )
                    if (!inSet) TextButton(onClick = { settingPlayed = true }) { Text(if (cur.played == null) "Set" else "Change") }
                }
                cur.answer?.let { Text("★ My answer: ${answerText(sp, it)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp)) }
            }
            BoardAndPanel(
                panelRight = settings.railRight, board = { m -> board(m) }, under = { underBoard() },
                views = com.boldblot.backgammonplyground.ui.shell.practiceTab(temp, shell), onView = { temp.front = false },
            ) {
                if (temp.shown) {
                    com.boldblot.backgammonplyground.ui.learning.TempMapPanel(temp, settings, Modifier.fillMaxSize())
                    return@BoardAndPanel
                }
                if (!inSet) FolderNames(app, cur.id, refresh, onOpen = { shell.openPositions(PositionsPane.Folder(it)) }, Modifier.padding(bottom = 2.dp))
                playedBest()
                com.boldblot.backgammonplyground.ui.components.PanelTabs(listOf("Analysis", "Details"), tab) { tab = it }
                Column(Modifier.weight(1f).desktopVerticalScroll().padding(end = 10.dp)) { if (tab == 0) analysisTab() else details() }
            }
        if (noting) {
            NoteDialog(cur.entity.note) { note ->
                noting = false
                if (note != null) scope.launch { app.positions.setNote(cur.id, note); refresh++ }
            }
        }
        if (answering && a != null) {
            AnswerDialog(sp, a.checker, cur.answer, onDismiss = { answering = false }) { ans ->
                answering = false
                scope.launch { app.positions.setAnswer(cur.id, ans); p = app.positions.position(cur.id); refresh++; deepen(ans) }
            }
        }
        if (settingPlayed) {
            AnswerDialog(
                sp, a?.checker, cur.played, onDismiss = { settingPlayed = false },
                title = "Played in the game", help = "What was played in the game this position comes from, for reference.",
                clearLabel = "Not known",
            ) { ans ->
                settingPlayed = false
                scope.launch { app.positions.setPlayed(cur.id, ans); p = app.positions.position(cur.id); refresh++; deepen(ans) }
            }
        }
        if (puttingBack) {
            PutBackDialog(1, onDismiss = { puttingBack = false }) { reset ->
                puttingBack = false
                scope.launch { app.positions.unlearn(listOf(cur.id), reset); refresh++ }
                showMessage("Back in My positions")
            }
        }
        if (filing) {
            CategoriesDialog(app, initial = null, positionId = cur.id, onDismiss = { filing = false }) { ids, _ ->
                filing = false
                scope.launch { app.positions.setCategories(cur.id, ids); refresh++ }
            }
        }
        if (labelling) {
            LabelsDialog(settings.labelKeys, settings.visible(cur.labels), onDismiss = { labelling = false }) { chosen ->
                labelling = false
                // Labels turned off in Settings stay on the position, hidden.
                val hidden = cur.labels - settings.labelKeys.toSet()
                scope.launch { app.positions.setLabels(cur.id, chosen + hidden); refresh++ }
            }
        }
        if (reanalyzing) {
            ReanalyzeDialog(settings, gameNumber = null, onDismiss = { reanalyzing = false }, match = (p?.position?.ctx()?.matchLength ?: 0) > 0, only = p?.position?.let(::kindOf), onStart = { reanalyzing = false; analyze(it) })
        }
        if (savingToMine) SaveToPositionsDialog(app, sp, "Set: ${cur.entity.source}", played = cur.played, analysis = cur.analysis) { savingToMine = false }
        if (removing) {
            AlertDialog(
                onDismissRequest = { removing = false },
                title = { Text("Remove this position?") },
                text = { Text("It leaves My positions and all its folders.") },
                confirmButton = { TextButton(onClick = { removing = false; scope.launch { app.positions.remove(cur.id); onBack() } }) { Text("Remove") } },
                dismissButton = { TextButton(onClick = { removing = false }) { Text("Cancel") } },
            )
        }
    }
}

@Composable
private fun NoteDialog(initial: String, onDone: (String?) -> Unit) {
    var note by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = { onDone(null) },
        title = { Text("Note") },
        text = {
            OutlinedTextField(
                value = note, onValueChange = { note = it.take(500) }, minLines = 3,
                label = { Text("Why you saved it, or where the answer comes from") }, modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onDone(note) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { onDone(null) }) { Text("Cancel") } },
    )
}

/**
 * The player's own right answer: a cube action, or a play (the engine's candidates first, then
 * every other legal play). "Engine's best" clears it.
 */
@Composable
private fun AnswerDialog(
    p: StudyPosition, checker: com.boldblot.backgammonplyground.core.CheckerAnalysis?, current: MyAnswer?,
    onDismiss: () -> Unit,
    title: String = "My answer",
    help: String = "The quiz counts your answer as the right one. Add a note to say where it comes from.",
    /** The button that clears it. */
    clearLabel: String = "Engine's best",
    onSet: (MyAnswer?) -> Unit,
) {
    val plays = remember(p) {
        val dice = p.dice ?: return@remember emptyList()
        val listed = checker?.candidates?.map { it.move }.orEmpty()
        val seen = listed.map { p.board.applyMove(Player.HUMAN, it) }.toMutableSet()
        listed + MoveGenerator.legalMoves(p.board, Player.HUMAN, dice.d1, dice.d2).filter { seen.add(p.board.applyMove(Player.HUMAN, it)) }
    }
    var pickedMove by remember { mutableStateOf(current?.move) }
    var pickedCube by remember { mutableStateOf(current?.takeIf { it.cube != null }) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            val scroll = rememberScrollState()
            Column(Modifier.heightIn(max = 420.dp).desktopVerticalScroll(scroll).padding(end = 8.dp)) {
                Text(help, style = MaterialTheme.typography.bodySmall)
                if (p.dice != null) {
                    plays.forEachIndexed { i, m ->
                        val picked = pickedMove?.let { p.board.applyMove(Player.HUMAN, it) == p.board.applyMove(Player.HUMAN, m) } == true
                        val eqText = checker?.candidates?.getOrNull(i)?.takeIf { i < (checker.candidates.size) }?.let { "  ${fmt(it.equity.toDouble(), 3)}" } ?: ""
                        Row(Modifier.fillMaxWidth().clickable { pickedMove = m }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = picked, onClick = { pickedMove = m })
                            Text(MoveNotation.format(p.board, Player.HUMAN, m) + eqText)
                        }
                        if (checker != null && i == checker.candidates.size - 1 && plays.size > checker.candidates.size) {
                            Text("Other plays", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                } else {
                    // The whole decision when on roll (No double, Double/take, Double/pass), as in Analyze Position.
                    cubeAnswerChoices(p).forEach { k ->
                        Row(Modifier.fillMaxWidth().clickable { pickedCube = k }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = pickedCube == k, onClick = { pickedCube = k })
                            Text(answerText(p, k))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSet(if (p.dice != null) pickedMove?.let { MyAnswer(move = it) } else pickedCube) },
                enabled = pickedMove != null || pickedCube != null,
            ) { Text("Set") }
        },
        dismissButton = {
            Row {
                if (current != null) TextButton(onClick = { onSet(null) }) { Text(clearLabel) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

/**
 * Categories to tick (with "New category…"), for saving a position ([initial] ids) or changing a
 * saved one's ([positionId]); with [withNote] also a note. Gives the ticked ids and the note.
 */
@Composable
private fun CategoriesDialog(
    app: PlyGroundApp, initial: Set<Long>?, positionId: Long?, withNote: Boolean = false, title: String = "Folders",
    /** A folder not offered (the one the positions are moved or copied from). */
    exclude: Long? = null,
    onDismiss: () -> Unit, onDone: (Set<Long>, String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var cats by remember { mutableStateOf<List<CategoryCount>>(emptyList()) }
    var chosen by remember { mutableStateOf(initial ?: emptySet()) }
    var newName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        cats = app.positions.categories()
        if (positionId != null) chosen = app.positions.categoriesOf(positionId).toSet()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            val scroll = rememberScrollState()
            Column(Modifier.heightIn(max = 460.dp).desktopVerticalScroll(scroll).padding(end = 8.dp)) {
                cats.filter { it.id != exclude }.forEach { c -> CheckRow(c.name, c.id in chosen) { chosen = if (c.id in chosen) chosen - c.id else chosen + c.id } }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName, onValueChange = { newName = it.take(40) }, singleLine = true,
                        label = { Text("New folder") }, modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = {
                        val n = newName.trim()
                        if (n.isNotEmpty()) scope.launch {
                            val id = cats.firstOrNull { it.name.equals(n, ignoreCase = true) }?.id ?: app.positions.createCategory(n)
                            cats = app.positions.categories()
                            chosen = chosen + id
                            newName = ""
                        }
                    }, enabled = newName.isNotBlank()) { Icon(Icons.Default.Add, "Add folder") }
                }
                if (withNote) {
                    OutlinedTextField(
                        value = note, onValueChange = { note = it.take(500) }, minLines = 2,
                        label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // A name typed but not added with + is a folder wanted too.
                val n = newName.trim()
                if (n.isEmpty()) onDone(chosen, note) else scope.launch {
                    val id = app.positions.categories().firstOrNull { it.name.equals(n, ignoreCase = true) }?.id ?: app.positions.createCategory(n)
                    newName = ""
                    onDone(chosen + id, note)
                }
            }) { Text(if (withNote) "Save" else "OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/**
 * "Save to My positions" for [position] (null: nothing to save): pick categories and a note; the
 * position is analyzed at the depths in Settings once saved.
 */
@Composable
fun SaveToPositionsDialog(
    app: PlyGroundApp, position: StudyPosition, source: String,
    /** The decision's labels from its game (error size, whose it was); null = from the position. */
    labels: Set<String>? = null,
    /** What was played in the game. */
    played: MyAnswer? = null,
    /** Called once the position is saved (before its analysis). */
    onSaved: () -> Unit = {},
    /** The position's analysis when it has one (a set's): kept, instead of analyzing it again. */
    analysis: com.boldblot.backgammonplyground.core.PositionAnalysis? = null,
    onDismiss: () -> Unit,
) {
    CategoriesDialog(app, initial = emptySet(), positionId = null, withNote = true, title = "Save to My positions", onDismiss = onDismiss) { ids, note ->
        onDismiss()
        app.appScope.launch {
            val id = app.positions.save(position, source, note, ids, analysis = analysis, labels = labels, played = played)
            val saved = id != com.boldblot.backgammonplyground.data.PositionsRepository.NOT_SAVED
            val text = if (saved) "Saved to My positions"
            else com.boldblot.backgammonplyground.data.PositionsRepository.fullText(app.settings.settings.first().positionsMax)
            showMessage(text)
            if (!saved) return@launch
            onSaved()
            if (analysis != null) return@launch
            val s = app.settings.settings.first()
            runCatching { analyzePosition(app, position, s) }.onSuccess { app.positions.setAnalysis(id, it) }
        }
    }
}

/** Saves all of [positions] (a set's) to My positions, in the folders picked, with the analyses they have. */
@Composable
fun SaveAllToPositionsDialog(app: PlyGroundApp, positions: List<SavedPosition>, source: String, onDismiss: () -> Unit) {
    CategoriesDialog(app, initial = emptySet(), positionId = null, title = "Save ${positions.size} to My positions", onDismiss = onDismiss) { ids, _ ->
        onDismiss()
        app.appScope.launch {
            val refused = positions.count {
                app.positions.save(it.position, source, "", ids, analysis = it.analysis, played = it.played) ==
                    com.boldblot.backgammonplyground.data.PositionsRepository.NOT_SAVED
            }
            val text = if (refused == 0) "Saved ${positions.size} to My positions"
            else "Saved ${positions.size - refused}. " +
                com.boldblot.backgammonplyground.data.PositionsRepository.fullText(app.settings.settings.first().positionsMax)
            showMessage(text)
        }
    }
}

// ---- quiz --------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(vm: QuizViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit = {}) {
    val st by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(st.lastRemoved) {
        val d = st.lastRemoved ?: return@LaunchedEffect
        // Undo stays up for 5 seconds (a snackbar with an action would otherwise wait for a tap).
        val r = kotlinx.coroutines.withTimeoutOrNull(5_000) {
            snackbar.showSnackbar("Deleted from My positions", actionLabel = "Undo", withDismissAction = true, duration = androidx.compose.material3.SnackbarDuration.Indefinite)
        }
        if (r == SnackbarResult.ActionPerformed) vm.undoDelete(d)
    }
    // Leaving a quiz under way (Esc) asks first.
    var leaving by remember { mutableStateOf(false) }
    val playing = !st.loading && st.total > 0 && !st.finished
    val asks = playing && st.answered > 0
    com.boldblot.backgammonplyground.BackHandler(enabled = asks && !leaving) { leaving = true }
    // A timed quiz's clock runs while the card is on the screen to be answered: not with the window minimized, in
    // Preferences, at "Leave the quiz?" or while an answered card is browsed.
    val minimized = com.boldblot.backgammonplyground.WindowActivity.minimized
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    val away = minimized || shell.preferencesOpen
    val ticking = playing && st.timeLimitMs > 0 && st.timeLeftMs > 0 && st.result == null && !st.busy && st.viewing == null && !leaving && !away
    LaunchedEffect(ticking, st.current?.id) {
        if (ticking) {
            var last = System.nanoTime() / 1_000_000
            while (true) {
                kotlinx.coroutines.delay(100)
                val now = System.nanoTime() / 1_000_000
                vm.tick(now - last)
                last = now
            }
        }
    }
    // An untimed quiz keeps the time each answer took, for spaced repetition: the same conditions.
    val thinking = playing && st.timeLimitMs <= 0 && st.result == null && !st.busy && st.viewing == null && !leaving && !away
    LaunchedEffect(thinking, st.current?.id) {
        if (thinking) {
            var last = System.nanoTime() / 1_000_000
            while (true) {
                kotlinx.coroutines.delay(200)
                val now = System.nanoTime() / 1_000_000
                vm.think(now - last)
                last = now
            }
        }
    }
    if (leaving) AlertDialog(
        onDismissRequest = { leaving = false },
        title = { Text("Leave the quiz?") },
        text = {
            Text(
                "${st.queue.size - if (st.result != null) 1 else 0} of ${st.total} positions are left. " +
                    if (st.friend || st.unrecorded) "Nothing is saved in this quiz." else if (st.setQuiz) "The set keeps the answers so far (they are not in the statistics)." else if (st.detached) "The answers count in the statistics; the positions are not changed." else "The answers so far are kept.",
            )
        },
        confirmButton = { TextButton(onClick = { leaving = false; onBack() }) { Text("Leave") } },
        dismissButton = { TextButton(onClick = { leaving = false }) { Text("Stay") } },
    )
    Box(Modifier.fillMaxSize()) {
        when {
            st.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            st.total == 0 -> Text("No positions to ask.", Modifier.padding(24.dp))
            st.finished -> QuizFinished(st, vm, onBack, onOpen)
            else -> QuizContent(st, vm)
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

/** The end of the quiz: how it went in the board's place, the round's positions and what to do next in the side panel. */
@Composable
private fun QuizFinished(st: QuizState, vm: QuizViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    BoardAndPanel(
        panelRight = st.settings.railRight,
        board = {
            QuizResults(st, vm.app, onOpen, shell::openLabel)
        },
    ) { QuizSummary(st, vm, onBack, onOpen) }
}

@Composable
private fun QuizSummary(st: QuizState, vm: QuizViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    // A learned position tapped in the list below, to put back.
    var puttingBack by remember { mutableStateOf<Long?>(null) }
    puttingBack?.let { id ->
        PutBackDialog(1, onDismiss = { puttingBack = null }) { reset -> puttingBack = null; vm.putBack(id, reset) }
    }
    Column(Modifier.fillMaxSize().desktopVerticalScroll(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Done", style = MaterialTheme.typography.titleLarge)
        if (st.setQuiz) Text("Set quiz${st.gameTitle?.let { ": $it" } ?: ""}. " + if (st.friend) "Nothing was saved." else "The set keeps the last answers; they are not in the statistics.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else if (st.detached) Text("Game quiz${st.gameTitle?.let { ": $it" } ?: ""}. " + if (st.friend) "Nothing was saved." else "The answers are in the statistics.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else if (st.friend) Text("Quiz a friend: nothing was saved.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else if (st.unrecorded) Text("Results not included: nothing was saved.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "${st.total} position${if (st.total == 1) "" else "s"}, ${st.answered} answer${if (st.answered == 1) "" else "s"}" +
                if (st.stoppedEarly) " (finished early)." else ".",
        )
        val manual = st.deleted - st.learned
        // The Learned chip always moves a position to Learned; the balance threshold may delete it instead (Settings).
        val byHand = st.history.count { it.result.learnedByHand }
        val moved = if (st.settings.quizLearned) st.learned else byHand
        if (moved > 0) Text("Moved to Learned: $moved")
        if (st.learned - moved > 0) Text("Learned and deleted: ${st.learned - moved}")
        if (manual > 0) Text("Deleted: $manual")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Repeat: the same cards; Another: as many new ones with the same settings, while there are some.
            Button(onClick = vm::repeat) { Text("Repeat") }
            val more = remember(st.history) { vm.anotherCount() }
            if (more > 0) Button(onClick = vm::another) { Text("Another $more") }
            OutlinedButton(onClick = onBack) { Text("Done") }
        }
        // The quiz's positions, as a folder lists them (the last answer to each; deleted ones left out).
        val cards = st.history.reversed().distinctBy { it.position.id }.reversed().filter { !it.result.deleted && it.result.removed == null }
        if (cards.isNotEmpty()) {
            Text("Positions in this quiz", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            cards.forEach { c -> PositionRow(c.position, st.settings, quizAnswer = c.result.verdict) { if (!st.detached) onOpen(c.position.id) } }
        }
        // The positions that went to Learned in this quiz: tap one to put it back in My positions.
        val learned = st.history.reversed().distinctBy { it.position.id }.reversed()
            .filter { it.result.deleted && it.result.removed == null && (it.result.learnedByHand || st.settings.quizLearned) }
        if (learned.isNotEmpty()) {
            Text("Learned", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("Click one to put it back in My positions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            learned.forEach { c -> PositionRow(c.position, st.settings, quizAnswer = c.result.verdict) { puttingBack = c.position.id } }
        }
    }
}

@Composable
private fun QuizContent(st: QuizState, vm: QuizViewModel) {
    // The arrows can show an answered card again (view only).
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    val past = st.viewing?.let { st.history.getOrNull(it) }
    val sp = past?.position ?: st.current ?: return
    val p = sp.position
    val r = past?.result ?: st.result
    val own = boardColorsFor(st.settings)
    // Game quiz, the opponent's decision: turned with the game's colours, turned in mine, or from the top as in the
    // game (a take or pass is always turned: the board only offers the cube from its top half).
    val their = st.viewOf(sp)?.let { if (it == TheirView.TOP && p.doubled) TheirView.COLOUR else it }
    val top = their == TheirView.TOP
    val side = if (top) Player.CPU else Player.HUMAN
    val theirColors = own.copy(human = own.cpu, humanRim = own.cpuRim, cpu = own.human, cpuRim = own.humanRim, humanPip = own.cpuPip, cpuPip = own.humanPip)
    // The board's colours, and those of the decider's own view (the score line, the cube table).
    val colors = if (their == TheirView.COLOUR) theirColors else own
    val deciderColors = if (their == TheirView.COLOUR || top) theirColors else own
    fun turn(i: Int) = if (top && i in 0..23) 23 - i else i
    val capture = rememberBoardCapture()
    // The list holds every legal play.
    val checker = com.boldblot.backgammonplyground.ui.components.rememberAllMoves(vm.app, p.board, Player.HUMAN, p.ctx(), p.dice, r?.analysis?.checker)
    val picked = st.candidate?.let { checker?.candidates?.getOrNull(it) }
    // After an answer: the position after the play picked in the list (or the answer), or the position itself.
    val afterMove = if (r != null && st.view.after) (picked?.move ?: r.move) else null
    val arrows = if (r == null || !st.view.arrows) emptyList() else if (picked != null && checker != null) {
        arrowsFor(side, picked.move, ArrowColors.forSeverity(XgRules.severity((checker.bestEquity - picked.equity) * r.factor)))
    } else buildList {
        val right = when {
            r.mine != null -> sp.answer?.move
            else -> r.bestMove
        }
        right?.let { addAll(arrowsFor(side, it, ArrowColors.best)) }
        val played = r.move
        if (played != null) {
            val playedBoard = p.board.applyMoveOrNull(Player.HUMAN, played)
            val rightBoard = right?.let { p.board.applyMoveOrNull(Player.HUMAN, it) }
            if (right == null || playedBoard != rightBoard) {
                addAll(arrowsFor(side, played, ArrowColors.forSeverity(r.severity.takeIf { it != Severity.NONE } ?: Severity.INACCURACY)))
            }
        }
    }
    val interactive = r == null && !st.busy && p.dice != null
    val diceOrder = if (past != null) p.dice?.highFirst ?: emptyList() else st.diceOrder
    // The answers to a cube question, in the order shown, each with its keys.
    val cubeChoices: List<CubeChoice> = if (r != null || st.busy || p.dice != null) emptyList() else {
        fun doubles(label: String) = !p.doubled && label.startsWith("Double")
        val list: List<Triple<String, String?, () -> Unit>> = when {
            p.doubled && st.firstCube != null -> listOf(
                Triple("Yes, a double", null) { vm.answerDoubleClaim(true) }, Triple("No, not a double", null) { vm.answerDoubleClaim(false) },
            )
            p.doubled -> cubeActions(p).map { k ->
                Triple(cubeLabel(k), when (k) { DecisionKind.TAKE -> "T"; DecisionKind.PASS -> "P"; else -> null }) { vm.answerCube(k) }
            }
            // Preferences → Quiz: the full decision, or the cube action alone (with Too good).
            else -> when (st.settings.quizMyCube) {
                com.boldblot.backgammonplyground.data.QuizMyCube.FULL -> listOf(CubeAnswer.NO_DOUBLE, CubeAnswer.DOUBLE_TAKE, CubeAnswer.DOUBLE_PASS, CubeAnswer.TOO_GOOD).map { c -> Triple(c.label, null) { vm.answerCube(c) } }
                com.boldblot.backgammonplyground.data.QuizMyCube.THREE -> listOf(
                    Triple("No double", null) { vm.answerCube(CubeAnswer.NO_DOUBLE) },
                    Triple("Double", "D") { vm.answerCube(CubeAnswer.DOUBLE_TAKE, partial = true) },
                    Triple("Too good", null) { vm.answerCube(CubeAnswer.TOO_GOOD) },
                )
                com.boldblot.backgammonplyground.data.QuizMyCube.TWO -> listOf(
                    Triple("No double", null) { vm.answerCube(CubeAnswer.NO_DOUBLE, partial = true) },
                    Triple("Double", "D") { vm.answerCube(CubeAnswer.DOUBLE_TAKE, partial = true) },
                )
            }
        }
        list.mapIndexed { i, (label, letter, choose) -> CubeChoice(label, i + 1, letter, doubles(label), choose) }
    }
    val doubles = cubeChoices.filter { it.double }
    // A click on the cube is a double. Where the opponent's answer is asked with it, the board then has only those two answers.
    var cubeClicked by remember(sp.id, st.history.size) { mutableStateOf(false) }
    val onlyDoubles = cubeClicked && doubles.size > 1
    val onBoard = when {
        st.settings.moveButtons != com.boldblot.backgammonplyground.data.ButtonPlace.PANEL -> cubeChoices
        onlyDoubles -> doubles
        else -> emptyList()
    }
    val board: @Composable (Modifier) -> Unit = { m ->
        val decider = when {
            afterMove != null -> p.board.applyMoveOrNull(Player.HUMAN, afterMove) ?: p.board
            r != null -> p.board
            else -> st.board
        }
        // From the top: the sides change places, and the decider's points count from the other end.
        val shown = if (top) com.boldblot.backgammonplyground.core.Board.fromSides(IntArray(25) { decider.count(Player.CPU, it) }, IntArray(25) { decider.count(Player.HUMAN, it) }) else decider
        val cube = p.setup.cube.let { c -> if (top && c.owner != -1) c.copy(owner = Player.other(c.owner)) else c }
        BoardWithNames(positionNames(LocalPlayerName.current).let { if (top) it.second to it.first else it }, p.setup.matchLength, if (top) p.setup.score.reversed() else p.setup.score, colors, TurnMark(side, p.doubled).takeIf { afterMove == null }) {
            val mirrored = st.settings.mirrorBoard != (past?.flipped ?: st.flipped)
            Box(m) {
            BoardView(
                board = shown, modifier = Modifier.fillMaxSize().then(capture.modifier), colors = colors, mirrored = mirrored,
                dice = listOfNotNull(p.dice?.takeIf { afterMove == null }?.let { DiceView(side, diceOrder, if (r != null) diceOrder.map { 0f } else st.diceDim, error = st.diceError) }),
                cube = cube, cubeOffered = p.doubled,
                crawford = p.setup.crawford, crawfordSign = st.settings.crawfordSign,
                dmp = com.boldblot.backgammonplyground.core.Scoring.isDmp(p.setup.matchLength, p.setup.score, p.setup.crawford),
                movable = if (interactive) st.movable.mapTo(LinkedHashSet()) { turn(it) } else emptySet(),
                pips = listOf(shown.pipCount(Player.HUMAN), shown.pipCount(Player.CPU)),
                arrows = arrows, arrowsAfter = afterMove != null, dragPlayer = side,
                onTap = if (interactive) { t -> vm.tap(turn(t)) } else null, onDrag = if (interactive) { f, t -> vm.drag(turn(f), turn(t)) } else null,
                onRightClick = if (interactive) vm::undo else null,
                // Once answered, a tap on the dice (or where they would be) goes to the next card.
                onDiceTap = if (interactive || (r != null && !st.busy)) vm::tapDice else null,
                onCubeTap = if (doubles.isEmpty()) null else ({ doubles.singleOrNull()?.choose?.invoke() ?: run { cubeClicked = !cubeClicked } }),
            )
            if (onBoard.isNotEmpty()) AnswersOnBoard(onBoard, mirrored, onlyDoubles)
            }
        }
    }
    QuizKeys(st, vm, past != null, cubeChoices)
    if (r != null) {
        val request = detailRequest(sp, st.candidate, "quiz, position ${sp.id}", TempMode.MAP)
        com.boldblot.backgammonplyground.ui.learning.OfferTempMap(request)
        RegisterCommand(Cmd.TEMP_MAP) { shell.openTempMap() }
    }
    // [wide]: landscape, beside the board (Undo and Done as chips there, as in a game).
    val panel: @Composable (wide: Boolean) -> Unit = { wide ->
        if (st.timeLimitMs > 0 && r == null && past == null) TimeLeft(st.timeLeftMs, st.timeLimitMs)
        ContextText(p, deciderColors, style = MaterialTheme.typography.titleSmall)
        // A set's card: its line (number, who decides, score) is its note, shown below; here the set's name.
        if (st.setQuiz) Text(
            "Set: ${sp.entity.source}",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        else if (st.detached) Text(
            (if (sp.id in st.theirs) "The opponent's decision" else "My decision") + " · ${sp.entity.source}",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Back and forth through the cards answered this round (above the answer, so they stay in one place).
        if (st.history.isNotEmpty()) {
            val at = st.viewing ?: st.history.size
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = vm::back, enabled = at > 0) { Icon(Icons.AutoMirrored.Filled.NavigateBefore, "Previous card") }
                Text(
                    if (st.viewing != null) "Card ${at + 1} of ${st.history.size} answered" else "Answered cards: ${st.history.size}",
                    style = MaterialTheme.typography.labelMedium,
                )
                IconButton(onClick = vm::forward, enabled = st.viewing != null) { Icon(Icons.AutoMirrored.Filled.NavigateNext, "Next card") }
                if (st.viewing != null) com.boldblot.backgammonplyground.ui.controls.AssistChip(
                    onClick = { repeat(st.history.size) { vm.forward() } }, label = { Text("Back to Quiz", maxLines = 1) },
                    colors = com.boldblot.backgammonplyground.ui.components.negativeChipColors(), border = null,
                )
            }
        }
        // The position's labels, after the answer (some, like Blunder, would give it away).
        if (r != null && st.settings.quizLabels) LabelTags(st.settings.visible(sp.labels).filterNot { r.trend != null && Labels.isTrend(it) }, Modifier.padding(vertical = 4.dp))
        if (sp.entity.note.isNotBlank() && r != null) Text(sp.entity.note, style = MaterialTheme.typography.bodySmall)
        when {
            st.busy -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("  Analyzing…")
                if (st.slow) TextButton(onClick = vm::stopWaiting) { Text("Stop") }
            }
            r != null -> QuizResultCard(st, sp, r, vm, capture, readOnly = past != null, colors = deciderColors, allMoves = checker)
            // Undo and Done as chips in both orientations, as in a game, at the panel's left edge.
            p.dice != null -> {
                Box(Modifier.fillMaxWidth().padding(vertical = if (wide) 2.dp else 6.dp), contentAlignment = Alignment.CenterStart) {
                    com.boldblot.backgammonplyground.ui.components.MoveChips(
                        canUndo = st.steps.isNotEmpty(), canDone = st.moveComplete, onUndo = vm::undo, onDone = vm::done,
                    )
                }
                WhileThinking(st, vm, quizKeyHelp(checker = true, answered = false, choices = 0, graded = false))
            }
            else -> {
                if (p.doubled && st.firstCube != null) Text("You: ${cubeLabel(st.firstCube)}. Was the opponent's double right?", style = MaterialTheme.typography.bodyMedium)
                if (st.settings.moveButtons != com.boldblot.backgammonplyground.data.ButtonPlace.BOARD) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    cubeChoices.forEach { c ->
                        com.boldblot.backgammonplyground.ui.components.Tooltip(c.hint) { FilledTonalButton(onClick = c.choose) { Text(c.label) } }
                    }
                }
                WhileThinking(st, vm, quizKeyHelp(checker = false, answered = false, choices = cubeChoices.size, graded = false))
            }
        }
        st.message?.let {
            Text(
                it, color = if (it.startsWith("Analysis failed")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable(onClick = vm::dismissMessage),
            )
        }
    }
    RegisterCommand(Cmd.UNDO, enabled = interactive && st.steps.isNotEmpty()) { vm.undo() }
    if (st.history.isNotEmpty()) {
        val at = st.viewing ?: st.history.size
        RegisterCommand(Cmd.PREVIOUS, enabled = at > 0) { vm.back() }
        RegisterCommand(Cmd.NEXT, enabled = st.viewing != null) { vm.forward() }
    }
    BoardAndPanel(panelRight = st.settings.railRight, board = { m -> board(m) }) {
        QuizProgress(st, vm)
        Column(Modifier.weight(1f).desktopVerticalScroll().padding(end = 10.dp)) { panel(true) }
    }
}

/** The grades a player can give an answer, in the order of their buttons and keys. */
private val GRADES = listOf("I guessed" to Fsrs.Rating.AGAIN, "Felt hard" to Fsrs.Rating.HARD, "Easy" to Fsrs.Rating.EASY)

private fun numberOf(k: Key): Int? = when (k) {
    Key.One, Key.NumPad1 -> 1
    Key.Two, Key.NumPad2 -> 2
    Key.Three, Key.NumPad3 -> 3
    Key.Four, Key.NumPad4 -> 4
    else -> null
}

/** The quiz's keys: Done and Next, taking a checker back, the cube answers and the grades. */
@Composable
private fun QuizKeys(st: QuizState, vm: QuizViewModel, browsing: Boolean, choices: List<CubeChoice>) {
    val help = quizKeyHelp(
        checker = (st.viewing?.let { st.history.getOrNull(it)?.position } ?: st.current)?.position?.dice != null,
        answered = browsing || st.result != null, choices = choices.size, graded = st.result?.srs != null,
    )
    com.boldblot.backgammonplyground.KeyHandler(help = help) { e ->
        val number = numberOf(e.key)
        val letter = when (e.key) { Key.D -> "D"; Key.T -> "T"; Key.P -> "P"; else -> null }
        val answer = choices.firstOrNull { (number != null && it.number == number) || (letter != null && it.letter == letter) }
        val grade = st.result?.srs?.takeIf { !browsing && !st.busy }
        when {
            e.key == Key.Enter || e.key == Key.NumPadEnter || e.key == Key.Spacebar -> when {
                browsing -> { vm.forward(); true }
                st.busy -> false
                st.result != null -> { vm.next(); true }
                st.moveComplete -> { vm.done(); true }
                else -> false
            }
            e.key == Key.Backspace -> { vm.undo(); st.result == null }
            answer != null -> { answer.choose(); true }
            grade != null && number != null && number <= GRADES.size -> {
                val rating = GRADES[number - 1].second
                vm.grade(if (grade.overridden && grade.rating == rating) null else rating)
                true
            }
            else -> false
        }
    }
}

/** The keys that work on the card, for the help and for the panel while thinking, so the two never differ. */
internal fun quizKeyHelp(checker: Boolean, answered: Boolean, choices: Int, graded: Boolean): List<Pair<String, String>> = buildList {
    if (checker || answered) add("Enter, Space" to "Done, then the next card")
    if (checker && !answered) add("Backspace" to "Take back a checker")
    if (choices > 0) add("1 to $choices, D, T, P" to "Answer the cube question")
    if (graded) add("1, 2, 3" to GRADES.joinToString(", ") { it.first })
}

/** What fills the panel while a card waits for its answer: the keys, and how the round has gone. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WhileThinking(st: QuizState, vm: QuizViewModel, keys: List<Pair<String, String>>) {
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Keys", style = MaterialTheme.typography.labelLarge, color = quiet)
        keys.forEach { (key, does) -> Text("$key: $does", style = MaterialTheme.typography.labelMedium, color = quiet) }
        if (st.history.isEmpty()) return@Column
        Text("This round", style = MaterialTheme.typography.labelLarge, color = quiet, modifier = Modifier.padding(top = 10.dp))
        FlowRow {
            st.history.forEachIndexed { i, card ->
                val r = card.result
                val play = r.youText ?: r.cubeAnswer?.label ?: decisionText(card.position.position, r.move, r.cube)
                com.boldblot.backgammonplyground.ui.components.Tooltip(play) {
                    Box(Modifier.size(24.dp).clickable { vm.view(i) }, contentAlignment = Alignment.Center) {
                        Text(verdictMark(r.verdict), color = verdictColor(r.verdict), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** A right, neutral or missed answer as one character. */
internal fun verdictMark(v: QuizVerdict): String = when (v) {
    QuizVerdict.RIGHT -> "✓"
    QuizVerdict.NEUTRAL -> "–"
    QuizVerdict.WRONG -> "✗"
}

/** Where the quiz is, with a thin bar, the score and the button that ends it early. */
@Composable
private fun QuizProgress(st: QuizState, vm: QuizViewModel) {
    val cards = st.history.size + st.queue.size
    val answered = st.history.size + if (st.result != null) 1 else 0
    val left = st.queue.size - if (st.result != null) 1 else 0
    val missed = st.answered - st.right - st.neutral
    Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                com.boldblot.backgammonplyground.ui.components.PanelTitle(
                    (if (st.timeLimitMs > 0) "Timed: " else "") + if (st.due) "$left left" else "Question ${st.history.size + 1} of $cards",
                )
                Text(
                    "${st.right} right, $missed missed" + (if (st.neutral > 0) ", ${st.neutral} neutral" else "") +
                        (if (!st.countRepeats && st.repeats > 0) " · ${st.repeats} repeat${if (st.repeats == 1) "" else "s"}" else ""),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Ends the quiz early with its summary.
            if (st.answered > 0) FilterChip(selected = false, onClick = vm::finish, label = { Text("Finish") })
        }
        com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator(
            progress = { if (cards > 0) answered.toFloat() / cards else 0f }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(3.dp),
        )
    }
}

/** A timed quiz's countdown: "0:24" and a shrinking bar, red for the last 5 seconds. */
@Composable
private fun TimeLeft(left: Long, limit: Long) {
    val seconds = (left + 999) / 1000
    val colour = if (seconds <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("%d:%02d".format(seconds / 60, seconds % 60), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colour)
        com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator(
            progress = { left.toFloat() / limit }, modifier = Modifier.weight(1f).padding(start = 10.dp), color = colour,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizResultCard(
    st: QuizState, sp: SavedPosition, r: QuizResult, vm: QuizViewModel, capture: BoardCapture, readOnly: Boolean = false,
    /** The colours as the decider sees them (a game quiz may show the opponent's decision in the game's colours). */
    colors: com.boldblot.backgammonplyground.ui.board.BoardColors = boardColorsFor(st.settings),
    /** The analysis with every legal play in it: what the list and the board's picks go by. */
    allMoves: com.boldblot.backgammonplyground.core.CheckerAnalysis? = r.analysis.checker,
) {
    val p = sp.position
    var filing by remember(sp.id) { mutableStateOf(false) }
    var puttingBack by remember(sp.id) { mutableStateOf(false) }
    if (puttingBack) {
        PutBackDialog(1, onDismiss = { puttingBack = false }) { reset -> puttingBack = false; vm.toggleLearned(reset) }
    }
    // A game quiz's card is not in My positions: its folder button saves it there (with what was played in the game).
    if (filing && st.setQuiz) SaveToPositionsDialog(vm.app, p, "Set: ${sp.entity.source}", analysis = r.analysis) { filing = false }
    else if (filing && st.detached) SaveToPositionsDialog(vm.app, p, "Game quiz", played = sp.played) { filing = false }
    else if (filing) {
        CategoriesDialog(vm.app, initial = null, positionId = sp.id, title = "Move to folder", onDismiss = { filing = false }) { ids, _ ->
            filing = false
            vm.moveToFolders(sp.id, ids)
        }
    }
    // The answer's actions are in the main toolbar with their names, as in Review.
    RegisterCommand(Cmd.DEEP_DIVE) {
        com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest.preset(p, r.analysis, sp.played, sp.lastAnswer)?.let { vm.app.pendingDeepDive.value = it }
    }
    val kept = !r.deleted && r.removed == null
    RegisterCommand(Cmd.SAVE_POSITION, enabled = st.detached || kept, label = if (st.detached) null else "Folders…") { filing = true }
    RegisterCommand(
        Cmd.FAVOURITE, enabled = !st.detached && !readOnly && r.removed == null && (!r.deleted || r.learnedByHand), checked = r.favourite,
    ) { vm.toggleFavourite() }
    RegisterCommand(Cmd.DELETE_POSITION, enabled = !st.detached && !readOnly && kept) { vm.deleteCurrent() }
    val answerIndex = candidateIndexFor(p.board, r.analysis.checker?.candidates.orEmpty(), r.move)
    ShareCommands(p, r.analysis, answerIndex, r.cube, capture, friend = st.friend)
    /** The row of [move] in the list. */
    fun listed(move: Move): Int? = candidateIndexFor(p.board, allMoves?.candidates.orEmpty(), move)
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // The verdict, then Next. The verdict takes what is left after them, so it never squeezes Next.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    QuizChip(
                        if (r.timedOut) "Time's up" else when (r.verdict) { QuizVerdict.RIGHT -> "Right"; QuizVerdict.NEUTRAL -> "Neutral"; QuizVerdict.WRONG -> "Wrong" },
                        verdictChipColor(r.verdict), bold = true,
                    )
                }
                if (!readOnly) Button(onClick = vm::next, Modifier.padding(start = 4.dp), contentPadding = PaddingValues(horizontal = 18.dp)) { Text("Next", maxLines = 1, softWrap = false) }
            }
            // The trend against the last answer to this position (or the original play), then Learned.
            // One line always (the narrow side column in landscape too): it scrolls sideways rather than wrap.
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                r.trend?.let { t -> trendStyle(t.name)?.let { (sign, colour) -> QuizChip(sign + t.title, colour) } }
                if (!st.detached && !readOnly && r.removed == null && (!r.deleted || r.learnedByHand)) {
                    FilterChip(
                        selected = r.learnedByHand, onClick = { if (r.learnedByHand) puttingBack = true else vm.toggleLearned() }, enabled = !r.favourite,
                        leadingIcon = { Icon(Icons.Default.TaskAlt, null, Modifier.size(18.dp)) },
                        label = { Text("Learned", maxLines = 1, softWrap = false) },
                    )
                }
            }
            val you = r.youText ?: r.cubeAnswer?.label ?: decisionText(p, r.move, r.cube)
            Text("You: $you", style = MaterialTheme.typography.bodyMedium)
            if (r.doubleClaim != null) {
                fun yn(b: Boolean) = if (b) "yes" else "no"
                Text(
                    "Was the double right? You: ${yn(r.doubleClaim)}" + (r.doubleRight?.let { " · engine: ${yn(it)}" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (r.doubleRight == null || r.doubleRight == r.doubleClaim) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                )
            }
            if (r.counts != null) Text("This position: ${r.counts}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (r.practice) Text("Repeat: practice, not in the score", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            // Spaced repetition: when it comes back, and the player's say in the grade (a lucky guess, a hard one).
            r.srs?.let { line ->
                val whenText = if (line.days == 1) "tomorrow" else "in ${line.days} days"
                Text(
                    "Next review $whenText (${line.rating.label}${if (line.overridden) ", your grade" else ""})",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!readOnly) FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    GRADES.forEachIndexed { n, (label, rating) ->
                        val on = line.overridden && line.rating == rating
                        com.boldblot.backgammonplyground.ui.components.Tooltip("Key ${n + 1}") { com.boldblot.backgammonplyground.ui.controls.FilterChip(
                            selected = on, onClick = { vm.grade(if (on) null else rating) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }, modifier = Modifier.height(30.dp),
                            // A clear outline, and filled (in negative, as Undo/Done and Quick quiz) once picked.
                            border = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = on,
                                borderColor = MaterialTheme.colorScheme.onSurfaceVariant, selectedBorderColor = MaterialTheme.colorScheme.inverseSurface,
                                borderWidth = 1.5.dp, selectedBorderWidth = 1.5.dp,
                            ),
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.inverseSurface, selectedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
                            ),
                        ) }
                    }
                }
                // Mastered: its memory should last for months. With "Move to Learned" off the answer offers it (on, it moved already).
                if (line.mastered && r.verdict == QuizVerdict.RIGHT && !readOnly && !st.detached && !r.deleted && r.removed == null && !r.favourite) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Mastered: you will remember it for months.", style = MaterialTheme.typography.labelMedium,
                            color = ArrowColors.right, modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { vm.toggleLearned() }) { Text("Move to Learned") }
                    }
                }
                // Recurring trouble: forgotten again and again. A note, or a closer look in Deep dive, may break the pattern.
                if (line.leech && !(line.mastered && r.verdict == QuizVerdict.RIGHT)) {
                    var noting by remember(sp.id) { mutableStateOf(false) }
                    Text(
                        "Recurring trouble: forgotten ${line.lapses} times.", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    if (!readOnly) FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                        if (!st.detached) com.boldblot.backgammonplyground.ui.controls.AssistChip(
                            onClick = { noting = true }, modifier = Modifier.height(30.dp),
                            label = { Text(if (sp.entity.note.isBlank()) "Add a note" else "Edit the note", style = MaterialTheme.typography.labelMedium) },
                        )
                        com.boldblot.backgammonplyground.ui.controls.AssistChip(
                            onClick = {
                                com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest.preset(p, r.analysis, sp.played, sp.lastAnswer)?.let { vm.app.pendingDeepDive.value = it }
                            },
                            label = { Text("Tweak it", style = MaterialTheme.typography.labelMedium) }, modifier = Modifier.height(30.dp),
                        )
                    }
                    if (noting) NoteDialog(sp.entity.note) { text ->
                        noting = false
                        if (text != null) vm.saveNote(sp.id, text)
                    }
                }
            }
            // Every answer given to it before, with how often; a tap shows that play on the board and in the list.
            val earlier by produceState<Pair<Long, List<Pair<com.boldblot.backgammonplyground.data.QuizAnswerEntity, MyAnswer?>>>?>(null, sp.id, r) {
                val rows = if (!shouldLoadEarlierAnswers(sp.id, st.detached, st.setQuiz)) emptyList() else vm.app.positions.answersOf(sp.id)
                illegalAnswerLogs(sp.id, p, rows).forEach { com.boldblot.backgammonplyground.AppLog.w(it) }
                value = sp.id to rows
            }
            val groups = answerGroups(p, sp.id, earlier)
            if (groups.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    Text("Your answers:", style = MaterialTheme.typography.labelMedium)
                    for ((text, list) in groups.entries.sortedByDescending { it.value.size }) {
                        val a = list.first().second
                        val v = runCatching { QuizVerdict.valueOf(list.last().first.verdict) }.getOrDefault(QuizVerdict.NEUTRAL)
                        val idx = a?.move?.let(::listed)
                        com.boldblot.backgammonplyground.ui.controls.AssistChip(
                            onClick = { idx?.let { vm.selectCandidate(it) } }, enabled = text != null && idx != null,
                            label = { Text((text ?: "earlier (not recorded)") + " ×${list.size}", style = MaterialTheme.typography.labelMedium, color = if (text != null) verdictColor(v) else MaterialTheme.colorScheme.onSurfaceVariant) },
                            modifier = Modifier.height(30.dp),
                        )
                    }
                }
            }
            if (r.learnedByHand) {
                Text("Moved to Learned.", style = MaterialTheme.typography.bodyMedium, color = ArrowColors.right)
            } else if (r.deleted) {
                Text(
                    if (st.settings.srsEnabled) {
                        if (st.settings.quizLearned) "Mastered: you will remember it for months, so it moved to Learned (My positions → Learned; Preferences → FSRS Quiz)."
                        else "Mastered: you will remember it for months, so it was deleted from My positions (Preferences → FSRS Quiz)."
                    } else if (st.settings.quizLearned) "Learned: its balance reached the threshold, so it moved to Learned (My positions → Learned; Preferences → Quiz)."
                    else "Learned: its balance reached the threshold, so it was deleted from My positions (Preferences → Quiz).",
                    style = MaterialTheme.typography.bodyMedium, color = ArrowColors.right,
                )
            }
            if (r.removed != null) Text("Deleted from My positions.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (r.mine != null) Text("★ Your saved answer: ${r.mine}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            // After "Analyze again": the saved answer decides the verdict, and the new analysis calls it an error.
            if (!readOnly) r.savedNote?.let { n ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(
                            "By this analysis your saved answer ${n.text} is an error of ${errWithUnit(n.error.toDouble(), LocalErrorUnit.current)}. " +
                                "It decides Right and Wrong for this position. Keep it, change it to the best answer, or clear it?",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = vm::keepSavedAnswer) { Text("Keep") }
                            TextButton(onClick = { vm.changeSavedAnswer(toBest = true) }) { Text("Change to best") }
                            TextButton(onClick = { vm.changeSavedAnswer(toBest = false) }) { Text("Clear") }
                        }
                    }
                }
            }
            // What was played in the game, as a chip: a tap shows that play on the board and in the list.
            if (r.played != null) {
                val gameIndex = sp.played?.move?.let(::listed)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("In the game: ", style = MaterialTheme.typography.bodyMedium)
                    com.boldblot.backgammonplyground.ui.controls.AssistChip(
                        onClick = { gameIndex?.let { vm.selectCandidate(it) } }, enabled = gameIndex != null,
                        label = { Text(r.played, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)) },
                        modifier = Modifier.heightIn(min = 30.dp),
                    )
                }
            }
            val best = r.bestText ?: r.bestCubeAnswer?.label ?: decisionText(p, r.bestMove, r.bestCube)
            val checker = r.analysis.checker?.takeIf { it.candidates.isNotEmpty() }
            val playedMove = r.move
            if (checker != null && playedMove != null) {
                // The played and best plays as in the match review: a tap shows that play on the board and in the list.
                com.boldblot.backgammonplyground.ui.components.PlayedBestBar(
                    playedText = decisionText(p, playedMove, null),
                    playedError = r.error / r.factor, playedSeverity = r.severity,
                    bestText = decisionText(p, checker.candidates.first().move, null),
                    bestEquity = checker.candidates.first().equity,
                    onPlayed = { listed(playedMove)?.let { vm.selectCandidate(it) } },
                    onBest = { listed(checker.candidates.first().move)?.let { vm.selectCandidate(it) } },
                )
            } else if ((r.cubeAnswer ?: r.cube) != null) {
                com.boldblot.backgammonplyground.ui.components.PlayedBestBar(
                    playedText = r.cubeAnswer?.label ?: r.cube?.let { cubeLabel(it) } ?: "?",
                    playedError = r.error / r.factor, playedSeverity = r.severity,
                    bestText = best, bestEquity = null,
                )
            } else Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Engine: $best", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                if (!r.timedOut) SeverityBadge(r.severity, r.error, factor = r.factor)
            }
            if (r.equity != null && r.bestEquity != null) {
                Text("Equity: yours ${eq(r.equity)}, best ${eq(r.bestEquity)}", style = MaterialTheme.typography.labelMedium)
            }
            // The analysis behind the verdict, and another one at other depths or with another engine.
            var asking by remember(sp.id) { mutableStateOf(false) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Analysis: ${r.analysis.shownLabel.ifBlank { UNKNOWN_ENGINE }}",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
                )
                if (st.reanalyzing) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    if (st.slow && !readOnly) TextButton(onClick = vm::stopWaiting) { Text("Stop") }
                } else if (!readOnly) TextButton(onClick = { asking = true }) {
                    Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Analyze again")
                }
            }
            if (asking) ReanalyzeDialog(st.settings, gameNumber = null, onDismiss = { asking = false }, match = p.ctx().matchLength > 0, only = kindOf(p), onStart = { asking = false; vm.reanalyze(it) })
            r.analysis.cube?.let { CubeTable(it, if (p.doubled) DecisionKind.TAKE else null, factorOf(p), p.beavers, colors = colors, rollerHuman = !p.doubled, situation = CubeSituation(p.board, p.ctx())) }
            allMoves?.let { c ->
                // Plays picked together for Evaluate; Esc drops them.
                val picked = remember(sp.id) { com.boldblot.backgammonplyground.ui.components.PickedPlays() }
                com.boldblot.backgammonplyground.BackHandler(enabled = !readOnly && picked.rows.selected.isNotEmpty()) { picked.clear() }
                fun evaluate(request: ReanalyzeRequest, moves: List<Move>) = vm.evaluateCandidates(request, moves, c.candidates.filter { it.move in moves })
                val several = picked.moves(c)
                if (!readOnly) com.boldblot.backgammonplyground.ui.components.EvaluateLine(several.size, !st.reanalyzing, st.settings, p.ctx().matchLength > 0) { evaluate(it, several) }
                ReviewViewChips(st.view, true, vm::setView, null, Modifier.fillMaxWidth())
                CandidateList(
                    board = p.board, player = Player.HUMAN, analysis = c, factor = factorOf(p),
                    highlightIndex = r.move?.let(::listed), maxRows = Int.MAX_VALUE, selectedIndex = st.candidate,
                    detailed = true,
                    moverColor = colors.human, opponentColor = colors.cpu, moverRim = colors.humanRim, opponentRim = colors.cpuRim,
                    onSelect = { i, _ -> picked.click(c, i, st.candidate); vm.selectCandidate(if (st.candidate == i) null else i) },
                    onDeepen = { _, candidate -> vm.deepenCandidate(candidate) },
                    marked = picked.indices(c),
                    onMultiSelect = if (readOnly) null else { i, ctrl, shift, shownRows -> vm.selectCandidate(if (picked.press(c, i, ctrl, shift, shownRows, st.candidate)) i else null) },
                    onLevel = if (readOnly) null else { i, level -> evaluate(com.boldblot.backgammonplyground.ui.components.levelRequest(st.settings, p.ctx().matchLength > 0, level), picked.targets(c, i)) },
                    levels = com.boldblot.backgammonplyground.ui.components.evaluationLevels(p.ctx().matchLength > 0 && st.settings.analysisEngine.current == com.boldblot.backgammonplyground.core.EngineKind.PURETD),
                )
            }
        }
    }
}

/** [contextParts] as one line, with a checker by each player's score. */
@Composable
internal fun ContextText(
    p: StudyPosition, colors: com.boldblot.backgammonplyground.ui.board.BoardColors,
    style: androidx.compose.ui.text.TextStyle, maxLines: Int = Int.MAX_VALUE,
) {
    val (before, score, after) = contextParts(p)
    com.boldblot.backgammonplyground.ui.components.ScoreText(before, score, after, colors, style = style, maxLines = maxLines, matchLength = p.setup.matchLength)
}

/** The verdict on the last quiz answer to [p] (answered at least once). */
internal fun lastVerdict(p: SavedPosition): QuizVerdict =
    if (p.entity.lastRight == true) QuizVerdict.RIGHT else if (p.entity.lastNeutral) QuizVerdict.NEUTRAL else QuizVerdict.WRONG

/** " (−0.123)": what the last quiz answer to [p] loses by the analysis it has, at the end of the "Last quiz" line; nothing for a best play. */
internal fun lastAnswerErrorText(p: SavedPosition, unit: ErrorUnit): String =
    p.lastAnswer?.let { a -> answerError(p.position, p.analysis, a)?.div(factorOf(p.position))?.takeIf { it >= 0.0005f }?.let { " (${err(-it, unit)})" } }.orEmpty()

internal fun lastQuizText(p: SavedPosition): String = when (lastVerdict(p)) {
    QuizVerdict.RIGHT -> "right"
    QuizVerdict.NEUTRAL -> "neutral"
    QuizVerdict.WRONG -> "missed"
}

/** Green for a right answer, yellow for a neutral one, red for a missed one. */
@Composable
internal fun verdictColor(v: QuizVerdict): Color = when (v) {
    QuizVerdict.RIGHT -> ArrowColors.right
    QuizVerdict.NEUTRAL -> NEUTRAL_YELLOW
    QuizVerdict.WRONG -> MaterialTheme.colorScheme.error
}

private val NEUTRAL_YELLOW = Color(0xFFE6B800)

/** The verdict chip's colour: as the trend chips, green, yellow or red. */
internal fun verdictChipColor(v: QuizVerdict): Color = when (v) {
    QuizVerdict.RIGHT -> Color(0xFF2ECC71)
    QuizVerdict.NEUTRAL -> Color(0xFFF1C40F)
    QuizVerdict.WRONG -> Color(0xFFFF6B6B)
}

/** A coloured chip on the quiz result, as tall as the Learned and Favourite chips. */
@Composable
private fun QuizChip(text: String, colour: Color, bold: Boolean = false) {
    Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp), color = colour) {
        Box(Modifier.heightIn(min = 32.dp).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                text, style = MaterialTheme.typography.labelLarge, fontWeight = if (bold) FontWeight.Bold else null,
                color = Color.Black, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}
