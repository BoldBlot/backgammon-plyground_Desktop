package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.ViewPrefs
import com.boldblot.backgammonplyground.data.PositionsRepository
import com.boldblot.backgammonplyground.ui.home.SettingsGroup
import com.boldblot.backgammonplyground.ui.positions.QuizSpec
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** What the My positions window shows on the right; the tree on its left picks it. */
sealed interface PositionsPane {
    /** All positions (null), No folder, or a folder. */
    data class Folder(val id: Long?) : PositionsPane
    data object Errors : PositionsPane
    data object Marked : PositionsPane
    data object Learned : PositionsPane
}

/** The Quiz setup dialog's starting point. */
data class QuizSetup(val folders: List<Long> = emptyList(), val filter: Set<String> = emptySet())

/**
 * Which windows and dialogs are open, and the requests that reach the main board from anywhere: the menu bar, the toolbar and
 * the separate windows all go through this.
 */
class ShellState(val app: PlyGroundApp) {
    /** The main window, once it exists. */
    var mainWindow by mutableStateOf<java.awt.Window?>(null)

    private fun raiseMain() {
        mainWindow?.let { it.toFront(); it.requestFocus() }
    }

    /** Brings the main window forward (a view was opened from another window). */
    fun bringMainForward() = raiseMain()

    /** The main window's tabs. */
    val tabs = WorkTabs(onClosed = { if (it.kind == TabKind.STATISTICS) statisticsQuiz = false })

    private val view = ViewPrefs.load()

