package com.boldblot.backgammonplyground.ui.shell

import com.boldblot.backgammonplyground.ToolbarIcons
import com.boldblot.backgammonplyground.ViewPrefs
import java.util.Properties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatusLineTest {
    private val start = "XGID=-b----E-C---eE---c-e----B-:0:0:1:00:3:2:0:7:10"

    @Test
    fun aPositionsLineHasPipsAndScore() {
        assertEquals("Pips 167 – 167  ·  3 – 2 to 7", positionLine(start, pips = true))
        assertEquals("3 – 2 to 7", positionLine(start, pips = false))
        assertEquals("3 – 2 to 7, Crawford", positionLine("XGID=-b----E-C---eE---c-e----B-:0:0:1:00:3:2:1:7:10", pips = false))
        assertEquals("Money", positionLine("XGID=-b----E-C---eE---c-e----B-:0:0:1:00:0:0:0:0:10", pips = false))
        assertNull(positionLine("not a position", pips = true))
    }

    @Test
    fun theViewsChoicesAreRemembered() {
        val s = ViewPrefs.Saved(
            panel = false, toolbar = false, ownWindows = setOf("library", "statistics"), toolbarIcons = ToolbarIcons.LARGE, toolbarNames = false, hints = false,
            panelWidths = mapOf("MATCH" to 530, "PLAY" to 360), recent = listOf(12L, 3L),
        )
        assertEquals(s, ViewPrefs.read(ViewPrefs.write(s)))
        assertEquals("a file of an older version", ViewPrefs.Saved(panel = false), ViewPrefs.read(Properties().also { it["panel"] = "false"; it["toolbar"] = "true" }))
    }
}
