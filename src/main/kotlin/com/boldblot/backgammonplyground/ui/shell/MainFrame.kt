package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Star
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.HorizontalDivider
import com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.MenuScope
import com.boldblot.backgammonplyground.ui.transcribe.TAction
import com.boldblot.backgammonplyground.ui.transcribe.TranscriptionMenu
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.DesktopMessages
import com.boldblot.backgammonplyground.FileDialogs
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.showMessage
import com.boldblot.backgammonplyground.ui.components.ToolButton
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.home.MANUAL_URL
import com.boldblot.backgammonplyground.ui.positions.FolderAnalysis
import com.boldblot.backgammonplyground.ui.positions.QuizSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** The main window's frame: toolbar on top, status bar below, and the board's view between them. */
@Composable
fun MainFrame(shell: ShellState, gameVm: GameViewModel, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        if (shell.toolbarVisible && !shell.boardAlone) {
            Toolbar(shell)
            HorizontalDivider()
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            content()
            // The search someone is waiting for, at the bottom: what it is doing, and past its limit the offer to stop.
            com.boldblot.backgammonplyground.ui.components.SearchOverlay(shell.app.engine) {
                shell.openPreferences(com.boldblot.backgammonplyground.ui.home.SettingsGroup.ANALYSIS)
            }
        }
        if (!shell.boardAlone) {
            HorizontalDivider()
            StatusBar(shell, gameVm)
        }
    }
}

internal fun importMatch(shell: ShellState) {
    FileDialogs.openMany("Import matches (.mat or .xg)", com.boldblot.backgammonplyground.FileTypes.MATCHES).takeIf { it.isNotEmpty() }?.let { shell.app.openFiles(it) }
}

