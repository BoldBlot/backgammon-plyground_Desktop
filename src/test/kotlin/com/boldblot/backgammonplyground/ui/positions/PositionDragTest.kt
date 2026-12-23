package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PositionDragTest {
    private val names = mapOf(1L to "Checker", 2L to "Races")
    private fun drag(ids: Set<Long>) = PositionDrag().apply { positions = ids; targets[1] = Rect(0f, 0f, 100f, 20f); targets[2] = Rect(0f, 20f, 100f, 40f) }

    @Test fun `the label says what letting go does`() {
        val d = drag(setOf(7, 8))
        d.moveTo(Offset(300f, 300f), ctrl = false)
        assertEquals("2 positions: drop on a folder", d.text(names, from = true, errors = false))
        d.moveTo(Offset(50f, 30f), ctrl = false)
        assertEquals("Move 2 positions to \u201cRaces\u201d", d.text(names, from = true, errors = false))
        assertEquals("Add 2 positions to \u201cRaces\u201d", d.text(names, from = false, errors = false))
        assertEquals("Save 2 positions to \u201cRaces\u201d", d.text(names, from = false, errors = true))
        d.moveTo(Offset(50f, 30f), ctrl = true)
        assertEquals("Copy 2 positions to \u201cRaces\u201d", d.text(names, from = true, errors = false))
    }

    @Test fun `a drop goes to the folder under the pointer and ends the drag`() {
        val d = drag(setOf(7))
        var to: Long? = null
        d.onDrop = { to = it }
        d.moveTo(Offset(50f, 10f), ctrl = false)
        d.drop()
        assertEquals(1L, to)
        assertNull(d.at)
        assertEquals(emptySet<Long>(), d.positions)
    }

    @Test fun `the balance has its sign`() {
        assertEquals("+2", QuizCounts(3, 1, 1).balanceText)
        assertEquals("0", QuizCounts(1, 4, 1).balanceText)
        assertEquals("-2", QuizCounts(0, 0, 2).balanceText)
    }
}
