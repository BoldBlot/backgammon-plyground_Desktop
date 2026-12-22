package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.core.CpuLevel
import com.boldblot.backgammonplyground.core.MistakeRate
import org.junit.Assert.assertEquals
import org.junit.Test

class GamePresetsTest {
    private val money = GamePreset("Money vs Expert", GameChoices(length = 0, beavers = true, autoDoubles = 2, mistakes = MistakeRate.PR4))
    private val match = GamePreset("7-point vs World class", GameChoices(length = 7, level = CpuLevel.STRONG, crawford = false))

    @Test
    fun roundTrip() {
        assertEquals(listOf(money, match), GamePresets.decode(GamePresets.encode(listOf(money, match))))
    }

    @Test
    fun unreadableTextGivesNoPresets() {
        assertEquals(emptyList<GamePreset>(), GamePresets.decode(""))
        assertEquals(emptyList<GamePreset>(), GamePresets.decode("[{\"name\":"))
        assertEquals(emptyList<GamePreset>(), GamePresets.decode("{}"))
    }

    @Test
    fun atMostTwelveAreKept() {
        val many = List(15) { match.copy(name = "Preset $it") }
        assertEquals(many.take(GamePresets.MAX), GamePresets.decode(GamePresets.encode(many)))
        assertEquals(many.take(GamePresets.MAX), GamePresets.decode(AppJson.encodeToString(many)))
    }
}
