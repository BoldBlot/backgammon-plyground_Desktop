package com.boldblot.backgammonplyground.ui.positions

import org.junit.Assert.assertEquals
import org.junit.Test

class QuizKeyHelpTest {
    private fun keys(checker: Boolean, answered: Boolean, choices: Int = 0, graded: Boolean = false) =
        quizKeyHelp(checker, answered, choices, graded).map { it.first }

    @Test fun onlyTheKeysThatWork() {
        assertEquals(listOf("Enter, Space", "Backspace"), keys(checker = true, answered = false))
        assertEquals(listOf("1 to 3, D, T, P"), keys(checker = false, answered = false, choices = 3))
        assertEquals(listOf("Enter, Space", "1, 2, 3"), keys(checker = true, answered = true, graded = true))
    }
}
