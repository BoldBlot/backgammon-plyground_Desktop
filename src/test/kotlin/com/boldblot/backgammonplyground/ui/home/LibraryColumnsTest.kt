package com.boldblot.backgammonplyground.ui.home

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse

class LibraryColumnsTest {
    @Test
    fun storedOrderWidthsAndHiddenColumns() {
        val c = libraryColumns("PR:90,-DATE:200,NOPE:10")
        assertEquals(LibraryColumn.entries.size, c.size)
        assertEquals(LibraryColumnState(LibraryColumn.PR, 90), c[0])
        assertFalse(c[1].shown)
        assertEquals(c, libraryColumns(encodeColumns(c)))
    }

    @Test
    fun aListFromBeforeThePlayedColumnGetsItBesideDate() {
        val c = libraryColumns("OPPONENT:160,DATE:185,PR:60")
        assertEquals(listOf(LibraryColumn.OPPONENT, LibraryColumn.DATE, LibraryColumn.PLAYED, LibraryColumn.PR), c.take(4).map { it.column })
    }

    @Test
    fun aDraggedColumnPassesTheMiddlesItGoesBeyond() {
        val c = libraryColumns("")
        val widths = c.associate { it.column to 100 }
        assertEquals(c, movedColumn(c, LibraryColumn.DATE, 40f, widths))
        assertEquals(LibraryColumn.DATE, movedColumn(c, LibraryColumn.DATE, 160f, widths)[2].column)
        assertEquals(LibraryColumn.OPPONENT, movedColumn(c, LibraryColumn.OPPONENT, -360f, widths)[0].column)
    }
}
