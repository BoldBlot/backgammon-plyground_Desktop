package com.boldblot.backgammonplyground.ui.review

import androidx.compose.foundation.layout.ColumnScope
import com.boldblot.backgammonplyground.ui.video.VideoSession
import com.boldblot.backgammonplyground.data.TranscriptStore
import com.boldblot.backgammonplyground.core.Transcript
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import androidx.compose.material.icons.filled.SkipNext
import com.boldblot.backgammonplyground.ui.components.rowPointer
import androidx.compose.material.icons.filled.GridOn
import com.boldblot.backgammonplyground.ui.components.CubeSituation
import com.boldblot.backgammonplyground.engine.Waiting
import androidx.compose.material.icons.filled.Calculate
import com.boldblot.backgammonplyground.ui.controls.AssistChip
import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import com.boldblot.backgammonplyground.ui.components.PanelTitle
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.shell.BoardAndPanel
import com.boldblot.backgammonplyground.ui.learning.RegisterLearning
import com.boldblot.backgammonplyground.ui.learning.StudyBoard
import com.boldblot.backgammonplyground.ui.learning.TempMapPanel
import com.boldblot.backgammonplyground.ui.learning.TempMode
import com.boldblot.backgammonplyground.ui.learning.TempRequest
import com.boldblot.backgammonplyground.ui.learning.afterScene
import com.boldblot.backgammonplyground.ui.learning.beforeScene
import com.boldblot.backgammonplyground.ui.learning.decisionContext
import com.boldblot.backgammonplyground.ui.learning.rememberTempMap
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand
import com.boldblot.backgammonplyground.ui.shell.RegisterStatus

import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import com.boldblot.backgammonplyground.KeyHandler
import com.boldblot.backgammonplyground.LocalApp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.StudyPosition
import com.boldblot.backgammonplyground.ui.positions.SaveToPositionsDialog
import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.CpuLevel
import com.boldblot.backgammonplyground.core.CubeState
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.DecisionRecord
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.core.Reanalysis
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.MoveNotation
import com.boldblot.backgammonplyground.core.PerformanceTotals
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.core.Summaries
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.data.GameEntity
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.ReviewStopLevel
import com.boldblot.backgammonplyground.data.ReviewStopPlayer
import com.boldblot.backgammonplyground.data.ReviewStopType
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.ArrowColors
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.MoveArrow
import com.boldblot.backgammonplyground.ui.board.arrowsFor
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.CandidateList
import com.boldblot.backgammonplyground.ui.components.CubeTable
import com.boldblot.backgammonplyground.ui.components.Labelled
import com.boldblot.backgammonplyground.ui.components.PlayedBestBar
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.severityFill
import com.boldblot.backgammonplyground.ui.theme.isDarkTheme
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.HorizontalSplit
import androidx.compose.material.icons.filled.VerticalSplit
import com.boldblot.backgammonplyground.ui.components.CheckerIcon
import com.boldblot.backgammonplyground.ui.components.ErrorPill
import com.boldblot.backgammonplyground.ui.components.errText
import com.boldblot.backgammonplyground.ui.components.decisionCube
import com.boldblot.backgammonplyground.ui.components.describeAction
import com.boldblot.backgammonplyground.ui.components.describePlayed
import com.boldblot.backgammonplyground.ui.components.bestCubeLabel
import com.boldblot.backgammonplyground.ui.components.fmt
import com.boldblot.backgammonplyground.ui.components.severityColor
import kotlinx.coroutines.Job
import com.boldblot.backgammonplyground.core.CubeEval
import com.boldblot.backgammonplyground.core.CubeContext
import kotlinx.coroutines.flow.first
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.filled.Folder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.boldblot.backgammonplyground.ui.board.BoardWithNames
import com.boldblot.backgammonplyground.ui.board.TurnMark
import com.boldblot.backgammonplyground.ui.board.LocalPlayerName
import com.boldblot.backgammonplyground.ui.board.matchNames

enum class ReviewFilter(val label: String) { ALL("All"), MINE("Mine"), MISTAKES("My mistakes") }

/**
 * The cube decision before a checker play (the Cube chip): the recorded one ([record]), or one analyzed when
 * asked ([eval] alone); [available] false when the player couldn't double.
 */
data class TurnCube(val record: DecisionRecord?, val eval: CubeEval?, val available: Boolean, val busy: Boolean = false)

data class ReviewState(
    val loading: Boolean = true,
    val match: MatchEntity? = null,
    val games: List<Pair<GameEntity, GameState>> = emptyList(),
    val gameIndex: Int = 0,
    /** Null: Marked alone ([marked] is on). */
    val filter: ReviewFilter? = ReviewFilter.ALL,
    /** The match being finished has marked positions, so the Marked chip shows. */
    val hasMarks: Boolean = false,
    /**
     * The Marked chip. With All, every decision stays in the list and "Next" also stops at the marked
     * ones; with any other filter (or alone) the list holds only the marked ones and "Next" stops at those.
     */
    val marked: Boolean = false,
    /** Index into the filtered decision list. */
    val position: Int = 0,
    /** Candidate whose arrow is shown; null = played and best together. */
    val candidate: Int? = null,
    /** Arrows, the bare position, or the position after the move (chosen in the list, or played). */
    val view: ReviewView = ReviewView.ARROWS,
    /** The selected decision's analysis is closed (tapped again), so the whole list shows. */
    val collapsed: Boolean = false,
    val settings: Settings = Settings(),
    /** Keys (XGID, doubled) of My positions, for the folder marker on decisions filed there. */
    val library: Set<Pair<String, Boolean>> = emptySet(),
    /** Top X per match, before the match ends: the errors going to My positions at its end (game index, decision index). */
    val goingIn: Set<Pair<Int, Int>> = emptySet(),
    /** The Cube chip on a checker play: that turn's cube decision is shown instead ([turnCube] once known). */
    val cubeShown: Boolean = false,
    val turnCube: TurnCube? = null,
    /** Swap players: the opponent at the bottom. Only for this review; never saved. */
    val swapped: Boolean = false,
    /** Analyzing again: decisions done and in all; null = not running. */
    val progress: Pair<Int, Int>? = null,
    val message: String? = null,
    /** The video and its timestamps, for a match that has them (transcribed, or a video added to it). */
    val transcript: Transcript? = null,
) {
    val factor: Float get() = XgRules.errorFactor(match?.length ?: 0)
    val game: GameState? get() = games.getOrNull(gameIndex)?.second

    val decisions: List<IndexedValue<DecisionRecord>>
        get() {
            // Obvious, error-free "no double" decisions (not counted by XG) are left out of the list.
            val marks = game?.marked.orEmpty()
            val all = game?.decisions?.withIndex()?.filterNot { (i, d) ->
                i !in marks && d.kind == DecisionKind.NO_DOUBLE && !d.counted && (d.error ?: 0f) < 0.0005f
            } ?: return emptyList()
            if (onlyMarked) return all.filter { it.index in marks }
            return when (filter) {
                ReviewFilter.ALL, null -> all
                ReviewFilter.MINE -> all.filter { it.value.player == Player.HUMAN }
                ReviewFilter.MISTAKES -> all.filter {
                    (watched != null || it.value.player == Player.HUMAN) && severityOf(it.value).atLeast(Severity.ERROR)
                }
            }
        }

    val current: DecisionRecord? get() = decisions.getOrNull(position)?.value

    /** Only the marked decisions are listed. */
    val onlyMarked: Boolean get() = hasMarks && marked && filter != ReviewFilter.ALL

    /** Whether the decision shown is marked (only while the match's marks count). */
    val currentMarked: Boolean get() = hasMarks && decisions.getOrNull(position)?.index?.let { it in game?.marked.orEmpty() } == true

    /** The user is neither player of this match ([Opponent.watched]): no decision is "mine". */
    val watched: Pair<String, String>? get() = match?.let { Opponent.watchedNames(it.cpuLevel) }

    /** A decision tried again is graded by its first try. */
    fun severityOf(d: DecisionRecord): Severity = XgRules.severity((d.scoredError ?: 0f) * factor)

    private fun isMistake(d: DecisionRecord): Boolean {
        val who = watched != null || when (settings.reviewStopPlayer) {
            ReviewStopPlayer.YOU -> d.player == Player.HUMAN
            ReviewStopPlayer.COMPUTER -> d.player == Player.CPU
            ReviewStopPlayer.BOTH -> true
        }
        val what = when (settings.reviewStopType) {
            ReviewStopType.CHECKER -> d.kind == DecisionKind.CHECKER
            ReviewStopType.CUBE -> d.kind != DecisionKind.CHECKER
            ReviewStopType.BOTH -> true
        }
        return who && what && severityOf(d).atLeast(settings.reviewStopLevel.severity)
    }

    /** Where "Next" stops in [g]: at mistakes, also at marked decisions with Marked on, and only at those when only they are listed. */
    private fun isStop(g: GameState?, d: IndexedValue<DecisionRecord>): Boolean {
        val isMarked = hasMarks && marked && d.index in g?.marked.orEmpty()
        return isMarked || (!onlyMarked && isMistake(d.value))
    }

    /** Every mistake of the match that Next mistake can stop at, whatever the list shows. */
    val mistakes: List<Pair<GameEntity, IndexedValue<DecisionRecord>>>
        get() = games.flatMap { (e, g) -> g.decisions.withIndex().filter { !it.value.auto && isMistake(it.value) }.map { e to it } }

    /** The next stop of "Next" (game index, list position): later in this game, or in a later game of the match. */
    val nextMistake: Pair<Int, Int>?
        get() {
            val list = decisions
            (position + 1 until list.size).firstOrNull { isStop(game, list[it]) }?.let { return gameIndex to it }
            for (gi in gameIndex + 1 until games.size) {
                val other = copy(gameIndex = gi, position = 0).decisions
                other.indices.firstOrNull { isStop(games[gi].second, other[it]) }?.let { return gi to it }
            }
            return null
        }

    /** The previous stop (game index, list position): earlier in this game, or in an earlier game of the match. */
    val previousMistake: Pair<Int, Int>?
        get() {
            val list = decisions
            (position - 1 downTo 0).firstOrNull { isStop(game, list[it]) }?.let { return gameIndex to it }
            for (gi in gameIndex - 1 downTo 0) {
                val other = copy(gameIndex = gi, position = 0).decisions
                other.indices.lastOrNull { isStop(games[gi].second, other[it]) }?.let { return gi to it }
            }
            return null
        }

    /**
     * True for a game played after the Crawford game. A .mat file cannot say that the
     * Crawford game is over, so on its own such a game is read as the Crawford game.
     */
    val isPostCrawford: Boolean
        get() {
            val m = match ?: return false
            val (e, g) = games.getOrNull(gameIndex) ?: return false
            return m.length > 0 && m.crawford && !g.crawford &&
                (e.scoreBeforeHuman == m.length - 1 || e.scoreBeforeCpu == m.length - 1)
        }
}

/**
 * This review on game [gameNumber] at decision [decisionIndex] (null: at its first). When the list's filter hides that
 * decision the filter goes to All; one that even All leaves out shows as the listed one before it.
 */
internal fun ReviewState.showing(gameNumber: Int, decisionIndex: Int?): ReviewState {
    val game = games.indexOfFirst { it.first.number == gameNumber }.takeIf { it >= 0 } ?: return this
    val there = copy(gameIndex = game, position = 0, candidate = null, collapsed = false, cubeShown = false, turnCube = null)
    if (decisionIndex == null) return there
    val listed = there.decisions.indexOfFirst { it.index == decisionIndex }
    if (listed >= 0) return there.copy(position = listed)
    val all = there.copy(filter = ReviewFilter.ALL, marked = false)
    return all.copy(position = all.decisions.indexOfLast { it.index <= decisionIndex }.coerceAtLeast(0))
}