@Composable
private fun Toolbar(shell: ShellState) {
    val cmds = LocalCommands.current
    val settings by shell.app.settings.settings.collectAsState(initial = null)
    // Refreshed when the settings change and whenever another view is shown (back from a quiz).
    LaunchedEffect(settings, shell.route) { shell.refreshQuickQuiz() }
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        CompositionLocalProvider(com.boldblot.backgammonplyground.ui.components.LocalToolIcons provides shell.toolbarIcons.size) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Two groups: the places to go to, and what can be done in the view on show. The view's own names stay longest.
            // A game has the most buttons.
            val compact = !shell.toolbarNames || maxWidth < (if (cmds.transcription != null && shell.tabs.selected.kind == TabKind.TRANSCRIPTION) 2170.dp else if (cmds[Cmd.RESIGN] != null) 1610.dp else if (shell.viewTools != null) 1830.dp else if (cmds[Cmd.DEEP_DIVE] == null) 1040.dp else 1400.dp)
            // The search is a field where there is room for it, else a button.
            val tight = maxWidth < 1180.dp
            val compactView = !shell.toolbarNames || maxWidth < 1100.dp
            val compactTools = !shell.toolbarNames || maxWidth < 1330.dp
            val compactTranscription = !shell.toolbarNames || maxWidth < 1820.dp
            Row(Modifier.fillMaxWidth().height((shell.toolbarIcons.size + 20).dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                // The search and Preferences have their room at the right end first; the rest shares what is left.
                Row(Modifier.weight(1f).clipToBounds(), verticalAlignment = Alignment.CenterVertically) {
                ToolButton(Icons.Default.Add, "New game", iconOnly = compact, keys = "Ctrl+N", onClick = shell::newGame)
                ToolButton(Icons.Default.FileOpen, "Import", iconOnly = compact, keys = "Ctrl+O") { importMatch(shell) }
                ToolButton(Icons.Default.LibraryBooks, "Library", iconOnly = compact, keys = "Ctrl+1") { shell.libraryOpen = true }
                ToolButton(Icons.Default.Folder, "Positions", iconOnly = compact, keys = "Ctrl+2") { shell.openPositions() }
                Box {
                    var sizes by remember { mutableStateOf(false) }
                    com.boldblot.backgammonplyground.ui.components.QuickQuizButton(
                        Icons.Default.Bolt,
                        look = shell.quickQuizLook,
                        toAsk = shell.quickQuizToAsk,
                        count = shell.quickQuizCount,
                        iconOnly = compact,
                        onMenu = if (settings?.let(QuizSpec::aligned) == true) ({ sizes = true }) else null,
                    ) { shell.quickQuiz() }
                    // While the quick quiz is aligned, the right button offers a number of positions for one quiz.
                    DropdownMenu(expanded = sizes, onDismissRequest = { sizes = false }, atPointer = true) {
                        QuizSpec.SIZES.forEach { n ->
                            DropdownMenuItem(
                                text = { Text(if (n == 0) "Quick quiz: all positions" else "Quick quiz: $n positions") },
                                onClick = { sizes = false; shell.quickQuiz(limit = n) },
                            )
                        }
                    }
                }
                ToolButton(Icons.Default.BarChart, "Statistics", iconOnly = compact, keys = "Ctrl+3") { shell.statisticsOpen = true }
                ToolButton(Icons.Default.Edit, "Set up position", iconOnly = compact, keys = "Ctrl+E") { shell.open("position") }
                androidx.compose.material3.VerticalDivider(Modifier.padding(horizontal = 8.dp).height((shell.toolbarIcons.size + 6).dp))
                ViewButton(cmds, Cmd.DOUBLE, Icons.Default.KeyboardDoubleArrowUp, "Double", compactView, keys = "D")
                ViewButton(cmds, Cmd.HINT, Icons.Default.Lightbulb, "Hint", compactView, keys = "H")
                ViewButton(cmds, Cmd.UNDO, Icons.AutoMirrored.Filled.Undo, "Undo", compactView, keys = "Ctrl+Z")
                ViewButton(cmds, Cmd.MARK, com.boldblot.backgammonplyground.ui.components.BlotIcon, "Mark", compactView, keys = "M")
                ViewButton(cmds, Cmd.RESIGN, Icons.Default.Flag, "Resign", compactView)
                if (settings?.chipsInToolbar == true) {
                    ViewButton(cmds, Cmd.MAX_BEAROFF, Icons.Default.FastForward, "Max Bearoff", compactView)
                    ViewButton(cmds, Cmd.KEEP_ROLLING, Icons.Default.Casino, "Keep rolling", compactView)
                }
                ViewButton(cmds, Cmd.BACK_TO_GAME, Icons.Default.History, "Back to game", compactView)
                // In a review it is a sub-tab.
                if (shell.tabs.selected.kind != TabKind.MATCH) ViewButton(cmds, Cmd.SUMMARY, Icons.Default.BarChart, "Summary", compactView)
                // One Save: a new error goes to the folder of Preferences → Sort into; the menu can save it to another.
                if (cmds[Cmd.KEEP_POSITION] == null) ViewButton(cmds, Cmd.SAVE_POSITION, Icons.Default.BookmarkAdd, "Save position", compactView)
                ViewButton(cmds, Cmd.KEEP_POSITION, Icons.Default.BookmarkAdd, "Save", compactView)
                ViewButton(cmds, Cmd.LEARNED, Icons.Default.TaskAlt, "Learned", compactView)
                ViewButton(cmds, Cmd.FAVOURITE, if (cmds[Cmd.FAVOURITE]?.checked == true) Icons.Default.Star else Icons.Default.StarBorder, "Favourite", compactView)
                ViewButton(cmds, Cmd.DELETE_POSITION, Icons.Default.Delete, "Delete", compactView)
                cmds[Cmd.DEEP_DIVE]?.let { d ->
                    ToolButton(com.boldblot.backgammonplyground.ui.components.deepDiveVector(androidx.compose.material3.LocalContentColor.current), "Deep dive", enabled = d.enabled, iconOnly = compactView, tint = androidx.compose.ui.graphics.Color.Unspecified) { d.run() }
                }
                LearningButton(shell, cmds, compactView)
                // A list's own actions, which take the rest of the row.
                val tools = shell.viewTools
                if (tools != null) CompositionLocalProvider(com.boldblot.backgammonplyground.ui.components.LocalIconsOnly provides compactTools) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, content = tools)
                }
                cmds.transcription?.let { TranscriptionButtons(it, compact = compactTranscription) }
                }
                SearchBox(shell, wide = !tight)
                ToolButton(Icons.Default.Settings, "Preferences", iconOnly = compact, keys = "Ctrl+,") { shell.openPreferences() }
            }
        }
        }
    }
}

/** Where the search is: a click opens it in the same place, wider. */
@Composable
private fun SearchBox(shell: ShellState, wide: Boolean) {
    if (!wide) return ToolButton(Icons.Default.Search, "Search", iconOnly = true, keys = "Ctrl+K") { shell.searchOpen = true }
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)
    Row(
        Modifier.padding(horizontal = 6.dp).width(170.dp).height(28.dp).clip(shape).background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape).clickable { shell.searchOpen = true }.pointerHoverIcon(PointerIcon.Text).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        androidx.compose.material3.Icon(Icons.Default.Search, null, Modifier.size(16.dp), tint = grey)
        Text("Search", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = grey, maxLines = 1)
        Text("Ctrl+K", style = MaterialTheme.typography.labelMedium, color = grey, maxLines = 1)
    }
}

