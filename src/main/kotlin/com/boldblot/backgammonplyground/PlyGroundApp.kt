package com.boldblot.backgammonplyground

import com.boldblot.backgammonplyground.data.gpuSetting
import com.boldblot.backgammonplyground.data.gpuOffReason
import com.boldblot.backgammonplyground.core.NewErrors
import com.boldblot.backgammonplyground.ui.positions.libraryAverageError
import com.boldblot.backgammonplyground.data.AppDatabase
import com.boldblot.backgammonplyground.data.BackgroundPriority
import com.boldblot.backgammonplyground.data.ErrorsMode
import com.boldblot.backgammonplyground.data.ErrorsSort
import com.boldblot.backgammonplyground.data.PositionsRepository
import com.boldblot.backgammonplyground.data.Repository
import com.boldblot.backgammonplyground.data.SettingsStore
import com.boldblot.backgammonplyground.engine.EngineService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The running app, for composables that need it ([PlyGroundApp] is passed down explicitly elsewhere). */
val LocalApp = androidx.compose.runtime.staticCompositionLocalOf<PlyGroundApp?> { null }

class PlyGroundApp {

    val appScope = CoroutineScope(SupervisorJob())

    val engine: EngineService by lazy { EngineService() }
    val database: AppDatabase by lazy { AppDatabase.create(DataDirs.file("plyground.db").path) }
    val repository: Repository by lazy { Repository(database).also { r -> r.hidden = { deletions.hidden } } }
    /** Decisions picked in reviews for a deeper analysis, done in the background. */
    val queue: com.boldblot.backgammonplyground.data.DecisionQueue by lazy {
        com.boldblot.backgammonplyground.data.DecisionQueue(appScope) { q ->
            val match = repository.match(q.game.matchId)
            val old = repository.savedGame(q.game.matchId, q.game.number)?.second?.decisions?.getOrNull(q.index)
            if (match == null || old == null) return@DecisionQueue null
            val search: com.boldblot.backgammonplyground.engine.SearchEngine.() -> com.boldblot.backgammonplyground.core.DecisionRecord = {
                com.boldblot.backgammonplyground.core.Reanalysis(this, q.checker.code, q.cube.code).decision(old, match.length, match.jacoby)
            }
            val label = com.boldblot.backgammonplyground.engine.EngineLabel("Analysis queue: game ${q.game.number}, decision ${q.index + 1}", owned = true)
            val new = kotlinx.coroutines.withContext(label) { if (engine.twoSlots) engine.runBackground(search) else engine.run(q.engine, null, search) }
            new.takeIf { repository.saveDecision(q.game, q.index, old, new) }
        }
    }
    /** Matches deleted in the library, which can be undone for a few seconds. */
    val deletions: com.boldblot.backgammonplyground.data.MatchDeletions by lazy {
        com.boldblot.backgammonplyground.data.MatchDeletions(appScope) { id, errors -> com.boldblot.backgammonplyground.ui.review.deleteMatchEverywhere(this, id, errors) }
    }
    val positions: PositionsRepository by lazy { PositionsRepository(database, appScope) }
    val sets: com.boldblot.backgammonplyground.data.PositionSetsRepository by lazy { com.boldblot.backgammonplyground.data.PositionSetsRepository(database) }
    /** The background analysis of sets' positions. */
    val setAnalysis: com.boldblot.backgammonplyground.ui.sets.SetAnalysis by lazy { com.boldblot.backgammonplyground.ui.sets.SetAnalysis(this) }
    val settings: SettingsStore by lazy { SettingsStore(DataDirs.file("settings.preferences_pb")) }
    private var gpuOffLogged: String? = null
    /** The background jobs running now, for Data and help and the status bar. */
    val work = com.boldblot.backgammonplyground.engine.BackgroundWork()
    /** A positions file opened with PlyGround (or picked in My positions), waiting for its import dialog. */
    val pendingImport = MutableStateFlow<String?>(null)
    /** Match files (.mat or .xg; name and contents) opened with PlyGround, picked or dropped, waiting for the Match Library's import. */
    val pendingMatches = MutableStateFlow<List<Pair<String, ByteArray>>?>(null)
    /** A series of positions for a new set (a text file or the paste dialog), waiting for the Match Library's Sets. */
    val pendingSet = MutableStateFlow<PendingSet?>(null)
    /** A position (XGID) for Analyze Position (a deep dive's "Edit position", My positions' "Modify position"), waiting to be set up there. */
    val pendingAnalyze = MutableStateFlow<String?>(null)
    /** With a position sent to Analyze Position: the play to set as the decision (a set position's move played), read once. */
    var pendingAnalyzePlayed: com.boldblot.backgammonplyground.core.Move? = null
    /** A deep dive asked for (Analyze Position, the review), waiting to open; then [deepDive] while its window shows. */
    val pendingDeepDive = MutableStateFlow<com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest?>(null)
    var deepDive: com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest? = null
    /** The requests opened since the app started, by [com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest.id]: one per window. */
    val deepDives = mutableMapOf<Long, com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest>()
    /** The practice games started since the app opened, by number: one per tab. */
    val practices = mutableMapOf<Long, com.boldblot.backgammonplyground.core.PracticeStart>()
    /** Routes the menu bar, the toolbar and the separate windows show on the main board (collected in AppNav). */
    val navRequests = MutableSharedFlow<String>(extraBufferCapacity = 4)
    /** Matches deleted now, by id: their tabs close. */
    val deletedMatches = MutableSharedFlow<Long>(extraBufferCapacity = 64)
    /** XGID text from the Edit menu's Paste, for the Analyze Position screen. */
    val pasteXgid = MutableSharedFlow<String>(extraBufferCapacity = 1)

