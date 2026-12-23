package com.boldblot.backgammonplyground.ui.shell

import com.boldblot.backgammonplyground.ViewPrefs
import org.junit.Assert.assertEquals
import org.junit.Test

class SubTabsTest {
    private val offered = setOf(SubTabKind.SUMMARY, SubTabKind.TEMP_MAP, SubTabKind.RACE, SubTabKind.PRACTICE, SubTabKind.HITS)

    @Test fun `all that a view offers has a sub-tab, in one order`() =
        assertEquals(offered.toList(), subTabs(offered.reversed().toSet(), emptySet(), emptySet()))

    @Test fun `a closed one stays away until it is opened again`() {
        val closed = setOf("race", "summary")
        assertEquals(listOf(SubTabKind.TEMP_MAP, SubTabKind.PRACTICE, SubTabKind.HITS), subTabs(offered, emptySet(), closed))
        assertEquals(listOf(SubTabKind.TEMP_MAP, SubTabKind.RACE, SubTabKind.PRACTICE, SubTabKind.HITS), subTabs(offered, setOf(SubTabKind.RACE), closed))
    }

    @Test fun `with everything closed only the view is left`() =
        assertEquals(emptyList<SubTabKind>(), subTabs(offered, emptySet(), offered.map { it.key }.toSet()))

    @Test fun `the queue joins only while it is open`() =
        assertEquals(listOf(SubTabKind.QUEUE), subTabs(emptySet(), setOf(SubTabKind.QUEUE), emptySet()))

    @Test fun `closed sub-tabs are remembered`() {
        val saved = ViewPrefs.Saved(closedSubTabs = setOf("race", "hits"))
        assertEquals(saved.closedSubTabs, ViewPrefs.read(ViewPrefs.write(saved)).closedSubTabs)
    }
}