class ReviewViewModel(
    val app: PlyGroundApp,
    private val matchId: Long,
    /** Game to open (its number); null = the last one. */
    private val startGame: Int? = null,
    /** Open on "My mistakes". */
    private val mistakesOnly: Boolean = false,
    /** Opened from the summary of a game or match just played: its marked positions still count. */
    private val marksCount: Boolean = false,
    /** "Review marked": open on the marked positions alone. */
    private val markedOnly: Boolean = false,
    /** The decision of [startGame] to open on (its index in the game's record). */
    private val startDecision: Int? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewState(filter = if (mistakesOnly) ReviewFilter.MISTAKES else ReviewFilter.ALL))
    val state: StateFlow<ReviewState> = _state.asStateFlow()

    /** The match's video, when it has one. */
    val video = VideoSession(app)
    private val transcripts = TranscriptStore()
    /** The selection the video itself made (Follow video): it is not to be sought again. */
    private var fromVideo: Pair<Int, Int?>? = null

    override fun onCleared() = video.close()

    private fun selection(st: ReviewState) = st.gameIndex to st.decisions.getOrNull(st.position)?.index

    private fun loadVideo(m: MatchEntity) {
        val t = transcripts.load(m.id, m.startedAt)?.takeIf { it.files.isNotEmpty() } ?: return
        fun keep(changed: Transcript) {
            transcripts.save(m.id, m.startedAt, changed)
            _state.update { it.copy(transcript = changed) }
        }
        video.follow = false
        video.onPreviousMove = ::previous
        video.onNextMove = ::next
        video.onFiles = { files -> _state.value.transcript?.let { keep(it.withFiles(files)) } }
        video.onRelocate = { i, path -> _state.value.transcript?.let { keep(it.copy(files = it.files.toMutableList().also { f -> f[i] = path })) } }
        _state.update { it.copy(transcript = t) }
        video.showFiles(t.files)
    }

    /** The video to where the turn on the board starts, so that the two show the same position. */
    fun seekToSelection(again: Boolean = false) {
        val st = _state.value
        val t = st.transcript ?: return
        if (!again && selection(st) == fromVideo) return
        fromVideo = null
        val number = st.games.getOrNull(st.gameIndex)?.first?.number ?: return
        val g = t.games.indices.firstOrNull { t.number(it) == number } ?: return
        val index = st.decisions.getOrNull(st.position)?.index ?: return
        video.seek(t.startOf(g, Transcript.turnOfDecision(st.game?.decisions.orEmpty(), index)))
    }

    /** Follow video: the board goes to the turn the video is showing. */
    fun followVideo() {
        val st = _state.value
        val t = st.transcript ?: return
        val (g, k) = t.turnAt(video.position ?: return) ?: return
        val gameIndex = st.games.indexOfFirst { it.first.number == t.number(g) }.takeIf { it >= 0 } ?: return
        val decision = Transcript.decisionOfTurn(st.games[gameIndex].second.decisions, k) ?: return
        val position = st.copy(gameIndex = gameIndex, position = 0).decisions.indexOfFirst { it.index == decision }.takeIf { it >= 0 } ?: return
        if (gameIndex == st.gameIndex && position == st.position) return
        fromVideo = gameIndex to decision
        _state.update { it.copy(gameIndex = gameIndex, position = position, candidate = null, collapsed = false, cubeShown = false, turnCube = null) }
    }

    private var reanalysis: Job? = null

    init {
        viewModelScope.launch { app.queue.analyzed.collect { (q, d) -> queued(q, d) } }
        viewModelScope.launch {
            val match = app.repository.match(matchId)
            val games = app.repository.games(matchId)
            val index = games.indexOfFirst { it.first.number == startGame }.takeIf { it >= 0 } ?: (games.size - 1).coerceAtLeast(0)
            com.boldblot.backgammonplyground.AppLog.i("Review opened: match $matchId, game ${games.getOrNull(index)?.first?.number} of ${games.size}, " + if (startGame != null) "asked for game $startGame" else "no game asked (last game)")
            // Review opens with Marked on (Review my mistakes keeps to the mistakes; the chip can add them).
            val hasMarks = marksCount && games.any { it.second.marked.isNotEmpty() }
            _state.update {
                it.copy(
                    loading = false, match = match, games = games, gameIndex = index, hasMarks = hasMarks,
                    marked = hasMarks && !mistakesOnly, filter = if (hasMarks && markedOnly) null else it.filter,
                )
            }
            if (startDecision != null) startGame?.let { show(it, startDecision) }
            match?.let(::loadVideo)
            loadLibrary()
        }
        viewModelScope.launch { app.settings.settings.collect { s -> _state.update { it.copy(settings = s) } } }
    }

    /** The folder markers: what is in My positions, and with Top X what will go at the end of the match. */
    private suspend fun loadLibrary() {
        val keys = com.boldblot.backgammonplyground.ui.positions.libraryKeys(app)
        val st = _state.value
        val s = app.settings.settings.first()
        val m = st.match
        var going = emptySet<Pair<Int, Int>>()
        if (m != null && s.errorsMode == com.boldblot.backgammonplyground.data.ErrorsMode.TOP_X && m.status == com.boldblot.backgammonplyground.data.MatchStatus.IN_PROGRESS) {
            val factor = XgRules.errorFactor(m.length)
            val errors = st.games.flatMapIndexed { gi, (_, g) ->
                g.decisions.mapIndexedNotNull { di, d ->
                    val w = (d.scoredError ?: return@mapIndexedNotNull null) * factor
                    if (d.player == Player.HUMAN && !d.hinted && severityAtLeastError(w)) ((gi.toLong() shl 32) or di.toLong()) to w else null
                }
            }
            going = com.boldblot.backgammonplyground.core.NewErrors.topX(errors, s.topX, s.errorMin, s.topXFiledOf(m.id))
                .map { (it shr 32).toInt() to (it and 0xffffffffL).toInt() }.toSet()
        }
        _state.update { it.copy(library = keys, goingIn = going) }
    }

    private fun severityAtLeastError(w: Float) = XgRules.severity(w).atLeast(Severity.ERROR)

    fun toggleSwap() {
        val on = !_state.value.swapped
        _state.update { it.copy(swapped = on) }
        com.boldblot.backgammonplyground.AppLog.i("Review: swap players ${if (on) "on" else "off"} (match $matchId)")
    }

    /** Game [gameNumber] at decision [decisionIndex] of its record (null: its first), as a chart of the summary asks. */
    fun show(gameNumber: Int, decisionIndex: Int?) = _state.update { it.showing(gameNumber, decisionIndex) }

    fun selectGame(i: Int) = _state.update { it.copy(gameIndex = i, position = 0, candidate = null, collapsed = false, cubeShown = false, turnCube = null) }
    fun setFilter(f: ReviewFilter) = _state.update {
        // Marked would hide what Mine or My mistakes are asked to show.
        it.copy(filter = f, marked = it.marked && f == ReviewFilter.ALL, position = 0, candidate = null, collapsed = false, cubeShown = false, turnCube = null)
    }

    /** The Marked chip. Turned off when it was alone, every decision shows again. */
    fun toggleMarked() = _state.update {
        it.copy(
            marked = !it.marked, filter = it.filter ?: ReviewFilter.ALL,
            position = 0, candidate = null, collapsed = false, cubeShown = false, turnCube = null,
        )
    }
    fun go(pos: Int) = _state.update {
        it.copy(position = pos.coerceIn(0, (it.decisions.size - 1).coerceAtLeast(0)), candidate = null, collapsed = false, cubeShown = false, turnCube = null)
    }

    /** The Cube chip: the selected checker play's cube decision (recorded, or analyzed now), or back to the play. */
    fun toggleCube() {
        val st = _state.value
        if (st.cubeShown) { _state.update { it.copy(cubeShown = false) }; return }
        val m = st.match ?: return
        val g = st.game ?: return
        val (index, d) = st.decisions.getOrNull(st.position) ?: return
        if (d.kind != DecisionKind.CHECKER) return
        // The doubling decision of the same turn comes just before it (an answer to a double may sit between).
        var k = index - 1
        var rec: DecisionRecord? = null
        while (k >= 0 && g.decisions[k].kind != DecisionKind.CHECKER) {
            val c = g.decisions[k]
            if (c.player == d.player && (c.kind == DecisionKind.DOUBLE || c.kind == DecisionKind.NO_DOUBLE)) { rec = c; break }
            k--
        }
        if (rec?.cubeEval != null) { _state.update { it.copy(cubeShown = true, turnCube = TurnCube(rec, rec.cubeEval, true)) }; return }
        val ctx = CubeContext(m.length, d.score, d.crawford, m.jacoby, d.cube, d.player)
        _state.update { it.copy(cubeShown = true, turnCube = TurnCube(rec, null, true, busy = true)) }
        viewModelScope.launch {
            val s = _state.value.settings
            val e = runCatching { app.engine.run(waiting = Waiting.ANALYSIS) { cubeDecision(d.board, ctx, s.cubeCode) } }.getOrNull()
            _state.update { st2 ->
                if (st2.decisions.getOrNull(st2.position)?.value !== d) st2
                else st2.copy(turnCube = TurnCube(rec, e, e?.cubeAvailable ?: false))
            }
        }
    }

    /** The next decision, or the first of the next game after the last one. */
    fun next() {
        val st = _state.value
        if (st.position < st.decisions.size - 1) go(st.position + 1)
        else if (st.gameIndex < st.games.size - 1) selectGame(st.gameIndex + 1)
    }

    /** The previous decision, or the last of the previous game before the first one. */
    fun previous() {
        val st = _state.value
        if (st.position > 0) go(st.position - 1)
        else if (st.gameIndex > 0) _state.update {
            val prev = it.copy(gameIndex = it.gameIndex - 1)
            prev.copy(position = (prev.decisions.size - 1).coerceAtLeast(0), candidate = null, collapsed = false, cubeShown = false, turnCube = null)
        }
    }

    /** A tap on a decision in the list: opens it, or closes its analysis when it is open already. */
    fun tapDecision(pos: Int) {
        if (pos == _state.value.position) {
            _state.update { it.copy(collapsed = !it.collapsed) }
            // Clicked again: the move once more.
            seekToSelection(again = true)
        } else go(pos)
    }
    fun selectCandidate(i: Int?) = _state.update { it.copy(candidate = i) }
    fun setView(v: ReviewView) = _state.update { it.copy(view = v) }

    /**
     * The game being reviewed (or the whole match) in the .mat format read by eXtreme
     * Gammon and GNU Backgammon: file name and content.
     */
    fun exportMat(wholeMatch: Boolean): Pair<String, String>? {
        val s = _state.value
        val match = s.match ?: return null
        if (s.games.isEmpty()) return null
        return MatFiles.matchFile(
            match, s.games, only = if (wholeMatch) null else s.games.getOrNull(s.gameIndex) ?: return null,
            playerName = s.settings.playerName, humanFirst = s.settings.meFirstInFiles,
        )
    }

    /** Analyzes the game shown (or the whole match) again; the results replace the stored analysis. */
    fun reanalyze(r: ReanalyzeRequest) {
        val s = _state.value
        val match = s.match ?: return
        if (reanalysis?.isActive == true) return
        val targets = if (r.wholeMatch) s.games.indices.toList() else listOf(s.gameIndex)
        val re = Reanalysis(app.engine.of(r.engine), r.checker.code, r.cube.code)
        val total = targets.sumOf { i -> s.games[i].second.decisions.count { re.wanted(it, r.cpu) } }
        reanalysis = viewModelScope.launch {
            kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]?.invokeOnCompletion { app.work.remove("review") }
            var done = 0
            var games = 0
            _state.update { it.copy(progress = 0 to total, message = null) }
            try {
                for (i in targets) {
                    val (e, g) = _state.value.games[i]
                    val decisions = g.decisions.toMutableList()
                    for ((k, d) in g.decisions.withIndex()) {
                        if (!re.wanted(d, r.cpu)) continue
                        app.work.put(com.boldblot.backgammonplyground.engine.WorkItem("review", com.boldblot.backgammonplyground.engine.WorkKind.REANALYSIS, "Review: analyze again", total - done, total, stop = { com.boldblot.backgammonplyground.AppLog.i("Review: analyze again stopped from Data and help"); stopReanalysis() }))
                        decisions[k] = kotlinx.coroutines.withContext(com.boldblot.backgammonplyground.engine.EngineLabel("Review: game ${i + 1}, decision ${k + 1}", owned = true)) { app.engine.run(r.engine) { re.decision(d, match.length, match.jacoby) } }
                        done++
                        _state.update { it.copy(progress = done to total) }
                    }
                    val g2 = g.copy(decisions = decisions)
                    val e2 = app.repository.saveReanalyzedGame(e, g2, match.length)
                    games++
                    _state.update { st -> st.copy(games = st.games.toMutableList().also { it[i] = e2 to g2 }) }
                }
                // Done: the new analysis shows in the review itself, so no message.
                _state.update { it.copy(progress = null) }
            } catch (c: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(progress = null, message = "Stopped. $games of ${targets.size} games were analyzed again.") }
                throw c
            } catch (t: Throwable) {
                _state.update { it.copy(progress = null, message = "Analysis failed: ${t.message}") }
            }
        }
    }

    /**
     * Evaluates the decision on show again ([ReanalyzeRequest.engine] and depths), or with the Cube chip on, that turn's cube decision.
     * The result replaces the stored analysis; a cube decision that was never recorded (a no double left out of the list) has none to
     * replace, so it is only shown.
     */
    fun evaluate(r: ReanalyzeRequest) {
        val s = _state.value
        val match = s.match ?: return
        val (index, d) = s.decisions.getOrNull(s.position) ?: return
        if (reanalysis?.isActive == true) return
        val turnCube = s.turnCube.takeIf { s.cubeShown }
        val gameIndex = s.gameIndex
        val engine = app.engine.of(r.engine)
        val cubeDepth = r.cube.code
        val done = "Evaluated: ${r.engine.label} ${if (turnCube != null || d.kind != DecisionKind.CHECKER) "cube ${r.cube.label()}" else r.checker.label()}."
        reanalysis = viewModelScope.launch {
            _state.update { it.copy(progress = 0 to 1, message = null) }
            try {
                if (turnCube != null && turnCube.record == null) {
                    val ctx = CubeContext(match.length, d.score, d.crawford, match.jacoby, d.cube, d.player)
                    val e = app.engine.run(waiting = Waiting.ANALYSIS) { engine.cubeDecision(d.board, ctx, cubeDepth) }
                    _state.update { it.copy(progress = null, message = done, turnCube = TurnCube(null, e, e.cubeAvailable)) }
                } else {
                    val (shownEntity, shown) = _state.value.games[gameIndex]
                    val target = turnCube?.record?.let { shown.decisions.indexOf(it) } ?: index
                    val re = Reanalysis(engine, r.checker.code, cubeDepth)
                    val fresh = app.engine.run(waiting = Waiting.ANALYSIS) { re.decision(shown.decisions[target], match.length, match.jacoby) }.copy(pending = false)
                    // As saved now: the background analysis may have filled in other decisions of this game meanwhile.
                    val (entity, g) = app.repository.savedGame(match.id, shownEntity.number) ?: (shownEntity to shown)
                    val g2 = g.copy(decisions = g.decisions.toMutableList().also { it[target] = fresh })
                    val e2 = app.repository.saveReanalyzedGame(entity, g2, match.length)
                    _state.update { st ->
                        st.copy(
                            games = st.games.toMutableList().also { it[gameIndex] = e2 to g2 }, candidate = null, progress = null, message = done,
                            turnCube = if (turnCube != null) TurnCube(fresh, fresh.cubeEval, fresh.cubeEval?.cubeAvailable ?: false) else st.turnCube,
                        )
                    }
                }
            } catch (c: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(progress = null, message = "Stopped.") }
                throw c
            } catch (t: Throwable) {
                _state.update { it.copy(progress = null, message = "Evaluation failed: ${t.message}") }
            }
        }
    }

    /** The plays [moves] of the decision shown searched as [r] asks, the others kept, and saved with the game. */
    fun evaluateMoves(r: ReanalyzeRequest, moves: List<com.boldblot.backgammonplyground.core.Move>) {
        val s = _state.value
        val match = s.match ?: return
        val (index, d) = s.decisions.getOrNull(s.position) ?: return
        val ch = d.checker ?: return
        if (reanalysis?.isActive == true || moves.isEmpty()) return
        val gi = s.gameIndex
        reanalysis = viewModelScope.launch {
            _state.update { it.copy(progress = 0 to 1, message = null) }
            try {
                val ctx = CubeContext(match.length, d.score, d.crawford, match.jacoby, d.cube, d.player)
                val new = com.boldblot.backgammonplyground.ui.positions.evaluateMoves(app, r.engine, d.board, d.player, ctx, ch, moves, r.checker)
                if (new == null) {
                    _state.update { it.copy(progress = null, message = "Stopped.") }
                    return@launch
                }
                // The error of the play made, by the analysis as it is now (the best may have changed).
                val played = d.move?.let { m -> d.board.applyMove(d.player, m) }?.let { t -> new.candidates.firstOrNull { d.board.applyMove(d.player, it.move) == t } }
                val d2 = d.copy(checker = new, error = played?.let { (new.candidates.first().equity - it.equity).coerceAtLeast(0f) } ?: d.error)
                val (e, g) = _state.value.games[gi]
                val g2 = g.copy(decisions = g.decisions.toMutableList().also { it[index] = d2 })
                val e2 = app.repository.saveReanalyzedGame(e, g2, match.length)
                _state.update { st ->
                    st.copy(
                        games = st.games.toMutableList().also { it[gi] = e2 to g2 }, candidate = null, progress = null,
                        message = "Evaluated ${moves.size} moves: ${r.engine.label} ${r.checker.label()}.",
                    )
                }
            } catch (c: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(progress = null, message = "Stopped.") }
                throw c
            } catch (t: Throwable) {
                com.boldblot.backgammonplyground.AppLog.error("Review: evaluating several plays failed", t)
                _state.update { it.copy(progress = null, message = "Evaluation failed: ${t.message}") }
            }
        }
    }

    fun stopReanalysis() { reanalysis?.cancel() }

    /** Analyzes the decision shown again (with the Cube chip on, that turn's recorded cube decision) and keeps it with the game. */
    fun reanalyzeOne(r: ReanalyzeRequest) {
        val s = _state.value
        val match = s.match ?: return
        val (shown, checkerOrCube) = s.decisions.getOrNull(s.position) ?: return
        val gi = s.gameIndex
        if (reanalysis?.isActive == true) return
        val turn = s.turnCube?.record?.takeIf { s.cubeShown }?.let { rec -> s.games[gi].second.decisions.indexOfFirst { it === rec } }
        val idx = turn?.takeIf { it >= 0 } ?: shown
        val d = if (idx == shown) checkerOrCube else s.games[gi].second.decisions[idx]
        val re = Reanalysis(app.engine.of(r.engine), r.checker.code, r.cube.code)
        reanalysis = viewModelScope.launch {
            _state.update { it.copy(message = "Analyzing the decision…") }
            val t0 = System.currentTimeMillis()
            try {
                val d2 = kotlinx.coroutines.withContext(com.boldblot.backgammonplyground.engine.EngineLabel("Review: game ${gi + 1}, decision ${idx + 1}", owned = true)) {
                    app.engine.run(r.engine, com.boldblot.backgammonplyground.engine.Waiting.ANALYSIS) { re.decision(d, match.length, match.jacoby) }
                }
                com.boldblot.backgammonplyground.AppLog.i(
                    "Review: analyzed game ${gi + 1} decision ${idx + 1} (${d.kind}) again, ${r.engine} ${r.checker.label()} / ${r.cube.label(cube = true)}: " +
                        "error ${d.error} -> ${d2.error} in ${System.currentTimeMillis() - t0} ms",
                )
                val (e, g) = _state.value.games[gi]
                val g2 = g.copy(decisions = g.decisions.toMutableList().also { it[idx] = d2 })
                val e2 = app.repository.saveReanalyzedGame(e, g2, match.length)
                _state.update { st -> st.copy(games = st.games.toMutableList().also { it[gi] = e2 to g2 }, message = null, candidate = null, cubeShown = false, turnCube = null) }
            } catch (c: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(message = null) }
                throw c
            } catch (t: Throwable) {
                com.boldblot.backgammonplyground.AppLog.error("Review: analyzing one decision failed", t)
                _state.update { it.copy(message = "Analysis failed: ${t.message}") }
            }
        }
    }

    fun setStops(level: ReviewStopLevel, player: ReviewStopPlayer, type: ReviewStopType) {
        com.boldblot.backgammonplyground.AppLog.i("Review: Previous/Next stop at $level, $player, $type")
        viewModelScope.launch { app.settings.update { it.copy(reviewStopLevel = level, reviewStopPlayer = player, reviewStopType = type) } }
    }

    /** "Play out": the decision shown, stopped at the T-Roller gate in the background, analyzed with its games (kept with the game). */
    fun playOut() {
        val s = _state.value
        val match = s.match ?: return
        val (idx, d) = s.decisions.getOrNull(s.position) ?: return
        val gi = s.gameIndex
        if (reanalysis?.isActive == true) return
        val checker = s.settings.checkerDepth(true)
        val cube = s.settings.cubeDepth(true)
        reanalysis = viewModelScope.launch {
            _state.update { it.copy(message = "Playing out the games…") }
            val t0 = System.currentTimeMillis()
            val re = com.boldblot.backgammonplyground.core.Reanalysis(app.engine.of(s.settings.analysisEngine), checker.code, cube.code)
            val d2 = runCatching {
                kotlinx.coroutines.withContext(com.boldblot.backgammonplyground.engine.EngineLabel("Review: play out game ${gi + 1}, decision ${idx + 1}", owned = true)) {
                    app.engine.run(s.settings.analysisEngine, com.boldblot.backgammonplyground.engine.Waiting.ANALYSIS) { re.decision(d, match.length, match.jacoby) }
                }
            }.getOrElse { e ->
                if (e is kotlinx.coroutines.CancellationException) throw e
                com.boldblot.backgammonplyground.AppLog.error("Review: play out failed", e); _state.update { it.copy(message = "Analysis failed: ${e.message}") }; return@launch
            }
            com.boldblot.backgammonplyground.AppLog.i("Review: played out game ${gi + 1} decision ${idx + 1} (${checker.label()} / ${cube.label(cube = true)}) in ${System.currentTimeMillis() - t0} ms")
            val (e, g) = _state.value.games[gi]
            val g2 = g.copy(decisions = g.decisions.toMutableList().also { it[idx] = d2 })
            val e2 = app.repository.saveReanalyzedGame(e, g2, match.length)
            _state.update { st -> st.copy(games = st.games.toMutableList().also { it[gi] = e2 to g2 }, message = null) }
        }
    }

    /** A long press on play [i] of the decision shown: that play searched to the analysis's full depth, kept with the game. */
    fun deepenCandidate(i: Int) {
        val s = _state.value
        val match = s.match ?: return
        val (idx, d) = s.decisions.getOrNull(s.position) ?: return
        val gi = s.gameIndex
        val ch = d.checker ?: return
        val c = ch.candidates.getOrNull(i) ?: return
        val dice = d.dice ?: return
        if (c.plies == ch.candidates.first().plies) { _state.update { it.copy(message = "That play is already searched to full depth.") }; return }
        viewModelScope.launch {
            _state.update { it.copy(message = "Searching the play to full depth…") }
            val ctx = com.boldblot.backgammonplyground.core.CubeContext(match.length, d.score, d.crawford, match.jacoby, d.cube, d.player)
            val new = runCatching { com.boldblot.backgammonplyground.ui.positions.deepenMove(app, null, d.board, d.player, ctx, dice, ch, c.move, s.settings.cubeDepth(match.length > 0).code) }
                .getOrElse { e -> com.boldblot.backgammonplyground.AppLog.error("Review: deepening a play failed", e); _state.update { it.copy(message = "Analysis failed: ${e.message}") }; return@launch }
            // The error of the play made, by the analysis as it is now (the best may have changed).
            val played = d.move?.let { m -> d.board.applyMove(d.player, m) }?.let { t -> new.candidates.firstOrNull { d.board.applyMove(d.player, it.move) == t } }
            val d2 = d.copy(checker = new, error = played?.let { (new.candidates.first().equity - it.equity).coerceAtLeast(0f) } ?: d.error)
            val (e, g) = _state.value.games[gi]
            val g2 = g.copy(decisions = g.decisions.toMutableList().also { it[idx] = d2 })
            val e2 = app.repository.saveReanalyzedGame(e, g2, match.length)
            _state.update { st -> st.copy(games = st.games.toMutableList().also { it[gi] = e2 to g2 }, message = null) }
        }
    }

    /** Puts back the analysis the match came with from its .xg file, in every game analyzed again since. */
    fun restoreOriginal() {
        val s = _state.value
        val match = s.match ?: return
        if (reanalysis?.isActive == true) return
        viewModelScope.launch {
            val games = s.games.map { (e, g) ->
                if (app.repository.reanalyzedSinceImport(e, g)) app.repository.restoreOriginal(e, g, match.length) ?: (e to g) else e to g
            }
            _state.update { it.copy(games = games, candidate = null) }
        }
    }

    fun dismissMessage() = _state.update { it.copy(message = null) }

    /** A decision the analysis queue has finished: shown here too, so that nothing saved from this review puts the old one back. */
    fun queued(q: com.boldblot.backgammonplyground.data.QueuedDecision, d: DecisionRecord) = _state.update { st ->
        val gi = st.games.indexOfFirst { (e, _) -> e.matchId == q.game.matchId && e.number == q.game.number }
        val (e, g) = st.games.getOrNull(gi) ?: return@update st
        if (q.index !in g.decisions.indices) return@update st
        st.copy(games = st.games.toMutableList().also { it[gi] = e to g.copy(decisions = g.decisions.toMutableList().also { l -> l[q.index] = d }) })
    }

    /** Next decision of the human with an error or blunder, in a later game of the match after this game's last. */
    fun nextMistake() {
        val (game, pos) = _state.value.nextMistake ?: return
        _state.update { it.copy(gameIndex = game, position = pos, candidate = null, collapsed = false) }
    }

    /** The decision of the human with an error or blunder (or a marked one) before this one, in an earlier game after this game's first. */
    fun previousMistake() {
        val (game, pos) = _state.value.previousMistake ?: return
        _state.update { it.copy(gameIndex = game, position = pos, candidate = null, collapsed = false) }
    }
}

