package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.Opponent
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MatchDetailsTest {
    @get:Rule val folder = TemporaryFolder()

    private val today = LocalDate.of(2026, 12, 23)

    @Test
    fun datesAreReadOrRefused() {
        assertEquals(LocalDate.of(2024, 2, 29), parsePlayedDate(" 2024-02-29 ", today).getOrThrow())
        assertEquals(today, parsePlayedDate("2026-12-23", today).getOrThrow())
        assertNull(parsePlayedDate("  ", today).getOrThrow())
        for (bad in listOf("2026-12-24", "2025-02-29", "2025-13-01", "25-01-01", "2025/01/01", "yesterday")) {
            assertTrue(bad, parsePlayedDate(bad, today).isFailure)
        }
    }

    @Test
    fun theTimeOfAnUnchangedDayIsKept() {
        val old = 1_700_000_000_000L
        assertEquals(old, playedAtOn(LocalDate.of(2023, 11, 14), old, ZoneOffset.UTC))
        assertEquals(1_700_049_600_000L, playedAtOn(LocalDate.of(2023, 11, 15), old, ZoneOffset.UTC))
        assertNull(playedAtOn(null, old, ZoneOffset.UTC))
    }

    private suspend fun AppDatabase.match(key: String, imported: Boolean = true): Long {
        val id = matches().insertMatch(
            MatchEntity(
                startedAt = 1, finishedAt = 1, length = 5, cpuLevel = key, useCube = true, jacoby = false, crawford = true,
                status = MatchStatus.FINISHED, winner = 0, games = 1, inStats = false, imported = imported,
            ),
        )
        val record = AppJson.encodeToString(GameState(importedPlayer = "Ann".takeIf { !Opponent.isWatched(key) }))
        matches().insertGame(
            GameEntity(
                matchId = id, number = 1, finishedAt = 1, winner = 0, winType = "SINGLE", points = 1, summary = "{}",
                record = record, originalRecord = record, scoreBeforeHuman = 0, scoreBeforeCpu = 0,
            ),
        )
        matches().insertBlunder(
            BlunderEntity(matchId = id, gameNumber = 1, decisionIndex = 0, playedAt = 1, matchLength = 5, cpuLevel = key, error = 0.2f, record = "{}"),
        )
        return id
    }

    private fun withDb(block: suspend (AppDatabase, Repository) -> Unit) = runBlocking {
        val db = AppDatabase.create(folder.newFile("d.db").path)
        try {
            block(db, Repository(db))
        } finally {
            db.close()
        }
    }

    @Test
    fun namesChangeWhereverTheyAreStored() = withDb { db, repo ->
        val id = db.match(Opponent.imported("Bo"))
        val before = db.matches().games(id).single()
        assertTrue(repo.updateMatchDetails(id, null, "Bob", 500L))
        assertEquals(Opponent.imported("Bob"), repo.match(id)!!.cpuLevel)
        assertEquals(500L, repo.match(id)!!.playedAt)
        assertEquals(Opponent.imported("Bob"), db.matches().blunders().single().cpuLevel)
        assertEquals("a changed record would count as a newer analysis in a sync", before, db.matches().games(id).single())

        // Only the date: the names stay.
        assertTrue(repo.updateMatchDetails(id, null, null, null))
        assertEquals(Opponent.imported("Bob"), repo.match(id)!!.cpuLevel)
        assertNull(repo.match(id)!!.playedAt)
    }

    @Test
    fun aWatchedMatchHasBothNamesInItsKey() = withDb { db, repo ->
        val id = db.match(Opponent.watched("Cy", "Di"))
        repo.updateMatchDetails(id, null, "Dee", null)
        assertEquals(Opponent.watched("Cy", "Dee"), repo.match(id)!!.cpuLevel)
        assertEquals(Opponent.watched("Cy", "Dee"), db.matches().blunders().single().cpuLevel)
        assertNull(AppJson.decodeFromString<GameState>(db.matches().games(id).single().record).importedPlayer)
    }

    @Test
    fun aMatchPlayedHereIsLeftAlone() = withDb { db, repo ->
        val id = db.match("MAXIMUM", imported = false)
        assertFalse(repo.updateMatchDetails(id, "A", "B", 5L))
        assertEquals("MAXIMUM", repo.match(id)!!.cpuLevel)
    }

    @Test
    fun aSavedPositionsOpponentIsFoundInTheLibrary() = withDb { db, repo ->
        val d = com.boldblot.backgammonplyground.core.DecisionRecord(
            kind = com.boldblot.backgammonplyground.core.DecisionKind.CHECKER, player = 0, board = com.boldblot.backgammonplyground.core.Board.INITIAL,
            dice = com.boldblot.backgammonplyground.core.Dice(3, 1), cube = com.boldblot.backgammonplyground.core.CubeState(), score = listOf(0, 0), crawford = false,
        )
        val id = db.match(Opponent.imported("Bo"))
        val g = db.matches().games(id).single()
        db.matches().updateGame(g.copy(record = AppJson.encodeToString(GameState(decisions = listOf(d)))))
        val p = com.boldblot.backgammonplyground.core.StudyPosition.of(d, 5, false)!!
        val key = p.xgid to p.doubled
        assertEquals(mapOf(key to setOf(Opponent.imported("Bo"))), repo.opponentsOf(setOf(key, "another" to false)))
    }
}