/** The transcription view's actions. */
@Composable
private fun TranscriptionButtons(menu: TranscriptionMenu, compact: Boolean) {
    @Composable
    fun button(a: TAction, icon: androidx.compose.ui.graphics.vector.ImageVector, named: Boolean = !compact) =
        ToolButton(icon, menu.label(a), enabled = menu.can(a), iconOnly = !named, keys = com.boldblot.backgammonplyground.ui.transcribe.transcriptionKeys(a)) { menu.run(a) }
    button(TAction.SAVE, Icons.Default.BookmarkAdd)
    button(TAction.DOUBLE, Icons.Default.KeyboardDoubleArrowUp)
    button(TAction.TAKE, Icons.Default.Check)
    button(TAction.DROP, Icons.Default.Close)
    if (TAction.BEAVER !in menu.unavailable) button(TAction.BEAVER, Icons.Default.SwapVert)
    button(TAction.RESIGN, Icons.Default.Flag)
    button(TAction.HINT, Icons.Default.Lightbulb)
    button(TAction.INSERT, Icons.Default.Add)
    button(TAction.DELETE, Icons.Default.Delete)
    button(TAction.DELETE_FROM, Icons.Default.DeleteSweep)
    if (TAction.END_NOW !in menu.unavailable) {
        button(TAction.END_NOW, Icons.Default.SkipNext, named = true)
        button(TAction.GAME_STARTS, Icons.Default.PlayArrow)
    }
    if (TAction.ADD_VIDEO !in menu.unavailable) button(TAction.ADD_VIDEO, Icons.Default.FileOpen)
    button(TAction.DETAILS, Icons.Default.Info)
}

/** The open book: the learning tools of the view on the board (Settings → Learning tools can hide it). */
@Composable
private fun LearningButton(shell: ShellState, cmds: CommandBoard, compact: Boolean) {
    val s by shell.app.settings.settings.collectAsState(initial = Settings())
    val tools = listOf(
        Cmd.MET_TABLE to "Match equity table", Cmd.TEMP_MAP to "Temperature map",
        Cmd.TEMP_PRACTICE to "Practice good / bad rolls", Cmd.TEMP_HITS to "Mark the rolls that hit",
    )
    if (!s.learningButton || tools.none { cmds[it.first] != null }) return
    var open by remember { mutableStateOf(false) }
    Box {
        if (compact) ToolButton(Icons.AutoMirrored.Filled.MenuBook, "Learning tools", iconOnly = true) { open = true }
        else com.boldblot.backgammonplyground.ui.components.Tooltip("Learning tools") { ToolButton(Icons.AutoMirrored.Filled.MenuBook, "Tools") { open = true } }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            tools.forEach { (cmd, label) ->
                // Without a score on show, the match equity table opens as it is, as from the Study menu.
                val table = cmd == Cmd.MET_TABLE && !cmds.enabled(cmd)
                DropdownMenuItem(
                    text = { Text(label) }, enabled = table || cmds.enabled(cmd),
                    onClick = { open = false; if (table) shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(null, false) else cmds.run(cmd) },
                )
            }
            DropdownMenuItem(text = { Text("Race") }, onClick = { open = false; shell.openRace() })
        }
    }
}

/** A toolbar button only the views that offer [cmd] show. */
@Composable
private fun ViewButton(cmds: CommandBoard, cmd: Cmd, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, compact: Boolean, keys: String? = null) {
    val c = cmds[cmd] ?: return
    ToolButton(icon, c.label ?: label, enabled = c.enabled, selected = c.checked == true, iconOnly = compact, keys = keys) { c.run() }
}

/** Who is ahead in the race; the counts themselves are on the board. */
fun pipLine(mine: Int, theirs: Int): String = when {
    mine < theirs -> "You lead by ${theirs - mine}"
    mine > theirs -> "You trail by ${mine - theirs}"
    else -> "Even race"
}

/** The main window's title: what is on show, then the app. */
@Composable
fun windowTitle(shell: ShellState, gameVm: GameViewModel): String {
    val tab = shell.tabs.selected
    val what = if (tab.kind != TabKind.PLAY) tab.label else {
        val game by gameVm.state.collectAsState()
        game.match?.takeIf { shell.route == "game" }?.let { "${it.opponentLabel} · " + if (it.rules.isMoney) "money" else "${it.rules.length} pt" }
    }
    return if (what == null) APP_TITLE else "$what – $APP_TITLE"
}

const val APP_TITLE = "Backgammon PlyGround"

/** "3-ply, fast · cube 4-ply": the levels of the view on show, checker play and cube. */
fun levelLine(checker: com.boldblot.backgammonplyground.core.Depth, cube: com.boldblot.backgammonplyground.core.Depth): String =
    checker.label() + if (cube.label(cube = true) == checker.label()) "" else " · cube ${cube.label(cube = true)}"

/** All the background analysis there is, in decisions: done and in all; null when there is none. */
fun analysisCount(work: Collection<com.boldblot.backgammonplyground.engine.WorkItem>, queueDone: Int, queueTotal: Int, folder: Pair<Int, Int>?, finished: Int = 0): Pair<Int, Int>? {
    val jobs = work.filter { it.kind == com.boldblot.backgammonplyground.engine.WorkKind.MATCH || it.kind == com.boldblot.backgammonplyground.engine.WorkKind.SET }
    val left = jobs.sumOf { it.left } + (queueTotal - queueDone) + (folder?.let { it.second - it.first } ?: 0)
    if (left <= 0) return null
    val total = jobs.sumOf { it.total } + (if (queueTotal > queueDone) queueTotal else 0) + (folder?.second ?: 0) + finished
    return (total - left) to total
}

