package com.boldblot.backgammonplyground.ui.shell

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

    /** A separate window. Every "open" counts, so one that is already open comes to the front. */
    class WindowFlag {
        var open by mutableStateOf(false)
            private set
        var requests by androidx.compose.runtime.mutableIntStateOf(0)
            private set

        operator fun getValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>) = open
        operator fun setValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>, value: Boolean) {
            open = value
            if (value) requests++
        }
    }

    val libraryWindow = WindowFlag()
    val positionsWindow = WindowFlag()
    val statisticsWindow = WindowFlag()
    var libraryOpen by libraryWindow
    var positionsOpen by positionsWindow
    var statisticsOpen by statisticsWindow
    /** The Statistics window opens on the quiz statistics (the quiz menu's chart icon). */
    var statisticsQuiz by mutableStateOf(false)
    var aboutOpen by mutableStateOf(false)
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
    /** The match equity table's window (null: closed). */
    var met by mutableStateOf<com.boldblot.backgammonplyground.ui.components.MetRequest?>(null)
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

    private val view = ViewPrefs.load()
    var panelVisible by mutableStateOf(view.panel)
        private set
    var toolbarVisible by mutableStateOf(view.toolbar)
        private set

    fun togglePanel() { panelVisible = !panelVisible; saveView() }
    fun toggleToolbar() { toolbarVisible = !toolbarVisible; saveView() }
    private fun saveView() = ViewPrefs.save(ViewPrefs.Saved(panelVisible, toolbarVisible))

    /** Shows [route] on the main board and brings the main window forward. */
    fun open(route: String) {
        raiseMain()
        app.navRequests.tryEmit(route)
    }

    /** The Start view: the board with the New game options. */
    fun newGame() {
        panelVisible = true
        open(START_ROUTE)
    }

    fun openPreferences(group: SettingsGroup? = null) {
        group?.let { preferencesGroup = it }
        preferencesOpen = true
    }

    fun openPositions(pane: PositionsPane? = null) {
        pane?.let { positionsPane = it }
        positionsOpen = true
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

    /** The saved quick quiz, without its deleted folders. */
    fun quickQuiz() {
        app.appScope.launch {
            val q = QuizSpec.quick(app.settings.settings.first())
            val known = app.positions.categories().map { it.id }.toSet() + PositionsRepository.UNCATEGORIZED
            open("positions/quiz/${q.copy(folders = q.folders.filter { it in known }).encode()}")
        }
    }
}

const val START_ROUTE = "start"

/** The Back button of a view opened over [previous], the route it goes back to. */
fun backLabel(previous: String?): String = when {
    previous == "game" -> "Back to game"
    previous == START_ROUTE -> "Back to start"
    previous?.startsWith("review/") == true -> "Back to review"
    previous?.startsWith("positions/quiz/") == true -> "Back to quiz"
    else -> "Back"
}

val LocalShell = staticCompositionLocalOf<ShellState> { error("No shell") }
