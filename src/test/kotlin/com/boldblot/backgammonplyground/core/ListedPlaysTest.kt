package com.boldblot.backgammonplyground.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** The quiz's list of all moves ([CheckerAnalysis.listing]) and the rows that join an analysis before Evaluate ([CheckerAnalysis.holding]). */
class ListedPlaysTest {
    private fun move(from: Int, to: Int) = Move(listOf(Step(from, to)))
    private fun candidate(from: Int, equity: Float, plies: Int) =
        Candidate(move(from, from - 3), equity, emptyList(), plies)
    private val board = Board.INITIAL
    private val kept = CheckerAnalysis(
        listOf(candidate(12, 0.3f, 3), candidate(7, 0.1f, 3)), playedIndex = 1, playedEquity = 0.1f, bestEquity = 0.3f, worstEquity = 0.1f,
        legalMoves = 3, plies = 3,
    )
    private val all = listOf(candidate(5, 0.5f, 1), candidate(12, 0.4f, 1), candidate(7, 0.2f, 1))

    @Test
    fun `the list holds every play, the kept ones with their values and first`() {
        val list = kept.listing(board, Player.HUMAN, all)
        assertEquals(listOf(0.3f, 0.1f, 0.5f), list.candidates.map { it.equity })
        assertEquals(1, list.playedIndex)
        assertEquals(0.3f, list.bestEquity)
    }

    @Test
    fun `an analysis that already holds them all is unchanged`() {
        assertSame(kept, kept.listing(board, Player.HUMAN, all.drop(1)))
    }

    @Test
    fun `only the rows not held join before they are searched`() {
        val joined = kept.holding(board, Player.HUMAN, listOf(all[0], all[1]))
        assertEquals(listOf(0.3f, 0.1f, 0.5f), joined.candidates.map { it.equity })
        assertSame(kept, kept.holding(board, Player.HUMAN, listOf(all[1])))
    }
}