/** What the status bar says about a position: who is ahead and the score, from its XGID. */
fun positionLine(xgid: String, pips: Boolean, /** The user is the other side of [xgid]. */ flipped: Boolean = false): String? = runCatching {
    val p = com.boldblot.backgammonplyground.core.PositionIds.parseXgid(xgid)
    val me = if (flipped) com.boldblot.backgammonplyground.core.Player.CPU else com.boldblot.backgammonplyground.core.Player.HUMAN
    val they = com.boldblot.backgammonplyground.core.Player.other(me)
    listOfNotNull(
        pipLine(p.board.pipCount(me), p.board.pipCount(they)).takeIf { pips },
        if (p.matchLength > 0) "${p.score[me]} – ${p.score[they]} to ${p.matchLength}" + (if (p.crawford) ", Crawford" else "") else "Money",
    ).joinToString("  ·  ")
}.getOrNull()

/** What can be done in the view on show, for the status bar; null: nothing worth a line. */
fun viewHint(kind: TabKind, route: String?): String? = when (kind) {
    TabKind.PLAY -> if (route == "game") "Space rolls and ends the turn · Backspace or right-click takes a checker back" else "Enter starts, or continues the match"
    TabKind.PRACTICE -> "A practice game: it doesn't count in your statistics · Space rolls and ends the turn"
    TabKind.MATCH -> "Page Down and Page Up step through the decisions, with Ctrl through the mistakes"
    TabKind.LIBRARY -> "Double-click reviews a match · right-click for more · Ctrl or Shift selects several"
    TabKind.TRANSCRIPTION -> "Type the dice, then click the checkers · Enter ends the turn"
    TabKind.POSITIONS -> "Double-click opens a position · drag it to a folder · right-click for more · Ctrl or Shift selects several"
    TabKind.STATISTICS -> "Point at a graph for its numbers · a click on a match or a folder opens it"
    TabKind.POSITION, TabKind.SET -> "Click a move to see it on the board · Page Down and Page Up go to the next and previous position"
    TabKind.QUIZ -> "Click the checkers or press a number to answer · Enter goes on · right-click takes a checker back"
    TabKind.ANALYZE -> "Left button: your checkers, right button: the opponent's · click the dice, cube or score"
    TabKind.DEEP_DIVE -> "Click a point of the graph, or a cell, to see that position on the board"
}

@Composable
private fun StatusBar(shell: ShellState, gameVm: GameViewModel) {
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        DesktopMessages.flow.collectLatest {
            message = it
            delay(8000)
            message = null
        }
    }
    val s by shell.app.settings.settings.collectAsState(initial = Settings())
    // The levels of the view on show: its own, the quiz's or the game's, else those for a match or an unlimited game.
    val match = remember(shell.position) {
        shell.position?.let { runCatching { com.boldblot.backgammonplyground.core.PositionIds.parseXgid(it).matchLength > 0 }.getOrNull() } ?: true
    }
    val level = when (shell.tabs.selected.kind) {
        TabKind.QUIZ -> levelLine(s.quizCheckerDepth(match), s.quizCubeDepth(match))
        TabKind.PLAY, TabKind.PRACTICE -> levelLine(
            com.boldblot.backgammonplyground.core.Depth.of(com.boldblot.backgammonplyground.core.Depth.resolve(s.playCheckerCode, match)),
            com.boldblot.backgammonplyground.core.Depth.of(com.boldblot.backgammonplyground.core.Depth.resolve(s.playCubeCode, match)),
        )
        else -> shell.levels?.let { levelLine(it.first, it.second) } ?: levelLine(s.checkerDepth(match), s.cubeDepth(match))
    }
    val folder by FolderAnalysis.progress.collectAsState()
    val status = LocalStatus.current
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            Modifier.fillMaxWidth().height(26.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // The engine the analyses here are made with.
            Text("${s.puretdNet.engineName} · $level", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false, color = grey)
            status.items.forEach { StatusEntry(it.text, it.progress, it.onStop) }
            // All the background analysis in one line: imports, the game played now, queued decisions, a folder. A click lists them.
            val queue by shell.app.queue.state.collectAsState()
            val work by shell.app.work.items.collectAsState()
            val finished by shell.app.work.finished.collectAsState()
            analysisCount(work.values, queue.done, queue.total, folder?.let { it.done to it.total }, finished)?.let { (done, total) ->
                Box(Modifier.clickable { shell.openQueue() }.pointerHoverIcon(PointerIcon.Hand)) {
                    StatusEntry("Analyzing: $done of $total", done / total.coerceAtLeast(1).toFloat(), null)
                }
            }
            // A message for a few seconds, else what can be done here.
            val hint = if (shell.hints) viewHint(shell.tabs.selected.kind, shell.route) else null
            Text(
                message ?: hint.orEmpty(), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (message != null) MaterialTheme.colorScheme.onSurface else grey, modifier = Modifier.weight(1f),
            )
            shell.position?.let { id ->
                remember(id, s.showPips, shell.positionFlipped) { positionLine(id, s.showPips, shell.positionFlipped) }?.let { Text(it, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                Text(
                    id, style = MaterialTheme.typography.labelMedium.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace), color = grey, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 260.dp).clickable { com.boldblot.backgammonplyground.ui.review.PositionShare.text(id) }.pointerHoverIcon(PointerIcon.Hand),
                )
            }
        }
    }
}

