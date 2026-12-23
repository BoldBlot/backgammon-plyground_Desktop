package com.boldblot.backgammonplyground.ui.stats

import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsLogicTest {
    private fun match(id: Long, imported: Boolean, inStats: Boolean, level: String = Opponent.imported("Anna"), status: Int = MatchStatus.FINISHED) =
        MatchEntity(
            id = id, startedAt = id, length = 5, cpuLevel = level, useCube = true, jacoby = false, crawford = true,
            status = status, games = if (status == MatchStatus.FINISHED) 3 else 0, inStats = inStats, imported = imported,
        )

    @Test fun noMatches() {
        val g = statsGate(emptyList())
        assertTrue(g.blocked)
        assertEquals("Play or import a match and its numbers show here.", g.blockText())
    }

    @Test fun onlyUncountedImportsBlock() {
        val g = statsGate(listOf(
            match(1, imported = true, inStats = false),
            match(2, imported = true, inStats = false, level = Opponent.watched("Anna", "Ben")),
        ))
        assertTrue(g.blocked)
        assertEquals(listOf(1L), g.uncounted)
        assertEquals("1 imported match is not counted in your statistics.", g.blockText())
    }

    @Test fun someCountSoNoBlock() {
        val g = statsGate(listOf(match(1, imported = true, inStats = false), match(2, imported = false, inStats = true)))
        assertFalse(g.blocked)
        assertEquals(listOf(1L), g.uncounted)
    }

    @Test fun aMatchJustStartedDoesNotCount() {
        val g = statsGate(listOf(
            match(1, imported = true, inStats = false),
            match(2, imported = false, inStats = true, status = MatchStatus.IN_PROGRESS),
        ))
        assertTrue(g.blocked)
    }

    @Test fun plural() = assertEquals("4 imported matches are not counted", uncountedText(4))

    @Test fun ratings() {
        assertEquals(listOf("Against the computer", "All matches"), ratingFigures(1500.0, 0, 1517.0, 12).map { it.name })
        assertEquals(listOf("All matches"), ratingFigures(null, null, 1517.0, 12).map { it.name })
        assertEquals(listOf("Against the computer"), ratingFigures(1500.0, 0, null, null).map { it.name })
    }
}
