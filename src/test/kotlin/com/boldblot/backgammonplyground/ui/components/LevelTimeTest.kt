package com.boldblot.backgammonplyground.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelTimeTest {
    @Test fun aTimeReadsInTheUnitThatSuitsIt() {
        assertEquals("about 0.4 s", aboutTime(400.0))
        assertEquals("about 0.1 s", aboutTime(3.0))
        assertEquals("about 3 s", aboutTime(3_200.0))
        assertEquals("about 2 min", aboutTime(120_000.0))
        assertEquals("about 2.0 h", aboutTime(7_200_000.0))
    }

    @Test fun oneDecisionOrAllOfThem() {
        assertEquals("about 3 s a decision", levelTimeText(3_000.0, null))
        assertEquals("about 3 s a decision", levelTimeText(3_000.0, 0))
        assertEquals("about 2 min for this match", levelTimeText(1_000.0, 120))
        assertEquals("about 40 s for this game", levelTimeText(1_000.0, 40, "this game"))
    }
}
