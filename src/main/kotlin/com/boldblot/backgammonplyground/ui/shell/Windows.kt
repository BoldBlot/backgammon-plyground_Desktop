package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import com.boldblot.backgammonplyground.BackHandler
import com.boldblot.backgammonplyground.WindowPrefs
import com.boldblot.backgammonplyground.generated.resources.Res
import com.boldblot.backgammonplyground.generated.resources.plyground_logo
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.home.AboutScreen
import com.boldblot.backgammonplyground.ui.home.PreferencesContent
import com.boldblot.backgammonplyground.ui.home.SpeedTestScreen
import com.boldblot.backgammonplyground.ui.home.WelcomeScreen
import com.boldblot.backgammonplyground.ui.home.speedTestLine
import com.boldblot.backgammonplyground.ui.positions.QuizMenuScreen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private fun EscapeStack.handleKey(e: KeyEvent): Boolean = e.type == KeyEventType.KeyDown && e.key == Key.Escape && handle()

/** Every open window of the app in front of other programs', the active one behind the rest. */
fun bringAllToFront() {
    val active = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
    java.awt.Window.getWindows().filter { it is java.awt.Frame && it.isShowing && it !== active }.forEach { it.toFront() }
}

/** Where a window of this size stands beside [main] on its screen: right of it, left of it, or over its right side. */
private fun besideMain(main: java.awt.Window?, width: Int, height: Int): WindowPosition {
    if (main == null || !main.isShowing) return WindowPosition.PlatformDefault
    val b = main.bounds
    val screen = main.graphicsConfiguration.bounds
    val x = when {
        b.x + b.width + width <= screen.x + screen.width -> b.x + b.width
        b.x - width >= screen.x -> b.x - width
        else -> (b.x + b.width - width - 12).coerceAtLeast(screen.x)
    }
    return WindowPosition(x.dp, (b.y + 90).coerceAtMost((screen.y + screen.height - height).coerceAtLeast(screen.y)).dp)
}