    /** A file opened from the system, the menu or a drop: a match goes to the Match Library, positions to My positions. */
    fun openFile(file: java.io.File) = openFiles(listOf(file))

    /** Files opened together: the matches (.mat or .xg) go to the Match Library as one import, positions to My positions. */
    fun openFiles(files: List<java.io.File>) {
        val matches = mutableListOf<Pair<String, ByteArray>>()
        for (file in files) {
            val bytes = runCatching { file.readBytes() }.getOrNull() ?: run { showMessage("${file.name} could not be read."); continue }
            if (com.boldblot.backgammonplyground.core.XgImport.isXg(bytes)) { matches += file.name to bytes; continue }
            val text = String(bytes)
            if (com.boldblot.backgammonplyground.ui.home.looksLikeMatch(text)) matches += file.name to bytes else pendingImport.value = text
        }
        if (matches.isNotEmpty()) pendingMatches.value = pendingMatches.value.orEmpty() + matches
    }

    /**
     * A command-line argument (also one handed over by a second copy): a file opens as [openFile]; text with one
     * position in it (an XGID or a GNU ID) opens Analyze Position with it.
     */
    fun openArgument(arg: String) {
        val file = java.io.File(arg)
        if (file.isFile) { openFile(file); return }
        val one = com.boldblot.backgammonplyground.core.PositionIds.single(arg)
        if (one != null) pasteXgid.tryEmit(one) else showMessage("Not a file or a position: $arg")
    }

