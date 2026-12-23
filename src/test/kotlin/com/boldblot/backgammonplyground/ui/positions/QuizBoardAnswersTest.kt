package com.boldblot.backgammonplyground.ui.positions

import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.Dice
import com.boldblot.backgammonplyground.core.PositionSetup
import com.boldblot.backgammonplyground.core.StudyPosition
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizBoardAnswersTest {
    @Test fun four_answers_are_split_between_the_halves_in_their_order() {
        assertEquals(listOf(1, 2) to listOf(3, 4), boardHalves(listOf(1, 2, 3, 4), mirrored = false))
        assertEquals(listOf(1, 2) to listOf(3, 4), boardHalves(listOf(1, 2, 3, 4), mirrored = true))
    }

    @Test fun fewer_go_to_the_half_of_the_home_board() {
        assertEquals(emptyList<Int>() to listOf(1, 2), boardHalves(listOf(1, 2), mirrored = false))
        assertEquals(listOf(1, 2, 3) to emptyList<Int>(), boardHalves(listOf(1, 2, 3), mirrored = true))
    }

    @Test fun a_position_asks_for_one_kind_of_analysis() {
        fun kind(dice: Dice?, doubled: Boolean) = kindOf(StudyPosition(PositionSetup(Board.INITIAL, onRoll = 0, dice = dice, format = ""), doubled, false))
        assertEquals(DecisionKind.CHECKER, kind(Dice(3, 1), false))
        assertEquals(DecisionKind.DOUBLE, kind(null, false))
        assertEquals(DecisionKind.TAKE, kind(null, true))
    }

    @Test fun a_small_change_shows_a_decimal() {
        assertEquals("62%" to "65%", changeText(0.62, 0.65))
        assertEquals("62.1%" to "62.4%", changeText(0.621, 0.624))
    }
}
