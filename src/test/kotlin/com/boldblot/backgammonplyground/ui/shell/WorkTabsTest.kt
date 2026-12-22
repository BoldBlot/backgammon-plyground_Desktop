package com.boldblot.backgammonplyground.ui.shell

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkTabsTest {
    private val closed = ArrayList<String>()
    private val tabs = WorkTabs { closed.add(it.key) }
    private fun keys() = tabs.list.map { it.key }

    @Test
    fun everyRouteHasItsTab() {
        assertEquals("match-12" to TabKind.MATCH, tabFor("review/12?game=1"))
        assertEquals("match-12" to TabKind.MATCH, tabFor("review/12?game=3&mistakes=true&marks=true"))
        assertEquals("deepdive-7" to TabKind.DEEP_DIVE, tabFor("deepdive/7"))
        assertEquals("set-3" to TabKind.SET, tabFor("sets/3/item/9"))
        assertEquals("position" to TabKind.POSITION, tabFor("positions/item/5"))
        assertEquals("position" to TabKind.POSITION, tabFor("blunder/5?marked=true"))
        assertEquals("analyze" to TabKind.ANALYZE, tabFor("position"))
        for (r in listOf("positions/quiz/x", "gamequizmenu?match=4", "gamequiz/x", "setquiz/x")) assertEquals("quiz" to TabKind.QUIZ, tabFor(r))
        assertEquals("transcription" to TabKind.TRANSCRIPTION, tabFor("transcribe?match=-1"))
        for (r in listOf(START_ROUTE, "game")) assertEquals(PLAY_TAB to TabKind.PLAY, tabFor(r))
    }

    @Test
    fun aMatchHasOneTabAndKeepsItsPlace() {
        tabs.open(plainReview(1))
        tabs.open(plainReview(2))
        assertEquals(listOf(PLAY_TAB, "match-1", "match-2"), keys())
        tabs["match-1"]!!.requests.clear()
        tabs.open(plainReview(1))
        assertEquals("match-1", tabs.current)
        assertEquals("the place in the match stays", 0, tabs["match-1"]!!.requests.size)
        tabs.open("review/1?game=2&mistakes=true")
        assertEquals(listOf("review/1?game=2&mistakes=true"), tabs["match-1"]!!.requests.toList())
        assertEquals(3, tabs.list.size)
    }

    @Test
    fun aNewTabOpensBesideTheOneItCameFrom() {
        tabs.show("library", TabKind.LIBRARY)
        tabs.show("statistics", TabKind.STATISTICS)
        tabs.select("library")
        tabs.open(plainReview(5))
        assertEquals(listOf(PLAY_TAB, "library", "match-5", "statistics"), keys())
        assertEquals("library", tabs["match-5"]!!.parent)
    }

    @Test
    fun closingGoesBackToTheTabShownBefore() {
        tabs.show("library", TabKind.LIBRARY)
        tabs.open(plainReview(1))
        tabs.open("position")
        tabs.select("match-1")
        tabs.close("match-1")
        assertEquals("analyze", tabs.current)
        tabs.close("library")
        assertEquals("closing another tab leaves the current one", "analyze", tabs.current)
        tabs.close("analyze")
        assertEquals(PLAY_TAB, tabs.current)
        assertEquals(listOf("match-1", "library", "analyze"), closed)
    }

    @Test
    fun playNeverCloses() {
        tabs.close(PLAY_TAB)
        tabs.open("position")
        tabs.closeOthers("analyze")
        assertEquals(listOf(PLAY_TAB, "analyze"), keys())
        tabs.closeOthers(PLAY_TAB)
        assertEquals(listOf(PLAY_TAB), keys())
    }

    @Test
    fun stepGoesRoundTheEnd() {
        tabs.open("position")
        tabs.open(plainReview(1))
        tabs.step(1)
        assertEquals(PLAY_TAB, tabs.current)
        tabs.step(-1)
        assertEquals("match-1", tabs.current)
    }

    @Test
    fun thePathNamesTheViewItGoesBackTo() {
        assertEquals("Game", routeName("game"))
        assertEquals("Start", routeName(START_ROUTE))
        assertEquals("Quiz", routeName("positions/quiz/{spec}"))
        assertEquals("Set", routeName("sets/{id}"))
        assertEquals("Back", routeName(null))
        assertEquals(TabKind.LIBRARY, homeOf(TabKind.MATCH))
        assertEquals(TabKind.POSITIONS, homeOf(TabKind.POSITION))
        assertNull(homeOf(TabKind.QUIZ))
    }
}
