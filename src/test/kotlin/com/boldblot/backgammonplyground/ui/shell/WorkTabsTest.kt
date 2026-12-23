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

    @Test
    fun theLastTabsComeBackWithTheirNamesAndTheOneInFront() {
        tabs.show("library", TabKind.LIBRARY)
        tabs.open(plainReview(1))
        tabs["match-1"]!!.apply { place = "review/1?game=2&decision=5"; name = "Final, 2nd | try" }
        tabs.open("deepdive/4")
        tabs.open(plainReview(2))
        tabs["match-2"]!!.title = "Bo · 7 pt"
        tabs.select("match-1")
        val kept = decodeTabs(encodeTabs(tabs.saved()))
        assertEquals("a deep dive can't come back", 3, kept.size)

        val again = WorkTabs()
        again.reopen(kept)
        assertEquals(setOf(PLAY_TAB, "library", "match-1", "match-2"), again.list.map { it.key }.toSet())
        assertEquals("match-1", again.current)
        assertEquals("Final, 2nd | try", again["match-1"]!!.label)
        assertEquals("the view's own name is there before the view is", "Bo · 7 pt", again["match-2"]!!.label)
        assertEquals("a line of 0.7.1's first test version", listOf(SavedTab("position", null, true)), decodeTabs("position||front"))
        assertEquals(listOf("review/1?game=2&decision=5"), again["match-1"]!!.requests.toList())
        // Once more: what is open stays as it is.
        again.reopen(kept)
        assertEquals(4, again.list.size)
        assertEquals(emptyList<SavedTab>(), decodeTabs(""))
        assertEquals(emptyList<SavedTab>(), decodeTabs("nonsense %%% a|b"))
    }

    @Test
    fun tabNamesAreCutOnlyInAFullRowAndTheLongestFirst() {
        assertEquals(listOf(60, 200, 340), tabWidths(listOf(60, 200, 340), 600))
        assertEquals(listOf(60, 170, 170), tabWidths(listOf(60, 200, 340), 400))
        assertEquals(listOf(60, 200, 240), tabWidths(listOf(60, 200, 340), 500))
        assertEquals(listOf(50, 50), tabWidths(listOf(80, 300), 100))
    }

    @Test
    fun aPositionsTabSaysItsRollAndScore() {
        assertEquals("52 · 3–4 to 7", positionTitle("52", doubled = false, matchLength = 7, score = listOf(3, 4)))
        assertEquals("Take or pass · money", positionTitle(null, doubled = true, matchLength = 0, score = listOf(0, 0)))
        assertEquals("Cube · 0–0 to 5", positionTitle(null, doubled = false, matchLength = 5, score = listOf(0, 0)))
    }
}
