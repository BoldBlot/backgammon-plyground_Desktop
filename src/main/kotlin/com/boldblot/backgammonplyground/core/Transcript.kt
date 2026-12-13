package com.boldblot.backgammonplyground.core

import kotlinx.serialization.Serializable

/**
 * A match entered by hand (File → Transcribe video), desktop only: each game's turns as they were played, each with the
 * moment of the video where it ended. [replay] turns it into the games the rest of the app knows; [of] goes the other way,
 * so that a saved or imported match can be opened in the transcription view.
 */

/** A moment of the video: [file] is a place in [Transcript.files]. */
@Serializable
data class Stamp(val file: Int, val ms: Long) : Comparable<Stamp> {
    override fun compareTo(other: Stamp): Int = if (file != other.file) file.compareTo(other.file) else ms.compareTo(other.ms)
}

@Serializable
enum class TurnKind { ROLL, DOUBLE, TAKE, DROP, BEAVER, RESIGN }

@Serializable
data class Turn(
    val kind: TurnKind,
    /** Who acts: [Player.HUMAN] is the side at the bottom of the board as transcribed. For [TurnKind.RESIGN], who resigns. */
    val player: Int,
    val dice: Dice? = null,
    /** The checker play ([Move.NONE]: the roll could not be played); null when the player resigned after rolling. */
    val move: Move? = null,
    /** An illegal play, only ever from an imported match; then [move] is null. */
    val illegal: IllegalPlay? = null,
    val resign: WinType? = null,
    /** Where the turn ends in the video (the next turn starts there). */
    val end: Stamp? = null,
)

@Serializable
data class TranscriptGame(
    val turns: List<Turn> = emptyList(),
    /** Where the game's first turn starts; null: where the game before ended. */
    val start: Stamp? = null,
    /** The score before the game, only where it does not follow from the games before (a file that starts part-way). */
    val score: List<Int>? = null,
    /** The game's number where it is not its place in the list (a file with games left out). */
    val number: Int? = null,
)

