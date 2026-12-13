package com.boldblot.backgammonplyground.ui

import androidx.compose.ui.input.key.Key
import com.boldblot.backgammonplyground.ui.transcribe.TAction
import com.boldblot.backgammonplyground.ui.transcribe.digitOf
import com.boldblot.backgammonplyground.ui.transcribe.transcriptionAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TranscribeKeysTest {

    @Test
    fun theKeysAreXGs() {
        assertEquals(TAction.TAKE_BACK, transcriptionAction(Key.T, ctrl = false))
        assertEquals(TAction.NEW, transcriptionAction(Key.T, ctrl = true))
        assertEquals(TAction.ILLEGAL, transcriptionAction(Key.I, false))
        assertEquals(TAction.EDIT, transcriptionAction(Key.E, false))
        assertEquals(TAction.FAN, transcriptionAction(Key.F, false))
        assertEquals(TAction.RANDOM, transcriptionAction(Key.R, false))
        assertEquals(TAction.RESIGN, transcriptionAction(Key.R, true))
        assertEquals(TAction.HINT, transcriptionAction(Key.H, true))
        assertEquals(TAction.DOUBLE, transcriptionAction(Key.D, true))
        // XG's way round: Page Down goes back.
        assertEquals(TAction.PREVIOUS, transcriptionAction(Key.PageDown, false))
        assertEquals(TAction.NEXT, transcriptionAction(Key.PageUp, false))
        assertEquals(TAction.MATCH_START, transcriptionAction(Key.MoveHome, true))
        assertNull(transcriptionAction(Key.Spacebar, false))
        assertNull(transcriptionAction(Key.DirectionLeft, false))
    }

    @Test
    fun noKeyDoesTwoThings() {
        val keys = TAction.entries.filter { it.key != null }.map { it.key to it.ctrl }
        assertEquals(keys.size, keys.distinct().size)
        for (action in TAction.entries) action.key?.let { assertEquals(action, transcriptionAction(it, action.ctrl)) }
    }

    @Test
    fun digits() {
        assertEquals(6, digitOf(Key.Six))
        assertEquals(1, digitOf(Key.NumPad1))
        assertEquals(0, digitOf(Key.Zero))
        assertNull(digitOf(Key.A))
    }
}