@Composable
fun ReviewScreen(
    vm: ReviewViewModel, onBack: () -> Unit,
    /** "Quiz this match" in the ⋮ menu: the game quiz's menu for the match. */
    onQuiz: ((Long) -> Unit)? = null,
) {
    val st by vm.state.collectAsState()
    // Left and Right step through the decisions (the arrows beside the counter).
    val ready = !st.loading && st.games.isNotEmpty()
    val keyHelp = listOfNotNull(
        "Page Down, Right" to "Next decision", "Page Up, Left" to "Previous decision",
        "Ctrl+Page Down" to "Next mistake", "Ctrl+Page Up" to "Previous mistake",
        "Home, End" to "First or last decision of the game", "Ctrl+Home, Ctrl+End" to "Start or end of the match",
        "Up, Down" to "Pick another play",
        if (st.transcript?.files?.isNotEmpty() == true) "Space" to "Play or pause the video" else "Space" to "The position before or after the move",
    )
    KeyHandler(enabled = ready && !vm.video.filesOpen, withCtrl = true, help = keyHelp) { e ->
        // XG's keys: Home and End for the game, with Ctrl the match; Page Down and Up step on and back, with Ctrl between errors.
        if (e.isCtrlPressed) when (e.key) {
            Key.MoveHome -> { vm.selectGame(0); true }
            Key.MoveEnd -> { vm.selectGame(st.games.lastIndex); vm.go(Int.MAX_VALUE); true }
            Key.PageDown -> { vm.nextMistake(); true }
            Key.PageUp -> { vm.previousMistake(); true }
            else -> false
        }
        else when (e.key) {
            Key.MoveHome -> { vm.go(0); true }
            Key.MoveEnd -> { vm.go(Int.MAX_VALUE); true }
            Key.PageDown -> { vm.next(); true }
            Key.PageUp -> { vm.previous(); true }
            Key.DirectionLeft -> if (st.position > 0 || st.gameIndex > 0) { vm.previous(); true } else false
            Key.DirectionRight -> if (st.position < st.decisions.size - 1 || st.gameIndex < st.games.size - 1) { vm.next(); true } else false
            // The plays in the analysis, the one picked shown on the board.
            Key.DirectionUp, Key.DirectionDown -> {
                val a = st.current?.checker?.takeIf { !st.cubeShown }
                val to = a?.let { stepCandidate(st.candidate, st.current?.reviewIndex, if (e.key == Key.DirectionUp) -1 else 1, it.candidates.size, REVIEW_ROWS) }
                if (to != null) vm.selectCandidate(to)
                a != null
            }
            // Play and pause, when the match has its video; else the position before or after the move.
            Key.Spacebar -> {
                val player = vm.video.player?.takeIf { st.transcript?.files?.isNotEmpty() == true }
                if (player != null) player.playPause() else if (st.current?.let { it.move != null || it.illegal != null } == true) vm.setView(st.view.withAfter(!st.view.after))
                true
            }
            else -> false
        }
    }
    Box(Modifier.fillMaxSize()) {
        when {
            st.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            st.games.isEmpty() -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No finished games in this match yet.")
                TextButton(onClick = onBack) { Text("Back") }
            }
            else -> ReviewContent(st, vm, onBack, onQuiz)
        }
    }
}

