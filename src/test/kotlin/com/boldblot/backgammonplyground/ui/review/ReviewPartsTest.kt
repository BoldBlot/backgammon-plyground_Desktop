package com.boldblot.backgammonplyground.ui.review

import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.CubeState
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.DecisionRecord
import com.boldblot.backgammonplyground.core.Labels
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.ui.components.LuckSign
import com.boldblot.backgammonplyground.ui.components.luckSign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPartsTest {
    private fun d(player: Int, kind: DecisionKind = DecisionKind.CHECKER) =
        DecisionRecord(kind = kind, player = player, board = Board.INITIAL, cube = CubeState(), score = listOf(0, 0), crawford = false)

    private val me = Player.HUMAN
    private val they = Player.CPU

    @Test
    fun aTurnOfEachPlayerSharesANumber() {
        assertEquals(listOf(1, 1, 2, 2, 3), turnNumbers(listOf(d(me), d(they), d(me), d(they), d(me))))
        assertEquals("the opponent began", listOf(1, 1, 2, 2), turnNumbers(listOf(d(they), d(me), d(they), d(me))))
        assertEquals(emptyList<Int>(), turnNumbers(emptyList()))
    }

    @Test
    fun aDoubleAndItsAnswerBelongToTheDoublersTurn() {
        val game = listOf(d(me), d(they), d(me, DecisionKind.DOUBLE), d(they, DecisionKind.TAKE), d(me), d(they))
        assertEquals(listOf(1, 1, 2, 2, 2, 2), turnNumbers(game))
        // The other player doubles: still their half of turn 1.
        assertEquals(listOf(1, 1, 1, 1, 2), turnNumbers(listOf(d(me), d(they, DecisionKind.DOUBLE), d(me, DecisionKind.TAKE), d(they), d(me))))
    }

    @Test
    fun upAndDownStayInTheList() {
        assertEquals("nothing picked: from the play made", 3, stepCandidate(null, played = 2, by = 1, count = 20, shown = 8))
        assertEquals("a play made that isn't shown: the best", 0, stepCandidate(null, played = 12, by = 1, count = 20, shown = 8))
        assertEquals(1, stepCandidate(0, null, 1, 20, 8))
        assertNull(stepCandidate(0, null, -1, 20, 8))
        assertNull(stepCandidate(7, null, 1, 20, 8))
        assertNull(stepCandidate(2, null, 1, 3, 8))
        assertNull(stepCandidate(null, null, 1, 0, 8))
    }

    @Test
    fun barsGrowWithTheErrorAndStop() {
        assertEquals(0f, errorHeight(0f), 0f)
        assertTrue(errorHeight(0.02f) > 0.25f)
        assertEquals(1f, errorHeight(0.2f), 1e-4f)
        assertEquals(1f, errorHeight(1.5f), 0f)
    }

    @Test
    fun theOpponentsLuckCanBeSeenFromMySide() {
        val lucky = Labels.LUCKY + 0.001f
        val very = Labels.VERY_LUCKY + 0.001f
        assertEquals(LuckSign(true, 1), luckSign(lucky, turned = false))
        assertEquals(LuckSign(false, 1), luckSign(lucky, turned = true))
        assertEquals(LuckSign(false, 2), luckSign(-very, turned = false))
        assertEquals(LuckSign(true, 2), luckSign(-very, turned = true))
        assertNull(luckSign(0.01f, turned = true))
        assertNull(luckSign(null, turned = false))
    }
}
