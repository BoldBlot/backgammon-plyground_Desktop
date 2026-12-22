package com.boldblot.backgammonplyground.ui.home

import com.boldblot.backgammonplyground.data.ControlSize
import com.boldblot.backgammonplyground.data.MeterMode
import com.boldblot.backgammonplyground.data.NEW_INSTALL
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.data.SettingsStore
import com.boldblot.backgammonplyground.data.TrainingPlan
import com.boldblot.backgammonplyground.data.settingsReport
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferencesTest {
    /** Some settings of every page, and some of what belongs to none, away from their defaults. */
    private val changed = NEW_INSTALL.copy(
        gameSummary = false, analysisLimit = 30, cubefulCheckers = false, autoRoll = false, meter = MeterMode.entries.last(),
        controlSize = ControlSize.COMFORTABLE, quizRepeat = true, srsFlip = true, topX = 10, deepDiveClose = 0.05f, tempNumbers = !NEW_INSTALL.tempNumbers,
        meFirstInFiles = false, playerName = "Ann", libraryMax = 7, learnedKeep = 500, excludedKeep = 200, myLabels = listOf("Mine"),
        syncDeviceId = "phone", deepDiveCustomColours = "FF000000",
    )

    @Test fun restoringAPageChangesOnlyThatPage() {
        val lines = settingsReport(changed).lines()
        val byPage = SettingsGroup.entries.associateWith { page ->
            val after = settingsReport(restoreDefaults(page, changed)).lines()
            lines.indices.filter { lines[it] != after[it] }.toSet()
        }
        for ((page, touched) in byPage) {
            assertTrue("$page restored nothing", touched.isNotEmpty())
            for ((other, its) in byPage) if (other != page) assertEquals("$page and $other", emptySet<Int>(), touched.intersect(its))
        }
    }

    @Test fun restoringNeverTouchesNamesDataLimitsOrSync() {
        val s = SettingsGroup.entries.fold(changed) { s, page -> restoreDefaults(page, s) }
        assertEquals("Ann", s.playerName)
        assertEquals(7, s.libraryMax)
        assertEquals(500, s.learnedKeep)
        assertEquals(200, s.excludedKeep)
        assertEquals(listOf("Mine"), s.myLabels)
        assertEquals("phone", s.syncDeviceId)
        assertEquals("FF000000", s.deepDiveCustomColours)
        assertEquals(NEW_INSTALL.autoRoll, s.autoRoll)
        assertEquals(NEW_INSTALL.controlSize, s.controlSize)
    }

    @Test fun theQuizPageLeavesThePlansLevel() {
        val s = Settings().withPlan(TrainingPlan.entries.first { it.level != null })
        assertEquals(s.quizCorrect, restoreDefaults(SettingsGroup.QUIZ, s).quizCorrect)
        assertEquals(s.quizFixedError, restoreDefaults(SettingsGroup.QUIZ, s).quizFixedError)
    }

    @Test fun otherPagesKeysStayInTheStore() = runBlocking {
        val dir = Files.createTempDirectory("prefs").toFile()
        try {
            val store = SettingsStore(File(dir, "settings.preferences_pb"))
            store.update { it.copy(autoRoll = false, gameSummary = false, playerName = "Ann") }
            store.update { restoreDefaults(SettingsGroup.PLAY, it) }
            val s = store.settings.first()
            assertEquals(NEW_INSTALL.autoRoll, s.autoRoll)
            assertNotEquals(NEW_INSTALL.gameSummary, s.gameSummary)
            assertEquals("Ann", s.playerName)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test fun searchFindsNamesAndHelpNamesFirst() {
        assertEquals(emptyList<Pref>(), searchPrefs("  "))
        assertEquals(Prefs.manualDice, searchPrefs("manual dice").first())
        // A word of the full help text only.
        assertTrue(Prefs.puretdNet in searchPrefs("recorded with each analysis"))
        assertEquals(emptyList<Pref>(), searchPrefs("zzzz"))
    }

    @Test fun theClearButtonNamesWhatItDoes() {
        assertEquals("Delete all matches", clearButtonText(setOf(ClearKind.MATCHES)))
        assertEquals("Clear New errors", clearButtonText(setOf(ClearKind.BLUNDERS)))
        assertEquals("Clear matches and positions", clearButtonText(setOf(ClearKind.POSITIONS, ClearKind.MATCHES)))
    }
}
