package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.FileDialogs
import com.boldblot.backgammonplyground.KeyActions
import com.boldblot.backgammonplyground.ToolbarIcons
import com.boldblot.backgammonplyground.data.AppTheme
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.showMessage
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.home.MANUAL_URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * An item of the menu bar as data: its [name] and [menu], its shortcut, and whether it can run now. [ofView]: it is offered
 * by the view on show.
 */
class AppCommand(val name: String, val menu: String, val keys: String? = null, val enabled: Boolean = true, val ofView: Boolean = false,
    /** Why it can't run now, for the search. */ val why: String? = null, val run: () -> Unit)

/** What [c] needs, where the view on show doesn't offer it ([offered]: it does, but not for what it shows now). */
fun whyNot(c: Cmd, offered: Boolean): String = when {
    offered -> "not possible here"
    c == Cmd.CLOSE_VIEW -> "nothing to go back to"
    c in GAME_COMMANDS -> "in a game"
    c in REVIEW_COMMANDS -> "open a match first"
    c == Cmd.LEARNED || c == Cmd.FAVOURITE || c == Cmd.DELETE_POSITION || c == Cmd.KEEP_POSITION -> "open a saved position first"
    else -> "open a match or a position first"
}

private val GAME_COMMANDS = setOf(
    Cmd.ROLL_DONE, Cmd.DOUBLE, Cmd.HINT, Cmd.MARK, Cmd.MAX_BEAROFF, Cmd.KEEP_ROLLING, Cmd.BACK_TO_GAME, Cmd.AUTOFINISH, Cmd.RESIGN, Cmd.RESIGN_MATCH,
    Cmd.NEXT_GAME, Cmd.LAST_SUMMARY, Cmd.TOGGLE_STATS, Cmd.ABANDON, Cmd.UNDO, Cmd.REVIEW_MATCH, Cmd.REVIEW_MISTAKES, Cmd.REVIEW_MARKED,
)
private val REVIEW_COMMANDS = setOf(
    Cmd.ANALYZE_AGAIN, Cmd.RESTORE_ORIGINAL, Cmd.STOP_ANALYSIS, Cmd.ANALYZE_ONE, Cmd.QUEUE_ONE, Cmd.QUEUE_MISTAKES, Cmd.REVIEW_STOPS, Cmd.SWAP_PLAYERS,
    Cmd.PREVIOUS, Cmd.NEXT, Cmd.FIRST, Cmd.LAST, Cmd.PREVIOUS_MISTAKE, Cmd.NEXT_MISTAKE, Cmd.PREVIOUS_GAME, Cmd.FOLLOWING_GAME, Cmd.SUMMARY,
    Cmd.ADD_VIDEO, Cmd.SAVE_MATCH, Cmd.SAVE_GAME,
)

/**
 * The [items] that have every word of [query] in their [name], case ignored: first those whose name starts with the text,
 * then those with a word that starts with it, then the rest; the order given is kept among equals.
 */
fun <T> searchByName(items: List<T>, query: String, name: (T) -> String): List<T> {
    val text = query.trim().lowercase()
    if (text.isEmpty()) return items
    val words = text.split(Regex("\\s+"))
    fun startsAWord(s: String): Boolean = generateSequence(s.indexOf(text)) { i -> s.indexOf(text, i + 1) }
        .takeWhile { it >= 0 }.any { it == 0 || !s[it - 1].isLetterOrDigit() }
    return items.map { it to name(it).lowercase() }
        .filter { (_, s) -> words.all { it in s } }
        .sortedBy { (_, s) -> if (s.startsWith(text)) 0 else if (startsAWord(s)) 1 else 2 }
        .map { it.first }
}