private fun title(m: MatchEntity?): String = when {
    m == null -> "Review"
    m.length == 0 -> "Unlimited session"
    else -> "${m.length}-point match"
}

@Composable
private fun ReviewContent(st: ReviewState, vm: ReviewViewModel, onBack: () -> Unit, onQuiz: ((Long) -> Unit)? = null) {
    val capture = rememberBoardCapture()
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    // The decision on the board, for File → Reopen last tabs.
    val tab = com.boldblot.backgammonplyground.ui.shell.LocalTab.current
    val here = st.games.getOrNull(st.gameIndex)?.first?.number?.let { n -> st.decisions.getOrNull(st.position)?.let { "review/${st.match?.id}?game=$n&decision=${it.index}" } }
    LaunchedEffect(here) { if (here != null && st.match != null && tab?.kind == com.boldblot.backgammonplyground.ui.shell.TabKind.MATCH) tab.place = here }
    // The summary's sub-tab is in front, and what it shows.
    var summaryShown by rememberSaveable { mutableStateOf(false) }
    var summaryMatch by rememberSaveable { mutableStateOf(false) }
    var summaryView by rememberSaveable { androidx.compose.runtime.mutableIntStateOf(SummaryViewKind.SUMMARY.ordinal) }
    var summaryWindow by remember { mutableStateOf(false) }
    var summaryRaise by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val marked = st.games.getOrNull(st.gameIndex)?.first?.number?.let { n -> st.decisions.getOrNull(st.position)?.let { n to it.index } }
    LaunchedEffect(st.gameIndex, st.current, st.transcript?.files) { vm.seekToSelection() }
    if (vm.video.follow == true) {
        vm.video.player?.state?.collectAsState()?.value?.let { playing -> LaunchedEffect(playing.file, playing.ms) { vm.followVideo() } }
    }
    // Learning tools: the practice takes the side panel (stepping to another decision closes it); the Temperature map has a window.
    val temp = rememberTempMap(vm.app)
    LaunchedEffect(st.gameIndex, st.position) { temp.close() }
    fun showSummary() {
        shell.reviveSubTab(com.boldblot.backgammonplyground.ui.shell.SubTabKind.SUMMARY)
        temp.front = false
        shell.showView()
        summaryShown = true
    }
    ReviewCommands(st, vm, capture) {
        com.boldblot.backgammonplyground.AppLog.i("Review summary opened: match=${st.match?.id}")
        showSummary()
    }
    // Asked for by the summary's own window, wherever that was opened.
    LaunchedEffect(shell.summaryOf, st.match?.id) {
        if (shell.summaryOf == null || shell.summaryOf != st.match?.id) return@LaunchedEffect
        shell.summaryOf = null
        showSummary()
    }
    // Another part asked for takes the summary's place.
    LaunchedEffect(shell.dockTab, temp.shown) { if (shell.dockTab != null || temp.shown) summaryShown = false }
    st.match?.takeIf { summaryWindow }?.let { m ->
        SavedSummaryDialog(
            vm.app, m.id, gameNumber = st.games.getOrNull(st.gameIndex)?.first?.number, startWithMatch = false,
            onDismiss = { summaryWindow = false }, raise = summaryRaise, onGo = vm::show, marked = marked,
            onBack = { summaryWindow = false; shell.summaryOf = m.id; shell.bringMainForward() },
        )
    }
    RegisterLearning(
        temp, st.settings.tempDepth, reviewRequest(st, TempMode.MAP), reviewRequest(st, TempMode.PRACTICE), reviewRequest(st, TempMode.HITS),
    )
    BoardAndPanel(
        panelRight = st.settings.railRight,
        board = { m ->
            com.boldblot.backgammonplyground.ui.shell.BoardMenu(review = true) { onRightClick -> ReviewBoard(st, m.then(capture.modifier), temp.board().takeIf { temp.shown }, onRightClick) }
        },
        under = {
            BottomBar(st, vm)
            val colors = boardColorsFor(st.settings)
            ErrorStrip(st, colors.human, colors.cpu, onGo = vm::go, rims = colors.humanRim to colors.cpuRim)
            if (shell.analysisUnder && !temp.shown) {
                DragLine(onDrag = { dy -> shell.analysisHeight = (shell.analysisHeight - dy).toInt().coerceIn(120, 600) }, onEnd = shell::dragged)
                Column(Modifier.fillMaxWidth().height(shell.analysisHeight.dp)) { st.current?.let { DecisionAnalysis(st, vm, it) } }
            }
        },
        underHeight = 96.dp + STRIP_HEIGHT + if (shell.analysisUnder) (shell.analysisHeight + 7).dp else 0.dp,
        video = vm.video.takeIf { st.transcript != null },
        views = listOf(
            com.boldblot.backgammonplyground.ui.shell.ViewTab(
                com.boldblot.backgammonplyground.ui.shell.SubTabKind.SUMMARY, summaryShown, onSelect = ::showSummary, onClose = { summaryShown = false },
                onWindow = { summaryShown = false; summaryWindow = true; summaryRaise++ },
            ) {
                PanelSummary(
                    st, vm, marked, summaryMatch, SummaryViewKind.entries.getOrElse(summaryView) { SummaryViewKind.SUMMARY },
                    onModeChange = { summaryMatch = it }, onViewChange = { summaryView = it.ordinal },
                    onGo = vm::show, modifier = Modifier.fillMaxSize(),
                )
            },
        ) + com.boldblot.backgammonplyground.ui.shell.practiceTab(temp, shell),
        onView = { summaryShown = false; temp.front = false },
    ) {
        if (temp.shown) {
            TempMapPanel(temp, st.settings, Modifier.fillMaxSize())
            return@BoardAndPanel
        }
        st.message?.let { msg ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(msg, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = vm::dismissMessage) { Text("OK") }
            }
        }
        GameAndFilter(st, vm)
        if (shell.analysisUnder) DecisionList(st, vm, Modifier.weight(1f))
        else {
            // The list of moves over the analysis of the decision on the board; the line between them can be dragged.
            var height by remember { androidx.compose.runtime.mutableIntStateOf(1) }
            Column(Modifier.weight(1f).fillMaxWidth().onSizeChanged { height = it.height.coerceAtLeast(1) }) {
                val density = androidx.compose.ui.platform.LocalDensity.current.density
                var share by remember(shell.listShare) { androidx.compose.runtime.mutableFloatStateOf(shell.listShare.toFloat()) }
                DecisionList(st, vm, Modifier.weight(share))
                DragLine(
                    onDrag = { dy -> share = (share + dy * density / height * 100).coerceIn(20f, 80f) },
                    onEnd = { shell.listShare = share.toInt(); shell.dragged() },
                )
                Column(Modifier.weight(100 - share).fillMaxWidth()) { st.current?.let { DecisionAnalysis(st, vm, it) } }
            }
        }
    }
}