@Composable
private fun StatusEntry(text: String, progress: Float?, onStop: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        progress?.let { p -> LinearProgressIndicator(progress = { p }, modifier = Modifier.width(90.dp)) }
        onStop?.let { stop ->
            TextButton(
                onClick = stop, modifier = Modifier.height(24.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp),
            ) { Text("Stop", style = MaterialTheme.typography.labelMedium) }
        }
    }
}

/** The menu bar. Everything is here; what the view on the board can't do now is greyed out. */
@Composable
fun FrameWindowScope.AppMenuBar(shell: ShellState, gameVm: GameViewModel, onFullScreen: () -> Unit, onQuit: () -> Unit) {
    val app = shell.app
    val cmds = LocalCommands.current
    val s by app.settings.settings.collectAsState(initial = Settings())
    val scope = rememberCoroutineScope()
    fun update(f: (Settings) -> Settings) { scope.launch { app.settings.update(f) } }
    val uri = LocalUriHandler.current
    val game by gameVm.state.collectAsState()
    val hasMatch = game.match != null && game.match?.isOver == false
    // The matches opened last, then the newest of the library, ten in all.
    val recent by androidx.compose.runtime.produceState(emptyList<Pair<Long, String>>(), shell.recent, shell.tabs.list.size) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { shell.app.repository.recentMatches(shell.recent, 10) }.map { it.id to matchTitle(it) }
    }
    val transcribing = shell.tabs.selected.kind == TabKind.TRANSCRIPTION && cmds.transcription != null
    // Swing draws a menu that comes, but leaves one that goes on show until something else draws the bar.
    LaunchedEffect(transcribing) {
        androidx.compose.runtime.withFrameNanos {}
        window.jMenuBar?.let { it.revalidate(); it.repaint() }
    }
    MenuBar {
        Menu("File", mnemonic = 'F') {
            Item("New game…", shortcut = KeyShortcut(Key.N, ctrl = true), onClick = shell::newGame)
            Item("Continue match", enabled = hasMatch) { shell.open("game") }
            Separator()
            Item("Import matches…", shortcut = KeyShortcut(Key.O, ctrl = true)) { importMatch(shell) }
            Item("Transcribe video…") { shell.transcribeAsk = true }
            CmdItem(cmds, Cmd.ADD_VIDEO, "Add video to this match")
            Menu("Open recent", enabled = recent.isNotEmpty()) {
                for ((id, title) in recent) Item(title) { shell.open(plainReview(id)) }
            }
            Item("Reopen last tabs", enabled = shell.tabsBefore.isNotEmpty(), onClick = shell::reopenTabs)
            Item("Import positions…", shortcut = KeyShortcut(Key.O, ctrl = true, shift = true)) {
                FileDialogs.open("Import positions", com.boldblot.backgammonplyground.FileTypes.POSITIONS)?.let { app.openFile(it) }
            }
            Separator()
            CmdItem(cmds, Cmd.SAVE_MATCH, "Save match as .mat…", KeyShortcut(Key.S, ctrl = true))
            CmdItem(cmds, Cmd.SAVE_GAME, "Save game as .mat…")
            Item("Export matches…") { shell.exportMatches = true; shell.libraryOpen = true }
            Item("Export positions…") { shell.exportPositions = true; shell.positionsOpen = true }
            Separator()
            Item("Sync with phone…") { shell.syncOpen = true }
            Separator()
            CmdItem(cmds, Cmd.SAVE_BOARD, "Save board picture…")
            CmdItem(cmds, Cmd.SAVE_TOP5, "Save board with top 5…")
            Separator()
            Item("Quit", shortcut = KeyShortcut(Key.Q, ctrl = true), onClick = onQuit)
        }
        Menu("Edit", mnemonic = 'E') {
            CmdItem(cmds, Cmd.UNDO, "Undo move", KeyShortcut(Key.Z, ctrl = true))
            Separator()
            // As in eXtreme Gammon: Ctrl+C the position as text (XGID, board, analysis), Ctrl+Shift+C the XGID alone.
            // A text box that has the focus takes Ctrl+C itself.
            CmdItem(cmds, Cmd.COPY_POSITION, "Copy position", KeyShortcut(Key.C, ctrl = true))
            CmdItem(cmds, Cmd.COPY_XGID, "Copy XGID", KeyShortcut(Key.C, ctrl = true, shift = true))
            CmdItem(cmds, Cmd.COPY_GNU_ID, "Copy GNU ID")
            CmdItem(cmds, Cmd.COPY_DIAGRAM, "Copy text diagram")
            CmdItem(cmds, Cmd.COPY_BOARD, "Copy board picture")
            CmdItem(cmds, Cmd.COPY_TOP5, "Copy board with top 5")
            // A text box that has the focus takes Ctrl+V itself; everywhere else it opens the position in Analyze Position.
            Item("Paste XGID", shortcut = KeyShortcut(Key.V, ctrl = true)) {
                val text = runCatching {
                    java.awt.Toolkit.getDefaultToolkit().systemClipboard.getData(java.awt.datatransfer.DataFlavor.stringFlavor) as String
                }.getOrNull()
                if (text.isNullOrBlank()) showMessage("The clipboard has no text.")
                // The one position in the text (an XGID anywhere in it), else the text as it is, for the message.
                else app.pasteXgid.tryEmit(com.boldblot.backgammonplyground.core.PositionIds.single(text) ?: text.trim())
            }
            CmdItem(cmds, Cmd.IMPORT_XGID, "Import XGID…")
            Separator()
            Item("Preferences…", shortcut = KeyShortcut(Key.Comma, ctrl = true)) { shell.openPreferences() }
        }
        Menu("View", mnemonic = 'V') {
            CheckboxItem("Side panel", shell.panelVisible, enabled = !shell.onStartPage, shortcut = KeyShortcut(Key.F9)) { shell.togglePanel() }
            CheckboxItem("Toolbar", shell.toolbarVisible) { shell.toggleToolbar() }
            Menu("Toolbar buttons") {
                CheckboxItem("Names beside the icons", shell.toolbarNames) { v -> shell.toolbarLook(names = v) }
                Separator()
                for (i in com.boldblot.backgammonplyground.ToolbarIcons.entries) RadioButtonItem("${i.label} icons", selected = shell.toolbarIcons == i) { shell.toolbarLook(icons = i) }
            }
            CheckboxItem("Analysis under the board (review)", shell.analysisUnder) { shell.toggleAnalysisUnder() }
            CheckboxItem("Hints in the status bar", shell.hints) { shell.toggleHints() }
            CheckboxItem("Side panel on the right", s.railRight) { v -> update { it.copy(railRight = v) } }
            Separator()
            CheckboxItem("Every play open in the analysis", s.playsOpen) { v -> update { it.copy(playsOpen = v) } }
            CheckboxItem("Show pip counts", s.showPips) { v -> update { it.copy(showPips = v) } }
            CheckboxItem("Match score as away", s.scoreAway) { v -> update { it.copy(scoreAway = v) } }
            CheckboxItem("Crawford and DMP sign", s.crawfordSign) { v -> update { it.copy(crawfordSign = v) } }
            CheckboxItem("Arrows to past positions", s.pastPositions) { v -> update { it.copy(pastPositions = v) } }
            CheckboxItem("Home boards on the left", cmds.transcription?.mirrored ?: s.mirrorBoard) { v ->
                cmds.transcription?.setMirrored?.invoke(v) ?: update { it.copy(mirrorBoard = v) }
            }
            Separator()
            Menu("Theme") {
                com.boldblot.backgammonplyground.data.AppTheme.entries.forEach { t ->
                    RadioButtonItem(t.label, selected = s.appTheme == t) { update { it.copy(appTheme = t) } }
                }
            }
            Separator()
            CheckboxItem("Board only", shell.boardOnly, enabled = !shell.onStartPage, shortcut = KeyShortcut(Key.B, ctrl = true)) { shell.boardOnly = it }
            Item("Full screen", shortcut = KeyShortcut(Key.F11), onClick = onFullScreen)
        }
        Menu("Game", mnemonic = 'G') {
            Separator()
            CmdItem(cmds, Cmd.PLAY_FROM, "Play from here…", KeyShortcut(Key.P, ctrl = true))
            Separator()
            CmdItem(cmds, Cmd.ROLL_DONE, "Roll", KeyShortcut(Key.Enter))
            CmdItem(cmds, Cmd.DOUBLE, "Double", KeyShortcut(Key.D))
            CmdItem(cmds, Cmd.HINT, "Hint", KeyShortcut(Key.H))
            CmdCheck(cmds, Cmd.MARK, "Mark this position", KeyShortcut(Key.M))
            Separator()
            CmdCheck(cmds, Cmd.MAX_BEAROFF, "Max Bearoff")
            CmdCheck(cmds, Cmd.KEEP_ROLLING, "Keep rolling")
            CmdItem(cmds, Cmd.BACK_TO_GAME, "Back to game")
            CmdItem(cmds, Cmd.AUTOFINISH, "Autofinish game")
            Separator()
            CmdItem(cmds, Cmd.RESIGN, "Resign…")
            CmdItem(cmds, Cmd.RESIGN_MATCH, "Resign match…")
            CmdItem(cmds, Cmd.NEXT_GAME, "Next game")
            CmdItem(cmds, Cmd.LAST_SUMMARY, "Last game's summary")
            CmdItem(cmds, Cmd.TOGGLE_STATS, "Exclude from statistics")
            CmdItem(cmds, Cmd.ABANDON, "Abandon match")
        }
        if (transcribing) cmds.transcription?.let { TranscriptionItems(it, s, ::update) }
        Menu("Go", mnemonic = 'O') {
            CmdItem(cmds, Cmd.CLOSE_VIEW, "Back", KeyShortcut(Key.DirectionLeft, alt = true))
            Separator()
            CmdItem(cmds, Cmd.FIRST, "First decision", KeyShortcut(Key.MoveHome))
            CmdItem(cmds, Cmd.PREVIOUS, "Previous", KeyShortcut(Key.PageUp))
            CmdItem(cmds, Cmd.NEXT, "Next", KeyShortcut(Key.PageDown))
            CmdItem(cmds, Cmd.LAST, "Last decision", KeyShortcut(Key.MoveEnd))
            Separator()
            CmdItem(cmds, Cmd.PREVIOUS_MISTAKE, "Previous mistake", KeyShortcut(Key.PageUp, ctrl = true))
            CmdItem(cmds, Cmd.NEXT_MISTAKE, "Next mistake", KeyShortcut(Key.PageDown, ctrl = true))
            CmdItem(cmds, Cmd.REVIEW_STOPS, "What counts as a mistake…")
            Separator()
            CmdItem(cmds, Cmd.PREVIOUS_GAME, "Previous game")
            CmdItem(cmds, Cmd.FOLLOWING_GAME, "Next game")
        }
        Menu("Analyze", mnemonic = 'A') {
            Item("Set up position", shortcut = KeyShortcut(Key.E, ctrl = true)) { shell.open("position") }
            Separator()
            CmdItem(cmds, Cmd.ANALYZE_NOW, "Analyze")
            CmdItem(cmds, Cmd.ANALYZE_ONE, "Analyze this decision deeper…")
            CmdItem(cmds, Cmd.QUEUE_ONE, "Add to the analysis queue…")
            CmdItem(cmds, Cmd.QUEUE_MISTAKES, "Add my mistakes to the queue…")
            CmdItem(cmds, Cmd.ANALYZE_AGAIN, "Re-analyze…")
            CmdItem(cmds, Cmd.RESTORE_ORIGINAL, "Restore original analysis")
            CmdItem(cmds, Cmd.STOP_ANALYSIS, "Stop analysis")
            Separator()
            CmdItem(cmds, Cmd.DEEP_DIVE, "Deep dive…")
            CmdItem(cmds, Cmd.SAVE_POSITION, "Save to My positions…")
            CmdItem(cmds, Cmd.KEEP_POSITION, "Save this error")
            CmdCheck(cmds, Cmd.LEARNED, "Learned")
            CmdCheck(cmds, Cmd.FAVOURITE, "Favourite")
            CmdItem(cmds, Cmd.DELETE_POSITION, "Delete this position")
            CmdCheck(cmds, Cmd.SWAP_PLAYERS, "Swap players")
            Separator()
            CmdItem(cmds, Cmd.REVIEW_MATCH, "Review match")
            CmdItem(cmds, Cmd.REVIEW_MISTAKES, "Review my mistakes")
            CmdItem(cmds, Cmd.REVIEW_MARKED, "Review marked")
            Separator()
            Item("Engine speed test…") { shell.speedTestOpen = true }
        }
        Menu("Study", mnemonic = 'S') {
            Item("New errors") { shell.openPositions(PositionsPane.Errors) }
            Item("New Marked") { shell.openPositions(PositionsPane.Marked) }
            Item("Learned") { shell.openPositions(PositionsPane.Learned) }
            Separator()
            Item("Quiz…") { shell.quizSetup = QuizSetup() }
            Item("Quick quiz") { shell.quickQuiz() }
            Separator()
            Menu("Learning tools") {
                Item("Match equity table…") {
                    // The view on the board knows the score; without one the table is shown as it is.
                    cmds[Cmd.MET_TABLE]?.run() ?: run { shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(null, false) }
                }
                CmdItem(cmds, Cmd.TEMP_MAP, "Temperature map")
                CmdItem(cmds, Cmd.TEMP_PRACTICE, "Practice good / bad rolls")
                CmdItem(cmds, Cmd.TEMP_HITS, "Mark the rolls that hit")
                Item("Race") { shell.openRace() }
            }
        }
        Menu("Windows", mnemonic = 'W') {
            Item("Match Library", shortcut = KeyShortcut(Key.One, ctrl = true)) { shell.libraryOpen = true }
            Item("My positions", shortcut = KeyShortcut(Key.Two, ctrl = true)) { shell.openPositions() }
            Item("Statistics", shortcut = KeyShortcut(Key.Three, ctrl = true)) { shell.statisticsOpen = true }
            CmdItem(cmds, Cmd.SUMMARY, "Summary")
            Item("Analysis queue") { shell.openQueue() }
            Menu("In its own window") {
                for (p in shell.places) CheckboxItem(p.kind.title, p.inWindow) { own -> if (own) p.toWindow() else p.toTab() }
            }
            Separator()
            Item("Next tab", enabled = shell.tabs.list.size > 1, shortcut = KeyShortcut(Key.Tab, ctrl = true)) { shell.tabs.step(1) }
            Item("Close tab", enabled = shell.tabs.current != PLAY_TAB, shortcut = KeyShortcut(Key.W, ctrl = true)) { shell.tabs.close(shell.tabs.current) }
            Separator()
            // What is open: a dot by the tab on show, and the lists that have a window.
            for (t in shell.tabs.list) RadioButtonItem(t.label, selected = t.key == shell.tabs.current) { shell.tabs.select(t.key) }
            for (p in shell.places) if (p.inWindow && p.windowOpen) Item("${p.kind.title} (window)") { p.bringForward() }
            Item("Bring all to front") { bringAllToFront() }
        }
        Menu("Help", mnemonic = 'H') {
            Item("Find a command…", shortcut = KeyShortcut(Key.K, ctrl = true)) { shell.searchOpen = true }
            Item("Shortcuts…", shortcut = KeyShortcut(Key.Slash, ctrl = true)) { shell.shortcutsOpen = true }
            Separator()
            Item("Manual (boldblot.com)", shortcut = KeyShortcut(Key.F1)) { uri.openUri(MANUAL_URL) }
            Item("Welcome screen") { shell.welcome = false }
            Item("Send error report") { AppLog.sendReport().let { showMessage("Log saved to ${it.path}") } }
            Item(if (shell.checkingUpdate) "Checking for updates…" else "Check for updates…", enabled = !shell.checkingUpdate) { shell.checkForUpdates() }
            Separator()
            Item("About") { shell.aboutOpen = true }
        }
    }
}