/** A window that stays open beside the board and remembers its size and place under [name]. */
@Composable
private fun SeparateWindow(
    name: String, title: String, width: Int, height: Int, onClose: () -> Unit,
    /** Keys the window hands to the main board's view (the video's window). */
    keys: (KeyEvent) -> Boolean = { false },
    /** Counts the requests to open this window: each one brings it to the front. */
    raise: Int = 0,
    /** Esc closes the window once nothing in it takes the key. */
    closeOnEscape: Boolean = true, minWidth: Int = 520, minHeight: Int = 400,
    /** Shows the window's content as a tab of the main window again (null: it has none); [canGoBack]: it can now. */
    onBack: (() -> Unit)? = null, canGoBack: Boolean = true,
    /** The first time, it opens beside the main window where the screen has the room, else over its side panel. */
    beside: Boolean = false, content: @Composable FrameWindowScope.() -> Unit,
) {
    val saved = remember { WindowPrefs.load(name, minWidth, minHeight) }
    val main = LocalShell.current.mainWindow
    val state = rememberWindowState(
        size = DpSize((saved?.width ?: width).dp, (saved?.height ?: height).dp),
        position = if (saved?.x != null && saved.y != null) WindowPosition(saved.x.dp, saved.y!!.dp) else if (beside) remember { besideMain(main, width, height) } else WindowPosition.PlatformDefault,
    )
    // The size the window settles at after opening is the saved one plus its frame, so saving that would make the window grow each
    // time: the saved size is kept unless the user resized the window (as for the main window).
    var settled by remember { mutableStateOf<DpSize?>(null) }
    androidx.compose.runtime.LaunchedEffect(Unit) { kotlinx.coroutines.delay(1000); settled = state.size }
    // Also when the app quits with this window open.
    DisposableEffect(Unit) {
        onDispose {
            val p = state.position
            val opened = DpSize((saved?.width ?: width).dp, (saved?.height ?: height).dp)
            val size = if (settled == null || state.size == settled) opened else state.size
            WindowPrefs.save(
                WindowPrefs.Saved(
                    size.width.value.toInt(), size.height.value.toInt(),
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
        window.minimumSize = java.awt.Dimension(minWidth, minHeight)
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
                if (onBack == null) content()
                else androidx.compose.foundation.layout.Column {
                    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                        com.boldblot.backgammonplyground.ui.components.ToolButton(DockIcon, "Back to tab", enabled = canGoBack, onClick = onBack)
                    }
                    androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { content() }
                }
                com.boldblot.backgammonplyground.FileDrop(window, LocalShell.current)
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
fun SummaryWindow(onClose: () -> Unit, raise: Int = 0, /** Enter: true when it pressed the summary's main button. */ onEnter: () -> Boolean = { false },
    /** Shows it as a sub-tab of the match's review. */ onBack: (() -> Unit)? = null, content: @Composable () -> Unit) {
    SeparateWindow(
        "summary", "Summary", 1000, 760, onClose = onClose, raise = raise, onBack = onBack,
        keys = { e -> (e.key == Key.Enter || e.key == Key.NumPadEnter) && onEnter() },
    ) { content() }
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
                com.boldblot.backgammonplyground.FileDrop(window, LocalShell.current)
            }
        }
    }
}

private val DockIcon get() = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ExitToApp

/** What the [tool] shows, in the side panel ([docked]) or in its window. */
@Composable
fun ToolContent(tool: Tool, shell: ShellState, docked: Boolean) = when (tool) {
    Tool.TEMP_MAP -> com.boldblot.backgammonplyground.ui.learning.TempMapWindow(shell, docked)
    Tool.RACE -> com.boldblot.backgammonplyground.ui.learning.RaceContent(shell.racePosition ?: shell.position, flipped = shell.racePosition == null && shell.positionFlipped)
    Tool.QUEUE -> com.boldblot.backgammonplyground.ui.review.QueueContent(shell.app, shell)
}

/** Every window and dialog the shell can have open, beside the main window in the composition. */
@Composable
fun ShellWindows(shell: ShellState, gameVm: GameViewModel) {
    val app = shell.app
    for ((place, w, h) in listOf(Triple(shell.library, 940, 640), Triple(shell.positions, 1060, 720), Triple(shell.statistics, 960, 760))) {
        if (place.inWindow && place.windowOpen) androidx.compose.runtime.key(place.key) {
            SeparateWindow(place.key, place.kind.title, w, h, raise = place.requests, closeOnEscape = false, onBack = place::toTab, onClose = {
                if (place === shell.library) shell.libraryOpen = false
                if (place === shell.positions) shell.positionsOpen = false
                if (place === shell.statistics) { shell.statisticsOpen = false; shell.statisticsQuiz = false }
            }) { ListView(place.kind, app, shell, gameVm) }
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
    for (tool in Tool.entries) {
        val state = shell.tool(tool)
        if (state.open && state.out) androidx.compose.runtime.key(tool) {
            SeparateWindow(
                "tool-${tool.key}", tool.title, tool.width, tool.height, onClose = { shell.closeTool(tool) }, raise = state.requests, minWidth = 420, minHeight = 300,
                beside = true, onBack = { shell.moveTool(tool, out = false) }, canGoBack = shell.canDock,
            ) { ToolContent(tool, shell, docked = false) }
        }
    }
    if (shell.transcribeAsk) {
        AppDialog("Transcribe video", 540, 290, onClose = { shell.transcribeAsk = false }) {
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
        SeparateWindow("met", "Match equity table", 1100, 800, onClose = { shell.met = null }, raise = shell.metRequests, minWidth = 420, minHeight = 360) {
            // The score on the board, where there is one; else the one it was opened with.
            val live = shell.position?.let { runCatching { com.boldblot.backgammonplyground.core.PositionIds.parse(it) }.getOrNull() }
            val away = if (live == null) m.away else if (live.matchLength > 0) (live.matchLength - live.score[0]) to (live.matchLength - live.score[1]) else null
            val post = if (live == null) m.postCrawford else away != null && !live.crawford && minOf(away.first, away.second) == 1
            com.boldblot.backgammonplyground.ui.components.MetContent(away, post)
        }
    }
    shell.quizSetup?.let { setup ->
        AppDialog("Quiz", 860, 660, onClose = { shell.quizSetup = null }) {
            QuizMenuScreen(
                app, setup.folders, preFilter = setup.filter,
                onGameQuiz = { shell.quizSetup = null; shell.open("gamequizmenu") },
                onStats = { shell.quizSetup = null; shell.statisticsQuiz = true; shell.statisticsOpen = true },
                onCancel = { shell.quizSetup = null },
            ) { spec ->
                shell.quizSetup = null
                shell.open("positions/quiz/${spec.encode()}")
            }
        }
    }
    if (shell.aboutOpen) {
        AppDialog("About Backgammon PlyGround", 620, 680, onClose = { shell.aboutOpen = false }) {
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
                        com.boldblot.backgammonplyground.ui.controls.TextButton(onClick = close) { androidx.compose.material3.Text("Later") }
                        com.boldblot.backgammonplyground.ui.controls.Button(onClick = { uri.openUri(r.latest.url); close() }) { androidx.compose.material3.Text("Open download page") }
                    } else {
                        com.boldblot.backgammonplyground.ui.controls.Button(onClick = close) { androidx.compose.material3.Text("OK") }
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
