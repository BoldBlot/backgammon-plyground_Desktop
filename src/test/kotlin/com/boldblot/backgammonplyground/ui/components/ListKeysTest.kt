package com.boldblot.backgammonplyground.ui.components

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull

class ListKeysTest {
    private val order = (1..10).toList()

    @Test
    fun arrowsPagesAndEnds() {
        assertEquals(0, movedIndex(-1, 10, ListMove.DOWN, 4))
        assertEquals(9, movedIndex(-1, 10, ListMove.UP, 4))
        assertEquals(0, movedIndex(0, 10, ListMove.UP, 4))
        assertEquals(9, movedIndex(9, 10, ListMove.DOWN, 4))
        assertEquals(6, movedIndex(2, 10, ListMove.PAGE_DOWN, 4))
        assertEquals(0, movedIndex(2, 10, ListMove.PAGE_UP, 4))
        assertEquals(9, movedIndex(2, 10, ListMove.END, 4))
        assertEquals(5, movedIndex(2, 10, ListMove.DOWN, 4, columns = 3))
        assertEquals(8, movedIndex(8, 10, ListMove.DOWN, 4, columns = 3))
        assertNull(movedIndex(0, 0, ListMove.DOWN, 4))
    }

    @Test
    fun shiftExtendsFromWhereItStarted() {
        var s = RowSelection(setOf(4), 4)
        s = s.move(order, ListMove.DOWN, 3, shift = true)
        s = s.move(order, ListMove.DOWN, 3, shift = true)
        assertEquals(setOf(4, 5, 6), s.selected)
        s = s.move(order, ListMove.HOME, 3, shift = true)
        assertEquals(setOf(1, 2, 3, 4), s.selected)
        assertEquals(setOf(2), s.move(order, ListMove.DOWN, 3, shift = false).selected)
    }

    @Test
    fun typedLettersJumpToAName() {
        val names = listOf("Anna", "Bob", "Ben", "Carl")
        assertEquals(1, typeAhead(names, -1, "b"))
        assertEquals(2, typeAhead(names, 1, "b"))
        assertEquals(1, typeAhead(names, 2, "bb"))
        assertEquals(2, typeAhead(names, 1, "be"))
        assertNull(typeAhead(names, 0, "x"))
    }
}
