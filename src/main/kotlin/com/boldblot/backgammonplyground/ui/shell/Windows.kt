package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.awt.ComposeDialog
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.boldblot.backgammonplyground.EscapeStack
import com.boldblot.backgammonplyground.LocalEscape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.boldblot.backgammonplyground.BackHandler
import com.boldblot.backgammonplyground.WindowPrefs
import com.boldblot.backgammonplyground.generated.resources.Res
import com.boldblot.backgammonplyground.generated.resources.plyground_logo
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.home.AboutScreen
import com.boldblot.backgammonplyground.ui.home.HistoryScreen
import com.boldblot.backgammonplyground.ui.home.PreferencesContent
import com.boldblot.backgammonplyground.ui.home.SpeedTestScreen
import com.boldblot.backgammonplyground.ui.home.WelcomeScreen
import com.boldblot.backgammonplyground.ui.home.speedTestLine
import com.boldblot.backgammonplyground.ui.positions.PositionsBrowser
import com.boldblot.backgammonplyground.ui.positions.QuizMenuScreen
import com.boldblot.backgammonplyground.ui.stats.StatsScreen
import com.boldblot.backgammonplyground.ui.stats.StatsViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private fun EscapeStack.handleKey(e: KeyEvent): Boolean = e.type == KeyEventType.KeyDown && e.key == Key.Escape && handle()

/** A window that stays open beside the board and remembers its size and place under [name]. */
@Composable
private fun SeparateWindow(
    name: String, title: String, width: Int, height: Int, onClose: () -> Unit,
    /** Keys the window hands to the main board's view (the video's window). */
    keys: (KeyEvent) -> Boolean = { false },
    /** Counts the requests to open this window: each one brings it to the front. */
    raise: Int = 0,
    /** Esc closes the window once nothing in it takes the key. */
    closeOnEscape: Boolean = true, content: @Composable FrameWindowScope.() -> Unit,
) {
    val saved = remember { WindowPrefs.load(name, 520, 400) }
    val state = rememberWindowState(
        size = DpSize((saved?.width ?: width).dp, (saved?.height ?: height).dp),
        position = if (saved?.x != null && saved.y != null) WindowPosition(saved.x.dp, saved.y!!.dp) else WindowPosition.PlatformDefault,
    )
    // Also when the app quits with this window open.
    DisposableEffect(Unit) {
        onDispose {
            val p = state.position
            WindowPrefs.save(
                WindowPrefs.Saved(
                    state.size.width.value.toInt(), state.size.height.value.toInt(),
                    p.takeIf { it.isSpecified }?.x?.value?.toInt(), p.takeIf { it.isSpecified }?.y?.value?.toInt(), false,
                ),
                name,
            )
        }
    }
    Window(onCloseRequest = onClose, state = state, title = title, icon = painterResource(Res.drawable.plyground_logo), onPreviewKeyEvent = { e ->
        e.type == KeyEventType.KeyDown && !e.isCtrlPressed && keys(e)
    }, onKeyEvent = { e ->
        if (e.type == KeyEventType.KeyDown && e.isCtrlPressed && e.key == Key.W) { onClose(); true } else false
    }) {
        window.minimumSize = java.awt.Dimension(520, 400)
        androidx.compose.runtime.LaunchedEffect(raise) {
            state.isMinimized = false
            window.toFront()
            window.requestFocus()
        }
        CompositionLocalProvider(LocalEscape provides null) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                // Esc closes the window when nothing else takes it. Registered first, so it runs last: menus, dialogs and the
                // view's own handlers (a selection, a level back) come before it.
                BackHandler(enabled = closeOnEscape, onBack = onClose)
                content()
                // Searches started here (an analysis in My positions, the quiz) can be watched and stopped here too.
                val shell = LocalShell.current
                com.boldblot.backgammonplyground.ui.components.SearchOverlay(shell.app.engine) {
                    shell.openPreferences(com.boldblot.backgammonplyground.ui.home.SettingsGroup.ANALYSIS)
                }
            }
        }
    }
}

