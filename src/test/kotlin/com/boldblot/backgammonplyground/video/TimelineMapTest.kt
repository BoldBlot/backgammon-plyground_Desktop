package com.boldblot.backgammonplyground.video

import com.boldblot.backgammonplyground.core.Stamp
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineMapTest {
    private val map = TimelineMap(listOf(60_000, 0, 30_000, 45_000))

    @Test
    fun totalAndStarts() {
        assertEquals(135_000, map.totalMs)
        assertEquals(listOf(0L, 60_000, 60_000, 90_000), (0 until 4).map { map.startOf(it) })
    }

    @Test
    fun stampsAndGlobalMillisecondsRoundTrip() {
        for (g in listOf(0L, 1, 59_999, 60_000, 60_001, 89_999, 90_000, 134_999)) assertEquals(g, map.toGlobal(map.toStamp(g)))
        assertEquals(Stamp(0, 59_999), map.toStamp(59_999))
        assertEquals(Stamp(3, 5_000), map.toStamp(95_000))
    }

    @Test
    fun aBoundaryIsTheStartOfTheLaterFileAndEmptyFilesArePassedOver() {
        assertEquals(Stamp(2, 0), map.toStamp(60_000))
        assertEquals(Stamp(3, 0), map.toStamp(90_000))
        assertEquals(60_000, map.toGlobal(Stamp(0, 60_000)))
        assertEquals(60_000, map.toGlobal(Stamp(1, 0)))
    }

    @Test
    fun theEndsAreKeptInside() {
        assertEquals(Stamp(0, 0), map.toStamp(-5))
        assertEquals(Stamp(3, 45_000), map.toStamp(500_000))
        assertEquals(60_000, map.toGlobal(Stamp(0, 90_000)))
        assertEquals(60_000, map.toGlobal(Stamp(2, -3)))
        assertEquals(Stamp(2, 0), TimelineMap(listOf(0, 0, 10_000)).toStamp(-1))
        assertEquals(Stamp(0, 0), TimelineMap(emptyList()).toStamp(1000))
    }

    @Test
    fun shiftingCrossesFilesBothWays() {
        assertEquals(Stamp(2, 4_000), map.shift(Stamp(0, 58_000), 6_000))
        assertEquals(Stamp(0, 58_000), map.shift(Stamp(2, 4_000), -6_000))
        assertEquals(Stamp(0, 0), map.shift(Stamp(0, 1_000), -9_999))
        assertEquals(Stamp(3, 45_000), map.shift(Stamp(3, 44_000), 9_999))
        assertEquals(75_000, map.between(Stamp(0, 0), Stamp(2, 15_000)))
        assertEquals(-75_000, map.between(Stamp(2, 15_000), Stamp(0, 0)))
    }
}