/** Everything the menu bar offers, in its order and with its names and shortcuts (see [AppMenuBar]). */
fun appCommands(
    shell: ShellState, cmds: CommandBoard, s: Settings, update: ((Settings) -> Settings) -> Unit, hasMatch: Boolean,
    openUri: (String) -> Unit, onFullScreen: () -> Unit, onQuit: () -> Unit,
): List<AppCommand> = buildList {
    val app = shell.app
    var menu = "File"
    fun item(name: String, keys: String? = null, enabled: Boolean = true, why: String = "not now", run: () -> Unit) { add(AppCommand(name, menu, keys, enabled, why = why, run = run)) }
    fun cmd(c: Cmd, name: String, keys: String? = null) {
        val offered = cmds[c]
        add(AppCommand(offered?.label ?: name, menu, keys, offered?.enabled == true, ofView = true, why = whyNot(c, offered != null)) { cmds.run(c) })
    }

    item("New game…", "Ctrl+N", run = shell::newGame)
    item("Continue match", enabled = hasMatch, why = "no match to continue") { shell.open("game") }
    item("Import matches…", "Ctrl+O") { importMatch(shell) }
    item("Transcribe video…") { shell.transcribeAsk = true }
    cmd(Cmd.ADD_VIDEO, "Add video to this match")
    item("Reopen last tabs", enabled = shell.tabsBefore.isNotEmpty(), why = "none were open", run = shell::reopenTabs)
    item("Import positions…", "Ctrl+Shift+O") { FileDialogs.open("Import positions", com.boldblot.backgammonplyground.FileTypes.POSITIONS)?.let { app.openFile(it) } }
    cmd(Cmd.SAVE_MATCH, "Save match as .mat…", "Ctrl+S")
    cmd(Cmd.SAVE_GAME, "Save game as .mat…")
    item("Export matches…") { shell.exportMatches = true; shell.libraryOpen = true }
    item("Export positions…") { shell.exportPositions = true; shell.positionsOpen = true }
    item("Sync with phone…") { shell.syncOpen = true }
    cmd(Cmd.SAVE_BOARD, "Save board picture…")
    cmd(Cmd.SAVE_TOP5, "Save board with top 5…")
    item("Quit", "Ctrl+Q", run = onQuit)

    menu = "Edit"
    cmd(Cmd.UNDO, "Undo move", "Ctrl+Z")
    cmd(Cmd.COPY_POSITION, "Copy position", "Ctrl+C")
    cmd(Cmd.COPY_XGID, "Copy XGID", "Ctrl+Shift+C")
    cmd(Cmd.COPY_GNU_ID, "Copy GNU ID")
    cmd(Cmd.COPY_DIAGRAM, "Copy text diagram")
    cmd(Cmd.COPY_BOARD, "Copy board picture")
    cmd(Cmd.COPY_TOP5, "Copy board with top 5")
    item("Paste XGID", "Ctrl+V") {
        val text = runCatching {
            java.awt.Toolkit.getDefaultToolkit().systemClipboard.getData(java.awt.datatransfer.DataFlavor.stringFlavor) as String
        }.getOrNull()
        if (text.isNullOrBlank()) showMessage("The clipboard has no text.")
        else app.pasteXgid.tryEmit(com.boldblot.backgammonplyground.core.PositionIds.single(text) ?: text.trim())
    }
    cmd(Cmd.IMPORT_XGID, "Import XGID…")
    item("Preferences…", "Ctrl+,") { shell.openPreferences() }

    menu = "View"
    item("Side panel", "F9", enabled = !shell.onStartPage) { shell.togglePanel() }
    item("Toolbar") { shell.toggleToolbar() }
    item("Names beside the icons") { shell.toolbarLook(names = !shell.toolbarNames) }
    for (i in ToolbarIcons.entries) item("${i.label} icons") { shell.toolbarLook(icons = i) }
    item("Analysis under the board (review)") { shell.toggleAnalysisUnder() }
    item("Hints in the status bar") { shell.toggleHints() }
    item("Side panel on the right") { update { it.copy(railRight = !it.railRight) } }
    item("Every play open in the analysis") { update { it.copy(playsOpen = !it.playsOpen) } }
    item("Show pip counts") { update { it.copy(showPips = !it.showPips) } }
    item("Match score as away") { update { it.copy(scoreAway = !it.scoreAway) } }
    item("Crawford and DMP sign") { update { it.copy(crawfordSign = !it.crawfordSign) } }
    item("Arrows to past positions") { update { it.copy(pastPositions = !it.pastPositions) } }
    item("Home boards on the left") {
        val t = cmds.transcription
        if (t != null) t.setMirrored(!t.mirrored) else update { it.copy(mirrorBoard = !it.mirrorBoard) }
    }
    for (t in AppTheme.entries) item("Theme: ${t.label}") { update { it.copy(appTheme = t) } }
    item("Board only", "Ctrl+B", enabled = !shell.onStartPage) { shell.boardOnly = !shell.boardOnly }
    item("Full screen", "F11", run = onFullScreen)

    menu = "Game"
    cmd(Cmd.PLAY_FROM, "Play from here…", "Ctrl+P")
    cmd(Cmd.ROLL_DONE, "Roll", "Enter")
    cmd(Cmd.DOUBLE, "Double", "D")
    cmd(Cmd.HINT, "Hint", "H")
    cmd(Cmd.MARK, "Mark this position", "M")
    cmd(Cmd.MAX_BEAROFF, "Max Bearoff")
    cmd(Cmd.KEEP_ROLLING, "Keep rolling")
    cmd(Cmd.BACK_TO_GAME, "Back to game")
    cmd(Cmd.AUTOFINISH, "Autofinish game")
    cmd(Cmd.RESIGN, "Resign…")
    cmd(Cmd.RESIGN_MATCH, "Resign match…")
    cmd(Cmd.NEXT_GAME, "Next game")
    cmd(Cmd.LAST_SUMMARY, "Last game's summary")
    cmd(Cmd.TOGGLE_STATS, "Exclude from statistics")
    cmd(Cmd.ABANDON, "Abandon match")

    cmds.transcription?.let { t ->
        menu = "Transcription"
        for (a in com.boldblot.backgammonplyground.ui.transcribe.TAction.entries) {
            val keys = com.boldblot.backgammonplyground.ui.transcribe.transcriptionKeys(a)
            add(AppCommand(t.label(a), menu, keys, t.can(a), ofView = true) { t.run(a) })
        }
        item("Play forced moves automatically") { update { it.copy(autoForced = !it.autoForced) } }
        item("End the turn without confirmation") { update { it.copy(autoConfirm = !it.autoConfirm) } }
        for ((ms, label) in listOf(0 to "Not at all", 500 to "Half a second", 1000 to "1 second", 2000 to "2 seconds")) {
            item("Wait before ending it: $label", enabled = s.autoConfirm) { update { it.copy(confirmDelayMs = ms) } }
        }
        item("Click anywhere to end the turn") { update { it.copy(confirmClickAnywhere = !it.confirmClickAnywhere) } }
        item("Show move help") { update { it.copy(moveHelp = !it.moveHelp) } }
        item("Broadcast banner") { update { it.copy(broadcastBanner = !it.broadcastBanner) } }
    }

    menu = "Go"
    cmd(Cmd.CLOSE_VIEW, "Back", "Alt+Left")
    cmd(Cmd.FIRST, "First decision", "Home")
    cmd(Cmd.PREVIOUS, "Previous", "Page Up")
    cmd(Cmd.NEXT, "Next", "Page Down")
    cmd(Cmd.LAST, "Last decision", "End")
    cmd(Cmd.PREVIOUS_MISTAKE, "Previous mistake", "Ctrl+Page Up")
    cmd(Cmd.NEXT_MISTAKE, "Next mistake", "Ctrl+Page Down")
    cmd(Cmd.REVIEW_STOPS, "What counts as a mistake…")
    cmd(Cmd.PREVIOUS_GAME, "Previous game")
    cmd(Cmd.FOLLOWING_GAME, "Next game")

    menu = "Analyze"
    item("Set up position", "Ctrl+E") { shell.open("position") }
    cmd(Cmd.ANALYZE_NOW, "Analyze")
    cmd(Cmd.ANALYZE_ONE, "Analyze this decision deeper…")
    cmd(Cmd.QUEUE_ONE, "Add to the analysis queue…")
    cmd(Cmd.QUEUE_MISTAKES, "Add my mistakes to the queue…")
    cmd(Cmd.ANALYZE_AGAIN, "Re-analyze…")
    cmd(Cmd.RESTORE_ORIGINAL, "Restore original analysis")
    cmd(Cmd.STOP_ANALYSIS, "Stop analysis")
    cmd(Cmd.DEEP_DIVE, "Deep dive…")
    cmd(Cmd.SAVE_POSITION, "Save to My positions…")
    cmd(Cmd.KEEP_POSITION, "Save this error")
    cmd(Cmd.LEARNED, "Learned")
    cmd(Cmd.FAVOURITE, "Favourite")
    cmd(Cmd.DELETE_POSITION, "Delete this position")
    cmd(Cmd.SWAP_PLAYERS, "Swap players")
    cmd(Cmd.REVIEW_MATCH, "Review match")
    cmd(Cmd.REVIEW_MISTAKES, "Review my mistakes")
    cmd(Cmd.REVIEW_MARKED, "Review marked")
    item("Engine speed test…") { shell.speedTestOpen = true }

    menu = "Study"
    item("New errors") { shell.openPositions(PositionsPane.Errors) }
    item("New Marked") { shell.openPositions(PositionsPane.Marked) }
    item("Learned") { shell.openPositions(PositionsPane.Learned) }
    item("Quiz…") { shell.quizSetup = QuizSetup() }
    item("Quick quiz") { shell.quickQuiz() }
    item("Match equity table…") { cmds[Cmd.MET_TABLE]?.run() ?: run { shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(null, false) } }
    cmd(Cmd.TEMP_MAP, "Temperature map")
    cmd(Cmd.TEMP_PRACTICE, "Practice good / bad rolls")
    cmd(Cmd.TEMP_HITS, "Mark the rolls that hit")
    item("Race") { shell.openRace() }

    menu = "Windows"
    item("Match Library", "Ctrl+1") { shell.libraryOpen = true }
    item("My positions", "Ctrl+2") { shell.openPositions() }
    item("Statistics", "Ctrl+3") { shell.statisticsOpen = true }
    cmd(Cmd.SUMMARY, "Summary")
    item("Analysis queue") { shell.openQueue() }
    item("Bring all to front") { bringAllToFront() }
    for (p in shell.places) item("In its own window: ${p.kind.title}") { if (p.inWindow) p.toTab() else p.toWindow() }
    item("Next tab", "Ctrl+Tab", enabled = shell.tabs.list.size > 1) { shell.tabs.step(1) }
    item("Close tab", "Ctrl+W", enabled = shell.tabs.current != PLAY_TAB) { shell.tabs.close(shell.tabs.current) }
    for (t in shell.tabs.list) item(t.label) { shell.tabs.select(t.key) }
    for (p in shell.places) if (p.inWindow && p.windowOpen) item("${p.kind.title} (window)") { p.bringForward() }

    menu = "Help"
    item("Find a command…", "Ctrl+K") { shell.searchOpen = true }
    item("Shortcuts…", "Ctrl+/") { shell.shortcutsOpen = true }
    item("Manual (boldblot.com)", "F1") { openUri(MANUAL_URL) }
    item("Welcome screen") { shell.welcome = false }
    item("Send error report") { AppLog.sendReport().let { showMessage("Log saved to ${it.path}") } }
    item(if (shell.checkingUpdate) "Checking for updates…" else "Check for updates…", enabled = !shell.checkingUpdate) { shell.checkForUpdates() }
    item("About") { shell.aboutOpen = true }
}

