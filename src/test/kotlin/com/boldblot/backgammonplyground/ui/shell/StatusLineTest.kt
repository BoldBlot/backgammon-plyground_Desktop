package com.boldblot.backgammonplyground.ui.shell

import com.boldblot.backgammonplyground.ToolbarIcons
import com.boldblot.backgammonplyground.ViewPrefs
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.core.MoveFilter
import com.boldblot.backgammonplyground.engine.WorkItem
import com.boldblot.backgammonplyground.engine.WorkKind
import java.util.Properties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatusLineTest {
    private val start = "XGID=-b----E-C---eE---c-e----B-:0:0:1:00:3:2:0:7:10"

    @Test
    fun aPositionsLineHasPipsAndScore() {
        assertEquals("Even race  ·  3 – 2 to 7", positionLine(start, pips = true))
        assertEquals("3 – 2 to 7", positionLine(start, pips = false))
        assertEquals("3 – 2 to 7, Crawford", positionLine("XGID=-b----E-C---eE---c-e----B-:0:0:1:00:3:2:1:7:10", pips = false))
        assertEquals("Money", positionLine("XGID=-b----E-C---eE---c-e----B-:0:0:1:00:0:0:0:0:10", pips = false))
        assertNull(positionLine("not a position", pips = true))
    }

    @Test
    fun aPositionWrittenFromTheOpponentsSideIsTurnedRound() {
        // Both back checkers of the side at the bottom are a pip further on.
        val id = "XGID=-b----E-C---eE---c-e---B--:0:0:1:00:3:2:0:7:10"
        val mine = positionLine(id, pips = true)!!
        val theirs = positionLine(id, pips = true, flipped = true)!!
        assertEquals("3 – 2 to 7", mine.substringAfter("·  "))
        assertEquals("2 – 3 to 7", theirs.substringAfter("·  "))
        assertEquals("You lead by 2" to "You trail by 2", mine.substringBefore("  ·") to theirs.substringBefore("  ·"))
    }

    @Test
    fun theRaceIsSaidFromTheUsersSide() {
        assertEquals("You lead by 9", pipLine(158, 167))
        assertEquals("You trail by 9", pipLine(167, 158))
    }

    @Test
    fun theLevelsSayTheCubesOnlyWhereItDiffers() {
        assertEquals("3-ply, fast", levelLine(Depth(3, MoveFilter.FAST), Depth(3, MoveFilter.FAST)))
        assertEquals("3-ply, fast · cube 4-ply", levelLine(Depth(3, MoveFilter.FAST), Depth(4)))
    }

    @Test
    fun allTheBackgroundAnalysisIsOneCount() {
        fun job(key: String, kind: WorkKind, left: Int, total: Int) = WorkItem(key, kind, key, left, total) {}
        assertNull(analysisCount(emptyList(), 5, 5, null))
        val jobs = listOf(job("match-1", WorkKind.MATCH, 30, 100), job("set-2", WorkKind.SET, 10, 20), job("quiz", WorkKind.QUIZ, 7, 9))
        assertEquals("80 of 120, the quiz's look-ahead left out", 80 to 120, analysisCount(jobs, 0, 0, null))
        assertEquals(80 + 2 + 4 to 120 + 5 + 10, analysisCount(jobs, 2, 5, 4 to 10))
    }

    @Test
    fun theViewsChoicesAreRemembered() {
        val s = ViewPrefs.Saved(
            panel = false, toolbar = false, ownWindows = setOf("library", "statistics"), toolbarIcons = ToolbarIcons.LARGE, toolbarNames = false, hints = false,
            panelWidths = mapOf("MATCH" to 530, "PLAY" to 360), recent = listOf(12L, 3L),
            lastTabs = encodeTabs(listOf(SavedTab("review/3?game=2&decision=14", "Sunday | final", true))), toolsOut = setOf("race"),
        )
        assertEquals(s, ViewPrefs.read(ViewPrefs.write(s)))
        assertEquals("a file of an older version", ViewPrefs.Saved(panel = false), ViewPrefs.read(Properties().also { it["panel"] = "false"; it["toolbar"] = "true" }))
    }
}
