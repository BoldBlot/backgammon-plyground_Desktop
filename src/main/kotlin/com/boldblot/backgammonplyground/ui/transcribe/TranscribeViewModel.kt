package com.boldblot.backgammonplyground.ui.transcribe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.BAR
import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.CHECKERS_PER_SIDE
import com.boldblot.backgammonplyground.core.Candidate
import com.boldblot.backgammonplyground.core.CubeContext
import com.boldblot.backgammonplyground.core.CubeEval
import com.boldblot.backgammonplyground.core.Dice
import com.boldblot.backgammonplyground.core.FreePlay
import com.boldblot.backgammonplyground.core.GameReplay
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.MatImport
import com.boldblot.backgammonplyground.core.Move
import com.boldblot.backgammonplyground.core.OFF
import com.boldblot.backgammonplyground.core.Phase
import com.boldblot.backgammonplyground.core.PlayEntry
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Replay
import com.boldblot.backgammonplyground.core.Stamp
import com.boldblot.backgammonplyground.core.Step
import com.boldblot.backgammonplyground.core.Transcript
import com.boldblot.backgammonplyground.core.TranscriptGame
import com.boldblot.backgammonplyground.core.Turn
import com.boldblot.backgammonplyground.core.TurnKind
import com.boldblot.backgammonplyground.core.WinType
import com.boldblot.backgammonplyground.data.transcriptOf
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.data.TranscriptStore
import com.boldblot.backgammonplyground.engine.Waiting
import com.boldblot.backgammonplyground.ui.position.PositionViewModel
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.video.VideoSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/** What is asked on top of the transcription. */
enum class TDialog { ILLEGAL, TAKE_BACK, RESIGN, FAN, SCORE, NEXT_GAME }

/** The analysis asked for with H: of the plays of [dice], or without dice of the cube. */
data class Hint(
    val title: String,
    val board: Board,
    val player: Int,
    val dice: Dice? = null,
    val checker: List<Candidate>? = null,
    val cube: CubeEval? = null,
    val problem: String? = null,
) {
    val busy: Boolean get() = checker == null && cube == null && problem == null
}

/** A turn being entered: the dice as typed (the opening roll: bottom's die, then top's) and the checkers moved so far. */
data class EntryState(
    val dice: List<Int> = emptyList(),
    /** The dice in the order shown: a tap on a checker uses the left one first. */
    val order: List<Int> = emptyList(),
    val steps: List<Step> = emptyList(),
    /** Where the video was at the last checker moved: the turn's end, when it is the next roll that ends it. */
    val movedAt: Stamp? = null,
) {
    val started: Boolean get() = dice.isNotEmpty()
}

data class TranscribeState(
    val loading: Boolean = true,
    /** Why there is nothing to transcribe (a match whose games were not kept). */
    val failed: String? = null,
    val transcript: Transcript = Transcript(),
    val replay: Replay = Transcript().replay(),
    /** The game and turn the board shows. [turn] == the game's turn count: the next one, to be entered. */
    val game: Int = 0,
    val turn: Int = 0,
    /** The turn entered goes before turn [turn] rather than in its place. */
    val inserting: Boolean = false,
    val entry: EntryState = EntryState(),
    val matchId: Long? = null,
    /** Both players' mistakes go to New errors on saving, not only the user's. */
    val blundersBoth: Boolean = false,
    val video: Boolean = false,
    /** Changed since it was last saved to the library. */
    val unsaved: Boolean = false,
    val saving: Boolean = false,
    val canUndo: Boolean = false,
    val message: String? = null,
    val dialog: TDialog? = null,
    /** The board being set up by hand (E); null: not editing. */
    val edit: Board? = null,
    val hint: Hint? = null,
    val settings: Settings = Settings(),
) {
    val gameReplay: GameReplay? get() = replay.games.getOrNull(game)
    val turns: List<Turn> get() = transcript.game(game).turns

    /** The turn the cursor is on, when it is one already entered (not the next, not an insertion point). */
    val current: Turn? get() = if (inserting) null else turns.getOrNull(turn)

    /** The position before the turn at the cursor; null past a turn that does not fit. */
    val at: GameState?
        get() {
            val r = gameReplay ?: return GameState()
            return r.before.getOrNull(turn) ?: r.state.takeIf { r.broken == null }
        }

    /** The player whose dice are being entered; null before the opening dice say who starts. */
    val roller: Int?
        get() {
            val s = at ?: return null
            if (s.phase != Phase.OPENING) return s.turn
            val (a, b) = entry.dice.takeIf { it.size == 2 } ?: return null
            return if (a > b) Player.HUMAN else if (b > a) Player.CPU else null
        }

    /** The move being entered, once both dice are in. */
    val play: PlayEntry?
        get() {
            val s = at ?: return null
            if (entry.dice.size != 2 || s.phase !in listOf(Phase.OPENING, Phase.PRE_ROLL, Phase.BEAVERED)) return null
            val who = roller ?: return null
            return PlayEntry(s.board, who, entry.dice[0], entry.dice[1])
        }

    /** The match was given up and the cursor is where the next turn would go. */
    val resignedHere: Boolean get() = transcript.resigned != null && current == null

    /** The cursor is at the end of the last game: a new turn. */
    val atEnd: Boolean get() = game == transcript.games.lastIndex && turn == turns.size
}