    init {
        AppLog.init()
        AppLog.settingsText = { settings.reportText() }
        AppLog.gpuText = { gpuReport() }
        // Warm up the engine (data extraction + neural net loading) in the background.
        appScope.launch { engine.start() }
        // 0.7.4, for the testers' phones; remove before the production release (see Positions.migrateFolders074).
        appScope.launch {
            if (!settings.settings.first().folders074) {
                val collecting = positions.migrateFolders074()
                settings.update { it.copy(folders074 = true, errorsMode = if (collecting) ErrorsMode.AUTOMATIC else it.errorsMode) }
            }
        }
        // Games stored before 0.10.10 get their luck-adjusted result, once.
        appScope.launch {
            if (settings.settings.first().luckBackfilled) return@launch
            val t0 = System.currentTimeMillis()
            runCatching { repository.backfillLuckAdjusted() }
                .onSuccess { n ->
                    settings.update { it.copy(luckBackfilled = true) }
                    AppLog.i("Luck-adjusted result worked out for $n older games in ${System.currentTimeMillis() - t0} ms")
                }
                .onFailure { AppLog.error("Luck-adjusted backfill failed", it) }
        }
        // The searches changed since the saved analyses were made ([SEARCH_VERSION] raised): mark them all obsolete, once.
        // A first start only records the version.
        appScope.launch {
            val seen = settings.settings.first().searchVersion
            if (seen == com.boldblot.backgammonplyground.core.SEARCH_VERSION) return@launch
            if (seen >= 0) {
                val n = positions.markAllObsolete() + repository.markBlundersObsolete() + sets.markAllObsolete()
                AppLog.i("Searches changed (version $seen → ${com.boldblot.backgammonplyground.core.SEARCH_VERSION}): $n analyses marked obsolete")
            }
            settings.update { it.copy(searchVersion = com.boldblot.backgammonplyground.core.SEARCH_VERSION) }
        }
        // A new error: autofilters take the ones they match; the automatic methods file it at once when it
        // passes the fixed or adaptive threshold ([Settings.errorsSort]), Top X at the end of the match. A filed
        // error skips New errors; with the automatic methods New errors keeps the others, a rolling list.
        repository.onNewBlunder = { b ->
            val s = settings.settings.first()
            var filed = false
            for (c in positions.categories()) {
                val filter = c.filter?.takeIf { c.autoAdd }?.let { com.boldblot.backgammonplyground.core.Labels.decode(it) } ?: continue
                if (com.boldblot.backgammonplyground.core.Labels.matchesAll(b.labels, s.visible(filter))) {
                    if (positions.addBlunders(listOf(b), c.id, jacoby).refused.isEmpty()) filed = true
                }
            }
            val threshold = when (s.errorsMode) {
                ErrorsMode.AUTOMATIC -> s.errorMin
                ErrorsMode.ADAPTIVE -> NewErrors.adaptiveThreshold(s.errorMin, s.adaptiveRatio, libraryAverageError(this))
                else -> null
            }
            if (!b.entity.opponent && threshold != null && b.entity.error >= threshold) {
                if (positions.fileErrors(listOf(b), s.errorsSort == ErrorsSort.SPLIT, jacoby).refused.isEmpty()) filed = true
            }
            if (filed) repository.removeBlunder(b.entity.id)
            // An error analyzed after its match ended (the background analysis) can still be among its top X.
            if (!filed && s.errorsMode == ErrorsMode.TOP_X && repository.matchOver(b.entity.matchId)) fileTopX(b.entity.matchId)
            // With My positions full, errors wait in New errors: none is trimmed away.
            if (s.errorsMode != ErrorsMode.MANUAL && !positions.isFull()) trimNewErrors(s.excludedKeep)
        }
        repository.libraryMax = { settings.settings.first().libraryMax }
        positions.maxPositions = { settings.settings.first().positionsMax }
        positions.srsRules = {
            settings.settings.first().let { if (it.srsEnabled) com.boldblot.backgammonplyground.core.Labels.SrsRules(it.srsRetention, it.srsMasteredDays, it.srsLeechLapses) else null }
        }
        repository.fileMarked = { settings.settings.first().fileMarked }
        repository.onMatchFinished = { id -> if (settings.settings.first().errorsMode == ErrorsMode.TOP_X) fileTopX(id) }
        // Analysis uses the engine chosen in Settings.
        appScope.launch {
            settings.settings.collect {
                engine.analysisKind = it.analysisEngine
                // Advanced engine settings (0 = the default: all cores for the game, a quarter for the analysis).
                engine.gameThreads = it.gameThreads.takeIf { n -> n > 0 } ?: engine.cores
                engine.backgroundThreads = it.backgroundThreads.takeIf { n -> n > 0 } ?: EngineService.defaultBackgroundThreads(engine.cores)
                engine.backgroundLow = it.backgroundPriority == BackgroundPriority.LOW
                engine.net = it.puretdNet
                engine.fastTRoller = it.fastTRoller
                if (engine.smallNet != it.smallNet) engine.smallNet = it.smallNet
                engine.gpuWanted = if (it.gpuGames) it.gpuSetting() else null
                // Logged when it changes: GPU games switched on but not run, and why.
                val off = it.gpuOffReason()
                if (off != gpuOffLogged) { gpuOffLogged = off; if (off != null) AppLog.i("GPU games are on in Settings but off: $off") }
                engine.gpuToBackground = it.gpuGames && it.gpuBackground
                engine.cubefulCheckers = it.cubefulCheckers
                engine.analysisLimitMs = it.analysisLimit * 1000L
                engine.playLimitMs = it.playLimit * 1000L
                engine.gamesOnErrorsOnly = it.gamesOnErrorsOnly
                engine.backgroundGatesOnly = it.backgroundGatesOnly
                com.boldblot.backgammonplyground.engine.GpuGames.load = it.gpuLoad
                engine.gamesGap = it.gamesGap
                engine.raceDepth = it.raceDepth
            }
        }
    }

