package com.boldblot.backgammonplyground

import com.boldblot.backgammonplyground.core.EngineKind
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.boldblot.backgammonplyground.ui.game.GameScreen
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.position.PositionScreen
import com.boldblot.backgammonplyground.ui.position.PositionViewModel
import com.boldblot.backgammonplyground.ui.positions.PositionDetailScreen
import com.boldblot.backgammonplyground.ui.positions.QuizScreen
import com.boldblot.backgammonplyground.ui.positions.QuizSpec
import com.boldblot.backgammonplyground.ui.positions.QuizViewModel
import com.boldblot.backgammonplyground.ui.review.BlunderScreen
import com.boldblot.backgammonplyground.ui.review.BlunderViewModel
import com.boldblot.backgammonplyground.ui.review.ReviewScreen
import com.boldblot.backgammonplyground.ui.review.ReviewViewModel
import com.boldblot.backgammonplyground.ui.shell.AppMenuBar
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand
import com.boldblot.backgammonplyground.ui.shell.LocalPath
import com.boldblot.backgammonplyground.ui.shell.LocalTab
import com.boldblot.backgammonplyground.ui.shell.PathStep
import com.boldblot.backgammonplyground.ui.shell.ROOT_ROUTE
import com.boldblot.backgammonplyground.ui.shell.TabKind
import com.boldblot.backgammonplyground.ui.shell.WorkTab
import com.boldblot.backgammonplyground.ui.shell.homeOf
import com.boldblot.backgammonplyground.ui.shell.routeName
import com.boldblot.backgammonplyground.ui.shell.CommandBoard
import com.boldblot.backgammonplyground.ui.shell.LocalCommands
import com.boldblot.backgammonplyground.ui.shell.LocalShell
import com.boldblot.backgammonplyground.ui.shell.LocalStatus
import com.boldblot.backgammonplyground.ui.shell.MainFrame
import com.boldblot.backgammonplyground.ui.shell.START_ROUTE
import com.boldblot.backgammonplyground.ui.shell.ShellState
import com.boldblot.backgammonplyground.ui.shell.ShellWindows
import com.boldblot.backgammonplyground.ui.shell.StartScreen
import com.boldblot.backgammonplyground.ui.shell.StatusBoard
import com.boldblot.backgammonplyground.ui.theme.GammonTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.unit.isSpecified
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import org.jetbrains.compose.resources.painterResource
import com.boldblot.backgammonplyground.generated.resources.Res
import com.boldblot.backgammonplyground.generated.resources.plyground_logo