class TranscribeViewModel(
    private val app: PlyGroundApp,
    /** The match of the library to open; null: a new transcription, or the unsaved one. */
    private val openMatch: Long?,
    /** The files chosen for a new transcription; null: go on with the unsaved one. */
    private val newFiles: List<String>?,
    /** A new transcription is shown with the video panel. */
    withVideo: Boolean,
    private val store: TranscriptStore = TranscriptStore(),
) : ViewModel() {

    private val _state = MutableStateFlow(TranscribeState(video = withVideo))
    val state: StateFlow<TranscribeState> = _state.asStateFlow()

    val video = VideoSession(app)

    private val history = ArrayDeque<Transcript>()
    private var startedAt = 0L
    /** The moves as the library has them, to leave its games alone when only the video changed. */
    private var saved: Any? = null
    /** The turn that is about to end by itself (confirmation off). */
    private var confirming: Job? = null
    /** The point (target) under the mouse while editing, and whose bar half. */
    private var editAt: Pair<Int, Int>? = null
    /** The point just made by a click: the second click of a double-click is not a move from it. */
    private var made: Pair<Int, Long>? = null
    private var hinting: Job? = null

    init {
        video.onPreviousMove = { stepMove(-1) }
        video.onNextMove = { stepMove(1) }
        video.onFiles = { files -> change(state.value.transcript.withFiles(files), undoable = false) }
        video.onRelocate = { i, path ->
            val t = state.value.transcript
            change(t.copy(files = t.files.toMutableList().also { it[i] = path }), undoable = false)
        }
        viewModelScope.launch { load() }
        viewModelScope.launch { app.settings.settings.collect { s -> _state.update { it.copy(settings = s) } } }
    }

    override fun onCleared() = video.close()

    private suspend fun load() {
        val id = openMatch
        var both = false
        val transcript: Transcript?
        var unsaved = false
        if (id != null) {
            val match = app.repository.match(id)
            val fromLibrary = match?.let { libraryTranscript(it) }
            if (match == null || fromLibrary == null) {
                _state.update { it.copy(loading = false, failed = "This match's games were not kept, so it cannot be opened here.") }
                return
            }
            startedAt = match.startedAt
            both = match.blundersBoth
            saved = Transcript.moves(fromLibrary)
            val draft = store.draft(id, startedAt)
            val kept = store.load(id, startedAt)
            // The library's moves are the truth; the video's files and times come from the transcript kept with it.
            transcript = draft ?: kept?.takeIf { Transcript.moves(it) == saved } ?: kept?.let { fromLibrary.copy(files = it.files, mirrored = it.mirrored) }
                ?: fromLibrary
            unsaved = draft != null
        } else {
            val draft = store.draft(null)
            transcript = if (newFiles != null) Transcript(files = newFiles) else draft ?: Transcript()
            unsaved = newFiles == null && draft != null
        }
        val t = transcript.withOpenGame()
        val replay = t.replay()
        // A new transcription or an unfinished one: at the end. A finished match: at its beginning.
        val last = t.games.lastIndex
        val finished = replay.winner != null
        _state.update {
            it.copy(
                loading = false, transcript = t, replay = replay, matchId = id, blundersBoth = both,
                game = if (finished) 0 else last, turn = if (finished) 0 else t.game(last).turns.size,
                video = it.video || t.files.isNotEmpty(), unsaved = unsaved,
            )
        }
        video.showFiles(t.files)
        seekToCursor()
    }

    private suspend fun libraryTranscript(m: MatchEntity): Transcript? {
        val games = app.repository.games(m.id)
        if (games.isEmpty()) return null
        return transcriptOf(m, games, app.settings.settings.first().playerName)
    }

    // ---- changes ---------------------------------------------------------------------

    /** Takes [t] as the transcript, keeps it for undo and writes the draft. */
    private fun change(t: Transcript, undoable: Boolean = true) {
        val st = _state.value
        if (st.loading || t == st.transcript) return
        if (undoable) {
            history.addLast(st.transcript)
            if (history.size > 200) history.removeFirst()
        }
        val next = t.withOpenGame()
        _state.update { it.copy(transcript = next, replay = next.replay(), unsaved = true, canUndo = history.isNotEmpty(), message = null, hint = null) }
        runCatching { store.saveDraft(st.matchId, startedAt, next) }
            .onFailure { e -> AppLog.error("Transcript draft", e); say("The transcript could not be written: ${e.message}") }
    }

    fun say(text: String) = _state.update { it.copy(message = text) }
    fun dismissMessage() = _state.update { it.copy(message = null) }

    /** A right click on the board, as in XG: a checker back; with none moved, the dice change places. */
    fun rightClick() {
        val e = _state.value.entry
        when {
            e.steps.isNotEmpty() -> undo()
            e.order.size == 2 -> swapDice()
            e.started -> undo()
        }
    }

    private fun swapDice() = _state.update { it.copy(entry = it.entry.copy(order = it.entry.order.reversed())) }

    /** Takes back a checker, then the dice, then the last change to the turns. */
    fun undo() {
        confirming?.cancel()
        val st = _state.value
        when {
            st.edit != null -> _state.update { it.copy(edit = null) }
            st.entry.steps.isNotEmpty() -> _state.update { it.copy(entry = it.entry.copy(steps = it.entry.steps.dropLast(1))) }
            st.entry.started -> _state.update { it.copy(entry = EntryState()) }
            history.isNotEmpty() -> {
                // The video's files are as they are now; the stamps of the older turns follow them.
                val before = history.removeLast().withFiles(st.transcript.files).copy(mirrored = st.transcript.mirrored)
                val kept = history.toList()
                history.clear()
                change(before, undoable = false)
                history.addAll(kept)
                _state.update {
                    val g = it.game.coerceAtMost(it.transcript.games.lastIndex)
                    it.copy(game = g, turn = it.turn.coerceAtMost(it.transcript.game(g).turns.size), canUndo = history.isNotEmpty(), inserting = false)
                }
            }
        }
    }

    // ---- entering a turn -------------------------------------------------------------

    fun typeDie(value: Int) {
        var st = _state.value
        // The play is finished: the next number ends the turn and is the first die of the next one.
        if (st.play?.move(st.entry.steps) != null) {
            confirm(st.entry.movedAt)
            st = _state.value
        }
        confirming?.cancel()
        if (st.resignedHere) return say("${st.transcript.names[st.transcript.resigned!!]} gave up the match; Undo to go on.")
        val s = st.at ?: return say("A turn above does not fit; put it right first.")
        if (s.phase == Phase.DOUBLED) return say("The double has to be answered first: Take or Drop.")
        if (s.phase == Phase.OVER) return
        // A third digit starts again.
        val dice = if (st.entry.dice.size < 2) st.entry.dice + value else listOf(value)
        if (dice.size == 2 && s.phase == Phase.OPENING && dice[0] == dice[1]) {
            _state.update { it.copy(entry = EntryState(), message = "A tie: the opening roll is rolled again.") }
            return
        }
        val order = if (dice.size == 2) listOf(dice.max(), dice.min()) else emptyList()
        _state.update { it.copy(entry = EntryState(dice, order), message = null, hint = null) }
        if (dice.size < 2) return
        // XG's "Auto Move": a roll that can only be played one way is played.
        val play = _state.value.play ?: return
        val forced = play.options.takeIf { _state.value.settings.autoForced && it.canMove && it.isForced }
        forced?.distinctMoves?.firstOrNull()?.let { m -> _state.update { it.copy(entry = it.entry.copy(steps = m.steps)) } }
        moved()
    }

    /** The checkers stand somewhere new: the moment is noted, and with confirmation off a finished turn ends by itself. */
    private fun moved() {
        confirming?.cancel()
        val now = video.position
        _state.update { it.copy(entry = it.entry.copy(movedAt = now), hint = null) }
        val st = _state.value
        val entry = st.entry
        if (!st.settings.autoConfirm || st.play?.move(entry.steps) == null) return
        if (st.settings.confirmDelayMs <= 0) return confirm(entry.movedAt)
        confirming = viewModelScope.launch {
            delay(st.settings.confirmDelayMs.toLong())
            val later = _state.value
            if (later.entry == entry && later.game == st.game && later.turn == st.turn) confirm(entry.movedAt)
        }
    }

    /** R: the dice are thrown for the players. */
    fun randomDice() {
        var st = _state.value
        if (st.play?.move(st.entry.steps) != null) {
            confirm(st.entry.movedAt)
            st = _state.value
        }
        val s = st.at ?: return
        if (s.phase == Phase.DOUBLED || s.phase == Phase.OVER) return
        val a = Random.nextInt(1, 7)
        var b = Random.nextInt(1, 7)
        while (s.phase == Phase.OPENING && a == b) b = Random.nextInt(1, 7)
        _state.update { it.copy(entry = EntryState()) }
        typeDie(a)
        typeDie(b)
    }

    private fun setSteps(steps: List<Step>?) {
        if (steps == null) return
        _state.update { it.copy(entry = it.entry.copy(steps = steps)) }
        moved()
    }

    /** A click on point [target] (as the board shows it). */
    fun tap(target: Int) {
        val st = _state.value
        val play = st.play ?: return
        val steps = st.entry.steps
        if (st.settings.confirmClickAnywhere && play.move(steps) != null) return confirm()
        if (play.isPointTap(steps, target)) {
            val plays = play.pointPlays(steps, target).firstOrNull()?.steps ?: return
            made = target to System.currentTimeMillis()
            setSteps(plays)
            return
        }
        if (made?.let { it.first == target && System.currentTimeMillis() - it.second < DOUBLE_CLICK_MS } == true) return
        // The checker moves by the left die, or by the other if it cannot.
        val from = play.own(target)
        val step = play.options.tapStep(steps, from, st.entry.order) ?: return
        setSteps(steps + step)
    }

    /** Ctrl+click: the checker moves by both dice at once. */
    fun tapBoth(target: Int) {
        val st = _state.value
        val play = st.play ?: return
        if (target == OFF) return
        val steps = st.entry.steps
        val both = play.options.destinations(steps, play.own(target)).values.firstOrNull { it.size == 2 } ?: return
        setSteps(steps + both)
    }

    fun drag(from: Int, to: Int) {
        val st = _state.value
        setSteps(st.play?.drag(st.entry.steps, from, to))
    }

    /** A click on the dice: the turn is over when the play is complete, else the dice change places. */
    fun tapDice() {
        val st = _state.value
        val play = st.play
        if (play != null) {
            if (play.move(st.entry.steps) != null) confirm()
            else swapDice()
        } else if (st.current != null) next()
    }

    /** The turn is over: it is kept, with [at] (the video's moment now, if null) as its end. */
    fun confirm(at: Stamp? = null) {
        confirming?.cancel()
        val st = _state.value
        if (!st.entry.started) {
            if (st.current != null) next()
            return
        }
        val play = st.play ?: return
        val move = play.move(st.entry.steps) ?: return say("The play is not finished.")
        add(Turn(TurnKind.ROLL, play.player, dice = Dice(play.d1, play.d2), move = move), at)
    }

    /** [turn] goes in at the cursor, and the cursor moves past it. A new one gets the video's moment as its end. */
    private fun add(turn: Turn, at: Stamp? = null) {
        val st = _state.value
        if (st.resignedHere && !st.inserting) return say("${st.transcript.names[st.transcript.resigned!!]} gave up the match; Undo to go on.")
        val replacing = st.current != null
        val stamped = if (replacing && st.turns[st.turn].end != null) turn else turn.copy(end = at ?: video.position)
        val t = if (st.inserting) st.transcript.insert(st.game, st.turn, stamped) else st.transcript.put(st.game, st.turn, stamped)
        change(t)
        _state.update {
            var g = it.game
            var k = it.turn + 1
            val r = it.replay.games[g]
            // The game is over: on to the next one, if there is one.
            if (r.over && k >= it.transcript.game(g).turns.size && g < it.transcript.games.lastIndex) { g++; k = 0 }
            val winner = it.replay.winner
            it.copy(
                game = g, turn = k, inserting = false, entry = EntryState(), hint = null, edit = null,
                message = if (winner != null && k >= it.transcript.game(g).turns.size && g == it.transcript.games.lastIndex) {
                    "${it.transcript.names[winner]} wins the match. Save it to the library."
                } else null,
            )
        }
    }

    // ---- the cube and resigning ------------------------------------------------------

    private fun cube(kind: TurnKind) {
        val st = _state.value
        val s = st.at ?: return
        val who = if (kind == TurnKind.DOUBLE) s.turn else s.responder
        val turn = Turn(kind, who)
        val problem = runCatching {
            com.boldblot.backgammonplyground.core.TurnRules.apply(s, turn, st.transcript.rules, st.gameReplay?.score ?: listOf(0, 0))
        }.exceptionOrNull()
        if (problem != null) return say(problem.message?.replaceFirstChar { it.uppercase() } ?: "Not possible here.")
        // A double remembered late goes before the roll it preceded, not in its place.
        if (st.current?.kind == TurnKind.ROLL) _state.update { it.copy(inserting = true) }
        _state.update { it.copy(entry = EntryState()) }
        add(turn)
    }

    fun double() = cube(TurnKind.DOUBLE)
    fun take() = cube(TurnKind.TAKE)
    fun drop() = cube(TurnKind.DROP)
    fun beaver() = cube(TurnKind.BEAVER)

    fun resign(player: Int, type: WinType) {
        var st = _state.value
        if (st.current != null || st.inserting) return say("A resignation ends the game: go to the game's last turn first.")
        // Rolled, then resigned: the roll is kept.
        val play = st.play
        if (play != null && play.options.canMove) {
            add(Turn(TurnKind.ROLL, play.player, dice = Dice(play.d1, play.d2)))
            st = _state.value
        }
        _state.update { it.copy(entry = EntryState()) }
        add(Turn(TurnKind.RESIGN, player, resign = type))
    }

    /** [player] gives up the whole match: the game under way is left as it is. */
    fun resignMatch(player: Int) {
        val st = _state.value
        if (st.transcript.length == 0) return
        confirming?.cancel()
        _state.update { it.copy(entry = EntryState(), edit = null) }
        change(st.transcript.copy(resigned = player))
        val t = _state.value.transcript
        select(t.games.lastIndex, t.games.last().turns.size, seek = false)
        say("${t.names[player]} gives up the match. Save it to the library.")
    }

    /** T: the last turn entered goes. */
    fun takeBackTurn() {
        confirming?.cancel()
        val st = _state.value
        val t = st.transcript
        // A match given up: that is what was entered last.
        change(if (t.resigned != null) t.copy(resigned = null) else t.withoutLastTurn())
        val now = _state.value.transcript
        _state.update { it.copy(entry = EntryState(), edit = null) }
        select(now.games.lastIndex, now.games.last().turns.size)
    }

    // ---- what happened that the rules do not allow ------------------------------------

    /** The position, the roller and the dice of the turn being entered; says what is missing if it has none. */
    private fun rolled(): Triple<GameState, Int, Dice>? {
        val st = _state.value
        val s = st.at
        val play = st.play
        if (s == null || play == null) {
            say("Type the dice of the turn first.")
            return null
        }
        return Triple(s, play.player, Dice(play.d1, play.d2))
    }

    /** I: the play typed out. Returns what is wrong with it, or null when it is kept. */
    fun illegal(text: String): String? {
        val (s, player, dice) = rolled() ?: return "Type the dice of the turn first."
        val turn = try {
            FreePlay.typed(s.board, player, dice, text)
        } catch (e: IllegalArgumentException) {
            return e.message
        }
        _state.update { it.copy(dialog = null) }
        add(turn)
        return null
    }

    /** E: the board is set up by hand, and on leaving, the turn is what gives that board. */
    fun toggleEdit() {
        confirming?.cancel()
        val st = _state.value
        val edited = st.edit
        if (edited == null) {
            if (rolled() == null) return
            _state.update { it.copy(edit = st.play!!.boardAfter(st.entry.steps), hint = null, message = null) }
            editAt = null
            return
        }
        val (s, player, dice) = rolled() ?: return
        _state.update { it.copy(edit = null) }
        if (edited != s.board) add(FreePlay.edited(s.board, player, dice, edited))
    }

    fun cancelEdit() = _state.update { it.copy(edit = null) }

    private fun editBoard(f: (Board) -> Board) {
        val b = _state.value.edit ?: return
        _state.update { it.copy(edit = f(b), message = null) }
    }

    /** A click while editing: [player]'s checkers on the point, as many as the slot clicked (as Analyze Position does). */
    fun editTap(target: Int, slot: Int, barPlayer: Int, player: Int) = editBoard { b ->
        if (target == BAR) {
            val n = b.bar(barPlayer)
            setChecked(b, barPlayer, BAR, if (slot < n) slot else n + 1)
        } else {
            val idx = if (player == Player.HUMAN) target else 23 - target
            val n = b.count(player, idx)
            val there = b.count(Player.other(player), 23 - idx)
            val want = when {
                there > 0 -> slot + 1
                slot >= 4 && n >= 5 -> n + 1
                n == slot + 1 -> slot
                else -> slot + 1
            }
            setChecked(b, player, idx, want)
        }
    }

    fun editHover(at: Pair<Int, Int>?) { editAt = at }

    /** The point under the mouse gets [f] of its count, for the side that is there (the bottom one on an empty point). */
    private fun editCount(f: (Int) -> Int) {
        val (target, barPlayer) = editAt?.takeIf { it.first != OFF } ?: return
        editBoard { b ->
            if (target == BAR) setChecked(b, barPlayer, BAR, f(b.bar(barPlayer)))
            else {
                val player = if (b.count(Player.CPU, 23 - target) > 0) Player.CPU else Player.HUMAN
                val idx = if (player == Player.HUMAN) target else 23 - target
                setChecked(b, player, idx, f(b.count(player, idx)))
            }
        }
    }

    fun editSet(n: Int) = editCount { n }
    fun editAdd(by: Int) = editCount { it + by }
    fun editClear() = editBoard { Board.fromSides(IntArray(25), IntArray(25)) }
    fun editStart() = editBoard { Board.INITIAL }

    /** [n] checkers of [player] on [index], at most what is not on the board yet; the other side's there go. */
    private fun setChecked(b: Board, player: Int, index: Int, n: Int): Board {
        val want = n.coerceIn(0, CHECKERS_PER_SIDE - (b.onBoard(player) - b.count(player, index)))
        val cleared = if (index != BAR && want > 0) PositionViewModel.setCount(b, Player.other(player), 23 - index, 0) else b
        return PositionViewModel.setCount(cleared, player, index, want)
    }

    /** F: the rolls that do not come in from the bar, to pick one from. */
    fun askFan() {
        val st = _state.value
        val s = st.at ?: return
        if (s.phase == Phase.OPENING || s.phase == Phase.DOUBLED || s.phase == Phase.OVER || s.board.bar(s.turn) == 0) {
            return say("A fan is for a player on the bar.")
        }
        if (FreePlay.fanRolls(s.board, s.turn).isEmpty()) return say("Every roll comes in here.")
        ask(TDialog.FAN)
    }

    fun fan(dice: Dice) {
        ask(null)
        val st = _state.value
        val s = st.at ?: return
        add(Turn(TurnKind.ROLL, s.turn, dice = dice, move = Move.NONE))
    }

    // ---- scores ----------------------------------------------------------------------

    /** The score before the game at the cursor is [score] (bottom's points, then top's). */
    fun setScore(score: List<Int>) {
        val st = _state.value
        _state.update { it.copy(dialog = null) }
        change(st.transcript.withGame(st.game, st.transcript.game(st.game).copy(score = score)))
    }

    /** A new game at [score], leaving the last one as far as it got. */
    fun startNextGame(score: List<Int>) {
        val st = _state.value
        _state.update { it.copy(dialog = null, entry = EntryState()) }
        val t = st.transcript
        val last = t.games.lastIndex
        change(
            if (t.games[last].turns.isEmpty()) t.withGame(last, t.games[last].copy(score = score))
            else t.copy(games = t.games + TranscriptGame(score = score)),
        )
        select(_state.value.transcript.games.lastIndex, 0, seek = false)
    }

    fun ask(dialog: TDialog?) = _state.update { it.copy(dialog = dialog) }

    // ---- help with the decision --------------------------------------------------------

    /** H: the analysis of the decision at the cursor, or away with it. */
    fun toggleHint() {
        val st = _state.value
        if (st.hint != null) return closeHint()
        val s = st.at ?: return
        val play = st.play
        val current = st.current
        val (player, dice) = when {
            play != null -> play.player to Dice(play.d1, play.d2)
            !st.entry.started && current?.kind == TurnKind.ROLL && current.dice != null -> current.player to current.dice
            s.phase in listOf(Phase.PRE_ROLL, Phase.DOUBLED, Phase.BEAVERED) -> s.turn to null
            else -> return say("Nothing to analyze yet: type the dice.")
        }
        val rules = st.transcript.rules
        val ctx = CubeContext(rules.length, st.gameReplay?.score ?: listOf(0, 0), s.crawford, rules.jacoby, s.cube, player)
        val title = if (dice != null) "${st.transcript.names[player]}, $dice" else "${st.transcript.names[player]}: cube"
        val asked = Hint(title, s.board, player, dice)
        _state.update { it.copy(hint = asked, message = null) }
        val settings = st.settings
        hinting?.cancel()
        hinting = viewModelScope.launch {
            val done = try {
                app.engine.run(waiting = Waiting.ANALYSIS) {
                    if (dice != null) asked.copy(checker = rankMoves(s.board, ctx, dice.d1, dice.d2, settings.checkerCode, null).candidates.take(HINT_MOVES))
                    else asked.copy(cube = cubeDecision(s.board, ctx, settings.cubeCode))
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                AppLog.error("Transcription hint", e)
                asked.copy(problem = "The analysis failed: ${e.message}")
            }
            // Only if it is still the one asked for.
            _state.update { if (it.hint === asked) it.copy(hint = done) else it }
        }
    }

    fun closeHint() {
        hinting?.cancel()
        _state.update { it.copy(hint = null) }
    }

    /** A double-click on a play of the analysis: it goes on the board, to be confirmed. */
    fun playHint(move: Move) {
        val st = _state.value
        val hint = st.hint ?: return
        val dice = hint.dice ?: return
        if (st.play == null) {
            // A turn already entered: it is entered again, with this play.
            _state.update { it.copy(entry = EntryState(listOf(dice.d1, dice.d2), dice.highFirst.toList())) }
        }
        setSteps(move.steps)
    }

    // ---- the turns -------------------------------------------------------------------

    /** The cursor to turn [turn] of game [game], and the video to where it starts. */
    fun select(game: Int, turn: Int, seek: Boolean = true) {
        _state.update {
            val g = game.coerceIn(0, it.transcript.games.lastIndex)
            val broken = it.replay.games.getOrNull(g)?.broken
            val k = turn.coerceIn(0, broken ?: it.transcript.game(g).turns.size)
            it.copy(game = g, turn = k, inserting = false, entry = EntryState(), message = null, hint = null, edit = null)
        }
        if (seek) seekToCursor()
    }

    fun gameStart() = select(_state.value.game, 0)

    fun gameEnd() {
        val st = _state.value
        val n = st.transcript.game(st.game).turns.size
        select(st.game, if (st.game < st.transcript.games.lastIndex) n - 1 else n)
    }

    fun matchStart() = select(0, 0)

    fun matchEnd() {
        val t = _state.value.transcript
        select(t.games.lastIndex, t.games.last().turns.size)
    }

    private fun seekToCursor() {
        val st = _state.value
        if (st.transcript.files.isNotEmpty()) video.seek(st.transcript.startOf(st.game, st.turn))
    }

    private fun next() = stepMove(1, seek = false)

    /** To the turn before or after, across games; with [seek] the video goes along. */
    fun stepMove(by: Int, seek: Boolean = true) {
        val st = _state.value
        var g = st.game
        var k = st.turn + by
        // Every game but the last ends at its last turn; the last has one place more, for the next turn.
        fun last(i: Int) = st.transcript.game(i).turns.size - if (i < st.transcript.games.lastIndex) 1 else 0
        if (k < 0) {
            if (g == 0) return
            g--
            k = last(g).coerceAtLeast(0)
        } else if (k > last(g)) {
            if (g == st.transcript.games.lastIndex) return
            g++
            k = 0
        }
        select(g, k, seek)
    }

    /** The next turn entered goes before this one. */
    fun insertHere() {
        val st = _state.value
        if (st.current != null) _state.update { it.copy(inserting = true, entry = EntryState()) }
    }

    fun delete() {
        val st = _state.value
        if (st.current != null) change(st.transcript.delete(st.game, st.turn))
    }

    fun deleteFrom() {
        val st = _state.value
        if (st.turn < st.turns.size) {
            change(st.transcript.deleteFrom(st.game, st.turn))
            select(st.game, st.turn, seek = false)
        }
    }

    /** "END = now": the turn at the cursor (at the next turn, the one before) ends where the video is. */
    fun endNow() {
        val st = _state.value
        val at = video.position ?: return say("There is no video.")
        var g = st.game
        var k = if (st.turn < st.turns.size) st.turn else st.turn - 1
        if (k < 0 && g > 0) { g--; k = st.transcript.game(g).turns.lastIndex }
        val turn = st.transcript.game(g).turns.getOrNull(k) ?: return say("No turn to mark yet; use Game starts here.")
        change(st.transcript.put(g, k, turn.copy(end = at)))
    }

    /** Where the game's first turn starts in the video. */
    fun gameStartsHere() {
        val st = _state.value
        val at: Stamp = video.position ?: return say("There is no video.")
        change(st.transcript.withGame(st.game, st.transcript.game(st.game).copy(start = at)))
    }

    fun setDetails(t: Transcript, blundersBoth: Boolean) {
        _state.update { it.copy(blundersBoth = blundersBoth) }
        change(t)
    }

    /** "Add video" in a transcription begun without one. */
    fun showVideo() = _state.update { it.copy(video = true) }

    fun setMirrored(mirrored: Boolean) = change(_state.value.transcript.copy(mirrored = mirrored), undoable = false)

    fun togglePips() {
        viewModelScope.launch { app.settings.update { it.copy(showPips = !it.showPips) } }
    }

    // ---- saving ----------------------------------------------------------------------

    fun save(gameVm: GameViewModel) {
        val st = _state.value
        if (st.saving || st.loading) return
        _state.update { it.copy(saving = true, message = null) }
        viewModelScope.launch {
            val t = st.transcript
            try {
                val repo = app.repository
                var id = st.matchId?.takeIf { repo.match(it)?.startedAt == startedAt }
                // Only the video's part changed: the library's games stay as they are, with their analysis.
                if (id == null || Transcript.moves(t) != saved) {
                    val im = t.imported()
                    val watched = t.you < 0
                    val old = id
                    if (old == null) {
                        val (newId, keys) = repo.saveTranscribed(null, im, st.blundersBoth, watched)
                        id = newId
                        gameVm.queueAnalysis(keys)
                    } else {
                        gameVm.resaveMatch(old) { repo.saveTranscribed(old, im, st.blundersBoth, watched) }
                    }
                }
                startedAt = requireNotNull(repo.match(id)).startedAt
                store.save(id, startedAt, t)
                store.deleteDraft(st.matchId)
                saved = Transcript.moves(t)
                val unfinished = st.replay.games.withIndex().any { (g, r) -> t.game(g).turns.isNotEmpty() && !r.over }
                _state.update {
                    it.copy(
                        matchId = id, saving = false, unsaved = false,
                        message = "Saved to the Match Library." +
                            if (unfinished) " The unfinished game is not in the library; it is kept for when you open the match here again." else "",
                    )
                }
            } catch (e: MatImport.FormatException) {
                _state.update { it.copy(saving = false, message = e.message) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                AppLog.error("Saving a transcribed match", e)
                _state.update { it.copy(saving = false, message = "The match could not be saved: ${e.message}") }
            }
        }
    }

    private companion object {
        const val DOUBLE_CLICK_MS = 400L
        const val HINT_MOVES = 8
    }
}
