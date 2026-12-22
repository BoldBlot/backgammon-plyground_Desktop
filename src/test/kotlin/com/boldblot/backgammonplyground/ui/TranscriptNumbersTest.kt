package com.boldblot.backgammonplyground.ui

import com.boldblot.backgammonplyground.core.Dice
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Turn
import com.boldblot.backgammonplyground.core.TurnKind
import com.boldblot.backgammonplyground.ui.transcribe.transcriptNumbers
import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptNumbersTest {
    private fun roll(p: Int) = Turn(TurnKind.ROLL, p, Dice(3, 1))

    @Test fun aTurnAndTheAnswerToItShareANumber() {
        val me = Player.HUMAN
        val they = Player.CPU
        assertEquals(emptyList<Int>(), transcriptNumbers(emptyList()))
        // The second player began: the number goes up when their turn comes again.
        assertEquals(listOf(1, 1, 2, 2), transcriptNumbers(listOf(roll(they), roll(me), roll(they), roll(me))))
        // A double and its take belong to the doubler's turn, as does the roll after them.
        val turns = listOf(roll(me), roll(they), Turn(TurnKind.DOUBLE, me), Turn(TurnKind.TAKE, they), roll(me), roll(they))
        assertEquals(listOf(1, 1, 2, 2, 2, 2), transcriptNumbers(turns))
    }
}