fun main(args: Array<String>) {
    // Keep Java's own look for the menu bar: Compose would switch to the system's, which ignores the app's theme (MenuColours).
    System.setProperty("skiko.rendering.laf.global", "false")
    // A second copy hands its files to the first and quits: two would fight over the database.
    val pending = java.util.concurrent.ConcurrentLinkedQueue<String>()
    val raise = java.util.concurrent.atomic.AtomicInteger(0)
    if (!SingleInstance.acquire { paths -> pending.addAll(paths.filter { it.isNotBlank() }); raise.incrementAndGet() }) {
        if (SingleInstance.send(args.toList())) return
    }
    // Whether this is the first run, before anything creates the data folder's files.
    val newInstall = !DataDirs.file("settings.preferences_pb").exists()
    // The menu bar is Swing's: the same smallest text size as the rest.
    for (key in listOf("MenuBar.font", "Menu.font", "MenuItem.font", "CheckBoxMenuItem.font", "MenuItem.acceleratorFont", "CheckBoxMenuItem.acceleratorFont", "Menu.acceleratorFont", "RadioButtonMenuItem.font", "RadioButtonMenuItem.acceleratorFont")) {
        javax.swing.UIManager.getFont(key)?.let { javax.swing.UIManager.put(key, it.deriveFont(java.awt.Font.PLAIN, 14f)) }
    }
    // The menus in the app's colours, unavailable items plainly grey; again whenever the theme changes (below).
    MenuColours.apply(dark = false)
    val app = PlyGroundApp()
    pending.addAll(args)
    val crash = MutableStateFlow<Throwable?>(null)
    AppLog.onCrash = { e -> crash.compareAndSet(null, e) }
    application {
        val saved = androidx.compose.runtime.remember { WindowPrefs.load() }
        val state = rememberWindowState(
            size = DpSize((saved?.width ?: 1280).dp, (saved?.height ?: 820).dp),
            position = if (saved?.x != null && saved.y != null) WindowPosition(saved.x.dp, saved.y!!.dp) else WindowPosition.PlatformDefault,
        )
        androidx.compose.runtime.SideEffect { WindowActivity.minimized = state.isMinimized }
        val owner = androidx.compose.runtime.remember { object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() } }
        val shell = androidx.compose.runtime.remember { ShellState(app) }
        // The size the window settles at after opening differs a few pixels from the saved one (the menu bar and the
        // frame take some), so saving it back every time would shrink the window each run: keep the saved size
        // unless the user resized the window since it settled.
        var settled: DpSize? = null
        fun quit() {
            val p = state.position
            val keepSaved = saved != null && settled != null && state.size == settled
            if (state.placement != WindowPlacement.Fullscreen) {
                WindowPrefs.save(WindowPrefs.Saved(
                    if (keepSaved) saved!!.width else state.size.width.value.toInt(), if (keepSaved) saved!!.height else state.size.height.value.toInt(),
                    p.takeIf { it.isSpecified }?.x?.value?.toInt(), p.takeIf { it.isSpecified }?.y?.value?.toInt(),
                    state.placement == WindowPlacement.Maximized,
                ))
            }
            shell.tabs.clear()
            owner.viewModelStore.clear()
            app.shutdown()
            exitApplication()
        }
        fun toggleFullScreen() {
            state.placement = if (state.placement == WindowPlacement.Fullscreen) WindowPlacement.Floating else WindowPlacement.Fullscreen
        }
        val commands = androidx.compose.runtime.remember { CommandBoard() }
        val status = androidx.compose.runtime.remember { StatusBoard() }
        // Errors in Eq or mEq everywhere (Preferences → Display).
        val errorUnit by androidx.compose.runtime.remember { app.settings.settings.map { it.errorUnit } }.collectAsState(initial = com.boldblot.backgammonplyground.data.ErrorUnit.EQ)
        val checkerStyle by androidx.compose.runtime.remember { app.settings.settings.map { it.checkerStyle } }.collectAsState(initial = com.boldblot.backgammonplyground.data.CheckerStyle.RIMMED)
        val scoreAway by androidx.compose.runtime.remember { app.settings.settings.map { it.scoreAway } }.collectAsState(initial = false)
        val namesScale by androidx.compose.runtime.remember { app.settings.settings.map { it.namesScale } }.collectAsState(initial = com.boldblot.backgammonplyground.data.Settings().namesScale)
        val playerName by androidx.compose.runtime.remember { app.settings.settings.map { com.boldblot.backgammonplyground.ui.board.shownPlayerName(it.playerName) } }.collectAsState(initial = com.boldblot.backgammonplyground.data.Settings().playerName)
        val cubeSpread by androidx.compose.runtime.remember { app.settings.settings.map { it.showCubeSpread } }.collectAsState(initial = false)
        val chancesBars by androidx.compose.runtime.remember { app.settings.settings.map { it.chancesBars } }.collectAsState(initial = false)
        val playsOpen by androidx.compose.runtime.remember { app.settings.settings.map { it.playsOpen } }.collectAsState(initial = false)
        val severity by androidx.compose.runtime.remember { app.settings.settings.map { it.severityPalette to it.severityCustom } }.collectAsState(initial = null)
        LaunchedEffect(severity) { severity?.let { (palette, custom) -> com.boldblot.backgammonplyground.ui.theme.Quality.colours = com.boldblot.backgammonplyground.ui.theme.SeverityColours.of(palette, custom) } }
        val slowModes by androidx.compose.runtime.remember { app.settings.settings.map { it.slowModes } }.collectAsState(initial = false)
        val controlSize by androidx.compose.runtime.remember { app.settings.settings.map { it.controlSize } }.collectAsState(initial = com.boldblot.backgammonplyground.data.ControlSize.COMPACT)
        val shareDark by androidx.compose.runtime.remember { app.settings.settings.map { it.shareDark } }.collectAsState(initial = false)
        com.boldblot.backgammonplyground.ui.review.PositionShare.darkPictures = shareDark
        val shareChances by androidx.compose.runtime.remember { app.settings.settings.map { it.shareChances } }.collectAsState(initial = true)
        // Light or dark (View → Theme, Preferences → Display); as the system says until the settings are read.
        val appTheme by androidx.compose.runtime.remember { app.settings.settings.map { it.appTheme } }.collectAsState(initial = com.boldblot.backgammonplyground.data.AppTheme.SYSTEM)
        val crashed by crash.collectAsState()
        GammonTheme(appTheme) {
            val dark = com.boldblot.backgammonplyground.ui.theme.LocalDarkTheme.current
            androidx.compose.runtime.LaunchedEffect(dark) { MenuColours.apply(dark) }
            CompositionLocalProvider(
                LocalViewModelStoreOwner provides owner, LocalApp provides app,
                LocalShell provides shell, LocalCommands provides commands, LocalStatus provides status,
                com.boldblot.backgammonplyground.ui.components.LocalScoreAway provides scoreAway,
                com.boldblot.backgammonplyground.ui.board.LocalNamesScale provides namesScale,
                com.boldblot.backgammonplyground.ui.board.LocalPlayerName provides playerName,
                com.boldblot.backgammonplyground.ui.components.LocalErrorUnit provides errorUnit,
                com.boldblot.backgammonplyground.ui.components.LocalCubeSpread provides cubeSpread,
                com.boldblot.backgammonplyground.ui.components.LocalChancesBars provides chancesBars,
                com.boldblot.backgammonplyground.ui.components.LocalPlaysOpen provides playsOpen,
                com.boldblot.backgammonplyground.ui.components.LocalCheckerStyle provides checkerStyle,
                com.boldblot.backgammonplyground.ui.components.LocalSlowModes provides slowModes,
                com.boldblot.backgammonplyground.ui.controls.LocalControls provides com.boldblot.backgammonplyground.ui.controls.ControlMetrics.of(controlSize),
                com.boldblot.backgammonplyground.ui.components.LocalShareDark provides shareDark,
                com.boldblot.backgammonplyground.ui.components.LocalShareChances provides shareChances,
                // A mouse needs no touch-sized targets.
                androidx.compose.material3.LocalMinimumInteractiveComponentSize provides 24.dp,
            ) {
                val gameVm: GameViewModel = viewModel { GameViewModel(app) }
                Window(
                    onCloseRequest = ::quit, state = state, title = com.boldblot.backgammonplyground.ui.shell.windowTitle(shell, gameVm),
                    icon = painterResource(Res.drawable.plyground_logo),
                    onPreviewKeyEvent = { e ->
                        if (e.type == KeyEventType.KeyDown && !KeyActions.onHold && tabKey(e, shell, commands)) true
                        else e.type == KeyEventType.KeyDown && !e.isAltPressed && !e.isMetaPressed && KeyActions.handle(e)
                    },
                ) {
                    window.minimumSize = java.awt.Dimension(WindowPrefs.MIN_WIDTH, WindowPrefs.MIN_HEIGHT)
                    androidx.compose.runtime.SideEffect { shell.mainWindow = window }
                    LaunchedEffect(Unit) { kotlinx.coroutines.delay(2000); settled = state.size }
                    if (saved?.maximized == true) androidx.compose.runtime.LaunchedEffect(Unit) { state.placement = WindowPlacement.Maximized }
                    // A dialog window closing can leave the focus on the frame itself, where no key arrives until a click.
                    androidx.compose.runtime.DisposableEffect(Unit) {
                        val passOn = object : java.awt.event.FocusAdapter() {
                            override fun focusGained(e: java.awt.event.FocusEvent) {
                                drawingSurface(window)?.requestFocusInWindow()
                            }
                        }
                        window.addFocusListener(passOn)
                        onDispose { window.removeFocusListener(passOn) }
                    }
                    // Files from the command line or from another copy; dropped ones come in through [FileDrop].
                    val wakeups by androidx.compose.runtime.remember { kotlinx.coroutines.flow.flow { while (true) { emit(raise.get()); kotlinx.coroutines.delay(300) } } }.collectAsState(initial = 0)
                    LaunchedEffect(wakeups) {
                        val args = generateSequence { pending.poll() }.toList()
                        // Dropped or handed-over files together (several matches make one import); other arguments one by one.
                        val (files, others) = args.partition { java.io.File(it).isFile }
                        if (files.isNotEmpty()) app.openFiles(files.map { java.io.File(it) })
                        others.forEach(app::openArgument)
                        if (wakeups > 0) { window.toFront(); window.requestFocus() }
                    }
                    AppMenuBar(shell, gameVm, onFullScreen = ::toggleFullScreen, onQuit = ::quit)
                    CompositionLocalProvider(com.boldblot.backgammonplyground.ui.controls.LocalMainWindow provides true) { Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        MainFrame(shell, gameVm) { MainViews(app, shell, gameVm, newInstall) }
                        if (shell.searchOpen) com.boldblot.backgammonplyground.ui.shell.CommandSearch(shell, gameVm, onFullScreen = ::toggleFullScreen, onQuit = ::quit)
                        if (shell.shortcutsOpen) com.boldblot.backgammonplyground.ui.shell.ShortcutsDialog(shell, gameVm, onFullScreen = ::toggleFullScreen, onQuit = ::quit)
                        com.boldblot.backgammonplyground.FileDrop(window, shell)
                        crashed?.let { e ->
                            com.boldblot.backgammonplyground.ui.controls.AlertDialog(
                                onDismissRequest = { crash.value = null },
                                title = { Text("Something went wrong") },
                                text = { Text("${e.javaClass.simpleName}: ${e.message ?: "no message"}\n\nIt was written to the log. The app may still work; if it doesn't, restart it. Send the log to help fix it.") },
                                confirmButton = { com.boldblot.backgammonplyground.ui.controls.TextButton(onClick = { crash.value = null; AppLog.sendReport().let { showMessage("Log saved to ${it.path}") } }) { Text("Send error report") } },
                                dismissButton = { com.boldblot.backgammonplyground.ui.controls.TextButton(onClick = { crash.value = null }) { Text("Dismiss") } },
                            )
                        }
                    } }
                }
                ShellWindows(shell, gameVm)
            }
        }
    }
}