    /**
     * One of the three lists: a tab of the main window, or a window of its own where the user moved it there. Every "open" counts, so a
     * window that is already open comes to the front.
     */
    inner class Place(val kind: TabKind, val key: String) {
        var inWindow by mutableStateOf(key in view.ownWindows)
            private set
        var windowOpen by mutableStateOf(false)
            private set
        var requests by androidx.compose.runtime.mutableIntStateOf(0)
            private set

        operator fun getValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>) = if (inWindow) windowOpen else tabs[key] != null
        operator fun setValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>, value: Boolean) {
            when {
                inWindow -> { windowOpen = value; if (value) requests++ }
                value -> { tabs.show(key, kind); raiseMain() }
                else -> tabs.close(key)
            }
        }

        fun bringForward() { requests++ }

        /** From a tab to a window of its own, which it then opens in from now on. */
        fun toWindow() { tabs.close(key); inWindow = true; windowOpen = true; requests++; saveView() }

        /** Back into the main window's tabs. */
        fun toTab() { val open = windowOpen; windowOpen = false; inWindow = false; saveView(); if (open) { tabs.show(key, kind); raiseMain() } }
    }

    val library = Place(TabKind.LIBRARY, "library")
    val positions = Place(TabKind.POSITIONS, "positions")
    val statistics = Place(TabKind.STATISTICS, "statistics")
    val places = listOf(library, positions, statistics)
    fun placeOf(kind: TabKind): Place? = places.firstOrNull { it.kind == kind }
    var libraryOpen by library
    var positionsOpen by positions
    var statisticsOpen by statistics
    /** The Statistics window opens on the quiz statistics (the quiz menu's chart icon). */
    var statisticsQuiz by mutableStateOf(false)
    var aboutOpen by mutableStateOf(false)
    /** The search over commands, matches and folders (Ctrl+K). */
    var searchOpen by mutableStateOf(false)
    /** The list of shortcuts (Ctrl+/). */
    var shortcutsOpen by mutableStateOf(false)
    /** Help → Check for updates: its answer, shown in a dialog (null: none, or still checking). */
    var updateResult by mutableStateOf<com.boldblot.backgammonplyground.UpdateCheck.Result?>(null)
    var checkingUpdate by mutableStateOf(false)

    fun checkForUpdates() {
        if (checkingUpdate) return
        checkingUpdate = true
        app.appScope.launch {
            val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.boldblot.backgammonplyground.UpdateCheck.check() }
            com.boldblot.backgammonplyground.AppLog.i("Update check: $r")
            checkingUpdate = false
            updateResult = r
        }
    }
    var speedTestOpen by mutableStateOf(false)
    /** The speed test starts at once (from the Welcome's "Continue to the speed test"). */
    var speedTestAuto by mutableStateOf(false)
    /** The Welcome dialog: null is closed; true when it comes up on a new install. */
    var welcome by mutableStateOf<Boolean?>(null)
    var preferencesOpen by mutableStateOf(false)
    var syncOpen by mutableStateOf(false)
    /** The match equity table's window (null: closed); setting it brings the window forward. */
    var met: com.boldblot.backgammonplyground.ui.components.MetRequest?
        get() = shownMet
        set(value) { shownMet = value; if (value != null) metRequests++ }
    private var shownMet by mutableStateOf<com.boldblot.backgammonplyground.ui.components.MetRequest?>(null)
    var metRequests by androidx.compose.runtime.mutableIntStateOf(0)
        private set

    fun openTempMap() = openTool(Tool.TEMP_MAP)
    /** The Temperature map's own board; null: only in a window, where the main board may be out of sight. */
    var tempBoard by mutableStateOf<Boolean?>(null)

    /** One of the small tools: [open], and [out] in a window instead of in the side panel. */
    inner class ToolState(val tool: Tool) {
        var open by mutableStateOf(false)
        var out by mutableStateOf(false)
        var requests by androidx.compose.runtime.mutableIntStateOf(0)
    }
    private val toolStates = Tool.entries.associateWith { ToolState(it) }
    fun tool(t: Tool): ToolState = toolStates.getValue(t)
    /** The tools docked in the side panel now, and the one on show there (null: the view's own panel). */
    val docked: List<Tool> get() = Tool.entries.filter { tool(it).let { s -> s.open && !s.out } }
    var dockTab: Tool?
        get() = tabs.selected.dockTab
        set(value) { tabs.selected.dockTab = value }
    /** A view with a board is on show, whose side panel takes the tools. */
    var canDock by mutableStateOf(false)

    /** Opens [t] where the user last had it; without a board on show, in a window this time. [inTab]: asked for by its sub-tab, so there. */
    fun openTool(t: Tool, inTab: Boolean = false) {
        val s = tool(t)
        // Used in the side panel, it opens there the next time too.
        if (inTab && t.key in toolsOut) { toolsOut = toolsOut - t.key; saveView() }
        if (!s.open) s.out = !inTab && t.key in toolsOut || !canDock
        else if (!s.out && !canDock) s.out = true
        s.open = true
        s.requests++
        SubTabKind.entries.firstOrNull { it.tool == t }?.let(::reviveSubTab)
        if (!s.out) { dockTab = t; tabs.selected.tools.let { if (t !in it) it.add(t) }; showPanel() }
    }
    fun closeTool(t: Tool) {
        tool(t).open = false
        tabs.list.forEach { it.tools.remove(t); if (it.dockTab == t) it.dockTab = null }
    }
    /** The side panel's sub-tabs the user closed; opening one from a menu, the toolbar or the search brings its sub-tab back. */
    var closedSubTabs by mutableStateOf(view.closedSubTabs)
        private set
    fun closeSubTab(k: SubTabKind) { closedSubTabs = closedSubTabs + k.key; saveView() }
    fun reviveSubTab(k: SubTabKind) { if (k.key in closedSubTabs) { closedSubTabs = closedSubTabs - k.key; saveView() } }
    /** The view's own panel comes in front of the tools. */
    fun showView() { dockTab = null; showPanel() }
    /** What was just opened needs the side panel. */
    private fun showPanel() {
        boardOnly = false
        if (!panelVisible) togglePanel()
    }
    /** A match whose review is to open on its summary (from the summary's own window). */
    var summaryOf by mutableStateOf<Long?>(null)
    /** Out of the side panel into a window ([out]), or back; kept for the next time. */
    fun moveTool(t: Tool, out: Boolean) {
        toolsOut = if (out) toolsOut + t.key else toolsOut - t.key
        saveView()
        tool(t).out = out
        if (out) tabs.list.forEach { it.tools.remove(t); if (it.dockTab == t) it.dockTab = null } else { dockTab = t; tabs.selected.tools.let { if (t !in it) it.add(t) }; showPanel(); raiseMain() }
    }
    /** What the view on the main board offers the Temperature map (null: only the position on the board, if any). */
    var tempSource by mutableStateOf<com.boldblot.backgammonplyground.ui.learning.TempRequest?>(null)
    /** A practice on the board's rolls is under way: the map keeps its values to itself. */
    var tempHidden by mutableStateOf(false)
    var preferencesGroup by mutableStateOf(SettingsGroup.TRAINING)
    var quizSetup by mutableStateOf<QuizSetup?>(null)

    /** What the My positions window shows. */
    var positionsPane by mutableStateOf<PositionsPane>(PositionsPane.Folder(null))
    /** File → Export positions asked for its dialog. */
    var exportPositions by mutableStateOf(false)
    /** File → Export matches asked for it: the Match Library says how. */
    var exportMatches by mutableStateOf(false)

    /** File → Transcribe video: how to start. */
    var transcribeAsk by mutableStateOf(false)
    /** The files chosen for a new transcription, for the view about to open. */
    var newTranscriptFiles: List<String>? = null

    /** The video of the view on the main board, if it has one. */
    var video by mutableStateOf<com.boldblot.backgammonplyground.ui.video.VideoSession?>(null)
    var videoUndocked by mutableStateOf(false)
    /** The video's part of the room it shares with the board. */
    var videoShare by mutableStateOf(0.5f)

    /**
     * Opens the transcription view: a saved match ([matchId]), a new transcription of [files] (empty: without video), or
     * with neither the unsaved one.
     */
    fun transcribe(matchId: Long? = null, files: List<String>? = null, withVideo: Boolean = false) {
        newTranscriptFiles = files
        open("transcribe?match=${matchId ?: -1L}&video=$withVideo&fresh=${files != null}&n=${System.nanoTime()}")
    }

    var panelVisible by mutableStateOf(view.panel)
        private set
    var toolbarVisible by mutableStateOf(view.toolbar)
        private set
    var toolbarIcons by mutableStateOf(view.toolbarIcons)
        private set
    var toolbarNames by mutableStateOf(view.toolbarNames)
        private set
    var hints by mutableStateOf(view.hints)
        private set
    var panelWidths by mutableStateOf(view.panelWidths)
        private set
    /** The matches opened last, newest first (File → Open recent). */
    var recent by mutableStateOf(view.recent)
        private set

    /** View → Analysis under the board, in a review. */
    var analysisUnder by mutableStateOf(view.analysisUnder)
        private set
    /** Dragged: the list of moves' part of the side panel, in percent. */
    var listShare by mutableStateOf(view.listShare)
    /** Dragged: the height of the analysis under the board, in dp. */
    var analysisHeight by mutableStateOf(view.analysisHeight)
    /** Dragged: Analyze Position's setup part of the side panel, in percent (0: as tall as it is). */
    var setupShare by mutableStateOf(view.setupShare)
    fun toggleAnalysisUnder() { analysisUnder = !analysisUnder; saveView() }
    /** Keeps what was dragged. */
    fun dragged() = saveView()

    /** Statistics → Games: the dashboard, or the cards in two columns. */
    var statsDashboard by mutableStateOf(view.statsDashboard)
        private set
    fun statisticsLook(dashboard: Boolean) { statsDashboard = dashboard; saveView() }

    /** How the lists look. */
    var lists by mutableStateOf(view.lists)
        private set
    /** Changes [lists]; [save] false while something is being dragged. */
    fun lists(save: Boolean = true, change: (com.boldblot.backgammonplyground.ListPrefs) -> com.boldblot.backgammonplyground.ListPrefs) {
        lists = change(lists)
        if (save) saveView()
    }

    /** The tabs as they are now, kept for the next start; a start with nothing but Play leaves the ones before. */
    private var lastTabs = view.lastTabs
    /** File → Reopen last tabs: what was open when the app was last used. */
    val tabsBefore: List<SavedTab> = decodeTabs(view.lastTabs)
    fun keepTabs(now: List<SavedTab>) {
        val text = encodeTabs(now)
        if (now.isEmpty() || text == lastTabs) return
        lastTabs = text
        saveView()
    }
    fun reopenTabs() {
        app.appScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            // A match deleted since has nothing to show.
            val there = tabsBefore.filter { t ->
                val id = t.place.takeIf { it.startsWith("review/") }?.removePrefix("review/")?.substringBefore('?')?.toLongOrNull()
                id == null || app.repository.match(id) != null
            }
            tabs.reopen(there)
        }
    }

    /** The tool windows the user took out of the side panel. */
    private var toolsOut by mutableStateOf(view.toolsOut)

    /** The actions of the list on show, in the right half of the toolbar (see [ViewTools]). */
    var viewTools by mutableStateOf<(@androidx.compose.runtime.Composable androidx.compose.foundation.layout.RowScope.() -> Unit)?>(null)
    /** The levels the view on show analyzes at, checker play and cube, where they are its own; null: those of the settings. */
    var levels by mutableStateOf<Pair<com.boldblot.backgammonplyground.core.Depth, com.boldblot.backgammonplyground.core.Depth>?>(null)

    /** View → Board only: the board without the toolbar, the tabs, the side panel and the status bar. Not remembered. */
    var boardOnly by mutableStateOf(false)
    /** The Start page has no board: Board only and the side panel do nothing there. */
    val onStartPage: Boolean get() = route == START_ROUTE
    /** [boardOnly] as the view on show takes it. */
    val boardAlone: Boolean get() = boardOnly && !onStartPage

    fun togglePanel() { if (!onStartPage) { panelVisible = !panelVisible; saveView() } }
    fun toggleToolbar() { toolbarVisible = !toolbarVisible; saveView() }
    fun toggleHints() { hints = !hints; saveView() }
    fun toolbarLook(icons: com.boldblot.backgammonplyground.ToolbarIcons = toolbarIcons, names: Boolean = toolbarNames) {
        toolbarIcons = icons; toolbarNames = names; toolbarVisible = true; saveView()
    }

    /** The side panel's width in the views of [kind], as dragged; null: as wide as it was made. [save] once the drag ends. */
    fun panelWidth(kind: TabKind, width: Int?, save: Boolean) {
        panelWidths = if (width == null) panelWidths - kind.name else panelWidths + (kind.name to width)
        if (save) saveView()
    }

    fun matchOpened(id: Long) {
        if (recent.firstOrNull() == id) return
        recent = (listOf(id) + (recent - id)).take(10)
        saveView()
    }

    private fun saveView() = ViewPrefs.save(
        ViewPrefs.Saved(panelVisible, toolbarVisible, places.filter { it.inWindow }.map { it.key }.toSet(), toolbarIcons, toolbarNames, hints, panelWidths, recent, analysisUnder, listShare, analysisHeight, setupShare, lists, statsDashboard, lastTabs, toolsOut, closedSubTabs),
    )

    /** The XGID of the position on the board, for the status bar (null: none, as in the lists). */
    var position: String?
        get() = shownPosition
        set(value) {
            if (value != shownPosition) racePosition = null
            shownPosition = value
        }
    /** [position] is written from the opponent's side. */
    var positionFlipped by mutableStateOf(false)
    private var shownPosition by mutableStateOf<String?>(null)

    /** Play from here: the position asked for (its XGID), while its dialog is open. */
    var practiceFrom by mutableStateOf<String?>(null)
    fun openQueue() = openTool(Tool.QUEUE)

    /** A position Race was opened with, shown until the board's changes. */
    var racePosition by mutableStateOf<String?>(null)
        private set
    fun openRace(xgid: String? = null) {
        racePosition = xgid
        openTool(Tool.RACE)
    }

    /** Shows [route] in its tab and brings the main window forward. */
    fun open(route: String) {
        raiseMain()
        app.navRequests.tryEmit(route)
    }

    /** The Start page, with the New game options. */
    fun newGame() {
        open(START_ROUTE)
    }

    fun openPreferences(group: SettingsGroup? = null) {
        group?.let { preferencesGroup = it }
        preferencesOpen = true
    }

    /** The setting Preferences goes to as it opens (from the search). */
    var preference by mutableStateOf<com.boldblot.backgammonplyground.ui.home.Pref?>(null)
    fun openPreference(p: com.boldblot.backgammonplyground.ui.home.Pref) {
        preference = p
        openPreferences(p.page)
    }

    fun openPositions(pane: PositionsPane? = null) {
        pane?.let { positionsPane = it }
        positionsOpen = true
    }

    /** All positions with this label. The app's own scope sets the filter: the view that asks goes away at once, and its jobs with it. */
    fun openLabel(label: String) {
        app.appScope.launch { app.settings.update { it.copy(positionsFilter = setOf(label)) } }
        openPositions(PositionsPane.Folder(null))
    }

    /** The view on the main board, to refresh what depends on it (the Quick quiz button). Set by the navigation. */
    var route by mutableStateOf<String?>(null)

    /** Align Quick Quiz on: the Quick quiz button is red (DUE), white with green outline (CLEAR), or plain. */
    var quickQuizLook by mutableStateOf(com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.PLAIN)
    /** How many positions the aligned quick quiz would ask now (for tooltips). */
    var quickQuizToAsk by mutableStateOf(0)
    /** When not null (aligned + srsQuickCount + >0 waiting), shown as a bold number in place of the bolt. */
    var quickQuizCount by mutableStateOf<Int?>(null)

    /** Works out the Quick quiz button's look and waiting count from the settings and the answers so far. */
    suspend fun refreshQuickQuiz() {
        val s = app.settings.settings.first()
        val aligned = QuizSpec.aligned(s)
        val wantQueue = aligned && (s.srsQuickColours || s.srsQuickCount)
        if (!wantQueue) {
            quickQuizLook = com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.PLAIN
            quickQuizToAsk = 0
            quickQuizCount = null
            return
        }
        val q = com.boldblot.backgammonplyground.ui.positions.dueQueue(
            app, com.boldblot.backgammonplyground.ui.positions.quizPositions(app, emptyList()), s,
        )
        val toAsk = q.ids.size
        val look = com.boldblot.backgammonplyground.ui.positions.quickQuizLook(aligned, s.srsQuickColours, toAsk)
        val count = if (s.srsQuickCount && toAsk > 0) toAsk else null
        if (look != quickQuizLook || count != quickQuizCount) {
            com.boldblot.backgammonplyground.AppLog.i(
                "Toolbar: Quick quiz $look: ${q.due.size} due, ${q.fresh.size} new to ask today, ${q.capLeft} left of ${s.srsNewPerDay}",
            )
        }
        quickQuizLook = look
        quickQuizToAsk = toAsk
        quickQuizCount = count
    }

    /** The saved quick quiz, without its deleted folders; with a [limit] (0: all), the aligned one with that many positions, this once. */
    fun quickQuiz(limit: Int? = null) {
        app.appScope.launch {
            val s = app.settings.settings.first()
            val q = if (limit == null) QuizSpec.quick(s) else QuizSpec.alignedSpec(s).copy(limit = limit)
            val known = app.positions.categories().map { it.id }.toSet() + PositionsRepository.UNCATEGORIZED
            open("positions/quiz/${q.copy(folders = q.folders.filter { it in known }).encode()}")
        }
    }
}

