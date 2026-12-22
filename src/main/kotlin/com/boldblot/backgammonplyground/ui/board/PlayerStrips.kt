package com.boldblot.backgammonplyground.ui.board

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.DecisionRecord
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.Phase
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.components.LocalScoreAway

/** Whom the board waits for: [player] is on roll, or with [answer] has a double to take or pass. */
data class TurnMark(val player: Int, val answer: Boolean = false) {
    companion object {
        /** The player deciding [d]: on roll, or answering a double. */
        fun of(d: DecisionRecord) = TurnMark(d.player, d.kind.isResponse)

        /** The mark in a game being played; [viewed] is an earlier decision shown instead. */
        fun of(g: GameState, viewed: DecisionRecord? = null): TurnMark? = when {
            viewed != null -> of(viewed)
            g.phase == Phase.DOUBLED -> TurnMark(g.responder, answer = true)
            g.phase == Phase.OPENING || g.phase == Phase.OVER -> null
            // After a beaver the doubler is to act again (play on or raccoon).
            else -> TurnMark(g.turn)
        }
    }
}

/**
 * The names at the bottom and the top of the board for a match against [opponentKey] ([Opponent]'s key): the two players of
 * a match the user only watched, else [you] and the imported opponent or the computer ("PureTD PR 4").
 */
fun matchNames(opponentKey: String?, you: String): Pair<String, String> =
    opponentKey?.let { Opponent.watchedNames(it) } ?: (you to (opponentKey?.let { Opponent.displayName(it) } ?: "Computer"))

/** The names where there is no match to take them from (positions, the Deep dive). */
fun positionNames(you: String): Pair<String, String> = you to "Opponent"

/** The user's name as shown: the one set in Preferences → Data and help. */
fun shownPlayerName(setting: String): String = setting.trim().ifEmpty { Settings().playerName }

/** [shownPlayerName], for everything that names the user. */
val LocalPlayerName = staticCompositionLocalOf { Settings().playerName }

/** [player]'s score as the strips and the game's cards show it: net points in an unlimited game, else "3/5" or "2-away". */
fun scoreText(matchLength: Int, score: List<Int>, player: Int, away: Boolean): String = if (matchLength == 0) {
    val net = score[player] - score[Player.other(player)]
    "${if (net > 0) "+" else ""}$net"
} else if (away) "${matchLength - score[player]}-away" else "${score[player]}/$matchLength"

/** How large the strips are, in percent of the app's normal size (Preferences → Display). */
val LocalNamesScale = staticCompositionLocalOf { Settings().namesScale }

/**
 * [board] with the players' names above and below it, against its right edge. [names] are the bottom (Player.HUMAN) and the
 * top player's; [score] (by player, in a match to [matchLength]) follows each name; [mark] puts a pill, "On roll" or "Take or pass?", by
 * one of them. The strips keep their room without a mark, so the board does not move.
 */
@Composable
fun BoardWithNames(
    names: Pair<String, String>,
    matchLength: Int,
    score: List<Int>?,
    colors: BoardColors,
    mark: TurnMark?,
    /** Pip counts by player, after the scores. */
    pips: List<Int>? = null,
    /** Position editing: a click on a player's name, or on the score; the mouse is a hand over them. */
    onName: ((player: Int) -> Unit)? = null,
    onScore: ((player: Int) -> Unit)? = null,
    board: @Composable () -> Unit,
) {
    val away = LocalScoreAway.current
    val density = LocalDensity.current
    // Everything in the strips grows together, as with a higher DPI.
    val scaled = Density(density.density * LocalNamesScale.current / 100f, density.fontScale)
    val stripHeight = with(scaled) { STRIP_HEIGHT.roundToPx() }
    @Composable
    fun strip(name: String, player: Int) = CompositionLocalProvider(LocalDensity provides scaled) {
        NameStrip(name, player, score?.let { scoreText(matchLength, it, player, away) }, colors, mark, pips?.get(player), onName?.let { f -> { f(player) } }, onScore?.let { f -> { f(player) } })
    }
    Layout(content = {
        strip(names.second, Player.CPU)
        Box(propagateMinConstraints = true) { board() }
        strip(names.first, Player.HUMAN)
    }) { (top, middle, bottom), c ->
        // The board takes what the strips leave, and the strips are as wide as it turns out.
        val height = if (c.hasBoundedHeight) (c.maxHeight - 2 * stripHeight).coerceAtLeast(0) else c.maxHeight
        val b = middle.measure(c.copy(minWidth = 0, minHeight = 0, maxHeight = height))
        val row = Constraints.fixed(b.width, stripHeight)
        val t = top.measure(row)
        val u = bottom.measure(row)
        layout(b.width, b.height + 2 * stripHeight) {
            t.place(0, 0)
            b.place(0, stripHeight)
            u.place(0, stripHeight + b.height)
        }
    }
}

private val STRIP_HEIGHT = 24.dp

@Composable
private fun NameStrip(
    name: String, player: Int, score: String?, colors: BoardColors, mark: TurnMark?, pips: Int?, onName: (() -> Unit)?, onScore: (() -> Unit)?,
) {
    fun Modifier.click(action: (() -> Unit)?) = if (action == null) this else pointerHoverIcon(PointerIcon.Hand).clickable(onClick = action)
    val mine = mark?.takeIf { it.player == player }
    val weight = if (mine != null) FontWeight.Bold else FontWeight.Normal
    Row(
        Modifier.padding(end = 4.dp),
        horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically,
    ) {
        // The mark stands before the name, so the name and the score stay put. It is a worded pill, so that who acts is
        // plain at a glance (card #16): "On roll", or "Take or pass?" for the player who has been doubled.
        if (mine != null) {
            Row(
                Modifier.background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!mine.answer) {
                    Icon(Icons.Default.Casino, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    if (mine.answer) "Take or pass?" else "On roll", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        Box(Modifier.size(12.dp).background(if (player == Player.HUMAN) colors.human else colors.cpu, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(
            name, Modifier.weight(1f, fill = false).click(onName), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
            fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        if (score != null) {
            Spacer(Modifier.width(10.dp))
            Text(score, Modifier.click(onScore), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        if (pips != null) {
            Spacer(Modifier.width(10.dp))
            Text("$pips pips", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal, maxLines = 1)
        }
    }
}