/**
 * The keys that work everywhere in the main window: Ctrl+Tab and Ctrl+Shift+Tab step through the tabs, Ctrl+W closes the one on
 * show, Alt+Left goes back; Ctrl+K searches the commands, Ctrl+/ lists the shortcuts.
 */
private fun tabKey(e: androidx.compose.ui.input.key.KeyEvent, shell: ShellState, commands: CommandBoard): Boolean = when {
    e.isCtrlPressed && e.key == Key.Tab -> { shell.tabs.step(if (e.isShiftPressed) -1 else 1); true }
    e.isCtrlPressed && e.key == Key.W -> { shell.tabs.close(shell.tabs.current); true }
    e.isCtrlPressed && e.key == Key.K -> { shell.searchOpen = true; true }
    e.isCtrlPressed && (e.key == Key.Slash || e.key == Key.NumPadDivide) -> { shell.shortcutsOpen = true; true }
    e.isAltPressed && e.key == Key.DirectionLeft -> { commands.run(Cmd.CLOSE_VIEW); true }
    else -> false
}

/** The main window's content: the tabs, and the view of the one on show. */
@androidx.compose.runtime.Composable
fun MainViews(app: PlyGroundApp, shell: ShellState, gameVm: GameViewModel, newInstall: Boolean) {
    val tabs = shell.tabs
    val positionVm: PositionViewModel = viewModel { PositionViewModel(app) }
    // Requests from the menu bar, the toolbar, the lists and the views.
    LaunchedEffect(Unit) { app.navRequests.collect { tabs.open(it) } }
    // A deleted match has nothing left to show.
    LaunchedEffect(Unit) { app.deletedMatches.collect { tabs.close("match-$it") } }
    LaunchedEffect(Unit) {
        app.pasteXgid.collect { text ->
            val problem = positionVm.import(text)
            if (problem != null) showMessage(problem) else tabs.open("position")
        }
    }
    // A deep dive asked for (Analyze Position, a review, My positions, the quiz) opens in a tab of its own.
    val pendingDeepDive by app.pendingDeepDive.collectAsState()
    LaunchedEffect(pendingDeepDive) {
        val req = pendingDeepDive ?: return@LaunchedEffect
        app.pendingDeepDive.value = null
        app.deepDives[req.id] = req
        shell.bringMainForward()
        tabs.open("deepdive/${req.id}")
    }
    // A set sent in (a text file or the paste dialog) opens the Match Library's Sets.
    val pendingSet by app.pendingSet.collectAsState()
    LaunchedEffect(pendingSet != null) { if (pendingSet != null) shell.libraryOpen = true }
    // A position for Analyze Position from elsewhere in the app (Modify position, a deep dive's Edit position).
    val pendingAnalyze by app.pendingAnalyze.collectAsState()
    LaunchedEffect(pendingAnalyze) {
        val text = pendingAnalyze ?: return@LaunchedEffect
        app.pendingAnalyze.value = null
        positionVm.openSent(text, played = app.pendingAnalyzePlayed.also { app.pendingAnalyzePlayed = null })
        tabs.open("position")
    }
    // A positions file to import opens My positions, a match file the Match Library: each shows the import dialog.
    val pendingImport by app.pendingImport.collectAsState()
    LaunchedEffect(pendingImport != null) { if (pendingImport != null) shell.positionsOpen = true }
    val pendingMatches by app.pendingMatches.collectAsState()
    LaunchedEffect(pendingMatches != null) { if (pendingMatches != null) shell.libraryOpen = true }

    // What is open, for File → Reopen last tabs.
    LaunchedEffect(Unit) { androidx.compose.runtime.snapshotFlow { tabs.saved() }.collect { kotlinx.coroutines.delay(500); shell.keepTabs(tabs.saved()) } }

    // The welcome dialog: only when it has never been shown (a new install, or the app's data cleared).
    LaunchedEffect(Unit) {
        if (app.settings.settings.first().welcomeSeen.isEmpty()) shell.welcome = newInstall
    }

    shell.practiceFrom?.let { xgid -> com.boldblot.backgammonplyground.ui.shell.PracticeDialog(app, shell, xgid) { shell.practiceFrom = null } }

    // Only the tab on show is composed, so its commands and keys are the only ones; what the others showed is kept here.
    // The key is outermost, so that a tab opened between two others doesn't give them new histories.
    for (t in tabs.list) androidx.compose.runtime.key(t.key) { if (!t.kind.isList) t.nav = rememberNavController() }
    val states = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize()) {
        if (!shell.boardAlone) com.boldblot.backgammonplyground.ui.shell.TabStrip(shell)
        val tab = tabs.selected
        androidx.compose.runtime.key(tab.key) {
            Box(Modifier.weight(1f)) {
                states.SaveableStateProvider(tab.key) {
                    CompositionLocalProvider(
                        LocalViewModelStoreOwner provides (if (tab.kind == TabKind.PLAY) LocalViewModelStoreOwner.current!! else tab.owner), LocalTab provides tab,
                    ) {
                        if (tab.kind.isList) {
                            androidx.compose.runtime.SideEffect { shell.route = tab.key }
                            com.boldblot.backgammonplyground.ui.shell.ListView(tab.kind, app, shell, gameVm)
                        } else BoardTab(tab, app, shell, gameVm, positionVm)
                    }
                }
            }
        }
    }
}

