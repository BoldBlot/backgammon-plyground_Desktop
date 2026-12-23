package com.boldblot.backgammonplyground.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CrossoversTest {
    @Test
    fun theStartingPosition() {
        // Two checkers on the 24 point (3 quarters each), five on the 13 (2 each), three on the 8 (1 each).
        val board = PositionIds.parseXgid("XGID=-b----E-C---eE---c-e----B-:0:0:1:00:0:0:0:0:10").board
        assertEquals(2 * 3 + 5 * 2 + 3, RaceCounts.crossovers(board, Player.HUMAN))
        assertEquals(19, RaceCounts.crossovers(board, Player.CPU))
    }
}
