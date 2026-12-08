package com.boldblot.backgammonplyground.engine

import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/** Windows picks the engine level from the JVM's CPU detection: it must agree with /proc/cpuinfo where both exist. */
class CpuLevelTest {
    @Test
    fun jvmDetectionPicksTheSameLevelAsProcCpuinfo() {
        val cpuinfo = File("/proc/cpuinfo")
        assumeTrue(cpuinfo.isFile)
        val flags = cpuinfo.useLines { ls -> ls.first { it.startsWith("flags") }.substringAfter(':').trim().split(Regex("\\s+")).toSet() }
        assertEquals(EngineFiles.cpuLevel(flags), EngineFiles.cpuLevel(EngineFiles.jvmCpuFlags()))
    }
}
