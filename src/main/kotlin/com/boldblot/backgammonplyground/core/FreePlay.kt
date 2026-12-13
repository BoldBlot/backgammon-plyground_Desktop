package com.boldblot.backgammonplyground.core

/**
 * Plays entered into a transcription as they happened at the table, legal or not: typed out (as XG's "Enter illegal
 * move"), or read off a board set up by hand. One that the dice do allow is kept as an ordinary move.
 */
object FreePlay {

    /**
     * [text] ("8/5 6/5", bar or 25, off or 0) played by [player] on [board]. Only the starting point is checked: each
     * step needs a checker of [player] there. Throws [IllegalArgumentException] with a message to show.
     */
    fun typed(board: Board, player: Int, dice: Dice, text: String): Turn {
        val written = try {
            MatImport.steps(text)
        } catch (e: MatImport.FormatException) {
            throw IllegalArgumentException("Write the play as 8/5 6/5 (bar or 25, off or 0).")
        }
        require(written.isNotEmpty()) { "Write the play as 8/5 6/5 (bar or 25, off or 0)." }
        val steps = written.map { (from, to) ->
            require(from > 0 && to < 25) { "A checker cannot go from off the board or onto the bar." }
            LooseStep(from - 1, if (to == 0) OFF else to - 1)
        }
        var after = board
        for (s in steps) {
            require(after.count(player, s.from) > 0) { "There is no checker on ${if (s.from == BAR) "the bar" else "point ${s.from + 1}"}." }
            after = after.applyLooseStep(player, s)
        }
        return turn(board, player, dice, after, steps)
    }

    /** The turn that left [after]. */
    fun edited(board: Board, player: Int, dice: Dice, after: Board): Turn {
        // The steps are kept only if they do explain the board; if not, the board alone says what happened.
        val steps = SnowieIllegalPlay.steps(board, after, player)
        val explains = runCatching { steps.fold(board) { b, s -> b.applyLooseStep(player, s) } }.getOrNull() == after
        return turn(board, player, dice, after, if (explains) steps else emptyList())
    }

    private fun turn(board: Board, player: Int, dice: Dice, after: Board, steps: List<LooseStep>): Turn {
        val legal = MoveGenerator.legalMoves(board, player, dice.d1, dice.d2).filter { !it.isEmpty }
        val move = if (legal.isEmpty()) Move.NONE.takeIf { after == board } else legal.firstOrNull { board.applyMove(player, it) == after }
        return Turn(TurnKind.ROLL, player, dice = dice, move = move, illegal = if (move == null) IllegalPlay(steps, after) else null)
    }

    /** The rolls [player] cannot play any part of on [board]. */
    fun fanRolls(board: Board, player: Int): List<Dice> = buildList {
        for (high in 6 downTo 1) for (low in high downTo 1) {
            if (MoveGenerator.legalMoves(board, player, high, low).all { it.isEmpty }) add(Dice(high, low))
        }
    }
}
