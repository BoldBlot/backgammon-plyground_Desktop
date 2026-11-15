package com.boldblot.backgammonplyground.ui.shell

import com.boldblot.backgammonplyground.UpdateCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckTest {
    @Test
    fun `versions compare number by number`() {
        assertTrue(UpdateCheck.isNewer("0.3.1", "0.3.0"))
        assertTrue(UpdateCheck.isNewer("0.10.0", "0.9.2"))
        assertTrue(UpdateCheck.isNewer("1.0", "0.9.9"))
        assertFalse(UpdateCheck.isNewer("0.3.0", "0.3.0"))
        assertFalse(UpdateCheck.isNewer("0.3", "0.3.0"))
        assertFalse(UpdateCheck.isNewer("0.2.1", "0.3.0"))
        // The Android version in brackets is not compared.
        assertFalse(UpdateCheck.isNewer("0.3.0 (A0.9.1)", "0.3.0 (A0.9.0)"))
    }

    @Test
    fun `the website's file is read, unknown fields ignored`() {
        val l = UpdateCheck.parse("""{"version": "0.3.0", "android": "0.9.0", "url": "https://boldblot.com/plyground/", "notes": "New."}""")
        assertEquals("0.3.0", l.version)
        assertEquals("New.", l.notes)
        assertEquals("https://boldblot.com/plyground/", UpdateCheck.parse("""{"version": "0.3.0"}""").url)
    }
}
