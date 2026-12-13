package com.boldblot.backgammonplyground.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** What can be entered into a transcription besides legal rolls: beavers, resigning the match, illegal plays, fans. */
class TranscriptEntryTest {

    private fun Transcript.state(g: Int = games.lastIndex): GameState = replay().games[g].state

    private fun Transcript.plus(turn: Turn): Transcript = put(games.lastIndex, games.last().turns.size, turn)

    private fun Transcript.rolled(d1: Int, d2: Int, player: Int? = null): Transcript {
        val s = state()
        val who = player ?: s.turn
        val move = MoveGenerator.legalMoves(s.board, who, d1, d2).firstOrNull { !it.isEmpty } ?: Move.NONE
        return plus(Turn(TurnKind.ROLL, who, dice = Dice(d1, d2), move = move))
    }

    /** The transcript written as a .mat file and read back, the bottom player as "you". */
    private fun Transcript.throughMat(): MatImport.ImportedMatch {
        val im = imported()
        val text = MatExport.write(
            MatExport.Info(im.rules, im.names, 0),
            im.games.map { MatExport.Game(it.number, it.score, it.state) },
        )
        val parsed = MatImport.parse(text)
        return MatImport.replay(parsed, parsed.names.indexOf(names[0]))
    }

    private val ann = Transcript(names = listOf("Ann", "Bo"), you = Player.HUMAN, length = 5)

    @Test
    fun theFirstBeaverOfAMoneyGameCanBeEntered() {
        var t = ann.copy(length = 0).rolled(3, 1, Player.HUMAN)
        t = t.plus(Turn(TurnKind.DOUBLE, Player.CPU)).plus(Turn(TurnKind.BEAVER, Player.HUMAN))
        assertNull(t.replay().games[0].problem)
        // The doubler plays on: the cube stands at 4, the beaverer's.
        val on = t.rolled(6, 5, Player.CPU).state()
        assertEquals(CubeState(4, Player.HUMAN), on.cube)
        assertEquals(false, t.copy(beavers = false).replay().games[0].problem == null)
    }

    @Test
    fun resigningTheMatchGivesItToTheOtherPlayer() {
        // One game finished, the second under way.
        var t = ann.rolled(3, 1, Player.HUMAN).plus(Turn(TurnKind.RESIGN, Player.CPU, resign = WinType.SINGLE)).withOpenGame()
        t = t.rolled(6, 5, Player.CPU).copy(resigned = Player.CPU)
        assertEquals(Player.HUMAN, t.replay().winner)
        val im = t.imported()
        assertEquals(Player.HUMAN, im.winner)
        assertEquals(listOf(1), im.games.map { it.number })
        assertEquals(listOf(1, 0), im.score)
        // No new game is opened after it.
        assertEquals(t.games.size, t.withOpenGame().games.size)
    }

    @Test
    fun aMatchResignedInItsFirstGameKeepsThatGame() {
        val t = ann.rolled(3, 1, Player.HUMAN).copy(resigned = Player.HUMAN)
        val im = t.imported()
        assertEquals(Player.CPU, im.winner)
        assertEquals(1, im.games.size)
        assertEquals(true, im.games[0].state.result!!.resigned)
    }

    @Test
    fun takingBackTheLastTurnGoesIntoTheGameBefore() {
        val t = ann.rolled(3, 1, Player.HUMAN).plus(Turn(TurnKind.RESIGN, Player.CPU, resign = WinType.SINGLE)).withOpenGame()
        assertEquals(2, t.games.size)
        val back = t.withoutLastTurn()
        assertEquals(1, back.games.size)
        assertEquals(listOf(TurnKind.ROLL), back.games[0].turns.map { it.kind })
        assertEquals(0, ann.withoutLastTurn().turnCount)
    }

    @Test
    fun aTypedIllegalPlayIsKeptAndSurvivesTheMatFile() {
        val t0 = ann.rolled(3, 1, Player.HUMAN)
        // The roll is 6-4, the checkers go 3 and 1.
        val turn = FreePlay.typed(t0.state().board, Player.CPU, Dice(6, 4), "24/21 6/5")
        assertNotNull(turn.illegal)
        assertNull(turn.move)
        var t = t0.plus(turn)
        assertNull(t.replay().games[0].problem)
        assertEquals(turn.illegal!!.after, t.state().board)
        t = t.plus(Turn(TurnKind.RESIGN, Player.HUMAN, resign = WinType.SINGLE))
        assertEquals(turn.illegal.after, t.throughMat().games[0].state.board)
    }

    @Test
    fun aTypedPlayThatIsLegalIsKeptAsAMove() {
        val s = ann.rolled(3, 1, Player.HUMAN).state()
        val turn = FreePlay.typed(s.board, Player.CPU, Dice(3, 1), "8/5 6/5")
        assertNull(turn.illegal)
        assertNotNull(turn.move)
    }

    @Test
    fun aTypedPlayFromAnEmptyPointIsRefused() {
        val s = ann.rolled(3, 1, Player.HUMAN).state()
        for (text in listOf("9/5", "nonsense", "")) {
            assertThrows(IllegalArgumentException::class.java) { FreePlay.typed(s.board, Player.CPU, Dice(3, 1), text) }
        }
    }

    @Test
    fun aTypedPlayOntoACrowdedPointSendsItToTheBar() {
        val board = Board.INITIAL
        // Bo's 24/19 lands on Ann's six point (five checkers).
        val after = FreePlay.typed(board, Player.CPU, Dice(2, 1), "24/19").illegal!!.after
        assertEquals(5, after.bar(Player.HUMAN))
    }

    @Test
    fun anEditedBoardSurvivesTheMatFile() {
        val t0 = ann.rolled(3, 1, Player.HUMAN)
        val before = t0.state().board
        // Edited by hand: one of Ann's own checkers moved too, and Bo's went somewhere no steps explain.
        val mine = IntArray(25) { before.count(Player.HUMAN, it) }
        val theirs = IntArray(25) { before.count(Player.CPU, it) }
        mine[12]--; mine[1]++
        theirs[5]--; theirs[20]++
        val after = Board.fromSides(mine, theirs)
        val turn = FreePlay.edited(before, Player.CPU, Dice(6, 4), after)
        assertEquals(after, turn.illegal!!.after)
        val t = t0.plus(turn).plus(Turn(TurnKind.RESIGN, Player.HUMAN, resign = WinType.SINGLE))
        assertNull(t.replay().games[0].problem)
        assertEquals(after, t.throughMat().games[0].state.board)
    }

    @Test
    fun fanRollsAreThoseThatCannotBePlayed() {
        // One checker on the bar against a home board with only the 2 point open.
        val mine = IntArray(25)
        val theirs = IntArray(25)
        mine[BAR] = 1; mine[5] = 14
        for (i in listOf(0, 2, 3, 4, 5)) theirs[i] = 2
        theirs[12] = 5
        val board = Board.fromSides(mine, theirs)
        val rolls = FreePlay.fanRolls(board, Player.HUMAN)
        assertTrue(Dice(6, 6) in rolls)
        assertTrue(Dice(3, 1) in rolls)
        assertTrue(rolls.none { it.d1 == 2 || it.d2 == 2 })
        assertEquals(emptyList<Dice>(), FreePlay.fanRolls(Board.INITIAL, Player.HUMAN))
    }
}
