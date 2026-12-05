package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.core.PureTdNet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GpuCheckKeyTest {
    private val net = PureTdNet.entries.first()
    private val rest = gpuCheckKey(net).substringAfter('/')

    @Test fun currentKeyIsValid() = assertTrue(gpuCheckValid(gpuCheckKey(net), net))

    // Android's carry-over of the checks of builds 102 to 107 is its own history: the desktop's GPU code is not any of those,
    // so only the current key counts (and a key of another GPU code, net or computer does not).
    @Test fun onlyTheCurrentKeyCounts() {
        assertFalse(gpuCheckValid("103/$rest", net))
        assertFalse(gpuCheckValid("g699d23e2258d/$rest", net))
        assertFalse(gpuCheckValid("g17056f7bc687/$rest", net))
        assertFalse(gpuCheckValid("g3f23f7f327da/$rest", net))   // Android builds 108-121
        assertFalse(gpuCheckValid("g000000000000/$rest", net))
        assertFalse(gpuCheckValid("${gpuCheckKey(net).substringBefore('/')}/OTHER/x/y", net))
    }

    @Test fun settingFromACheck() {
        val s = Settings(gpuGames = true, gpuCheck = "1 48|${gpuCheckKey(net)}", puretdNet = net)
        assertEquals("48", s.gpuSetting()?.tile)
        assertNull(s.gpuOffReason())
        val stale = s.copy(gpuCheck = "1 48|g000000000000/$rest")
        assertNull(stale.gpuSetting())
        assertTrue(stale.gpuOffReason()!!.startsWith("the last check was for other GPU code"))
    }
}
