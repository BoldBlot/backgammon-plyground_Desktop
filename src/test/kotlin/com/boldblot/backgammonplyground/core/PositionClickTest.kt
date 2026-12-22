package com.boldblot.backgammonplyground.core

import com.boldblot.backgammonplyground.ui.position.PositionViewModel.Companion.clicked
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The clicks of position setup: the left button places the bottom player's checkers, the right one the top player's. */
class PositionClickTest {
    private val empty = Board.fromSides(IntArray(25), IntArray(25))

    @Test
    fun eachButtonPlacesItsOwnCheckersAndReplacesTheOthers() {
        val mine = clicked(empty, 5, 2, Player.HUMAN, Player.HUMAN).board
        assertEquals(3, mine.count(Player.HUMAN, 5))
        val theirs = clicked(mine, 5, 1, Player.HUMAN, Player.CPU).board
        assertEquals(0, theirs.count(Player.HUMAN, 5))
        assertEquals(2, theirs.count(Player.CPU, 18))
        assertEquals(1, clicked(theirs, 5, 1, Player.HUMAN, Player.CPU).board.count(Player.CPU, 18))
    }

    @Test
    fun theBarHalfSaysWhoseAndNoMoreThanFifteenFit() {
        val bar = clicked(empty, BAR, 0, Player.CPU, Player.HUMAN).board
        assertEquals(1, bar.bar(Player.CPU))
        var full = empty
        for (p in 0..2) full = clicked(full, p, 4, Player.HUMAN, Player.HUMAN).board
        val over = clicked(full, 3, 0, Player.HUMAN, Player.HUMAN)
        assertTrue(over.capped)
        assertEquals(0, over.board.count(Player.HUMAN, 3))
    }
}