/** [appCommands] as things are now. */
@Composable
internal fun rememberAppCommands(shell: ShellState, gameVm: GameViewModel, onFullScreen: () -> Unit, onQuit: () -> Unit): List<AppCommand> {
    val s by shell.app.settings.settings.collectAsState(initial = Settings())
    val game by gameVm.state.collectAsState()
    val scope = rememberCoroutineScope()
    val uri = LocalUriHandler.current
    return appCommands(
        shell, LocalCommands.current, s, { f -> shell.app.appScope.launch { shell.app.settings.update(f) } },
        hasMatch = game.match != null && game.match?.isOver == false, openUri = uri::openUri, onFullScreen, onQuit,
    )
}

/** A line of the search's list: a command, a match or a folder. */
private class Found(val name: String, val note: String, val keys: String? = null, val enabled: Boolean = true, val run: () -> Unit)

private const val ROWS = 14
private const val SETTING_ROWS = 5

/** The search over the whole main window (Ctrl+K): commands, matches and the folders of My positions. */
@Composable
fun CommandSearch(shell: ShellState, gameVm: GameViewModel, onFullScreen: () -> Unit, onQuit: () -> Unit) {
    // The keys are the search's while it is open.
    DisposableEffect(Unit) {
        KeyActions.hold()
        onDispose { KeyActions.release() }
    }
    val close = { shell.searchOpen = false }
    var query by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf(0) }
    val commands = rememberAppCommands(shell, gameVm, onFullScreen, onQuit)
        // What can't be done now shows, in grey, only when it is searched for.
        .filter { (it.enabled || query.isNotBlank()) && it.name != "Find a command…" }
        // With nothing typed, what the view on show offers comes first; a search keeps the menu's order.
        .let { all -> if (query.isBlank()) all.sortedByDescending { it.ofView } else all }
        .map { Found(it.name, if (it.enabled) it.menu else "${it.menu} · ${it.why}", it.keys, it.enabled, it.run) }
    val places by produceState(emptyList<Found>()) {
        value = withContext(Dispatchers.IO) {
            val folders = shell.app.positions.categories().map { c -> Found(c.name, "Folder") { shell.openPositions(PositionsPane.Folder(c.id)) } }
            val matches = shell.app.repository.history().map { m ->
                Found("${matchTitle(m)} · ${com.boldblot.backgammonplyground.ui.components.dateText(m.startedAt)}", "Match") { shell.open(plainReview(m.id)) }
            }
            folders + matches
        }
    }
    // Without a text, the commands alone.
    val named = searchByName(if (query.isBlank()) commands else commands + places, query) { it.name }.sortedBy { !it.enabled }
    // The settings after them, with room kept for a few: each opens Preferences at its line.
    val settings = com.boldblot.backgammonplyground.ui.home.searchPrefs(query).map { p ->
        Found(p.name, "Preferences · ${p.page.title}") { shell.openPreference(p) }
    }
    val found = named.take((ROWS - settings.size.coerceAtMost(SETTING_ROWS))).let { it + settings.take(ROWS - it.size) }
    val at = picked.coerceIn(0, (found.size - 1).coerceAtLeast(0))
    fun run(f: Found) { if (f.enabled) { close(); f.run() } }
    val focus = remember { FocusRequester() }
    // Over the toolbar's own search field; without a toolbar, near the middle of the top.
    val corner = shell.toolbarVisible && !shell.boardAlone
    val offset = with(LocalDensity.current) { if (corner) IntOffset(-6.dp.roundToPx(), 0) else IntOffset(0, 56.dp.roundToPx()) }
    Popup(alignment = if (corner) Alignment.TopEnd else Alignment.TopCenter, offset = offset, onDismissRequest = close, properties = PopupProperties(focusable = true)) {
        LaunchedEffect(Unit) {
            withFrameNanos {}
            runCatching { focus.requestFocus() }
        }
        Surface(
            // Nothing gets past the search to the menu bar's shortcuts.
            modifier = Modifier.width(560.dp).onKeyEvent { true }.onPreviewKeyEvent { e ->
                val down = e.type == KeyEventType.KeyDown
                when (e.key) {
                    Key.DirectionDown -> { if (down) picked = (at + 1).coerceAtMost((found.size - 1).coerceAtLeast(0)); true }
                    Key.DirectionUp -> { if (down) picked = (at - 1).coerceAtLeast(0); true }
                    Key.Enter, Key.NumPadEnter -> { if (down) found.getOrNull(at)?.let(::run); true }
                    Key.Escape -> { if (down) close(); true }
                    else -> false
                }
            },
            shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), shadowElevation = 12.dp,
        ) {
            Column(Modifier.padding(8.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it; picked = 0 }, singleLine = true,
                    placeholder = { Text("Find a command, match, folder or setting") }, modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
                val grey = MaterialTheme.colorScheme.onSurfaceVariant
                if (found.isEmpty()) Text("Nothing found.", Modifier.padding(8.dp), style = MaterialTheme.typography.bodyMedium, color = grey)
                found.forEachIndexed { i, f ->
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (i == at) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable { run(f) }.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(f.name, style = MaterialTheme.typography.bodyMedium, color = if (f.enabled) androidx.compose.ui.graphics.Color.Unspecified else grey, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Text(f.note, style = MaterialTheme.typography.bodyMedium, color = grey, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 10.dp))
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(0.01f))
                        f.keys?.let { Text(it, style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                    }
                }
            }
        }
    }
}