/** A match or game summary, in a window of its own: the board stays usable beside it. Each [raise] brings it to the front. */
@Composable
fun SummaryWindow(onClose: () -> Unit, raise: Int = 0, content: @Composable () -> Unit) {
    SeparateWindow("summary", "Summary", 1000, 760, onClose = onClose, raise = raise) { content() }
}

/**
 * A dialog in a window of its own. It sits beside the main window in the composition but is, for the system, the child of the window
 * it was opened from, so it comes up in front of that one and holds it until answered; the other windows stay usable.
 */
@Composable
private fun AppDialog(title: String, width: Int, height: Int, onClose: () -> Unit, ownedByMain: Boolean = false, content: @Composable () -> Unit) {
    val main = LocalShell.current.mainWindow ?: return
    // A dialog that replaces the one it was opened from (welcome → speed test) belongs to the main window: closing an owner disposes
    // the windows it owns, which would leave this dialog's composition on a disposed container.
    val owner = remember { if (ownedByMain) main else java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow ?: main }
    val escape = remember { EscapeStack() }
    val close = rememberUpdatedState(onClose)
    DialogWindow(
        onKeyEvent = { escape.handleKey(it) },
        create = {
            ComposeDialog(owner, java.awt.Dialog.ModalityType.DOCUMENT_MODAL).apply {
                this.title = title
                setSize(width, height)
                setLocationRelativeTo(owner)
                isResizable = true
                defaultCloseOperation = javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE
                addWindowListener(object : java.awt.event.WindowAdapter() {
                    override fun windowClosing(e: java.awt.event.WindowEvent) = close.value()
                })
            }
        },
        dispose = { it.dispose() },
    ) {
        CompositionLocalProvider(LocalEscape provides escape) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                BackHandler(onBack = onClose)
                content()
            }
        }
    }
}

