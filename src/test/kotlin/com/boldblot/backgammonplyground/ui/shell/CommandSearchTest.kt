package com.boldblot.backgammonplyground.ui.shell

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandSearchTest {
    private val names = listOf("Import matches…", "Restore original analysis", "Stop analysis", "Analyze", "Re-analyze…", "Analyze this decision deeper…")

    private fun search(query: String) = searchByName(names, query) { it }

    @Test
    fun anEmptyQueryKeepsEverything() {
        assertEquals(names, search("  "))
    }

    @Test
    fun aStartOfTheNameComesBeforeAStartOfAWordAndThatBeforeTheRest() {
        assertEquals(listOf("Analyze", "Analyze this decision deeper…", "Restore original analysis", "Stop analysis", "Re-analyze…"), search("ANALY"))
        assertEquals(listOf("Restore original analysis", "Import matches…"), search("or"))
    }

    @Test
    fun everyWordTypedMustOccur() {
        assertEquals(listOf("Stop analysis"), search("analysis stop"))
        assertEquals(listOf("Analyze this decision deeper…"), search("deep  analyze"))
        assertEquals(emptyList<String>(), search("analyze quiz"))
    }

    @Test
    fun theViewsKeysComeFirstAndAreListedOnce() {
        val commands = listOf(
            AppCommand("Roll", "Game", "Enter", ofView = true) {},
            AppCommand("Hint", "Game", "H", ofView = true) {},
            AppCommand("Double", "Game", "D", enabled = false, ofView = true) {},
            AppCommand("Quit", "File", "Ctrl+Q") {},
        )
        val (view, general) = shortcutLists(listOf("Space, Enter" to "Roll, or end the turn"), commands)
        assertEquals(listOf("Space, Enter" to "Roll, or end the turn", "H" to "Hint"), view)
        assertEquals(listOf("Ctrl+Q" to "Quit", "Esc" to "Cancel, or go back"), general)
    }
}