    private val jacoby: suspend (Long) -> Boolean = { id -> repository.match(id)?.jacoby ?: true }

    /** Top X per match: files the biggest errors of match [id] still in New errors, up to X with the ones filed before. */
    private suspend fun fileTopX(id: Long) {
        val s = settings.settings.first()
        val waiting = repository.blundersOf(id, marked = s.fileMarked)
        val already = s.topXFiledOf(id)
        val chosen = NewErrors.topX(waiting.map { it.entity.id to it.entity.error }, s.topX, s.errorMin, already).toSet()
        if (chosen.isEmpty()) return
        val refused = positions.fileErrors(waiting.filter { it.entity.id in chosen }, s.errorsSort == ErrorsSort.SPLIT, jacoby).refused
        val filed = chosen - refused
        repository.removeBlunders(filed)
        settings.update { it.copy(topXFiled = it.withTopXFiled(id, already + filed.size)) }
    }

    /** The automatic methods' New errors: only the [keep] newest errors left out stay. */
    private suspend fun trimNewErrors(keep: Int) {
        val ids = repository.blunders(com.boldblot.backgammonplyground.data.BlunderSort.NEWEST).map { it.entity.id }
        NewErrors.overflow(ids, keep).takeIf { it.isNotEmpty() }?.let { repository.trimBlunders(it) }
    }

    /** Called when the window closes: stops new work and lets the database finish what it is writing. */
    fun shutdown() {
        AppLog.i("Closing")
        // What was deleted a moment ago is deleted for good.
        runCatching { kotlinx.coroutines.runBlocking { deletions.finishAll() } }.onFailure { AppLog.error("Deleting the last matches failed", it) }
        appScope.cancel()
        runCatching { database.close() }
        SingleInstance.release()
    }

    /** The GPU check's last full report (Advanced engine settings), kept for the error report. */
    val gpuCheckFile: java.io.File get() = DataDirs.file("gpu-check.txt")

    /** The GPU games' state for the error report: the computer, whether the GPU path is on, the last GPU check and its report. */
    fun gpuReport(): String = buildString {
        append("Computer: ${System.getProperty("os.name")} ${System.getProperty("os.version")} ${System.getProperty("os.arch")}\n")
        append("GPU path: ${engine.gpuState}\n")
        com.boldblot.backgammonplyground.engine.VkGamesNative.loadError?.let { append("Library: $it\n") }
        append("Last GPU check: ").append(gpuCheckFile.takeIf { it.exists() }?.let { "\n" + it.readText().takeLast(6000) } ?: "never run").append('\n')
    }
}

/** Positions for a new set: [text] with one ID per line; the set's name and players when the sender gave them. */
data class PendingSet(
    val text: String, val name: String? = null, val bottomName: String? = null, val topName: String? = null,
    /** The move played in each position (one entry per position line, "" when not known), when the sender sent them. */
    val played: List<String>? = null,
)