@Serializable
data class Transcript(
    /** The players by index: [Player.HUMAN] (bottom of the board), then [Player.CPU] (top). */
    val names: List<String> = listOf("Bottom", "Top"),
    /** Which player is the user: [Player.HUMAN], [Player.CPU] or -1 (neither). */
    val you: Int = -1,
    /** Match length; 0 = money game. */
    val length: Int = 7,
    val crawford: Boolean = true,
    val jacoby: Boolean = true,
    val event: String = "",
    val date: String = "",
    /** The video's files, in playing order. */
    val files: List<String> = emptyList(),
    /** The home boards are on the left in the video. */
    val mirrored: Boolean = false,
    /** Money game: a double may be beavered (and the beaver raccooned). */
    val beavers: Boolean = true,
    /** Who gave up the whole match (match play), the game under way left unfinished. */
    val resigned: Int? = null,
    val games: List<TranscriptGame> = listOf(TranscriptGame()),
) {
    val rules: MatchRules
        get() = MatchRules(
            length = length, useCube = true, jacoby = length == 0 && jacoby, crawford = length > 0 && crawford,
            beavers = length == 0 && beavers, raccoons = length == 0 && beavers,
        )

    val turnCount: Int get() = games.sumOf { it.turns.size }

    // ---- editing ---------------------------------------------------------------------

    /** Game [g]'s number. */
    fun number(g: Int): Int = games.getOrNull(g)?.number ?: (g + 1)

    fun game(g: Int): TranscriptGame = games.getOrElse(g) { TranscriptGame() }

    fun withGame(g: Int, game: TranscriptGame): Transcript {
        val list = games.toMutableList()
        while (list.size <= g) list += TranscriptGame()
        list[g] = game
        return copy(games = list)
    }

    /** [turn] in place of turn [k] of game [g], or added when [k] is past the last one. The stamp it had stays unless [turn] has one. */
    fun put(g: Int, k: Int, turn: Turn): Transcript {
        val game = game(g)
        val turns = game.turns.toMutableList()
        if (k < turns.size) turns[k] = turn.copy(end = turn.end ?: turns[k].end) else turns += turn
        return withGame(g, game.copy(turns = turns))
    }

    fun insert(g: Int, k: Int, turn: Turn): Transcript {
        val game = game(g)
        return withGame(g, game.copy(turns = game.turns.toMutableList().also { it.add(k.coerceIn(0, it.size), turn) }))
    }

    fun delete(g: Int, k: Int): Transcript {
        val game = game(g)
        return withGame(g, game.copy(turns = game.turns.filterIndexed { i, _ -> i != k }))
    }

    /** Game [g] from turn [k] on is taken away; with [k] = 0 the whole game and those after it. */
    fun deleteFrom(g: Int, k: Int): Transcript =
        if (k == 0 && g > 0) copy(games = games.take(g))
        else withGame(g, game(g).copy(turns = game(g).turns.take(k)))

    /** The last turn entered is taken back, in the game before if nothing has been entered in the current one. */
    fun withoutLastTurn(): Transcript {
        var list = games
        while (list.size > 1 && list.last().turns.isEmpty()) list = list.dropLast(1)
        val last = list.lastOrNull() ?: return this
        return copy(games = list.dropLast(1) + last.copy(turns = last.turns.dropLast(1)))
    }

    /** With an empty game to enter into, once the last one is over (and the match, if it is one, is not). */
    fun withOpenGame(): Transcript {
        val replay = replay()
        return if (games.isEmpty() || (replay.games.last().over && replay.winner == null)) copy(games = games + TranscriptGame()) else this
    }

    // ---- the video -------------------------------------------------------------------

    /** Where turn [k] of game [g] starts: the latest end stamped before it, else the start of the video. */
    fun startOf(g: Int, k: Int): Stamp {
        for (i in g downTo 0) {
            val game = game(i)
            val turns = if (i == g) game.turns.take(k) else game.turns
            turns.lastOrNull { it.end != null }?.let { return it.end!! }
            // A game's own start, set by hand: after anything in the games before.
            game.start?.let { return it }
        }
        return Stamp(0, 0)
    }

    /** The turn (game, index) the video shows at [at]: the last stamped one that starts at or before it. */
    fun turnAt(at: Stamp): Pair<Int, Int>? {
        var found: Pair<Int, Int>? = null
        var best: Stamp? = null
        for ((g, game) in games.withIndex()) for ((k, turn) in game.turns.withIndex()) {
            val end = turn.end ?: continue
            val start = startOf(g, k)
            if (start <= at && at < end) return g to k
            if (start <= at && (best == null || start >= best)) { best = start; found = g to k }
        }
        return found
    }

    /** The files changed to [newFiles]: stamps follow their file, and those on a removed file are dropped. */
    fun withFiles(newFiles: List<String>): Transcript {
        val map = files.map { newFiles.indexOf(it) }
        fun move(s: Stamp?): Stamp? = s?.let { map.getOrNull(it.file)?.takeIf { i -> i >= 0 }?.let { i -> it.copy(file = i) } }
        // Stamps made before any file was chosen (there are none to follow) are kept as they are.
        if (files.isEmpty()) return copy(files = newFiles)
        return copy(
            files = newFiles,
            games = games.map { g -> g.copy(start = move(g.start), turns = g.turns.map { it.copy(end = move(it.end)) }) },
        )
    }

    // ---- replaying -------------------------------------------------------------------

    fun replay(): Replay {
        val out = mutableListOf<GameReplay>()
        var score = listOf(0, 0)
        var crawfordDone = false
        var winner: Int? = null
        val rules = rules
        for (game in games) {
            game.score?.let { score = it }
            val crawfordGame = !rules.isMoney && rules.crawford && !crawfordDone && score.any { it == rules.length - 1 }
            if (!rules.isMoney && score.any { it == rules.length - 1 }) crawfordDone = true
            var state = GameState(crawford = crawfordGame)
            val before = mutableListOf<GameState>()
            var problem: String? = null
            var broken: Int? = null
            for ((k, turn) in game.turns.withIndex()) {
                before += state
                try {
                    state = TurnRules.apply(state, turn, rules, score, next = game.turns.getOrNull(k + 1))
                } catch (e: IllegalArgumentException) {
                    broken = k
                    problem = e.message
                    break
                }
            }
            out += GameReplay(state, before, broken, problem, score, crawfordGame)
            val r = state.result
            if (r != null && broken == null) {
                score = score.toMutableList().also { it[r.winner] += r.points }
                if (!rules.isMoney && score[r.winner] >= rules.length) winner = r.winner
            }
        }
        resigned?.takeIf { !rules.isMoney && winner == null }?.let { winner = Player.other(it) }
        return Replay(out, score, winner)
    }

    /**
     * The match for the library ([MatImport.ImportedMatch]), the user's side as [Player.HUMAN]. Only finished games go in,
     * numbered as they are here; a turn that does not fit stops it.
     */
    fun imported(startedAt: Long? = null): MatImport.ImportedMatch {
        val t = if (you == Player.CPU) flipped() else this
        val replay = t.replay()
        replay.games.forEachIndexed { g, r ->
            r.broken?.let { throw MatImport.FormatException("Game ${t.number(g)}, turn ${it + 1}: ${r.problem}") }
        }
        val gaveUp = t.resigned?.takeIf { !rules.isMoney }
        val games = t.libraryGames(replay)
        if (games.isEmpty()) throw MatImport.FormatException("No game is finished yet.")
        val last = games.last()
        val result = last.state.result!!
        val score = last.score.toMutableList().also { it[result.winner] += result.points }
        val winner = gaveUp?.let { Player.other(it) } ?: result.winner.takeIf { !rules.isMoney && score[it] >= rules.length }
        return MatImport.ImportedMatch(rules, t.names, startedAt, games, score, winner)
    }

    /**
     * The games of [replay] that the library gets: the finished ones, numbered as they are here. A match given up with none
     * finished keeps the one under way, resigned, or there would be nothing to save.
     */
    private fun libraryGames(replay: Replay): List<MatImport.ImportedGame> {
        val games = replay.games.mapIndexedNotNull { g, r ->
            if (r.state.result == null) null else MatImport.ImportedGame(number(g), r.score, r.state)
        }
        val gaveUp = resigned?.takeIf { !rules.isMoney }
        if (games.isNotEmpty() || gaveUp == null) return games
        val r = replay.games.last()
        val state = TurnRules.apply(r.state, Turn(TurnKind.RESIGN, gaveUp, resign = WinType.SINGLE), rules, r.score)
        return listOf(MatImport.ImportedGame(number(replay.games.lastIndex), r.score, state))
    }

    /** The same match seen from the other side of the board: the players change places. */
    fun flipped(): Transcript = copy(
        names = names.reversed(),
        you = if (you < 0) you else Player.other(you),
        resigned = resigned?.let { Player.other(it) },
        games = games.map { g ->
            g.copy(score = g.score?.reversed(), turns = g.turns.map { t ->
                // A player's moves are in their own numbering, so only who made them changes (and an illegal play's board).
                t.copy(player = Player.other(t.player), illegal = t.illegal?.let { it.copy(after = it.after.swapped()) })
            })
        },
    )

    companion object {
        /** The turns of a finished or unfinished game, as they can be entered again. */
        fun turnsOf(game: GameState): List<Turn> {
            val turns = mutableListOf<Turn>()
            var plays = 0
            for (d in game.decisions) {
                val kind = when (d.kind) {
                    DecisionKind.CHECKER -> TurnKind.ROLL
                    DecisionKind.DOUBLE -> TurnKind.DOUBLE
                    DecisionKind.TAKE -> TurnKind.TAKE
                    DecisionKind.PASS -> TurnKind.DROP
                    DecisionKind.BEAVER, DecisionKind.RACCOON -> TurnKind.BEAVER
                    DecisionKind.NO_DOUBLE, DecisionKind.NO_RACCOON -> continue
                }
                if (kind == TurnKind.ROLL) plays++
                turns += Turn(
                    kind, d.player, dice = d.dice.takeIf { kind == TurnKind.ROLL },
                    move = d.move.takeIf { kind == TurnKind.ROLL && d.illegal == null }, illegal = d.illegal,
                )
            }
            val result = game.result
            if (result != null && result.resigned) {
                // A roll without a play: the player resigned after rolling.
                if (game.rolls.size > plays) game.rolls.last().let { turns += Turn(TurnKind.ROLL, it.player, dice = it.dice) }
                turns += Turn(TurnKind.RESIGN, Player.other(result.winner), resign = result.type)
            }
            return turns
        }

        /** A saved game of the library. */
        data class SavedGame(val number: Int, val score: List<Int>, val state: GameState)

        /** A saved match as a transcript: [names] and [you] as the library has them ([Player.HUMAN] at the bottom). */
        fun of(games: List<SavedGame>, names: List<String>, you: Int, rules: MatchRules, resigned: Int? = null): Transcript {
            var t = Transcript(
                names = names, you = you, length = rules.length, crawford = rules.crawford, jacoby = rules.jacoby,
                games = games.mapIndexed { i, g -> TranscriptGame(turnsOf(g.state), number = g.number.takeIf { it != i + 1 }) }
                    .ifEmpty { listOf(TranscriptGame()) },
            )
            t = t.copy(resigned = resigned)
            // Scores that do not follow from the games before are kept as the match has them.
            for ((i, g) in games.withIndex()) {
                if (t.replay().games[i].score != g.score) t = t.withGame(i, t.games[i].copy(score = g.score))
            }
            return t
        }

        /**
         * What the library holds of [t], without the video: to tell whether a saved match has to be written again, and whether
         * a kept transcript is that match's. So finished games only, the user at the bottom, and the rules as they count
         * (match play keeps no Jacoby).
         */
        fun moves(t: Transcript): List<Any> {
            val x = if (t.you == Player.CPU) t.flipped() else t
            val games = x.libraryGames(x.replay()).map { Triple(it.number, it.score, turnsOf(it.state)) }
            // Not the rules as a whole: the library keeps nothing about beavers.
            return listOf(x.names, x.you, x.length, x.rules.jacoby, x.rules.crawford, x.resigned.takeIf { x.length > 0 } ?: -1, games)
        }

        /**
         * The turn that shows decision [index] of [decisions]: decisions and turns go one for one, except that "no double"
         * belongs to the roll after it.
         */
        fun turnOfDecision(decisions: List<DecisionRecord>, index: Int): Int =
            decisions.take(index).count { it.kind != DecisionKind.NO_DOUBLE && it.kind != DecisionKind.NO_RACCOON }

        /** The decision shown for turn [turn]: the one [turnOfDecision] maps to it, not a "no double" if there is another. */
        fun decisionOfTurn(decisions: List<DecisionRecord>, turn: Int): Int? {
            val at = decisions.indices.filter { turnOfDecision(decisions, it) == turn }
            return at.lastOrNull()
        }
    }
}

