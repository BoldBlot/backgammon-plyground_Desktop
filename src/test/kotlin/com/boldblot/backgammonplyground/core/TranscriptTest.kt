package com.boldblot.backgammonplyground.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranscriptTest {

    private fun play(t: Transcript, g: Int): GameState = t.replay().games[g].state

    /** The first legal play of [dice] in the position after all of game [g]'s turns. */
    private fun Transcript.rolled(dice: Dice, g: Int = 0, end: Stamp? = null, player: Int? = null): Transcript {
        val state = play(this, g)
        val who = player ?: state.turn
        val move = MoveGenerator.legalMoves(state.board, who, dice.d1, dice.d2).firstOrNull { !it.isEmpty } ?: Move.NONE
        return put(g, game(g).turns.size, Turn(TurnKind.ROLL, who, dice = dice, move = move, end = end))
    }

    private fun Transcript.add(kind: TurnKind, player: Int, g: Int = 0, resign: WinType? = null) =
        put(g, game(g).turns.size, Turn(kind, player, resign = resign))

    private fun sample(): Transcript = Transcript(names = listOf("Ann", "Bo"), you = Player.CPU, length = 5)
        .rolled(Dice(3, 1), player = Player.CPU, end = Stamp(0, 10_000))
        .rolled(Dice(6, 4), end = Stamp(0, 20_000))
        .add(TurnKind.DOUBLE, Player.CPU)
        .add(TurnKind.TAKE, Player.HUMAN)
        .rolled(Dice(2, 2), end = Stamp(1, 5_000))
        .add(TurnKind.RESIGN, Player.HUMAN, resign = WinType.GAMMON)

    @Test
    fun replayScoresTheGameAndOpensTheNext() {
        val replay = sample().replay()
        val game = replay.games.single()
        assertNull(game.problem)
        assertTrue(game.over)
        assertEquals(GameResult(Player.CPU, WinType.GAMMON, 4, resigned = true), game.state.result)
        assertEquals(listOf(0, 4), replay.score)
        assertNull(replay.winner)

        // At 4 of 5 the next game is the Crawford game.
        val next = sample().withOpenGame().rolled(Dice(5, 2), g = 1, player = Player.HUMAN).replay().games[1]
        assertTrue(next.crawford)
        assertEquals(listOf(0, 4), next.score)
    }

    @Test
    fun theLibraryGetsTheUsersSideAsItsOwn() {
        val im = sample().imported()
        assertEquals(listOf("Bo", "Ann"), im.names)
        assertEquals(listOf(4, 0), im.score)
        val state = im.games.single().state
        assertEquals(Player.HUMAN, state.decisions.first().player)
        assertTrue(state.decisions.all { it.pending })
    }

    /** What goes into a .mat file reads back as the same moves. */
    @Test
    fun matRoundTrip() {
        val im = sample().imported(startedAt = 0)
        val text = MatExport.write(
            MatExport.Info(im.rules, im.names, 0), im.games.map { MatExport.Game(it.number, it.score, it.state) },
        )
        val back = MatImport.replay(MatImport.parse(text), MatImport.parse(text).names.indexOf("Bo"))
        assertEquals(im.games.single().state.decisions.map(::essence), back.games.single().state.decisions.map(::essence))
        assertEquals(im.score, back.score)
    }

    /** Dice and steps may come back in another order; the positions may not differ. */
    private fun essence(d: DecisionRecord) = listOf(
        d.player, d.kind, d.board, d.cube, d.score, d.dice?.highFirst, d.move?.let { d.board.applyMove(d.player, it) },
    )

    @Test
    fun aSavedGameOpensAgain() {
        val t = sample()
        val again = Transcript.of(
            listOf(Transcript.Companion.SavedGame(1, listOf(0, 0), t.replay().games[0].state)), t.names, t.you, t.rules,
        )
        assertEquals(t.games[0].turns.map { it.copy(end = null) }, again.games[0].turns)
        assertNull(again.games[0].score)
    }

    @Test
    fun aMatchThatStartsPartWayKeepsItsScoreAndNumbers() {
        val t = sample()
        val again = Transcript.of(
            listOf(Transcript.Companion.SavedGame(3, listOf(2, 1), t.replay().games[0].state)), t.names, t.you, t.rules,
        )
        assertEquals(listOf(2, 1), again.replay().games[0].score)
        assertEquals(3, again.imported().games[0].number)
        assertEquals(listOf(2, 1), again.imported().games[0].score.reversed())
    }

    @Test
    fun aChangedTurnMarksTheFirstThatNoLongerFits() {
        val t = sample()
        // The opening roll given to the other side: the second turn is then out of order.
        val changed = t.put(0, 0, t.games[0].turns[0].copy(player = Player.HUMAN, move = MoveGenerator.legalMoves(Board.INITIAL, Player.HUMAN, 3, 1).first()))
        val game = changed.replay().games[0]
        assertEquals(1, game.broken)
        // Nothing is thrown away, and the stamp of the changed turn stays.
        assertEquals(t.games[0].turns.size, changed.games[0].turns.size)
        assertEquals(Stamp(0, 10_000), changed.games[0].turns[0].end)
        assertTrue(runCatching { changed.imported() }.isFailure)
    }

    @Test
    fun aTurnStartsWhereTheOneBeforeEnded() {
        val t = sample()
        assertEquals(Stamp(0, 0), t.startOf(0, 0))
        assertEquals(Stamp(0, 10_000), t.startOf(0, 1))
        // The double and the take were not stamped: from the last one that was.
        assertEquals(Stamp(0, 20_000), t.startOf(0, 4))
        assertEquals(Stamp(1, 5_000), t.startOf(1, 0))
        val marked = t.withGame(1, TranscriptGame(start = Stamp(1, 30_000)))
        assertEquals(Stamp(1, 30_000), marked.startOf(1, 0))
        assertEquals(0 to 1, t.turnAt(Stamp(0, 15_000)))
        assertEquals(0 to 0, t.turnAt(Stamp(0, 0)))
    }

    @Test
    fun stampsFollowTheirFiles() {
        val t = sample().copy(files = listOf("a", "b"))
        val swapped = t.withFiles(listOf("b", "a"))
        assertEquals(Stamp(1, 10_000), swapped.games[0].turns[0].end)
        assertEquals(Stamp(0, 5_000), swapped.games[0].turns[4].end)
        val removed = t.withFiles(listOf("b"))
        assertNull(removed.games[0].turns[0].end)
        assertEquals(Stamp(0, 5_000), removed.games[0].turns[4].end)
    }

    @Test
    fun decisionsAndTurns() {
        val d = sample().replay().games[0].state.decisions
        val kinds = d.map { it.kind }
        // The second roll could have been doubled: its "no double" shows the same turn as the roll.
        assertEquals(DecisionKind.NO_DOUBLE, kinds[1])
        assertEquals(1, Transcript.turnOfDecision(d, 1))
        assertEquals(1, Transcript.turnOfDecision(d, 2))
        assertEquals(2, Transcript.decisionOfTurn(d, 1))
        assertEquals(2, Transcript.turnOfDecision(d, 3))
    }
}
