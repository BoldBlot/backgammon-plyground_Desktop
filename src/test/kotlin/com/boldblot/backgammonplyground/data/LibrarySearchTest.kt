package com.boldblot.backgammonplyground.data

import org.junit.Test
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

class LibrarySearchTest {
    @Test
    fun everyWordMustOccur() {
        fun found(search: String) = LibraryView.found(search, "Anna Smith", 7, "12 Dec 2026, 14:05")
        assertTrue(found(""))
        assertTrue(found("  smith "))
        assertTrue(found("anna 7-point"))
        assertTrue(found("7 pt dec"))
        assertFalse(found("anna 5-point"))
        assertFalse(found("money"))
        assertTrue(LibraryView.found("money", "Computer", 0, "1 Jan 2026"))
    }
}