/** A tab of the board's views. Every route here is one view: the board and its side panel. */
@androidx.compose.runtime.Composable
private fun BoardTab(tab: WorkTab, app: PlyGroundApp, shell: ShellState, gameVm: GameViewModel, positionVm: PositionViewModel) {
    val nav = tab.nav ?: return
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val previous = nav.previousBackStackEntry?.destination?.route?.takeIf { it != ROOT_ROUTE }
    // Where the view comes from: the one before it in this tab, else the list or the tab it was opened from.
    val home = homeOf(tab.kind)
    // Only a deep dive and a practice game come from a tab; any other was only opened while that one was on show.
    val from = tab.parent?.let { shell.tabs[it] }?.takeIf { tab.kind == TabKind.DEEP_DIVE || tab.kind == TabKind.PRACTICE }
    fun homeStep(kind: TabKind) = PathStep(kind.title) { if (kind == TabKind.LIBRARY) shell.libraryOpen = true else shell.positionsOpen = true }
    val steps = when {
        tab.kind == TabKind.PLAY -> emptyList()
        previous != null -> listOf(PathStep(routeName(previous)) { nav.popBackStack() }, PathStep(tab.label, null))
        home != null -> listOf(homeStep(home), PathStep(tab.label, null))
        from != null -> listOfNotNull(homeOf(from.kind)?.let(::homeStep), PathStep(from.label) { shell.tabs.select(from.key) }, PathStep(tab.label, null))
        else -> emptyList()
    }
    CompositionLocalProvider(LocalPath provides steps) {
    val none = androidx.compose.animation.EnterTransition.None
    val noExit = androidx.compose.animation.ExitTransition.None
    // One graph for the tab's life: a new one would start its history again each time the tab comes back on show.
    val graph = tab.graph ?: nav.createGraph(startDestination = if (tab.kind == TabKind.PLAY) START_ROUTE else ROOT_ROUTE) {
        composable(ROOT_ROUTE) {}
        composable(START_ROUTE) {
            val gameState by gameVm.state.collectAsState()
            val hasMatch = gameState.match != null && gameState.match?.isOver == false
            StartScreen(app, gameVm, hasMatch, onContinue = { nav.navigate("game") { popUpTo(START_ROUTE); launchSingleTop = true } }) { rules, level, mistakes, engine ->
                gameVm.newMatch(rules, level, mistakes, engine)
                nav.navigate("game") { popUpTo(START_ROUTE); launchSingleTop = true }
            }
        }
        composable("game") {
            GameScreen(
                gameVm, onBack = { nav.popBackStack(START_ROUTE, inclusive = false) },
                onReview = { id -> shell.open("review/$id?marks=true") },
                onReviewMistakes = { id, game -> shell.open("review/$id?game=$game&mistakes=true&marks=true") },
                onReviewMarked = { id, game -> shell.open("review/$id?game=$game&marks=true&markedOnly=true") },
            )
        }
        composable(
            "review/{id}?game={game}&mistakes={mistakes}&marks={marks}&markedOnly={markedOnly}&decision={decision}",
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("game") { type = NavType.IntType; defaultValue = 0 },
                navArgument("mistakes") { type = NavType.BoolType; defaultValue = false },
                navArgument("marks") { type = NavType.BoolType; defaultValue = false },
                navArgument("markedOnly") { type = NavType.BoolType; defaultValue = false },
                navArgument("decision") { type = NavType.IntType; defaultValue = -1 },
            ),
        ) { entry ->
            val id = entry.arguments?.read { getLong("id") } ?: 0L
            val game = entry.arguments?.read { getInt("game") }?.takeIf { it > 0 }
            val mistakes = entry.arguments?.read { getBoolean("mistakes") } ?: false
            val marks = entry.arguments?.read { getBoolean("marks") } ?: false
            val markedOnly = entry.arguments?.read { getBoolean("markedOnly") } ?: false
            val decision = entry.arguments?.read { getInt("decision") }?.takeIf { it >= 0 }
            val vm: ReviewViewModel = viewModel(key = "review-$id-$game-$mistakes-$marks-$markedOnly-$decision") { ReviewViewModel(app, id, game, mistakes, marks, markedOnly, decision) }
            val reviewed by vm.state.collectAsState()
            LaunchedEffect(reviewed.match) { reviewed.match?.let { tab.title = com.boldblot.backgammonplyground.ui.shell.matchTitle(it); shell.matchOpened(it.id) } }
            ReviewScreen(vm, onBack = { nav.popBackStack() })
        }
        composable(
            "blunder/{id}?marked={marked}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }, navArgument("marked") { type = NavType.BoolType; defaultValue = false }),
        ) { entry ->
            val id = entry.arguments?.read { getLong("id") } ?: 0L
            val marked = entry.arguments?.read { getBoolean("marked") } ?: false
            val vm: BlunderViewModel = viewModel(key = "blunder-$id-$marked") { BlunderViewModel(app, id, marked) }
            BlunderScreen(vm, onBack = { nav.popBackStack() })
        }
        composable("position") {
            PositionScreen(positionVm)
        }
        composable(
            "transcribe?match={match}&video={video}&fresh={fresh}&n={n}",
            arguments = listOf(
                navArgument("match") { type = NavType.LongType; defaultValue = -1L },
                navArgument("video") { type = NavType.BoolType; defaultValue = false },
                navArgument("fresh") { type = NavType.BoolType; defaultValue = false },
                navArgument("n") { type = NavType.LongType; defaultValue = 0L },
            ),
        ) { entry ->
            val match = entry.arguments?.read { getLong("match") }?.takeIf { it > 0 }
            val withVideo = entry.arguments?.read { getBoolean("video") } ?: false
            val fresh = entry.arguments?.read { getBoolean("fresh") } ?: false
            val n = entry.arguments?.read { getLong("n") } ?: 0L
            val vm: com.boldblot.backgammonplyground.ui.transcribe.TranscribeViewModel = viewModel(key = "transcribe-$n") {
                val files = if (fresh) shell.newTranscriptFiles.orEmpty() else null
                shell.newTranscriptFiles = null
                com.boldblot.backgammonplyground.ui.transcribe.TranscribeViewModel(app, match, files, withVideo)
            }
            com.boldblot.backgammonplyground.ui.transcribe.TranscribeScreen(vm, gameVm, askDetails = fresh, onNew = { shell.transcribeAsk = true })
        }
        composable("positions/item/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            PositionDetailScreen(
                app, entry.arguments?.read { getLong("id") } ?: 0L, onBack = { nav.popBackStack() },
                onSettings = { shell.openPreferences(com.boldblot.backgammonplyground.ui.home.SettingsGroup.POSITIONS) },
                onStep = { p -> nav.navigate("positions/item/$p") { popUpTo("positions/item/{id}") { inclusive = true } } },
            )
        }
        // The Match Library's sets: a set, a position of it (on the page a folder's position opens on) and its quiz.
        composable("sets/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val setId = entry.arguments?.read { getLong("id") } ?: 0L
            com.boldblot.backgammonplyground.ui.sets.SetScreen(app, setId, onBack = { nav.popBackStack() }, onOpen = { nav.navigate("sets/$setId/item/$it") }) { spec ->
                nav.navigate("setquiz/${spec.encode()}")
            }
        }
        composable(
            "sets/{set}/item/{id}",
            arguments = listOf(navArgument("set") { type = NavType.LongType }, navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val setId = entry.arguments?.read { getLong("set") } ?: 0L
            PositionDetailScreen(
                app, entry.arguments?.read { getLong("id") } ?: 0L, onBack = { nav.popBackStack() },
                onSettings = { shell.openPreferences(com.boldblot.backgammonplyground.ui.home.SettingsGroup.POSITIONS) },
                onStep = { p -> nav.navigate("sets/$setId/item/$p") { popUpTo("sets/{set}/item/{id}") { inclusive = true } } },
                setId = setId,
            )
        }
        composable("setquiz/{spec}") { entry ->
            val key = entry.arguments?.read { getString("spec") }.orEmpty()
            val vm: QuizViewModel = viewModel(key = "setquiz-$key") { QuizViewModel(app, QuizSpec(), set = com.boldblot.backgammonplyground.ui.sets.SetQuizSpec.decode(key)) }
            QuizScreen(vm, onBack = { nav.popBackStack() })
        }
        // The game quiz: the decisions of a saved match.
        composable("gamequizmenu?match={match}", arguments = listOf(navArgument("match") { type = NavType.LongType; defaultValue = -1L })) { entry ->
            val match = entry.arguments?.read { getLong("match") }?.takeIf { it > 0 }
            com.boldblot.backgammonplyground.ui.positions.GameQuizMenuScreen(app, match, onBack = { nav.popBackStack() }) { spec ->
                nav.navigate("gamequiz/${spec.encode()}")
            }
        }
        composable("gamequiz/{spec}") { entry ->
            val key = entry.arguments?.read { getString("spec") }.orEmpty()
            val vm: QuizViewModel = viewModel(key = "gamequiz-$key") { QuizViewModel(app, QuizSpec(), com.boldblot.backgammonplyground.ui.positions.GameQuizSpec.decode(key)) }
            QuizScreen(vm, onBack = { nav.popBackStack() })
        }
        composable("practice/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.read { getLong("id") } ?: 0L
            val start = app.practices[id]
            if (start == null) {
                LaunchedEffect(Unit) { nav.popBackStack() }
            } else {
                val vm: GameViewModel = viewModel(key = "practice-$id") { GameViewModel(app, start) }
                GameScreen(
                    vm, onBack = { nav.popBackStack() },
                    onReview = { m -> shell.open("review/$m?marks=true") },
                    onReviewMistakes = { m, game -> shell.open("review/$m?game=$game&mistakes=true&marks=true") },
                    onReviewMarked = { m, game -> shell.open("review/$m?game=$game&marks=true&markedOnly=true") },
                )
            }
        }
        composable("deepdive/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val req = app.deepDives[entry.arguments?.read { getLong("id") } ?: 0L]
            if (req == null) {
                LaunchedEffect(Unit) { nav.popBackStack() }
            } else {
                val vm: com.boldblot.backgammonplyground.ui.deepdive.DeepDiveViewModel =
                    viewModel(key = "deepdive-${req.id}") { com.boldblot.backgammonplyground.ui.deepdive.DeepDiveViewModel(app, req) }
                com.boldblot.backgammonplyground.ui.deepdive.DeepDiveScreen(
                    vm, onBack = { nav.popBackStack() },
                    onSettings = { shell.openPreferences(com.boldblot.backgammonplyground.ui.home.SettingsGroup.DEEP_DIVE) },
                )
            }
        }
        composable("positions/quiz/{spec}") { entry ->
            val key = entry.arguments?.read { getString("spec") }.orEmpty()
            val vm: QuizViewModel = viewModel(key = "quiz-$key") { QuizViewModel(app, QuizSpec.decode(key)) }
            QuizScreen(vm, onBack = { nav.popBackStack() }, onOpen = { p -> nav.navigate("positions/item/$p") })
        }
    }.also { tab.graph = it }
    NavHost(nav, graph, enterTransition = { none }, exitTransition = { noExit }, popEnterTransition = { none }, popExitTransition = { noExit })
    }
    LaunchedEffect(tab.requests.size) {
        while (tab.requests.isNotEmpty()) {
            when (val to = tab.requests.removeAt(0)) {
                START_ROUTE -> nav.popBackStack(START_ROUTE, inclusive = false)
                "game" -> nav.navigate("game") { popUpTo(START_ROUTE); launchSingleTop = true }
                // A quiz started over another one goes back to it; elsewhere the new view takes the old one's place.
                else -> nav.navigate(to) { if (tab.kind == TabKind.QUIZ) launchSingleTop = true else popUpTo(ROOT_ROUTE) }
            }
        }
    }
    // Back past the tab's first view: it closes.
    LaunchedEffect(route) {
        if (route != null && route != ROOT_ROUTE) tab.entered = true
        else if (route == ROOT_ROUTE && tab.entered && tab.requests.isEmpty()) shell.tabs.close(tab.key)
    }
    // Esc cancels what is pending; it never closes a tab, nor leaves a game or a match review by accident.
    BackHandler(enabled = previous == null || route == "game" || route?.startsWith("review/") == true) {}
    androidx.compose.runtime.SideEffect { shell.route = route }
    steps.lastOrNull { it.go != null }?.let { back -> RegisterCommand(Cmd.CLOSE_VIEW, label = "Back to ${back.label}") { back.go?.invoke() } }
}

/** The component inside a Compose window that draws it, and is where key presses arrive from. */
private fun drawingSurface(c: java.awt.Container): java.awt.Canvas? =
    c.components.firstNotNullOfOrNull { it as? java.awt.Canvas ?: (it as? java.awt.Container)?.let(::drawingSurface) }