/** The same position with the two players' checkers changed over. */
private fun Board.swapped(): Board = toList().let { Board.fromList(it.subList(25, 50) + it.subList(0, 25)) }

/** [before] holds the state before each turn that was replayed (up to and including [broken]). */
data class GameReplay(
    val state: GameState,
    val before: List<GameState>,
    val broken: Int?,
    val problem: String?,
    /** The score before the game, by player index. */
    val score: List<Int>,
    val crawford: Boolean,
) {
    val over: Boolean get() = state.result != null && broken == null
}

data class Replay(val games: List<GameReplay>, val score: List<Int>, val winner: Int?)

/** One turn applied to a game, recording the decisions as [MatImport] does. */
object TurnRules {

    /** [next] is the turn after this one (a roll without a play must be followed by a resignation). */
    fun apply(game: GameState, turn: Turn, rules: MatchRules, score: List<Int>, next: Turn? = null): GameState {
        var g = game
        val who = turn.player
        require(g.phase != Phase.OVER) { "the game is already over." }
        fun record(by: Int, kind: DecisionKind, dice: Dice? = null, move: Move? = null, illegal: IllegalPlay? = null) {
            g = g.record(
                DecisionRecord(
                    player = by, kind = kind, board = g.board, cube = g.cube, score = score, crawford = g.crawford, dice = dice,
                    move = move, beavers = kind != DecisionKind.CHECKER && rules.beaversAllowed, pending = true, illegal = illegal,
                ),
            )
        }
        when (turn.kind) {
            TurnKind.ROLL -> {
                val dice = requireNotNull(turn.dice) { "a roll without dice." }
                when (g.phase) {
                    Phase.OPENING -> {
                        require(!dice.isDouble) { "a tied opening roll is rolled again." }
                        val (high, low) = dice.highFirst
                        g = if (who == Player.HUMAN) g.openingRoll(high, low) else g.openingRoll(low, high)
                    }
                    Phase.PRE_ROLL, Phase.BEAVERED -> {
                        if (g.phase == Phase.BEAVERED) g = g.acceptBeaver()
                        require(g.turn == who) { "it is the other player's roll." }
                        if (g.mayDouble(rules, score)) record(who, DecisionKind.NO_DOUBLE)
                        g = g.roll(dice)
                    }
                    else -> throw IllegalArgumentException("the double has not been answered.")
                }
                require(g.turn == who) { "it is the other player's roll." }
                turn.illegal?.let { play ->
                    record(who, DecisionKind.CHECKER, dice, null, play)
                    return g.moveTo(play.after, rules)
                }
                val move = turn.move
                if (move == null) {
                    require(next?.kind == TurnKind.RESIGN) { "the roll has no play." }
                    return g
                }
                val legal = MoveGenerator.legalMoves(g.board, who, dice.d1, dice.d2).filter { !it.isEmpty }
                if (move.isEmpty) {
                    require(legal.isEmpty()) { "$dice can be played here." }
                } else {
                    val after = runCatching { g.board.applyMove(who, move) }.getOrNull()
                    require(after != null && legal.any { g.board.applyMove(who, it) == after }) { "the play is not legal for $dice here." }
                }
                record(who, DecisionKind.CHECKER, dice, move)
                return g.move(move, rules)
            }
            TurnKind.DOUBLE -> {
                require(g.phase == Phase.PRE_ROLL || g.phase == Phase.BEAVERED) { "a double is made before rolling." }
                if (g.phase == Phase.BEAVERED) g = g.acceptBeaver()
                require(g.turn == who) { "it is the other player's turn." }
                require(g.mayDouble(rules, score)) { "the cube cannot be turned here." }
                record(who, DecisionKind.DOUBLE)
                return g.double()
            }
            TurnKind.TAKE -> {
                require(g.phase == Phase.DOUBLED && g.responder == who) { "there is no double to take." }
                record(who, DecisionKind.TAKE)
                return g.take()
            }
            TurnKind.DROP -> {
                require(g.phase == Phase.DOUBLED && g.responder == who) { "there is no double to drop." }
                record(who, DecisionKind.PASS)
                return g.pass()
            }
            TurnKind.BEAVER -> when {
                g.phase == Phase.DOUBLED && rules.beaversAllowed && g.responder == who -> {
                    record(who, DecisionKind.BEAVER)
                    return g.beaver(raccoons = true)
                }
                g.phase == Phase.BEAVERED && g.turn == who -> {
                    record(who, DecisionKind.RACCOON)
                    return g.raccoon()
                }
                else -> throw IllegalArgumentException("there is no double to beaver.")
            }
            TurnKind.RESIGN -> {
                val type = requireNotNull(turn.resign) { "a resignation without its kind." }
                // What was agreed at the table counts, but for the Jacoby rule.
                val winner = Player.other(who)
                val result = if (rules.isMoney && rules.jacoby) Resignation.result(winner, type, g.cube, rules)
                else GameResult(winner, type, g.cube.value * type.multiplier, resigned = true)
                return g.copy(phase = Phase.OVER, dice = null, result = result)
            }
        }
    }
}
