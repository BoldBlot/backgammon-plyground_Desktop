package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boldblot.backgammonplyground.ui.board.BoardGeometry
import com.boldblot.backgammonplyground.ui.board.NUMBER_EDGE
import com.boldblot.backgammonplyground.ui.controls.FilledTonalButton
import com.boldblot.backgammonplyground.ui.game.buttonHeight

/** One answer of a cube question: its button, its number as a key and, where it has one, its letter. [double]: it doubles. */
internal class CubeChoice(val label: String, val number: Int, val letter: String?, val double: Boolean, val choose: () -> Unit) {
    val hint: String get() = "Key $number" + (letter?.let { " or $it" } ?: "")
}

/**
 * The answers in each half of the board, left and right: up to three go together in the half of the home board, as in a game; four are
 * split evenly, in their order.
 */
internal fun <T> boardHalves(choices: List<T>, mirrored: Boolean): Pair<List<T>, List<T>> = when {
    choices.size > 3 -> choices.take(choices.size / 2) to choices.drop(choices.size / 2)
    mirrored -> choices to emptyList()
    else -> emptyList<T>() to choices
}

/** The answers to a cube question as buttons in the middle of the board, over it. [onlyDoubles]: the others go, and these stay in their places. */
@Composable
internal fun AnswersOnBoard(choices: List<CubeChoice>, mirrored: Boolean, onlyDoubles: Boolean = false) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val g = BoardGeometry(maxWidth.value, maxHeight.value, mirrored, NUMBER_EDGE)
    val height = buttonHeight(maxWidth, maxHeight)
    val (left, right) = boardHalves(choices, mirrored)
    listOf(left to 0, right to 6).forEach { (list, column) ->
        if (list.isEmpty()) return@forEach
        val gap = 6f
        val width = ((g.pointW * 6 - gap * (list.size + 1)) / list.size).coerceAtMost(150f)
        // The longest name still fits a small board.
        val size = ((width - 8f) / (choices.maxOf { it.label.length } * 0.56f)).coerceIn(9f, 14f)
        Box(Modifier.offset(x = g.columnLeft(column).dp).width((g.pointW * 6).dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                list.forEach { c ->
                    if (onlyDoubles && !c.double) return@forEach Box(Modifier.width(width.dp))
                    FilledTonalButton(onClick = c.choose, modifier = Modifier.width(width.dp).height(height), contentPadding = PaddingValues(horizontal = 2.dp)) {
                        Text(c.label, style = MaterialTheme.typography.labelLarge.copy(fontSize = size.sp, letterSpacing = 0.sp), maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