/** The small tools that dock in the side panel, or stand in a window of their own of this size. */
enum class Tool(val key: String, val title: String, val width: Int, val height: Int) {
    TEMP_MAP("tempmap", "Temperature map", 860, 640), RACE("race", "Race", 520, 560), QUEUE("queue", "Analysis queue", 560, 420);

    companion object {
        /** The practices' sub-tabs. */
        const val PRACTICE_TITLE = "Practice rolls"
        const val HITS_TITLE = "Rolls that hit"
    }
}

const val START_ROUTE = "start"

/** Tells the status bar which position the view shows, while it shows it. */
@androidx.compose.runtime.Composable
fun ShowPosition(xgid: String?, /** Written from the opponent's side, who is on roll. */ flipped: Boolean = false) {
    val shell = LocalShell.current
    // A game can be played on from here; not from a game that is on, nor from a quiz.
    val kind = LocalTab.current?.kind
    if (kind == TabKind.MATCH || kind == TabKind.POSITION || kind == TabKind.ANALYZE) {
        RegisterCommand(Cmd.PLAY_FROM, enabled = xgid != null) { shell.practiceFrom = xgid }
    }
    androidx.compose.runtime.DisposableEffect(xgid, flipped) {
        shell.position = xgid
        shell.positionFlipped = flipped
        onDispose { if (shell.position == xgid) shell.position = null }
    }
}

