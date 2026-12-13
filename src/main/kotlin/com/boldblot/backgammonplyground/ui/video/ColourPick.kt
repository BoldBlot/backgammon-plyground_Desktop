package com.boldblot.backgammonplyground.ui.video

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.boldblot.backgammonplyground.data.BoardTheme
import com.boldblot.backgammonplyground.data.CheckerSide
import com.boldblot.backgammonplyground.data.CustomBoard
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.BoardThemes

/** "Match colours": five clicks on the video make a board design of the video's colours. */
object ColourPick {
    const val NAME = "From video"

    val steps = listOf(
        "a checker of the player at the bottom", "a checker of the player at the top", "the board between the points",
        "a point", "a point of the other colour",
    )

    fun board(picked: List<Long>): CustomBoard {
        val (mine, theirs, surface, pointA, pointB) = picked
        val s = Color(surface.toInt())
        val frame = lerp(s, Color.Black, 0.35f)
        fun argb(c: Color) = c.toArgb().toLong() and 0xFFFFFFFFL
        return CustomBoard(
            name = NAME, frame = argb(frame), surface = surface, pointLight = pointA, pointDark = pointB, mine = mine, theirs = theirs,
            numbers = argb(if (frame.luminance() > 0.35f) Color(0xFF1E1F21) else Color(0xFFE8E8E8)),
            highlight = argb(BoardThemes.matts.highlight),
        )
    }

    /**
     * [s] with [board] in the slot made from a video before, or else a free one, and in use. Null when the four slots hold
     * the user's own designs: none is written over.
     */
    fun apply(s: Settings, board: CustomBoard): Settings? {
        val slot = s.customBoards.indexOfFirst { it?.name == NAME }.takeIf { it >= 0 }
            ?: s.customBoards.indexOfFirst { it == null }.takeIf { it >= 0 } ?: return null
        return s.copy(
            customBoards = s.customBoards.toMutableList().also { it[slot] = board },
            boardTheme = BoardTheme.CUSTOM, customSlot = slot, checkerSide = CheckerSide.FIRST,
        )
    }
}