/** The match's summary, on the game the review shows. */
@Composable
private fun PanelSummary(
    st: ReviewState, vm: ReviewViewModel, marked: Pair<Int, Int>?, showMatch: Boolean, view: SummaryViewKind,
    onModeChange: (Boolean) -> Unit, onViewChange: (SummaryViewKind) -> Unit, onGo: (Int, Int?) -> Unit, modifier: Modifier,
) {
    val id = st.match?.id ?: return
    val saved = rememberSavedSummary(vm.app, id, version = st.games)
    Box(modifier) {
        val match = saved?.match
        val analytics = saved?.analytics
        if (saved == null) CircularProgressIndicator(Modifier.align(Alignment.Center))
        else if (match == null || analytics == null || analytics.games.isEmpty()) Text("No finished games yet.", Modifier.align(Alignment.Center))
        else SavedSummarySheet(
            saved, match, analytics, st.settings, SummaryActions(copy = true),
            initialGameNumber = st.games.getOrNull(st.gameIndex)?.first?.number, startWithMatch = showMatch, view = view,
            onModeChange = onModeChange,
            onGameChange = { n -> st.games.indexOfFirst { it.first.number == n }.takeIf { it >= 0 && it != st.gameIndex }?.let(vm::selectGame) },
            onViewChange = onViewChange, onGo = onGo, marked = marked,
        )
    }
}

/** The plays the analysis lists, and Up and Down go through. */
private const val REVIEW_ROWS = 8

/** What the menus and the toolbar can do in a review. */
@Composable
private fun ReviewCommands(st: ReviewState, vm: ReviewViewModel, capture: BoardCapture, onSummary: () -> Unit) {
    var ask by remember { mutableStateOf(false) }
    val n = st.decisions.size
    val game = st.games.getOrNull(st.gameIndex)?.first?.number
    RegisterCommand(Cmd.ANALYZE_AGAIN, enabled = st.progress == null, label = "Re-analyze match…") { ask = true }
    var one by remember { mutableStateOf(false) }
    RegisterCommand(Cmd.ANALYZE_ONE, enabled = st.progress == null && st.current?.auto == false) { one = true }
    var stops by remember { mutableStateOf(false) }
    RegisterCommand(Cmd.REVIEW_STOPS) { stops = true }
    RegisterCommand(Cmd.SWAP_PLAYERS, checked = st.swapped) { vm.toggleSwap() }
    if (one) {
        ReanalyzeDialog(
            st.settings, gameNumber = null, onDismiss = { one = false }, match = (st.match?.length ?: 0) > 0,
            title = "Analyze this decision", only = st.current?.kind, onStart = { one = false; vm.reanalyzeOne(it) },
        )
    }
    // The queue: the decision shown, or every mistake Next mistake would stop at, at a level asked for.
    var queueing by remember { mutableStateOf<List<Pair<com.boldblot.backgammonplyground.data.GameKey, IndexedValue<DecisionRecord>>>>(emptyList()) }
    val shownNow = st.decisions.getOrNull(st.position)
    val keyNow = st.games.getOrNull(st.gameIndex)?.first?.let { com.boldblot.backgammonplyground.data.GameKey(it.matchId, it.number) }
    RegisterCommand(Cmd.QUEUE_ONE, enabled = shownNow != null && !shownNow.value.auto) { if (shownNow != null && keyNow != null) queueing = listOf(keyNow to shownNow) }
    RegisterCommand(Cmd.QUEUE_MISTAKES, enabled = st.previousMistake != null || st.nextMistake != null || shownNow?.let { st.severityOf(it.value).atLeast(Severity.ERROR) } == true) {
        queueing = st.mistakes.map { (e, d) -> com.boldblot.backgammonplyground.data.GameKey(e.matchId, e.number) to d }
    }
    if (queueing.isNotEmpty()) {
        val app = vm.app
        val asked = queueing
        ReanalyzeDialog(
            st.settings, gameNumber = null, onDismiss = { queueing = emptyList() }, match = (st.match?.length ?: 0) > 0,
            title = if (asked.size == 1) "Add to the analysis queue" else "Add ${asked.size} mistakes to the queue", confirm = "Add",
            showChecker = asked.any { it.second.value.kind == DecisionKind.CHECKER }, showCube = asked.any { it.second.value.kind != DecisionKind.CHECKER },
            note = "Analyzed one after another in the background. The new analysis replaces the old one, in the review and in your statistics.",
            onStart = { r ->
                queueing = emptyList()
                val name = st.match?.let { com.boldblot.backgammonplyground.ui.shell.matchTitle(it) }.orEmpty()
                app.queue.add(asked.map { (key, d) ->
                    com.boldblot.backgammonplyground.data.QueuedDecision(
                        key, d.index, r.engine, r.checker, r.cube, "$name, game ${key.number}", listOfNotNull(d.value.dice?.toString(), describePlayed(d.value)).joinToString(" "),
                        isCube = d.value.kind != DecisionKind.CHECKER,
                    )
                })
                com.boldblot.backgammonplyground.showMessage(if (asked.size == 1) "Added to the analysis queue." else "${asked.size} decisions added to the analysis queue.")
            },
        )
    }
    if (stops) ReviewStopsDialog(st.settings, onChange = vm::setStops, onDismiss = { stops = false })
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    RegisterCommand(Cmd.MET_TABLE) {
        val length = st.match?.length ?: 0
        val d = st.current
        val away = if (length > 0 && d != null) (length - d.score[Player.HUMAN]) to (length - d.score[Player.CPU]) else null
        shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(
            away, postCrawford = away != null && d != null && !d.crawford && minOf(away.first, away.second) == 1,
        )
    }
    // A match from an .xg file keeps the file's analysis: it can be put back once some game was analyzed again.
    val fromXg = st.games.any { (e, _) -> e.originalRecord != null }
    val restorable by androidx.compose.runtime.produceState(false, st.games) {
        value = fromXg && kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            st.games.any { (e, g) -> e.originalRecord != null && vm.app.repository.reanalyzedSinceImport(e, g) }
        }
    }
    RegisterCommand(Cmd.RESTORE_ORIGINAL, enabled = restorable && st.progress == null) { vm.restoreOriginal() }
    RegisterCommand(Cmd.STOP_ANALYSIS, enabled = st.progress != null) { vm.stopReanalysis() }
    RegisterCommand(Cmd.PREVIOUS, enabled = st.position > 0 || st.gameIndex > 0) { vm.previous() }
    RegisterCommand(Cmd.NEXT, enabled = st.position < n - 1 || st.gameIndex < st.games.size - 1) { vm.next() }
    RegisterCommand(Cmd.FIRST, enabled = st.position > 0) { vm.go(0) }
    RegisterCommand(Cmd.LAST, enabled = st.position < n - 1) { vm.go(Int.MAX_VALUE) }
    RegisterCommand(Cmd.PREVIOUS_MISTAKE, enabled = st.previousMistake != null) { vm.previousMistake() }
    RegisterCommand(Cmd.NEXT_MISTAKE, enabled = st.nextMistake != null) { vm.nextMistake() }
    RegisterCommand(Cmd.PREVIOUS_GAME, enabled = st.gameIndex > 0) { vm.selectGame(st.gameIndex - 1) }
    RegisterCommand(Cmd.FOLLOWING_GAME, enabled = st.gameIndex < st.games.lastIndex) { vm.selectGame(st.gameIndex + 1) }
    RegisterCommand(Cmd.SUMMARY) { onSummary() }
    fun saveMat(whole: Boolean) {
        val (name, text) = vm.exportMat(whole) ?: return
        com.boldblot.backgammonplyground.FileDialogs.save("Save .mat file", name)?.let { MatFiles.save(it, text) }
    }
    // A .mat file starts every game from the starting position.
    val fromPosition = st.games.any { it.second.start != null }
    RegisterCommand(Cmd.SAVE_MATCH, enabled = !fromPosition) { saveMat(true) }
    // A match from a file or a video can be gone through again, and given its video there.
    st.match?.takeIf { it.imported }?.let { m ->
        RegisterCommand(Cmd.ADD_VIDEO, label = if (st.transcript == null) "Add video to this match" else "Open in the Transcription view") { shell.transcribe(matchId = m.id) }
    }
    // A game after the Crawford game goes out with the whole match, so that XG and gnubg know that.
    RegisterCommand(Cmd.SAVE_GAME, enabled = !st.isPostCrawford && !fromPosition, label = "Save game $game as .mat…") { saveMat(false) }
    val d = st.current
    val m = st.match
    if (d != null && m != null) {
        ShareCommands(d, m.length, m.jacoby, PositionShare.title(d, m.length, com.boldblot.backgammonplyground.ui.components.LocalScoreAway.current), capture, m.cpuLevel)
    }
    st.progress?.let { (done, total) ->
        RegisterStatus("Analyzing… $done / $total decisions", if (total == 0) 0f else done / total.toFloat(), vm::stopReanalysis)
    }
    if (ask) {
        ReanalyzeDialog(
            st.settings, gameNumber = game,
            onDismiss = { ask = false },
            cpuDefault = st.settings.cpuAnalysis || st.games.any { (_, g) -> Reanalysis.unanalyzedCpu(g) },
            match = (st.match?.length ?: 0) > 0,
            counts = { r ->
                val games = if (r.wholeMatch) st.games.map { it.second } else listOfNotNull(st.games.getOrNull(st.gameIndex)?.second)
                val decisions = games.flatMap { it.decisions }.filter { !it.auto && (r.cpu || it.player == Player.HUMAN) }
                val checker = decisions.count { it.kind == DecisionKind.CHECKER }
                com.boldblot.backgammonplyground.ui.components.LevelCounts(checker, decisions.size - checker, if (r.wholeMatch) "this match" else "this game")
            },
            onStart = { ask = false; vm.reanalyze(it) },
        )
    }
}

