package com.boldblot.backgammonplyground.ui.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.Bearoff
import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.core.RaceCounts
import com.boldblot.backgammonplyground.ui.components.TableRow
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/** One player's bear-off figures; null until worked out, or while a checker is outside home. */
private data class BearingOff(val rolls: Double, val epc: Double)

/**
 * Race: both players' counts for the position [xgid], and the race formulas for the player on roll. [flipped]: the position is written
 * from the side of the player at the top.
 */
@Composable
fun RaceContent(xgid: String?, flipped: Boolean = false) {
    val position = remember(xgid) { xgid?.let { runCatching { PositionIds.parseXgid(it) }.getOrNull() } }
    Column(Modifier.fillMaxSize().desktopVerticalScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (position == null) {
            Text("There is no position on the board.", style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        val board = position.board
        val players = if (flipped) listOf(Player.CPU, Player.HUMAN) else listOf(Player.HUMAN, Player.CPU)
        if (!board.isRace()) {
            val pips = players.map { board.pipCount(it) }
            TableRow("", "Bottom", "Top", bold = true)
            TableRow("Pip count", *pips.map { "$it" }.toTypedArray())
            TableRow("Difference", *listOf(pips[0] - pips[1], pips[1] - pips[0]).map { "%+d".format(Locale.US, it) }.toTypedArray())
            // Against the count of the player ahead, as the usual 8-9-12 rule has it.
            TableRow("In percent of the leader's", *listOf(pips[0] - pips[1], pips[1] - pips[0]).map { "%+.1f%%".format(Locale.US, 100.0 * it / pips.min().coerceAtLeast(1)) }.toTypedArray())
            TableRow("Crossovers to come home", *players.map { "${RaceCounts.crossovers(board, it)}" }.toTypedArray())
            Text(
                "There is still contact. Effective pip counts and the Keith, Thorp and Trice rules come up here once neither side can hit.",
                Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        val home = players.map { Bearoff.home(board, it) != null }
        val off = key(board) { bearingOff(board) }
        fun figure(p: Int, value: (BearingOff) -> Double) = when {
            !home[p] -> "–"
            else -> off?.get(p)?.let { String.format(Locale.US, "%.2f", value(it)) } ?: "…"
        }
        TableRow("", "Bottom", "Top", bold = true)
        TableRow("Pip count", *players.map { "${board.pipCount(it)}" }.toTypedArray())
        TableRow("Effective pip count", *players.map { p -> figure(p) { it.epc } }.toTypedArray())
        TableRow("Wastage", *players.map { p -> figure(p) { it.epc - board.pipCount(p) } }.toTypedArray())
        TableRow("Rolls to bear off", *players.map { p -> figure(p) { it.rolls } }.toTypedArray())
        if (false in home) Text("EPC needs all checkers at home.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val verdicts = RaceCounts.of(board, position.onRoll) ?: return@Column
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Text("For the ${if (position.onRoll == players[0]) "bottom" else "top"} player, on roll.", style = MaterialTheme.typography.bodySmall)
        TableRow("", *verdicts.map { it.name }.toTypedArray(), bold = true)
        TableRow("Counts", *verdicts.map { "${it.roller} : ${it.opponent}" }.toTypedArray())
        TableRow("Double", *verdicts.map { yes(it.double) }.toTypedArray())
        TableRow("Redouble", *verdicts.map { yes(it.redouble) }.toTypedArray())
        TableRow("Opponent takes", *verdicts.map { yes(it.take) }.toTypedArray())
        Text(
            "Keith, Thorp and Trice's rules of thumb for races without contact, for money play. " +
                "Counts are each side's after the rule's adjustments, the player on roll first.",
            Modifier.padding(top = 8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Both players' figures for [board], worked out off the UI thread (a full home board takes a moment the first time). */
@Composable
private fun bearingOff(board: Board): List<BearingOff?>? {
    val figures by produceState<List<BearingOff?>?>(null) {
        value = withContext(Dispatchers.Default) {
            listOf(Player.HUMAN, Player.CPU).map { p -> Bearoff.home(board, p)?.let { c -> Bearoff.rolls(c).let { BearingOff(it, it * Bearoff.PIPS_A_ROLL) } } }
        }
    }
    return figures
}

private fun yes(b: Boolean) = if (b) "Yes" else "No"
