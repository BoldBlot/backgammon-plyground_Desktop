package com.boldblot.backgammonplyground.core

import org.junit.Assert.assertEquals
import org.junit.Test

/** Several plays evaluated together at a chosen depth: their values replace the old ones, the others are kept. */
class EvaluatedPlaysTest {
    private val probs = listOf(0.5f, 0.1f, 0.0f, 0.1f, 0.0f)
    private val moves = listOf(
        Move(listOf(Step(23, 20))), Move(listOf(Step(12, 7))), Move(listOf(Step(12, 9))), Move(listOf(Step(5, 2))),
    )
    private val two = Depth(2, MoveFilter.WIDE).code
    private val three = Depth(3, MoveFilter.WIDE).code
    private val before = CheckerAnalysis(
        candidates = listOf(0.30f, 0.20f, 0.10f, 0.00f).mapIndexed { i, eq -> Candidate(moves[i], eq, probs, two) },
        playedIndex = 2, playedEquity = 0.10f, bestEquity = 0.30f, worstEquity = 0.00f, legalMoves = 4, plies = two,
    )

    @Test
    fun theEvaluatedPlaysGetTheChosenDepthAndTheOthersKeepTheirs() {
        val after = before.withValues(Board.INITIAL, Player.HUMAN, listOf(Candidate(moves[1], 0.25f, probs, three), Candidate(moves[2], 0.28f, probs, three)))
        // The deeper searches lead, each depth by equity.
        assertEquals(listOf(moves[2], moves[1], moves[0], moves[3]), after.candidates.map { it.move })
        assertEquals(listOf(three, three, two, two), after.candidates.map { it.plies })
        assertEquals(listOf(0.28f, 0.25f, 0.30f, 0.00f), after.candidates.map { it.equity })
        assertEquals(0.28f, after.bestEquity, 0f)
        assertEquals(0.00f, after.worstEquity, 0f)
        // The play made is still the same play.
        assertEquals(0, after.playedIndex)
    }

    @Test
    fun plays_at_the_same_depth_are_ordered_by_their_new_values() {
        val after = before.withValues(Board.INITIAL, Player.HUMAN, listOf(Candidate(moves[3], 0.35f, probs, two)))
        assertEquals(listOf(moves[3], moves[0], moves[1], moves[2]), after.candidates.map { it.move })
        assertEquals(0.35f, after.bestEquity, 0f)
        assertEquals(3, after.playedIndex)
    }
}