/** What Previous and Next stop at (and, with Marked on, the marked decisions). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewStopsDialog(s: Settings, onChange: (ReviewStopLevel, ReviewStopPlayer, ReviewStopType) -> Unit, onDismiss: () -> Unit) {
    @Composable
    fun <T> Choice(title: String, all: List<T>, selected: T, label: (T) -> String, pick: (T) -> Unit) {
        Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
            for (v in all) FilterChip(selected = v == selected, onClick = { pick(v) }, label = { Text(label(v)) })
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Previous/Next stop at") },
        text = {
            Column {
                Choice("Decisions that are at least", ReviewStopLevel.entries, s.reviewStopLevel, { it.label }) { onChange(it, s.reviewStopPlayer, s.reviewStopType) }
                Choice("Made by", ReviewStopPlayer.entries, s.reviewStopPlayer, { it.label }) { onChange(s.reviewStopLevel, it, s.reviewStopType) }
                Choice("Of the kind", ReviewStopType.entries, s.reviewStopType, { it.label }) { onChange(s.reviewStopLevel, s.reviewStopPlayer, it) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } },
    )
}

/** One row: the game, with arrows to the ones beside it, and what the list shows. */
@Composable
private fun GameAndFilter(st: ReviewState, vm: ReviewViewModel) {
    fun label(e: GameEntity) = "Game ${e.number} (${e.scoreBeforeHuman}-${e.scoreBeforeCpu})"
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (st.games.size > 1) {
            com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.AutoMirrored.Filled.NavigateBefore, "Previous game", enabled = st.gameIndex > 0, iconOnly = true) { vm.selectGame(st.gameIndex - 1) }
            PickOne(st.games.getOrNull(st.gameIndex)?.first?.let(::label) ?: "Game") { close ->
                st.games.forEachIndexed { i, (e, _) ->
                    DropdownMenuItem(text = { Text(label(e), fontWeight = if (i == st.gameIndex) FontWeight.SemiBold else FontWeight.Normal) }, onClick = { close(); vm.selectGame(i) })
                }
            }
            com.boldblot.backgammonplyground.ui.components.ToolButton(Icons.AutoMirrored.Filled.NavigateNext, "Next game", enabled = st.gameIndex < st.games.lastIndex, iconOnly = true) { vm.selectGame(st.gameIndex + 1) }
        }
        Spacer(Modifier.weight(1f))
        fun name(f: ReviewFilter) = if (st.watched != null && f == ReviewFilter.MISTAKES) "Mistakes" else if (f == ReviewFilter.ALL) "All moves" else f.label
        val shown = listOfNotNull(st.filter?.let(::name), "Marked".takeIf { st.hasMarks && st.marked }).joinToString(" + ")
        PickOne("Show: $shown") { close ->
            ReviewFilter.entries.filter { st.watched == null || it != ReviewFilter.MINE }.forEach { f ->
                DropdownMenuItem(text = { Text(name(f), fontWeight = if (st.filter == f) FontWeight.SemiBold else FontWeight.Normal) }, onClick = { close(); vm.setFilter(f) })
            }
            if (st.hasMarks) DropdownMenuItem(
                text = { Text(if (st.marked) "Marked ones too: on" else "Marked ones too") }, onClick = { close(); vm.toggleMarked() },
                leadingIcon = { Icon(com.boldblot.backgammonplyground.ui.components.BlotIcon, null, Modifier.size(16.dp)) },
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Colour the whole row of a mistake") },
                trailingIcon = if (st.settings.severityRows) ({ Icon(Icons.Default.Check, "on", Modifier.size(16.dp)) }) else null,
                onClick = { close(); vm.app.appScope.launch { vm.app.settings.update { it.copy(severityRows = !it.severityRows) } } },
            )
        }
    }
}

/** A choice shown as its value with a small arrow; [rows] get what closes the menu. */
@Composable
private fun PickOne(value: String, rows: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }, contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 8.dp, end = 2.dp)) {
            Text(value, maxLines = 1)
            Icon(Icons.Default.ArrowDropDown, null, Modifier.size(20.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) { rows { open = false } }
    }
}

/** Arrows for the current decision: the chosen candidate, or played (severity colour) + best (green). */
private fun arrowsOf(st: ReviewState): List<MoveArrow> = st.current?.let { decisionArrows(it, st.candidate, st.factor) } ?: emptyList()

/** Arrows for [d]: candidate [selected], or (null) the played move in its severity colour plus the best in green. */
internal fun decisionArrows(d: DecisionRecord, selected: Int?, factor: Float): List<MoveArrow> {
    // An illegal play's arrows are its steps as written.
    val illegal = d.illegal?.steps?.map { MoveArrow(d.player, it.from, it.to, ArrowColors.neutral, emptyList()) }.orEmpty()
    val a = d.checker ?: return d.move?.let { arrowsFor(d.player, it, ArrowColors.neutral) } ?: illegal
    if (a.candidates.isEmpty()) return illegal
    if (selected != null) {
        val c = a.candidates.getOrNull(selected) ?: return emptyList()
        val sev = XgRules.severity((a.bestEquity - c.equity) * factor)
        return arrowsFor(d.player, c.move, ArrowColors.forSeverity(sev))
    }
    // Tried again: the first try is the play shown (what PR counts).
    val best = a.candidates.first()
    val index = d.reviewIndex
    val played = d.reviewMove ?: index?.let { a.candidates.getOrNull(it)?.move }
    val bestArrows = arrowsFor(d.player, best.move, ArrowColors.best)
    if (played == null || index == 0) return bestArrows + illegal
    return bestArrows + arrowsFor(d.player, played, ArrowColors.forSeverity(XgRules.severity((d.scoredError ?: 0f) * factor)))
}

@Composable
private fun reviewStrips(st: ReviewState): Pair<com.boldblot.backgammonplyground.ui.board.PlayerStripInfo, com.boldblot.backgammonplyground.ui.board.PlayerStripInfo> {
    val sw = st.swapped
    val m = st.match
    val d = st.current
    val length = m?.length ?: 0
    val crawford = d?.crawford ?: st.game?.crawford ?: false
    val score = d?.score ?: listOf(0, 0)
    val baseColors = boardColorsFor(st.settings)
    val watched = m?.let { Opponent.watchedNames(it.cpuLevel) }
    val rawBottomName = watched?.first ?: st.settings.playerName.ifBlank { "Player" }
    val rawTopName = watched?.second ?: m?.let { Opponent.displayName(it.cpuLevel).ifBlank { "Computer" } } ?: "Computer"
    val bottomIdx = if (sw) Player.CPU else Player.HUMAN
    val topIdx = if (sw) Player.HUMAN else Player.CPU
    val humanPr = remember(m?.humanPerformance) {
        m?.humanPerformance?.let { runCatching { com.boldblot.backgammonplyground.data.AppJson.decodeFromString<com.boldblot.backgammonplyground.core.PerformanceTotals>(it).pr }.getOrNull() }
    }
    val detail = if (watched != null) "imported" else m?.let {
        if (it.imported) "imported" else humanPr?.let { pr -> "PR ${"%.1f".format(java.util.Locale.US, pr)}" } ?: ""
    }.orEmpty()
    val oppDetail = if (watched != null) "imported" else m?.let { if (it.imported) "imported" else Opponent.displayName(it.cpuLevel) }.orEmpty()
    val top = com.boldblot.backgammonplyground.ui.board.playerStripInfo(
        name = if (sw) rawBottomName else rawTopName,
        score = score.getOrElse(topIdx) { 0 },
        oppScore = score.getOrElse(bottomIdx) { 0 },
        matchLength = length,
        scoreAway = st.settings.scoreAway,
        crawford = crawford,
        checker = if (sw) baseColors.human else baseColors.cpu,
        rim = if (sw) baseColors.humanRim else baseColors.cpuRim,
        onRoll = d?.player == topIdx,
        detail = if (sw) detail else oppDetail,
    )
    val bottom = com.boldblot.backgammonplyground.ui.board.playerStripInfo(
        name = if (sw) rawTopName else rawBottomName,
        score = score.getOrElse(bottomIdx) { 0 },
        oppScore = score.getOrElse(topIdx) { 0 },
        matchLength = length,
        scoreAway = st.settings.scoreAway,
        crawford = crawford,
        checker = if (sw) baseColors.cpu else baseColors.human,
        rim = if (sw) baseColors.cpuRim else baseColors.humanRim,
        onRoll = d?.player == bottomIdx,
        detail = if (sw) oppDetail else detail,
    )
    return top to bottom
}

@Composable
private fun ReviewBoard(st: ReviewState, modifier: Modifier, study: StudyBoard? = null, onRightClick: (() -> Unit)? = null) {
    // Swap players: the two sides of the board exchanged (each keeps its colour, name and score), for a match recorded from the opponent's seat.
    val sw = st.swapped
    fun Board.sw() = if (sw) swapped() else this
    fun CubeState.sw() = if (sw && owner >= 0) copy(owner = Player.other(owner)) else this
    fun DiceView.sw() = if (sw) copy(owner = Player.other(owner)) else this
    val colors = boardColorsFor(st.settings).let { if (sw) it.swapped() else it }
    val names = matchNames(st.match?.cpuLevel, st.game?.importedPlayer ?: LocalPlayerName.current).let { if (sw) it.second to it.first else it }
    val d = st.current
    val (board, after) = d?.let { reviewBoard(it, st.view, st.candidate) } ?: ((st.game?.board ?: Board.INITIAL) to false)
    val dice = d?.dice?.takeIf { !after }?.let { DiceView(d.player, it.highFirst) }
    val score = d?.score?.let { if (sw) it.reversed() else it }
    if (study != null) {
        // The Temperature map's position, or a roll's play: nothing to look at in the analysis.
        val b = study.board.sw()
        BoardWithNames(names, st.match?.length ?: 0, score, colors, null) {
            BoardView(
                board = b, modifier = modifier, colors = colors, mirrored = st.settings.mirrorBoard,
                dice = listOfNotNull(study.dice?.sw()), cube = study.cube.sw(), crawford = study.crawford, crawfordSign = st.settings.crawfordSign,
                dmp = study.dmp, pips = listOf(b.pipCount(Player.HUMAN), b.pipCount(Player.CPU)), onRightClick = onRightClick,
            )
        }
        return
    }
    val shown = board.sw()
    val mark = d?.takeIf { !after }?.let { TurnMark.of(it) }?.let { if (sw) it.copy(player = Player.other(it.player)) else it }
    BoardWithNames(names, st.match?.length ?: 0, score, colors, mark, pips = if (st.settings.showPips) listOf(shown.pipCount(Player.HUMAN), shown.pipCount(Player.CPU)) else null) {
        BoardView(
            board = shown, modifier = modifier,
            colors = colors,
            mirrored = st.settings.mirrorBoard,
            dice = listOfNotNull(dice?.sw()),
            cube = (d?.let { decisionCube(it).first } ?: CubeState()).sw(),
            cubeOffered = d?.let { decisionCube(it).second } ?: false,
            crawford = d?.crawford ?: st.game?.crawford ?: false,
            crawfordSign = st.settings.crawfordSign,
            dmp = d != null && com.boldblot.backgammonplyground.core.Scoring.isDmp(st.match?.length ?: 0, d.score, d.crawford),
            pips = listOf(shown.pipCount(Player.HUMAN), shown.pipCount(Player.CPU)),
            arrows = if (st.view.arrows) arrowsOf(st).map { if (sw) it.copy(player = Player.other(it.player)) else it } else emptyList(), arrowsAfter = after,
            onRightClick = onRightClick,
        )
    }
}

