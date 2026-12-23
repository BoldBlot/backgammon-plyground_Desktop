package com.boldblot.backgammonplyground.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.data.LibraryView
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.describePlayed
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.components.err
import com.boldblot.backgammonplyground.ui.components.fmt
import com.boldblot.backgammonplyground.ui.review.DecisionStrip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * The selected match beside the table: both PRs, each game with its errors, and the five biggest mistakes. [onOpen]
 * opens the review at a game's decision (its index in the record).
 */
@Composable
fun LibraryPreview(app: PlyGroundApp, m: MatchEntity, settings: Settings, onDetails: () -> Unit, onOpen: (game: Int, decision: Int) -> Unit) {
    // Only for a selection that stays: going down the list loads nothing on the way.
    val games by produceState<List<Pair<com.boldblot.backgammonplyground.data.GameEntity, com.boldblot.backgammonplyground.core.GameState>>?>(null, m) {
        value = null
        delay(150)
        value = withContext(Dispatchers.IO) { app.repository.games(m.id) }
    }
    val unit = LocalErrorUnit.current
    val colors = boardColorsFor(settings)
    val factor = XgRules.errorFactor(m.length)
    val watched = Opponent.watchedNames(m.cpuLevel)
    // An imported match keeps the user's name from its file.
    val me = watched?.first ?: games?.firstNotNullOfOrNull { it.second.importedPlayer } ?: settings.playerName.ifBlank { "Player" }
    val them = watched?.second ?: Opponent.displayName(m.cpuLevel)
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxSize().desktopVerticalScroll().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$me – $them · " + if (m.length == 0) "money" else "${m.length}-pt match", style = MaterialTheme.typography.titleSmall)
        Text((libraryPlayed(m)?.let { "played ${com.boldblot.backgammonplyground.ui.components.dateText(it)}" } ?: "imported ${libraryDate(m)}") + " · ${libraryResult(m)} ${m.humanScore}-${m.cpuScore}", style = MaterialTheme.typography.bodySmall, color = grey)
        Text(
            "PR: $me ${LibraryView.pr(m.humanPerformance)?.let { fmt(it) } ?: "–"} · $them ${LibraryView.pr(m.cpuPerformance)?.let { fmt(it) } ?: "–"}",
            style = MaterialTheme.typography.bodyMedium,
        )
        com.boldblot.backgammonplyground.ui.controls.TextButton(onClick = onDetails) { Text("Match details…") }
        val list = games
        if (list == null) return@Column
        if (list.isEmpty()) { Text("This match has no move records.", color = grey, style = MaterialTheme.typography.bodySmall); return@Column }
        list.forEach { (e, g) ->
            val listed = g.decisions.withIndex().filterNot { (_, d) -> d.kind == DecisionKind.NO_DOUBLE && !d.counted && (d.error ?: 0f) < 0.0005f }
            Text(
                "Game ${e.number}: ${if (e.winner == Player.HUMAN) me else them} won ${e.points} point${if (e.points == 1) "" else "s"}",
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable { listed.firstOrNull()?.let { onOpen(e.number, it.index) } },
            )
            DecisionStrip(listed.map { it.value }, factor, null, colors.human, colors.cpu, onGo = { i -> onOpen(e.number, listed[i].index) })
        }
        val mistakes = list.flatMap { (e, g) ->
            g.decisions.mapIndexedNotNull { i, d ->
                val w = (d.scoredError ?: return@mapIndexedNotNull null) * factor
                if (w < 0.0005f || (watched == null && d.player != Player.HUMAN)) null else Triple(e.number, i, d to w)
            }
        }.sortedByDescending { it.third.second }.take(5)
        if (mistakes.isNotEmpty()) {
            HorizontalDivider()
            Text("Biggest mistakes", style = MaterialTheme.typography.titleSmall)
            mistakes.forEach { (game, index, dw) ->
                val (d, w) = dw
                Row(Modifier.fillMaxWidth().clickable { onOpen(game, index) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Game $game · ${d.dice?.let { "$it " } ?: ""}${describePlayed(d)}" + if (watched != null) " (${if (d.player == Player.HUMAN) me else them})" else "",
                        Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                    )
                    Text(err(-w / factor, unit), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
