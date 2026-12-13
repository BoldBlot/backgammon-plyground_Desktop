package com.boldblot.backgammonplyground.ui.board

import com.boldblot.backgammonplyground.core.CpuLevel
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.DecisionRecord
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.Phase
import com.boldblot.backgammonplyground.core.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerStripsTest {
    private fun mark(phase: Phase, turn: Int = Player.CPU) = TurnMark.of(GameState(turn = turn, phase = phase))

    @Test fun `the player to act is marked, and the one doubled is asked`() {
        assertEquals(TurnMark(Player.CPU), mark(Phase.PRE_ROLL))
        assertEquals(TurnMark(Player.CPU), mark(Phase.MOVING))
        assertEquals(TurnMark(Player.HUMAN, answer = true), mark(Phase.DOUBLED))
        assertEquals(TurnMark(Player.CPU), mark(Phase.BEAVERED))
        assertNull(mark(Phase.OPENING))
        assertNull(mark(Phase.OVER))
    }

    @Test fun `an earlier decision on show takes the mark`() {
        val g = GameState(turn = Player.CPU, phase = Phase.MOVING)
        val take = DecisionRecord(player = Player.HUMAN, kind = DecisionKind.TAKE, board = g.board, cube = g.cube, score = listOf(0, 0), crawford = false)
        assertEquals(TurnMark(Player.HUMAN, answer = true), TurnMark.of(g, take))
        assertEquals(TurnMark(Player.HUMAN), TurnMark.of(g, take.copy(kind = DecisionKind.DOUBLE)))
    }

    @Test fun `names at the bottom and the top`() {
        assertEquals("Ann" to "Computer", matchNames(null, "Ann"))
        assertEquals("Ann" to "PureTD World Class", matchNames(Opponent.key(CpuLevel.WORLD_CLASS, null), "Ann"))
        assertEquals("Ann" to "Bob", matchNames(Opponent.imported("Bob"), "Ann"))
        assertEquals("Player", shownPlayerName("  "))
        assertEquals("Ann" to "Bob", matchNames(Opponent.watched("Ann", "Bob"), "Cleo"))
    }

    @Test fun `scores as out of the length, as away, and net in an unlimited game`() {
        assertEquals("3/7", scoreText(7, listOf(3, 5), Player.HUMAN, away = false))
        assertEquals("2-away", scoreText(7, listOf(3, 5), Player.CPU, away = true))
        assertEquals("+2", scoreText(0, listOf(1, 3), Player.CPU, away = true))
        assertEquals("-2", scoreText(0, listOf(1, 3), Player.HUMAN, away = false))
    }
}
