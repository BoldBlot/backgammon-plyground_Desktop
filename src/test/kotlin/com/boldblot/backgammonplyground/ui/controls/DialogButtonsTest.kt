package com.boldblot.backgammonplyground.ui.controls

import com.boldblot.backgammonplyground.KeyActions
import com.boldblot.backgammonplyground.data.ControlSize
import com.boldblot.backgammonplyground.data.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DialogButtonsTest {
    private var pressed = ""
    private fun button(name: String, enabled: Boolean = true) = DialogButton().also { it.enabled = enabled; it.onClick = { pressed += name } }

    @Test
    fun enterPressesTheOnlyButton() {
        val row = DialogButtons().apply { add(button("ok")) }
        assertTrue(row.isDefault)
        assertTrue(row.press())
        assertEquals("ok", pressed)
    }

    @Test
    fun enterDoesNothingWhenThereIsAChoiceOrTheButtonIsOff() {
        val two = DialogButtons().apply { add(button("a")); add(button("b")) }
        assertFalse(two.isDefault)
        assertFalse(two.press())
        assertFalse(DialogButtons().press())
        assertFalse(DialogButtons().apply { add(button("off", enabled = false)) }.press())
        assertEquals("", pressed)
    }

    @Test
    fun aButtonThatGoesAwayLeavesTheOtherAsTheDefault() {
        val a = button("a")
        val row = DialogButtons().apply { add(a); add(button("b")); remove(a) }
        assertTrue(row.press())
        assertEquals("b", pressed)
    }

    @Test
    fun compactIsTheDefaultSizeAndSmallerThroughout() {
        assertEquals(ControlSize.COMPACT, Settings().controlSize)
        val c = ControlMetrics.of(ControlSize.COMPACT)
        val l = ControlMetrics.of(ControlSize.COMFORTABLE)
        assertTrue(c.button < l.button && c.chip < l.chip && c.menuRow < l.menuRow && c.iconButton < l.iconButton)
        assertTrue(c.checkboxes && !l.checkboxes)
    }

    @Test
    fun shortcutsRestUntilEveryDialogIsClosed() {
        KeyActions.hold(); KeyActions.hold(); KeyActions.release()
        assertTrue(KeyActions.onHold)
        KeyActions.release()
        assertFalse(KeyActions.onHold)
    }
}