/** The Transcription menu: every action with its key, then the options (XG's). */
@Composable
private fun androidx.compose.ui.window.MenuBarScope.TranscriptionItems(
    menu: TranscriptionMenu, s: Settings, update: ((Settings) -> Settings) -> Unit,
) {
    Menu("Transcription", mnemonic = 'T') {
        for (a in TAction.entries) {
            if (a.group) Separator()
            Item(menu.label(a), enabled = menu.can(a), shortcut = a.key?.let { KeyShortcut(it, ctrl = a.ctrl) }) { menu.run(a) }
        }
        Separator()
        CheckboxItem("Play forced moves automatically", s.autoForced) { v -> update { it.copy(autoForced = v) } }
        CheckboxItem("End the turn without confirmation", s.autoConfirm) { v -> update { it.copy(autoConfirm = v) } }
        Menu("Wait before ending it", enabled = s.autoConfirm) {
            for ((ms, label) in listOf(0 to "Not at all", 500 to "Half a second", 1000 to "1 second", 2000 to "2 seconds")) {
                RadioButtonItem(label, selected = s.confirmDelayMs == ms) { update { it.copy(confirmDelayMs = ms) } }
            }
        }
        CheckboxItem("Click anywhere to end the turn", s.confirmClickAnywhere) { v -> update { it.copy(confirmClickAnywhere = v) } }
        CheckboxItem("Show move help", s.moveHelp) { v -> update { it.copy(moveHelp = v) } }
        CheckboxItem("Broadcast banner", s.broadcastBanner) { v -> update { it.copy(broadcastBanner = v) } }
    }
}

/** A menu item for [cmd]: greyed out unless the view on the board offers it now. */
@Composable
private fun MenuScope.CmdItem(cmds: CommandBoard, cmd: Cmd, text: String, shortcut: KeyShortcut? = null) {
    val c = cmds[cmd]
    Item(c?.label ?: text, enabled = c?.enabled == true, shortcut = shortcut) { c?.run() }
}

/** The same for a command that is on or off. */
@Composable
private fun MenuScope.CmdCheck(cmds: CommandBoard, cmd: Cmd, text: String, shortcut: KeyShortcut? = null) {
    val c = cmds[cmd]
    CheckboxItem(c?.label ?: text, c?.checked == true, enabled = c?.enabled == true, shortcut = shortcut) { c?.run() }
}