/** Every window and dialog the shell can have open, beside the main window in the composition. */
@Composable
fun ShellWindows(shell: ShellState, gameVm: GameViewModel) {
    val app = shell.app
    if (shell.libraryOpen) {
        SeparateWindow("library", "Match Library", 940, 640, raise = shell.libraryWindow.requests, onClose = { shell.libraryOpen = false }) {
            val progress by gameVm.analysisProgress.collectAsState()
            HistoryScreen(app, shell, onImported = gameVm::queueAnalysis, analysisProgress = progress)
        }
    }
    if (shell.positionsOpen) {
        SeparateWindow("positions", "My positions", 1060, 720, raise = shell.positionsWindow.requests, onClose = { shell.positionsOpen = false }) {
            PositionsBrowser(app, shell)
        }
    }
    if (shell.statisticsOpen) {
        SeparateWindow("statistics", "Statistics", 960, 760, raise = shell.statisticsWindow.requests, onClose = { shell.statisticsOpen = false; shell.statisticsQuiz = false }) {
            val vm: StatsViewModel = viewModel { StatsViewModel(app) }
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            StatsScreen(
                vm, app, quizFirst = shell.statisticsQuiz,
                onOpenFolder = { id -> shell.openPositions(PositionsPane.Folder(id)) },
                onOpenLabel = { label ->
                    scope.launch { app.settings.update { it.copy(positionsFilter = setOf(label)) } }
                    shell.openPositions(PositionsPane.Folder(null))
                },
                onOpenMatch = { id -> shell.open("review/$id?game=1") },
            )
        }
    }
    val video = shell.video
    if (video != null && shell.videoUndocked) {
        SeparateWindow(
            "video", "Video", 760, 560, onClose = { shell.videoUndocked = false },
            keys = com.boldblot.backgammonplyground.KeyActions::handle, closeOnEscape = false,
        ) {
            com.boldblot.backgammonplyground.ui.video.VideoPanel(video, undocked = true, onUndock = { shell.videoUndocked = false })
        }
    }
    if (shell.transcribeAsk) {
        AppDialog("Transcribe video", 520, 460, onClose = { shell.transcribeAsk = false }) {
            com.boldblot.backgammonplyground.ui.transcribe.TranscribeStart(shell)
        }
    }
    if (shell.preferencesOpen) {
        AppDialog("Preferences", 880, 660, onClose = { shell.preferencesOpen = false }) {
            PreferencesContent(app, shell)
        }
    }
    if (shell.syncOpen) {
        AppDialog("Sync with phone", 520, 700, onClose = { shell.syncOpen = false }) {
            com.boldblot.backgammonplyground.ui.sync.SyncContent(app) { shell.syncOpen = false }
        }
    }
    shell.met?.let { m ->
        AppDialog("Match equity table", 1100, 760, onClose = { shell.met = null }) {
            com.boldblot.backgammonplyground.ui.components.MetContent(m.away, m.postCrawford)
        }
    }
    shell.quizSetup?.let { setup ->
        AppDialog("Quiz", 620, 680, onClose = { shell.quizSetup = null }) {
            QuizMenuScreen(
                app, setup.folders, preFilter = setup.filter,
                onGameQuiz = { shell.quizSetup = null; shell.open("gamequizmenu") },
                onStats = { shell.quizSetup = null; shell.statisticsQuiz = true; shell.statisticsOpen = true },
            ) { spec ->
                shell.quizSetup = null
                shell.open("positions/quiz/${spec.encode()}")
            }
        }
    }
    if (shell.aboutOpen) {
        AppDialog("About", 620, 680, onClose = { shell.aboutOpen = false }) {
            val settings by app.settings.settings.collectAsState(initial = null)
            AboutScreen(
                speedTest = settings?.let { speedTestLine(it) },
                onSpeedTest = { shell.speedTestOpen = true },
                onWelcome = { shell.welcome = false },
            )
        }
    }
    shell.updateResult?.let { r ->
        val close = { shell.updateResult = null }
        AppDialog("Check for updates", 480, 260, onClose = close) {
            val uri = androidx.compose.ui.platform.LocalUriHandler.current
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            ) {
                androidx.compose.material3.Text(
                    when (r) {
                        is com.boldblot.backgammonplyground.UpdateCheck.Result.UpToDate -> "You have the latest version, ${r.current}."
                        is com.boldblot.backgammonplyground.UpdateCheck.Result.Available ->
                            "Version ${r.latest.version} is available; you have ${r.current}." + r.latest.notes.takeIf { it.isNotBlank() }?.let { "\n\n$it" }.orEmpty()
                        is com.boldblot.backgammonplyground.UpdateCheck.Result.Failed -> "The check didn't work: ${r.reason}. Try again later, or look at boldblot.com."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.weight(1f))
                androidx.compose.foundation.layout.Row(
                    androidx.compose.ui.Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp, androidx.compose.ui.Alignment.End),
                ) {
                    if (r is com.boldblot.backgammonplyground.UpdateCheck.Result.Available) {
                        androidx.compose.material3.TextButton(onClick = close) { androidx.compose.material3.Text("Later") }
                        androidx.compose.material3.Button(onClick = { uri.openUri(r.latest.url); close() }) { androidx.compose.material3.Text("Open download page") }
                    } else {
                        androidx.compose.material3.Button(onClick = close) { androidx.compose.material3.Text("OK") }
                    }
                }
            }
        }
    }
    if (shell.speedTestOpen) {
        AppDialog("Engine speed test", 680, 620, onClose = { shell.speedTestOpen = false; shell.speedTestAuto = false }, ownedByMain = shell.speedTestAuto) {
            SpeedTestScreen(app, autoStart = shell.speedTestAuto)
        }
    }
    shell.welcome?.let { newInstall ->
        val seen = {
            shell.welcome = null
            app.appScope.launch { app.settings.update { it.copy(welcomeSeen = com.boldblot.backgammonplyground.BuildConfig.VERSION_NAME) } }
            Unit
        }
        AppDialog("Welcome", 720, 800, onClose = seen) {
            WelcomeScreen(
                app, newInstall,
                onSpeedTest = { shell.welcome = null; shell.speedTestAuto = true; shell.speedTestOpen = true },
                onDone = { shell.welcome = null },
            )
        }
    }
}
