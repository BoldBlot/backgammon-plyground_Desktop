package com.boldblot.backgammonplyground.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class BackgroundWorkTest {
    private val work = BackgroundWork()
    private fun match(n: Int, left: Int, total: Int) = work.put(WorkItem("match-$n", WorkKind.MATCH, "", left, total) {})

    @Test
    fun aFinishedMatchStaysCountedWhileOthersRun() {
        match(1, 100, 100)
        match(2, 200, 200)
        match(1, 1, 100)
        work.remove("match-1")
        assertEquals(100, work.finished.value)
        // Stopped half way.
        match(3, 60, 100)
        work.remove("match-3")
        assertEquals(140, work.finished.value)
        work.remove("match-2")
        assertEquals("idle again", 0, work.finished.value)
    }
}