/** Tells the status bar the levels this view analyzes at, while it shows. */
@androidx.compose.runtime.Composable
fun ShowLevels(checker: com.boldblot.backgammonplyground.core.Depth, cube: com.boldblot.backgammonplyground.core.Depth) {
    val shell = LocalShell.current
    androidx.compose.runtime.DisposableEffect(checker, cube) {
        val mine = checker to cube
        shell.levels = mine
        onDispose { if (shell.levels === mine) shell.levels = null }
    }
}

/**
 * The actions of a list: in the right half of the main toolbar while the list is a tab, else (a window of its own, or the toolbar
 * hidden) in a row of their own on top of it.
 */
@androidx.compose.runtime.Composable
fun ViewTools(content: @androidx.compose.runtime.Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    val shell = LocalShell.current
    if (LocalTab.current != null && shell.toolbarVisible) {
        val now by androidx.compose.runtime.rememberUpdatedState(content)
        androidx.compose.runtime.DisposableEffect(Unit) {
            val tools: @androidx.compose.runtime.Composable androidx.compose.foundation.layout.RowScope.() -> Unit = { now() }
            shell.viewTools = tools
            onDispose { if (shell.viewTools === tools) shell.viewTools = null }
        }
        return
    }
    androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow) {
        androidx.compose.foundation.layout.Row(
            androidx.compose.ui.Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 6.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, content = content,
        )
    }
    androidx.compose.material3.HorizontalDivider()
}

val LocalShell = staticCompositionLocalOf<ShellState> { error("No shell") }
