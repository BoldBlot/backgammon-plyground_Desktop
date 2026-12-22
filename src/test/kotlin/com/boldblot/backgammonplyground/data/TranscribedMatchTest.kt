package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.core.Dice
import com.boldblot.backgammonplyground.core.MoveGenerator
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Stamp
import com.boldblot.backgammonplyground.core.Transcript
import com.boldblot.backgammonplyground.core.TranscriptGame
import com.boldblot.backgammonplyground.core.Turn
import com.boldblot.backgammonplyground.core.TurnKind
import com.boldblot.backgammonplyground.core.WinType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TranscribedMatchTest {
    @get:Rule val folder = TemporaryFolder()

    private fun Transcript.rolled(g: Int, dice: Dice, player: Int): Transcript {
        val state = replay().games[g].state
        val move = MoveGenerator.legalMoves(state.board, player, dice.d1, dice.d2).first { !it.isEmpty }
        return put(g, game(g).turns.size, Turn(TurnKind.ROLL, player, dice = dice, move = move, end = Stamp(0, 1000)))
    }

    private fun Transcript.resigned(g: Int, player: Int) =
        put(g, game(g).turns.size, Turn(TurnKind.RESIGN, player, resign = WinType.SINGLE))

    private val twoGames = Transcript(names = listOf("Ann", "Bo"), you = Player.HUMAN, length = 5)
        .rolled(0, Dice(3, 1), Player.HUMAN).resigned(0, Player.CPU)
        .withOpenGame()
        .rolled(1, Dice(6, 5), Player.CPU).resigned(1, Player.HUMAN)

    @Test
    fun savingAgainKeepsTheAnalysisOfGamesThatDidNotChange() = runBlocking {
        val db = AppDatabase.create(folder.newFile("t.db").path)
        try {
            val repo = Repository(db)
            val (id, keys) = repo.saveTranscribed(null, twoGames.imported(), blundersBoth = false, watched = false)
            assertEquals(2, keys.size)
            // Analyzed since.
            for ((e, g) in repo.games(id)) {
                repo.saveReanalyzedGame(e, g.copy(decisions = g.decisions.map { it.copy(pending = false, counted = true) }), 5)
            }
            val before = repo.games(id)

            // The second game's opening is entered again with other dice.
            val changed = twoGames.deleteFrom(1, 0).withOpenGame().rolled(1, Dice(4, 2), Player.CPU).resigned(1, Player.HUMAN)
            val (same, rewritten) = repo.saveTranscribed(id, changed.imported(), blundersBoth = false, watched = false)

            assertEquals(id, same)
            assertEquals(listOf(2), rewritten.map { it.number })
            val after = repo.games(id)
            assertEquals(before.map { it.first.id }, after.map { it.first.id })
            assertEquals(before[0].second, after[0].second)
            assertEquals(Dice(4, 2), after[1].second.decisions.first().dice)
            assertEquals(true, after[1].second.decisions.first().pending)

            // A game taken away goes.
            repo.saveTranscribed(id, changed.deleteFrom(1, 0).imported(), blundersBoth = false, watched = false)
            assertEquals(listOf(1), repo.games(id).map { it.first.number })
            assertEquals(1, repo.match(id)!!.games)
        } finally {
            db.close()
        }
    }

    @Test
    fun aResignedMatchKeepsItsWinnerAndIsRecognisedAgain() = runBlocking {
        val db = AppDatabase.create(folder.newFile("g.db").path)
        try {
            val repo = Repository(db)
            for (you in listOf(Player.HUMAN, Player.CPU)) {
                val entered = twoGames.withOpenGame().rolled(2, Dice(5, 2), Player.HUMAN).copy(you = you, resigned = Player.CPU)
                val (id, _) = repo.saveTranscribed(null, entered.imported(), blundersBoth = false, watched = false)
                assertEquals(if (you == Player.HUMAN) Player.HUMAN else Player.CPU, repo.match(id)!!.winner)
                val back = transcriptOf(repo.match(id)!!, repo.games(id), "Somebody")
                assertEquals("you = $you", Transcript.moves(entered), Transcript.moves(back))
            }
        } finally {
            db.close()
        }
    }

    /** The one game saved is made up from the one under way, which the transcript itself does not have as finished. */
    @Test
    fun aMatchGivenUpBeforeAnyGameEndedIsRecognisedAgain() = runBlocking {
        val db = AppDatabase.create(folder.newFile("n.db").path)
        try {
            val repo = Repository(db)
            // Game 1 left unfinished, game 2 under way when Bo gave up.
            val entered = Transcript(names = listOf("Ann", "Bo"), you = Player.HUMAN, length = 5)
                .rolled(0, Dice(3, 1), Player.HUMAN)
                .let { it.copy(games = it.games + TranscriptGame(score = listOf(1, 2))) }
                .rolled(1, Dice(6, 5), Player.CPU)
                .copy(resigned = Player.CPU)
            val (id, _) = repo.saveTranscribed(null, entered.imported(), blundersBoth = false, watched = false)
            val back = transcriptOf(repo.match(id)!!, repo.games(id), "Somebody")
            assertEquals(Transcript.moves(entered), Transcript.moves(back))
        } finally {
            db.close()
        }
    }

    /** The transcript kept beside a saved match has to be recognised as that match again, or its video times are dropped. */
    @Test
    fun aSavedMatchIsRecognisedAsTheTranscriptItCameFrom() = runBlocking {
        val db = AppDatabase.create(folder.newFile("r.db").path)
        try {
            val repo = Repository(db)
            // Game 3 is under way: the library does not get it.
            val unfinished = twoGames.withOpenGame().rolled(2, Dice(5, 2), Player.HUMAN)
            for (you in listOf(-1, Player.HUMAN, Player.CPU)) {
                val entered = unfinished.copy(you = you)
                val (id, _) = repo.saveTranscribed(null, entered.imported(), blundersBoth = false, watched = you < 0)
                val back = transcriptOf(repo.match(id)!!, repo.games(id), "Somebody")
                assertEquals("you = $you", Transcript.moves(entered), Transcript.moves(back))
                // Another roll in a finished game is another match.
                val changed = entered.deleteFrom(1, 0).withOpenGame().rolled(1, Dice(4, 2), Player.CPU).resigned(1, Player.HUMAN)
                assertNotEquals(Transcript.moves(changed), Transcript.moves(back))
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun theStoreKeepsAMatchsTranscriptAndItsDraft() {
        val store = TranscriptStore(folder.newFolder("video"))
        val t = twoGames.copy(files = listOf("/videos/first part.mp4", "/videos/second.mp4"))
        store.saveDraft(null, 0, t)
        assertEquals(t, store.draft(null))
        store.save(7, 123, t)
        assertEquals(t, store.load(7, 123))
        // Another match that got the same id.
        assertNull(store.load(7, 456))
        store.deleteDraft(null)
        assertNull(store.draft(null))
    }

    @Test
    fun deletingAllMatchesKeepsTheGamesOfTheOneInProgress() = runBlocking {
        val db = AppDatabase.create(folder.newFile("d.db").path)
        try {
            val repo = Repository(db)
            val (done, _) = repo.saveTranscribed(null, twoGames.imported(), blundersBoth = false, watched = false)
            val open = db.matches().insertMatch(MatchEntity(startedAt = 1, length = 5, cpuLevel = "", useCube = true, jacoby = false, crawford = true, games = 1))
            db.matches().insertGame(db.matches().games(done).first().copy(id = 0, matchId = open))

            repo.clearMatchHistory()

            assertEquals(null, repo.match(done))
            assertEquals(0, db.matches().games(done).size)
            assertEquals(1, db.matches().games(open).size)
        } finally {
            db.close()
        }
    }
}
