package com.boldblot.backgammonplyground.ui.review

import com.boldblot.backgammonplyground.core.GameAnalytics
import com.boldblot.backgammonplyground.core.GameResult
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PlayerDiceStats
import com.boldblot.backgammonplyground.core.PlayerSummaryStats
import com.boldblot.backgammonplyground.core.WinType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SummarySheetTest {

    private fun game(
        number: Int,
        scoreBefore: List<Int>,
        winner: Int,
        points: Int,
        youDecisions: Int = 10,
        youError: Double = 0.10,
        cpuDecisions: Int = 10,
        cpuError: Double = 0.20,
    ) = GameAnalytics(
        gameNumber = number,
        scoreBefore = scoreBefore,
        result = GameResult(winner, if (points > 1) WinType.GAMMON else WinType.SINGLE, points),
        finalCube = 1,
        crawford = false,
        playerStats = listOf(
            PlayerSummaryStats(checkerDecisions = youDecisions, checkerError = youError),
            PlayerSummaryStats(checkerDecisions = cpuDecisions, checkerError = cpuError),
        ),
        dice = listOf(PlayerDiceStats(), PlayerDiceStats()),
        totalDice = PlayerDiceStats(),
        halfMoves = emptyList(),
        luckRolls = emptyList(),
        luckAdjusted = null,
        hasRecords = true,
    )

    @Test
    fun `game menu labels format game number, score before, result and PRs`() {
        val entry = formatGameMenuEntry(
            game(number = 3, scoreBefore = listOf(2, 1), winner = Player.HUMAN, points = 2),
            youLabel = "You",
            cpuLabel = "Computer",
        )
        assertEquals(3, entry.gameNumber)
        assertEquals("Game 3 · 2-1 · You +2", entry.title)
        assertEquals("PR You 5.00 / Computer 10.00", entry.subtitle)

        val noDecisions = formatGameMenuEntry(
            game(number = 1, scoreBefore = listOf(0, 0), winner = Player.CPU, points = 1, youDecisions = 0, cpuDecisions = 0),
            youLabel = "Alice",
            cpuLabel = "Bob",
        )
        assertEquals("Game 1 · 0-0 · Bob +1", noDecisions.title)
        assertEquals("PR Alice — / Bob —", noDecisions.subtitle)
    }

    @Test
    fun `table text aligns the label left and the values right`() {
        val text = tableText(listOf(listOf("", "Alice", "Bob"), listOf("Rolls", "7", "1234"), listOf("Doubles ratio", "12.50%", "0")))
        assertEquals(
            "                Alice   Bob\n" +
                "Rolls               7  1234\n" +
                "Doubles ratio  12.50%     0",
            text,
        )
    }

    @Test
    fun `summary and dice tables copy with the players' names and the dice total`() {
        val g = game(number = 1, scoreBefore = listOf(0, 0), winner = Player.HUMAN, points = 1)
        val summary = summaryText(false, null, g, 7, "Alice", "Bob")!!.lines()
        assertTrue(summary.first().trim().startsWith("Alice"))
        assertTrue(summary.first().endsWith("Bob"))
        assertTrue(summary.any { it.startsWith("Performance Rating") && it.contains("5.00") && it.endsWith("10.00") })
        assertNull(summaryText(false, null, null, 7, "Alice", "Bob"))

        val dice = diceText(PlayerDiceStats(rolls = 3), PlayerDiceStats(rolls = 4), PlayerDiceStats(rolls = 7), "Alice", "Bob").lines()
        assertEquals(listOf("Statistic", "Alice", "Bob", "Total"), dice[0].split(Regex("\\s{2,}")))
        assertEquals(listOf("Total Dice", "3", "4", "7"), dice[1].split(Regex("\\s{2,}")))
    }

    @Test
    fun theWheelGoesOneGameForEachNotch() {
        assertEquals(1 to 0f, wheelStep(0f, 1f))
        assertEquals(-1 to 0f, wheelStep(0f, -3f))
        assertEquals(0 to 0.5f, wheelStep(0f, 0.5f))
        assertEquals(1 to 0f, wheelStep(0.5f, 0.5f))
        assertEquals(0 to -0.25f, wheelStep(0.5f, -0.25f))
    }
}