/**
 * Deep dive of the decision shown (card #22), as from a saved position: the play or cube action made first, then the best.
 * Null when there is no decision, no position to dive into, or nothing to follow.
 */
@Composable
private fun reviewDive(st: ReviewState, vm: ReviewViewModel): (() -> Unit)? {
    val d = st.current ?: return null
    val study = remember(d, st.match) { st.match?.let { m -> StudyPosition.of(d, m.length, m.jacoby) } } ?: return null
    val a = com.boldblot.backgammonplyground.core.PositionAnalysis(checker = d.checker, cube = d.cubeEval)
    val request = com.boldblot.backgammonplyground.ui.deepdive.DeepDiveRequest.preset(study, a, com.boldblot.backgammonplyground.core.MyAnswer.played(d), null) ?: return null
    return { vm.app.pendingDeepDive.value = request }
}

/** Save to My positions, for the decision shown. */
@Composable
private fun SaveCommand(st: ReviewState, vm: ReviewViewModel) {
    val d = st.current ?: return
    var saving by remember { mutableStateOf(false) }
    val study = remember(d, st.match) { st.match?.let { m -> StudyPosition.of(d, m.length, m.jacoby) } }
    if (saving && study != null) {
        val labels = com.boldblot.backgammonplyground.core.Labels.of(d, st.match?.length ?: 0, opponent = (d.player != Player.HUMAN).takeIf { st.watched == null }).mapTo(HashSet()) { it.name }
        // A marked position keeps the mark as a label.
        if (st.currentMarked) labels += com.boldblot.backgammonplyground.core.AutoLabel.MARKED.name
        SaveToPositionsDialog(vm.app, study, "Game review", labels, com.boldblot.backgammonplyground.core.MyAnswer.played(d)) { saving = false }
    }
    RegisterCommand(Cmd.SAVE_POSITION, enabled = study != null) { saving = true }
    val dive = reviewDive(st, vm)
    RegisterCommand(Cmd.DEEP_DIVE, enabled = dive != null) { dive?.invoke() }
}

/**
 * Under the board: the played and best moves, the decision stepper and the view chips. The played/best bar keeps its room
 * on cube decisions, so the board keeps its size.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BottomBar(st: ReviewState, vm: ReviewViewModel) {
    SaveCommand(st, vm)
    val d = st.current
    val a = d?.checker
    if (st.settings.showPlayedBest) {
        if (d != null && a != null && a.candidates.isNotEmpty()) {
            // Tried again: the first try (what PR counts) is the play shown.
            val played = d.reviewMove
            val best = a.candidates.first()
            PlayedBestBar(
                playedText = played?.let { MoveNotation.format(d.board, d.player, it) } ?: if (d.illegal != null) describePlayed(d) else "?",
                playedError = d.scoredError, playedSeverity = st.severityOf(d),
                bestText = MoveNotation.format(d.board, d.player, best.move), bestEquity = best.equity,
                modifier = Modifier.padding(top = 4.dp),
                // An illegal play is not among the listed ones: tapping it goes back to the play made.
                onPlayed = { if (d.illegal != null) vm.selectCandidate(null) else d.reviewIndex?.let { vm.selectCandidate(it) } },
                onBest = { vm.selectCandidate(0) },
            )
        } else if (d != null) {
            PlayedBestBar(
                playedText = describePlayed(d),
                playedError = d.scoredError, playedSeverity = st.severityOf(d),
                bestText = d.cubeEval?.let { bestCubeLabel(it, d.kind, d.beavers) } ?: "[n/a]", bestEquity = null,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
    val n = st.decisions.size
    FlowRow(
        Modifier.fillMaxWidth(), itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ChipGapH, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(ChipGapV),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val step: @Composable (androidx.compose.ui.graphics.vector.ImageVector, String, String?, Boolean, Color?, () -> Unit) -> Unit = { icon, name, keys, on, tint, go ->
                com.boldblot.backgammonplyground.ui.components.ToolButton(icon, name, enabled = on, iconOnly = true, keys = keys, tint = tint, onClick = go)
            }
            step(Icons.Default.FirstPage, "First decision of the game", "Home", st.position > 0, null) { vm.go(0) }
            // At either end of a game the arrows go on into the previous or next game.
            step(Icons.AutoMirrored.Filled.NavigateBefore, "Previous decision", "Page Up", st.position > 0 || st.gameIndex > 0, null, vm::previous)
            Text(if (n == 0) "0 of 0" else "${st.position + 1} of $n", Modifier.widthIn(min = 64.dp), style = MaterialTheme.typography.titleSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            step(Icons.AutoMirrored.Filled.NavigateNext, "Next decision", "Page Down", st.position < n - 1 || st.gameIndex < st.games.size - 1, null, vm::next)
            step(Icons.Default.LastPage, "Last decision of the game", "End", st.position < n - 1, null) { vm.go(Int.MAX_VALUE) }
            Spacer(Modifier.width(10.dp))
            // In red: from mistake to mistake (and marked positions), of the player chosen.
            val red = severityColor(Severity.BLUNDER)
            step(Icons.Default.SkipPrevious, "Previous mistake", "Ctrl+Page Up", st.previousMistake != null, red, vm::previousMistake)
            step(Icons.Default.SkipNext, "Next mistake", "Ctrl+Page Down", st.nextMistake != null, red, vm::nextMistake)
            if (st.watched == null) PickOne(st.settings.reviewStopPlayer.label) { close ->
                ReviewStopPlayer.entries.forEach { w ->
                    DropdownMenuItem(text = { Text("Mistakes of: ${w.label}") }, onClick = { close(); vm.setStops(st.settings.reviewStopLevel, w, st.settings.reviewStopType) })
                }
            }
        }
        if (d != null) ReviewViewChips(st.view, d.move != null || d.illegal != null, vm::setView, null)
    }
}

/** The columns the list of decisions has beside the play and its error. */
private data class MoveColumns(val marks: Boolean, val luck: Boolean, val folders: Boolean)

/** Every row of the list of decisions is as tall, with or without an error or a luck marker. */
private val ROW_HEIGHT = 28.dp

/**
 * All decisions of the game in one scrolling list (Galaxy style). The selected decision opens in place
 * with its analysis, so list and analysis share the whole height (no tabs, no second small window).
 */
@Composable
private fun DecisionList(st: ReviewState, vm: ReviewViewModel, modifier: Modifier) {
    val colors = boardColorsFor(st.settings)
    val turns = remember(st.game) { turnNumbers(st.game?.decisions.orEmpty()) }
    val luck = remember(st.game) { st.game?.luckOf().orEmpty() }
    val listState = rememberLazyListState()
    // The list moves only for a decision that isn't whole on show, so that a row clicked stays under the pointer.
    LaunchedEffect(st.position, st.gameIndex, st.filter) {
        if (st.decisions.isEmpty()) return@LaunchedEffect
        val info = listState.layoutInfo
        val row = info.visibleItemsInfo.firstOrNull { it.index == st.position }
        if (row == null || row.offset < info.viewportStartOffset || row.offset + row.size > info.viewportEndOffset) {
            // Going down, the decision comes in at the bottom with one after it; else with one before it at the top.
            val down = row != null && row.offset > info.viewportStartOffset || row == null && info.visibleItemsInfo.lastOrNull()?.let { it.index < st.position && st.position - it.index < 3 } == true
            val fit = info.visibleItemsInfo.size - 2
            listState.animateScrollToItem((st.position - if (down && fit > 1) fit - 1 else 1).coerceAtLeast(0))
        }
    }
    val length = st.match?.length ?: 0
    val jacoby = st.match?.jacoby ?: false
    /** The decisions of the game that are in My positions, by index. */
    val saved = remember(st.decisions, st.library, st.match) {
        st.decisions.filter { (_, d) ->
            d.player == Player.HUMAN && st.match != null && st.severityOf(d).atLeast(Severity.ERROR) &&
                com.boldblot.backgammonplyground.core.StudyPosition.of(d, length, jacoby)?.let { (it.xgid to it.doubled) in st.library } == true
        }.mapTo(HashSet()) { it.index }
    }
    val columns = remember(st.decisions, saved, luck, st.goingIn, st.gameIndex, st.settings.goodLuck, st.settings.badLuck, st.hasMarks) {
        MoveColumns(
            marks = st.hasMarks && st.decisions.any { it.index in st.game?.marked.orEmpty() },
            luck = !(st.settings.goodLuck == com.boldblot.backgammonplyground.data.GoodLuck.NONE && st.settings.badLuck == com.boldblot.backgammonplyground.data.BadLuck.NONE) &&
                st.decisions.any { com.boldblot.backgammonplyground.ui.components.luckSign(luck.getOrNull(it.index), turned = false) != null },
            folders = saved.isNotEmpty() || st.decisions.any { (st.gameIndex to it.index) in st.goingIn },
        )
    }
    // The right button selects the row and offers what the review can do with that decision.
    var menu by remember { mutableStateOf(false) }
    val commands = com.boldblot.backgammonplyground.ui.shell.LocalCommands.current
    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, atPointer = true) {
        com.boldblot.backgammonplyground.ui.shell.CommandMenuItems(commands, com.boldblot.backgammonplyground.ui.shell.DECISION_MENU) { menu = false }
    }
    LazyColumn(
        modifier.fillMaxWidth().padding(vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(6.dp)),
        state = listState,
    ) {
        if (st.decisions.isEmpty()) {
            item {
                Text(
                    when {
                        st.onlyMarked -> "No marked positions in this game."
                        st.filter == ReviewFilter.MISTAKES -> "No errors or blunders in this game. Well played!"
                        else -> "No decisions."
                    },
                    Modifier.padding(10.dp),
                )
            }
        }
        itemsIndexed(st.decisions) { pos, (index, d) ->
            // The turn's number, once: at its first row.
            val turn = turns.getOrNull(index)
            val begins = turn != null && turn != st.decisions.getOrNull(pos - 1)?.index?.let(turns::getOrNull)
            val sev = st.severityOf(d)
            val selected = pos == st.position
            // Whole rows coloured (Preferences → Display): the row chosen keeps its colour and gets an outline.
            val tinted = st.settings.severityRows && sev != Severity.NONE
            Column(Modifier.background(if (tinted) severityFill(sev).copy(alpha = if (isDarkTheme()) 0.28f else 0.42f) else Color.Transparent)) {
                Row(
                    Modifier.fillMaxWidth()
                        .then(
                            if (!selected) Modifier
                            else if (tinted) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                            else Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.21f)),
                        )
                        .clickable { vm.tapDecision(pos) }
                        .rowPointer(onPress = { _, _ -> }, onMenu = { if (pos != st.position) vm.go(pos); menu = true })
                        .height(ROW_HEIGHT).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (begins) "$turn" else "", Modifier.width(24.dp).padding(end = 6.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    )
                    CheckerIcon(if (d.player == Player.HUMAN) colors.human else colors.cpu, rim = if (d.player == Player.HUMAN) colors.humanRim else colors.cpuRim)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        d.dice?.toString() ?: "",
                        Modifier.width(26.dp), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        describePlayed(d),
                        Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                    // Each in a column of its own, there while any row of the game has something in it.
                    if (columns.marks) Box(Modifier.width(22.dp), contentAlignment = Alignment.Center) {
                        if (index in st.game?.marked.orEmpty()) Icon(com.boldblot.backgammonplyground.ui.components.BlotIcon, "Marked", Modifier.size(16.dp))
                    }
                    // The roll's luck: horseshoes for lucky, 💩 for unlucky (either player's roll).
                    if (columns.luck) Box(Modifier.width(38.dp), contentAlignment = Alignment.Center) {
                        com.boldblot.backgammonplyground.ui.components.LuckMarker(luck.getOrNull(index), st.settings, opponent = st.watched == null && d.player != Player.HUMAN)
                    }
                    // In My positions (filled folder), or going there at the end of the match with Top X (outlined).
                    if (columns.folders) Box(Modifier.width(22.dp), contentAlignment = Alignment.Center) {
                        val inLibrary = index in saved
                        if (inLibrary || (st.gameIndex to index) in st.goingIn) Icon(
                            if (inLibrary) Icons.Default.Folder else Icons.Outlined.Folder,
                            if (inLibrary) "In My positions" else "Goes to My positions at the end of the match",
                            Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    val scored = d.scoredError
                    Box(Modifier.width(if (LocalErrorUnit.current == com.boldblot.backgammonplyground.data.ErrorUnit.EQ) 76.dp else 84.dp), contentAlignment = Alignment.CenterEnd) {
                        if (scored != null && sev != Severity.NONE) ErrorPill(errText(-scored), sev, style = MaterialTheme.typography.bodySmall, mono = true, bold = selected)
                    }
                }
            }
        }
        item { GameSummary(st, Modifier.padding(6.dp)) }
    }
}

