package com.boldblot.backgammonplyground.ui.review

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.DecisionRecord
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.ui.components.Tooltip
import com.boldblot.backgammonplyground.ui.components.describePlayed
import com.boldblot.backgammonplyground.ui.components.errText

/** Whose turn [d] belongs to: the answer to a double belongs to the doubler's. */
private fun onRoll(d: DecisionRecord): Int = if (d.kind.isResponse) Player.other(d.player) else d.player

/**
 * The turn each decision of a game belongs to, numbered as in a match file: a turn of the player who began and the other's answer to it
 * have the same number.
 */
fun turnNumbers(decisions: List<DecisionRecord>): List<Int> {
    val first = decisions.firstOrNull()?.let(::onRoll) ?: return emptyList()
    var n = 1
    var before = first
    return decisions.map { d ->
        val now = onRoll(d)
        if (now == first && before != first) n++
        before = now
        n
    }
}

/** How high an error's bar is, 0 to 1: a blunder of 0.200 fills it. Small errors stay visible. */
fun errorHeight(error: Float): Float = kotlin.math.sqrt((error / 0.2f).coerceIn(0f, 1f))

/**
 * The errors of the game shown, a bar for each decision listed: mine up, the opponent's down, in the players' colours. The line marks the
 * decision on the board; a click goes to another.
 */
@Composable
fun ErrorStrip(st: ReviewState, human: Color, cpu: Color, onGo: (Int) -> Unit, modifier: Modifier = Modifier, rims: Pair<Color, Color>? = null) =
    DecisionStrip(
        st.decisions.map { it.value }, st.factor, st.position, human, cpu, onGo, modifier, rims,
        names = st.watched?.let { (a, b) -> com.boldblot.backgammonplyground.ui.board.shortPlayerName(a, 7) to com.boldblot.backgammonplyground.ui.board.shortPlayerName(b, 7) } ?: ("You" to "Opp."),
    )

/** [ErrorStrip] for the decisions of any game; [position]: the one marked, null for none. [onGo] gets an index in [list]. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DecisionStrip(
    list: List<DecisionRecord>, factor: Float, position: Int?, human: Color, cpu: Color, onGo: (Int) -> Unit, modifier: Modifier = Modifier,
    /** The checkers' rims, for the legend at the left end: whose errors stand above the line and whose below. */
    rims: Pair<Color, Color>? = null, names: Pair<String, String> = "You" to "Opp.",
) {
    if (list.size < 2) { Box(modifier.height(STRIP_HEIGHT)); return }
    var pointed by remember { mutableStateOf<Int?>(null) }
    val go by rememberUpdatedState(onGo)
    val axis = MaterialTheme.colorScheme.outlineVariant
    val mark = MaterialTheme.colorScheme.onSurface
    val at = pointed?.let(list::getOrNull)
    androidx.compose.foundation.layout.Row(modifier.fillMaxWidth().height(STRIP_HEIGHT), verticalAlignment = Alignment.CenterVertically) {
    Tooltip("The height is the size of the error: ${names.first} above the line, ${names.second} below, in the colours of the checkers") {
        androidx.compose.foundation.layout.Column(Modifier.padding(start = 8.dp)) {
            for ((name, fill, rim) in listOf(Triple(names.first, human, rims?.first ?: axis), Triple(names.second, cpu, rims?.second ?: axis))) {
                androidx.compose.foundation.layout.Row(Modifier.height(STRIP_HEIGHT / 2), verticalAlignment = Alignment.CenterVertically) {
                    com.boldblot.backgammonplyground.ui.components.CheckerIcon(fill, rim = rim)
                    androidx.compose.material3.Text(
                        name, Modifier.padding(start = 4.dp), maxLines = 1, softWrap = false, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = androidx.compose.ui.unit.TextUnit(15f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    )
                }
            }
        }
    }
    Box(Modifier.weight(1f)) {
    Tooltip(at?.let { d -> "${d.dice ?: ""} ${describePlayed(d)}".trim() + (d.scoredError?.takeIf { it > 0.0005f }?.let { " (${errText(-it)})" } ?: "") } ?: "The errors of this game") {
        Canvas(
            Modifier.fillMaxWidth().height(STRIP_HEIGHT).padding(horizontal = 8.dp).pointerHoverIcon(PointerIcon.Hand)
                .onPointerEvent(PointerEventType.Move) { e -> pointed = (e.changes.first().position.x / size.width * list.size).toInt().coerceIn(list.indices) }
                .pointerInput(list.size) { detectTapGestures { o -> go((o.x / size.width * list.size).toInt().coerceIn(0, list.size - 1)) } },
        ) {
            val step = size.width / list.size
            val mid = size.height / 2
            val bar = (step - 1.dp.toPx()).coerceIn(1.5.dp.toPx(), 10.dp.toPx())
            if (position != null) drawRect(mark.copy(alpha = 0.14f), Offset(step * position, 0f), Size(step.coerceAtLeast(3.dp.toPx()), size.height))
            drawLine(axis, Offset(0f, mid), Offset(size.width, mid), 1.dp.toPx())
            list.forEachIndexed { i, d ->
                // Not analyzed: a gap.
                val h = errorHeight((d.scoredError ?: return@forEachIndexed) * factor) * (mid - 1.dp.toPx())
                if (h < 1f) return@forEachIndexed
                val mine = d.player == Player.HUMAN
                drawRect(if (mine) human else cpu, Offset(step * i + (step - bar) / 2, if (mine) mid - h else mid), Size(bar, h))
            }
            if (position != null) {
                val x = step * (position + 0.5f)
                drawLine(mark, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            }
        }
    }
    }
    }
}

val STRIP_HEIGHT = 34.dp

/** A line between two parts, one above the other: [onDrag] gets how far it was dragged down, in dp; [onEnd] once let go. */
@Composable
fun DragLine(onDrag: (Float) -> Unit, onEnd: () -> Unit) {
    val density = LocalDensity.current.density
    val drag by rememberUpdatedState(onDrag)
    val end by rememberUpdatedState(onEnd)
    Box(
        Modifier.fillMaxWidth().height(7.dp).pointerHoverIcon(PointerIcon(java.awt.Cursor(java.awt.Cursor.N_RESIZE_CURSOR)))
            .pointerInput(Unit) { detectVerticalDragGestures(onDragEnd = { end() }) { change, dy -> change.consume(); drag(dy / density) } },
        contentAlignment = Alignment.Center,
    ) { HorizontalDivider() }
}

/** The play picked [by] rows down from [now] among the first [shown] of [count]; null when there is none that way. */
fun stepCandidate(now: Int?, played: Int?, by: Int, count: Int, shown: Int): Int? {
    val last = minOf(count, shown) - 1
    if (last < 0) return null
    val from = now ?: played?.takeIf { it <= last } ?: return 0
    return (from + by).takeIf { it in 0..last }
}