/**
 * The selected decision's analysis, shown in the side panel under [DecisionList]: the Checker / Cube / Evaluate row stays
 * put, and what is under it scrolls.
 */
@Composable
private fun ColumnScope.DecisionAnalysis(st: ReviewState, vm: ReviewViewModel, d: DecisionRecord) {
    val colors = boardColorsFor(st.settings)
    // Plays picked together for Evaluate; Esc drops them.
    val picked = remember(st.gameIndex, st.position) { com.boldblot.backgammonplyground.ui.components.PickedPlays() }
    val several = d.checker?.takeIf { d.kind == DecisionKind.CHECKER && !st.cubeShown }?.let { picked.moves(it) }.orEmpty().takeIf { it.size >= 2 }
    com.boldblot.backgammonplyground.BackHandler(enabled = picked.rows.selected.isNotEmpty()) {
        picked.clear()
        vm.selectCandidate(null)
    }
    // A checker play's Cube chip shows the cube decision of the same turn (no doubles are often left out of the list).
    FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
        if (d.kind == DecisionKind.CHECKER) {
            FilterChip(selected = !st.cubeShown, onClick = { if (st.cubeShown) vm.toggleCube() }, label = { Text("Checker") })
            FilterChip(selected = st.cubeShown, onClick = { if (!st.cubeShown) vm.toggleCube() }, label = { Text("Cube") })
        }
        var evaluating by remember { mutableStateOf(false) }
        AssistChip(
            onClick = { evaluating = true }, enabled = !d.auto && st.progress == null,
            label = { Text(several?.let { "Evaluate ${it.size} moves" } ?: "Evaluate") },
            leadingIcon = { Icon(Icons.Default.Calculate, null, Modifier.size(18.dp)) },
        )
        val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
        com.boldblot.backgammonplyground.ui.components.ToolButton(
            if (shell.analysisUnder) Icons.Default.VerticalSplit else Icons.Default.HorizontalSplit,
            if (shell.analysisUnder) "Analysis back in the side panel" else "Analysis under the board", iconOnly = true, onClick = shell::toggleAnalysisUnder,
        )
        if (evaluating) {
            val cube = st.cubeShown || d.kind != DecisionKind.CHECKER
            ReanalyzeDialog(
                st.settings, gameNumber = null, onDismiss = { evaluating = false },
                title = if (cube) "Evaluate this cube decision" else several?.let { "Evaluate ${it.size} moves" } ?: "Evaluate this move", confirm = "Evaluate",
                note = if (st.cubeShown && st.turnCube?.record == null) "This cube decision wasn't recorded, so the result is only shown."
                else if (several != null) "Only the picked moves are searched; the others keep their values. Saved with the game."
                else "The new evaluation replaces the old one, in the review and in your statistics.",
                match = (st.match?.length ?: 0) > 0,
                showChecker = !cube, showCube = cube,
                onStart = { evaluating = false; several?.let { m -> vm.evaluateMoves(it, m) } ?: vm.evaluate(it) },
            )
        }
    }
    Column(Modifier.weight(1f).fillMaxWidth().desktopVerticalScroll().padding(end = 10.dp)) {
        val notes = buildList {
            if (d.hinted) add("hint used, not counted")
            if (d.auto) add("played by autofinish, not counted")
            if (d.illegal != null) add("illegal play, as the match file has it: not counted")
            val quick = d.player == Player.CPU && (d.checker?.plies ?: d.cubeEval?.plies) == com.boldblot.backgammonplyground.core.MatchController.LIGHT_PLIES
            if (quick && !d.counted) add("quick 1-ply analysis, not in the computer's PR (its analysis is off)")
            else if (d.error != null && !d.counted && !d.hinted) add("obvious decision, not counted in PR")
            if (d.kind == DecisionKind.CHECKER && d.checker?.legalMoves == 1) add("forced move")
            d.firstTry?.let { t ->
                val last = describeAction(d.kind, d.board, d.player, d.move)
                val tries = if (t.retries == 1) "tried again" else "tried ${t.retries} more times"
                add("first try shown and counted in PR; $tries, played at last: $last (final)")
            }
        }
        if (notes.isNotEmpty()) {
            Text(notes.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        val tc = st.turnCube
        if (st.cubeShown && tc != null) {
            val played = tc.record?.let { describeAction(it.kind, it.board, it.player, null) }
            when {
                tc.busy -> Text("Analyzing the cube decision…", style = MaterialTheme.typography.bodyMedium)
                tc.eval == null -> Text("The cube decision could not be analyzed.")
                !tc.eval.cubeAvailable -> Text("No cube decision: the cube wasn't available to ${st.watched?.let { w -> if (d.player == Player.HUMAN) w.first else w.second } ?: if (d.player == Player.HUMAN) "you" else matchNames(st.match?.cpuLevel, st.game?.importedPlayer ?: LocalPlayerName.current).second}.")
                else -> {
                    val sev = tc.record?.scoredError?.let { st.severityOf(tc.record) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Before this roll: " + (played ?: "rolled (not recorded)"),
                            style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f),
                        )
                        val e = tc.record?.scoredError
                        if (e != null && sev != null && sev != Severity.NONE) ErrorPill(errText(-e), sev, style = MaterialTheme.typography.bodySmall, mono = true)
                    }
                    CubeTable(tc.eval, tc.record?.kind, st.factor, d.beavers || tc.record?.beavers == true, colors = colors, rollerHuman = d.player == Player.HUMAN,
                        situation = st.match?.let { m -> CubeSituation(d.board, com.boldblot.backgammonplyground.core.CubeContext(m.length, d.score, d.crawford, m.jacoby, d.cube, d.player), st.watched) })
                }
            }
            return@Column
        }
        when {
            d.checker != null && d.checker.candidates.isNotEmpty() -> CandidateList(
                board = d.board, player = d.player, analysis = d.checker, factor = st.factor,
                highlightIndex = d.reviewIndex, maxRows = REVIEW_ROWS, selectedIndex = st.candidate, detailed = true,
                triedIndices = d.triedIndices, finalIndex = d.checker.playedIndex.takeIf { d.firstTry != null },
                moverColor = if (d.player == Player.HUMAN) colors.human else colors.cpu,
                moverRim = if (d.player == Player.HUMAN) colors.humanRim else colors.cpuRim,
                opponentRim = if (d.player == Player.HUMAN) colors.cpuRim else colors.humanRim,
                opponentColor = if (d.player == Player.HUMAN) colors.cpu else colors.human,
                onSelect = { i, _ -> picked.click(d.checker, i, st.candidate); vm.selectCandidate(if (st.candidate == i) null else i) },
                marked = picked.indices(d.checker),
                // The board shows the row clicked last.
                onMultiSelect = { i, ctrl, shift, listed -> vm.selectCandidate(if (picked.press(d.checker, i, ctrl, shift, listed, st.candidate)) i else null) },
                onLevel = { i, level -> vm.evaluateMoves(com.boldblot.backgammonplyground.ui.components.levelRequest(st.settings, (st.match?.length ?: 0) > 0, level), picked.targets(d.checker, i)) },
                levels = com.boldblot.backgammonplyground.ui.components.evaluationLevels((st.match?.length ?: 0) > 0 && st.settings.analysisEngine.current == com.boldblot.backgammonplyground.core.EngineKind.PURETD),
                playedLabel = if (st.watched != null) "played" else matchNames(st.match?.cpuLevel, st.game?.importedPlayer ?: LocalPlayerName.current).let { if (d.player == Player.HUMAN) it.first else it.second },
            )
            d.cubeEval != null -> CubeTable(d.cubeEval, d.kind, st.factor, d.beavers, colors = colors, rollerHuman = (d.player == Player.HUMAN) != d.kind.isResponse,
                situation = st.match?.let { CubeSituation.of(d, it.length, it.jacoby)?.copy(names = st.watched) })
            d.kind == DecisionKind.CHECKER && d.checker != null -> Text("No legal move.")
            d.auto -> Text("Not analyzed (played by autofinish).")
            d.pending -> Text("Not analyzed yet: waiting for the background analysis. Analyze again does it now.")
            d.player == Player.CPU -> Text("Not analyzed. Analyze again, with \"The computer's decisions too\" on, analyzes it.")
            else -> Text("Not analyzed. Analyze again analyzes it.")
        }
    }
}

@Composable
private fun GameSummary(st: ReviewState, modifier: Modifier = Modifier) {
    val g = st.game ?: return
    if (g.result == null) return
    val s = Summaries.of(g, st.match?.length ?: 0)
    Column(
        modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(10.dp),
    ) {
        Text("Game summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        val r = g.result
        val how = when {
            r.byPass -> "double passed"
            r.resigned -> "${r.type.name.lowercase().replace("single", "single game")} resigned"
            else -> r.type.name.lowercase().replace("single", "single game")
        }
        val names = matchNames(st.match?.cpuLevel, st.game?.importedPlayer ?: LocalPlayerName.current)
        Labelled("Result", "${if (r.winner == Player.HUMAN) names.first else names.second} +${r.points} ($how)")
        PerfRows(names.first, s.performance[0])
        PerfRows(names.second, s.performance[1])
    }
}

@Composable
private fun PerfRows(who: String, p: PerformanceTotals) {
    Labelled(
        "$who PR (checker / cube)",
        "${p.pr?.let { fmt(it) } ?: "–"}  (${p.checkerPr?.let { fmt(it) } ?: "–"} / ${p.cubePr?.let { fmt(it) } ?: "–"})",
    )
    Labelled(
        "$who errors / blunders",
        "${p.checkerErrors + p.doubleErrors + p.takeErrors} / ${p.checkerBlunders + p.doubleBlunders + p.takeBlunders}",
    )
}

/** What the Temperature map is about in the review: the decision shown, before its roll and after the move picked or made. */
private fun reviewRequest(st: ReviewState, mode: TempMode): TempRequest? {
    val match = st.match ?: return null
    val d = st.current ?: return null
    val names = st.watched == null
    val ctx = decisionContext(d, match.length, match.jacoby)
    val move = st.candidate?.let { d.checker?.candidates?.getOrNull(it)?.move } ?: d.reviewMove
    val after = if (d.dice != null && move != null) afterScene(d.board, ctx, move, names = names) else null
    return TempRequest(
        beforeScene(d.board, ctx, d.dice, names = names), after, if (names && ctx.onRoll == Player.HUMAN) "My roll" else "Before roll",
        "review, match ${match.id}", startAfter = true, mode = mode,
    )
}
