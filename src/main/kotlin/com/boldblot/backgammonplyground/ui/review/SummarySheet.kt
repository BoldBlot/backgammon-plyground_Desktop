package com.boldblot.backgammonplyground.ui.review

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.core.GameAnalytics
import com.boldblot.backgammonplyground.core.MatchAnalytics
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.ui.board.BoardColors
import com.boldblot.backgammonplyground.ui.components.ToolButton
import com.boldblot.backgammonplyground.ui.components.fmt
import com.boldblot.backgammonplyground.ui.controls.Button
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.TextButton

data class SummaryActions(
    /** The main action of a summary shown as a game or match ends (null for a saved one): filled, last, and Enter presses it. */
    val primaryLabel: String? = null,
    val onPrimary: (() -> Unit)? = null,
    val reviewLabel: String? = null,
    val reviewEnabled: Boolean = true,
    val onReview: (() -> Unit)? = null,
    val reviewMarkedEnabled: Boolean = false,
    val onReviewMarked: (() -> Unit)? = null,
    val onEndSession: (() -> Unit)? = null,
    val quizEnabled: Boolean = true,
    val onQuiz: (() -> Unit)? = null,
    val onDelete: (() -> Unit)? = null,
    /** Offers Copy: the table on show, as text. */
    val copy: Boolean = false,
    /** Opens the summary in a window of its own (from the review's side panel). */
    val onOpenWindow: (() -> Unit)? = null,
)

internal data class GameMenuEntry(
    val gameNumber: Int,
    val title: String,
    val subtitle: String,
)

/**
 * The wheel turned by [delta] notches on top of [turned], a part left from before: the games to go on (-1, 0 or 1, wheel
 * down being on) and the part left over.
 */
internal fun wheelStep(turned: Float, delta: Float): Pair<Int, Float> {
    val sum = if (turned * delta < 0) delta else turned + delta
    return if (kotlin.math.abs(sum) < 0.99f) 0 to sum else (if (sum > 0) 1 else -1) to 0f
}

internal fun formatGameMenuEntry(
    game: GameAnalytics,
    youLabel: String,
    cpuLabel: String,
): GameMenuEntry {
    val winner = if (game.result.winner == Player.HUMAN) youLabel else cpuLabel
    val s0 = game.scoreBefore.getOrElse(0) { 0 }
    val s1 = game.scoreBefore.getOrElse(1) { 0 }
    val youPr = game.playerStats.getOrNull(0)?.pr?.let { fmt(it, 2) } ?: "—"
    val cpuPr = game.playerStats.getOrNull(1)?.pr?.let { fmt(it, 2) } ?: "—"
    return GameMenuEntry(
        gameNumber = game.gameNumber,
        title = "Game ${game.gameNumber} · $s0-$s1 · $winner +${game.result.points}",
        subtitle = "PR $youLabel $youPr / $cpuLabel $cpuPr",
    )
}

/**
 * The summary of a match and its games: a Match or Game switch with the game picker, a tab for each view and the view
 * under them, at any width.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummarySheet(
    match: MatchAnalytics?,
    games: List<GameAnalytics>,
    initialGameNumber: Int?,
    startWithMatch: Boolean,
    allowMatchSwitch: Boolean,
    matchLength: Int,
    colors: BoardColors,
    youLabel: String,
    cpuLabel: String,
    winnerName: String?,
    actions: SummaryActions,
    summaryBanners: @Composable ColumnScope.(isMatchMode: Boolean) -> Unit = {},
    summaryFooter: @Composable ColumnScope.(isMatchMode: Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    initialView: SummaryViewKind = SummaryViewKind.SUMMARY,
    onModeChange: ((Boolean) -> Unit)? = null,
    onGameChange: ((Int) -> Unit)? = null,
    onViewChange: ((SummaryViewKind) -> Unit)? = null,
    /** Set where a board shows the match: a click in a chart goes to that decision, or to the game. */
    onGo: ((gameNumber: Int, decisionIndex: Int?) -> Unit)? = null,
    /** The game number and decision index on that board, marked in the game's charts. */
    marked: Pair<Int, Int>? = null,
) {
    var showMatch by rememberSaveable(startWithMatch, allowMatchSwitch, match != null) {
        mutableStateOf(startWithMatch && allowMatchSwitch && match != null)
    }
    var gameNumber by rememberSaveable(initialGameNumber, games.size) {
        mutableIntStateOf(
            initialGameNumber?.takeIf { n -> games.any { it.gameNumber == n } }
                ?: games.lastOrNull()?.gameNumber
                ?: 1,
        )
    }
    var viewOrdinal by rememberSaveable(initialView) { mutableIntStateOf(initialView.ordinal) }

    val availableViews = if (showMatch) SummaryViewKind.matchViews else SummaryViewKind.gameViews
    val rawView = SummaryViewKind.entries.getOrElse(viewOrdinal) { SummaryViewKind.SUMMARY }
    val view = if (rawView in availableViews) rawView else SummaryViewKind.SUMMARY
    if (view.ordinal != viewOrdinal) {
        viewOrdinal = view.ordinal
    }

    val gameIndex = games.indexOfFirst { it.gameNumber == gameNumber }.coerceAtLeast(0)
    val currentGame = games.getOrNull(gameIndex)
    val mark = marked?.takeIf { it.first == currentGame?.gameNumber }?.second

    LaunchedEffect(showMatch, view, gameNumber) {
        AppLog.i("Summary view: ${view.label} (${if (showMatch) "match" else "game $gameNumber"}, games=${games.size})")
    }

    fun selectView(next: SummaryViewKind) {
        viewOrdinal = next.ordinal
        onViewChange?.invoke(next)
    }

    fun selectGame(num: Int, toSummary: Boolean = false) {
        gameNumber = num
        onGameChange?.invoke(num)
        if (showMatch) {
            showMatch = false
            onModeChange?.invoke(false)
        }
        if (toSummary || view !in SummaryViewKind.gameViews) {
            selectView(SummaryViewKind.SUMMARY)
        }
        AppLog.i("Summary game selected: game $num (toSummary=$toSummary)")
    }

    fun setMode(toMatch: Boolean) {
        if (toMatch == showMatch) return
        showMatch = toMatch
        onModeChange?.invoke(toMatch)
        val nextViews = if (toMatch) SummaryViewKind.matchViews else SummaryViewKind.gameViews
        if (view !in nextViews) selectView(SummaryViewKind.SUMMARY)
        AppLog.i("Summary mode switched: ${if (toMatch) "match" else "game $gameNumber"}")
    }

    /** The text of the table on show; null for a chart. */
    fun tableOnShow(): (() -> String?)? = when (view) {
        SummaryViewKind.SUMMARY -> ({ summaryText(showMatch, match, currentGame, matchLength, youLabel, cpuLabel) })
        SummaryViewKind.GAME_PER_GAME -> match?.let { m -> { gamePerGameText(m, youLabel, cpuLabel) } }
        SummaryViewKind.DICE -> ({
            if (showMatch && match != null) diceText(match.dice[0], match.dice[1], match.totalDice, youLabel, cpuLabel)
            else currentGame?.let { diceText(it.dice[0], it.dice[1], it.totalDice, youLabel, cpuLabel) }
        })
        else -> null
    }

    Column(modifier.fillMaxSize().safeDrawingPadding().background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
        val switch = allowMatchSwitch && match != null
        val picker = !showMatch && currentGame != null
        if (switch || picker || actions.onOpenWindow != null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                FlowRow(Modifier.weight(1f), itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (switch) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(selected = showMatch, onClick = { setMode(true) }, label = { Text("Match") })
                        FilterChip(selected = !showMatch, onClick = { setMode(false) }, label = { Text("Game") })
                    }
                    if (picker) GamePicker(games, gameIndex, youLabel, cpuLabel) { selectGame(it) }
                }
                actions.onOpenWindow?.let { open ->
                    ToolButton(Icons.AutoMirrored.Filled.OpenInNew, "Open in its own window", iconOnly = true, onClick = open)
                }
            }
        }
        SummaryTabs(availableViews, view, ::selectView)
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val narrow = maxWidth < 560.dp
            when (view) {
                SummaryViewKind.SUMMARY -> SummaryTableView(
                    isMatchMode = showMatch,
                    match = match,
                    game = currentGame,
                    matchLength = matchLength,
                    colors = colors,
                    youLabel = youLabel,
                    cpuLabel = cpuLabel,
                    winnerName = winnerName,
                    compact = narrow,
                    banners = { summaryBanners(showMatch) },
                    footerExtra = { summaryFooter(showMatch) },
                )
                SummaryViewKind.GAME_PER_GAME -> if (match != null) {
                    GamePerGameView(
                        match = match,
                        colors = colors,
                        youLabel = youLabel,
                        cpuLabel = cpuLabel,
                        onSelectGame = { num -> selectGame(num, toSummary = true) },
                    )
                }
                SummaryViewKind.PROGRESSION -> if (match != null) {
                    MatchProgressionChart(match, colors, youLabel, cpuLabel, onGo = onGo)
                }
                SummaryViewKind.WIN_CHANCES -> if (currentGame != null) {
                    GameWinningChancesChart(currentGame, colors, youLabel, cpuLabel, onGo = onGo, marked = mark)
                }
                SummaryViewKind.EQUITY -> if (currentGame != null) {
                    GameEquityChart(currentGame, colors, youLabel, cpuLabel, onGo = onGo, marked = mark)
                }
                SummaryViewKind.ERRORS -> if (showMatch && match != null) {
                    MatchErrorsChart(match, colors, youLabel, cpuLabel, onGo = onGo)
                } else if (currentGame != null) {
                    GameErrorsChart(currentGame, colors, youLabel, cpuLabel, onGo = onGo, marked = mark)
                }
                SummaryViewKind.LUCK -> if (showMatch && match != null) {
                    MatchLuckChart(match, colors, onGo = onGo)
                } else if (currentGame != null) {
                    GameLuckChart(currentGame, matchLength, colors, youLabel, cpuLabel, onGo = onGo, marked = mark)
                }
                SummaryViewKind.DICE -> {
                    val d = if (showMatch && match != null) Triple(match.dice[0], match.dice[1], match.totalDice)
                    else currentGame?.let { Triple(it.dice[0], it.dice[1], it.totalDice) }
                    if (d != null) DiceTableView(d.first, d.second, d.third, colors, youLabel, cpuLabel)
                }
            }
        }

        SummaryButtons(actions, tableOnShow())
    }
}

/** A tab for each view; where they don't fit one line, a list to pick from. */
@Composable
private fun SummaryTabs(views: List<SummaryViewKind>, selected: SummaryViewKind, onSelect: (SummaryViewKind) -> Unit) =
    BoxWithConstraints(Modifier.fillMaxWidth()) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val needed = remember(views, density) {
        val style = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
        with(density) { views.sumOf { measurer.measure(it.label, style).size.width }.toDp() } + 16.dp * views.size + 8.dp
    }
    if (needed > maxWidth) {
        var open by remember { mutableStateOf(false) }
        Box(Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
            OutlinedButton(onClick = { open = true }, contentPadding = PaddingValues(start = 10.dp, end = 4.dp)) {
                Text(selected.label, maxLines = 1)
                Icon(Icons.Default.ArrowDropDown, "Choose what the summary shows", Modifier.size(20.dp))
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                views.forEach { v ->
                    DropdownMenuItem(
                        text = { Text(v.label, fontWeight = if (v == selected) FontWeight.Bold else FontWeight.Normal) },
                        trailingIcon = if (v == selected) ({ Icon(Icons.Default.Check, null) }) else null,
                        onClick = { open = false; onSelect(v) },
                    )
                }
            }
        }
        return@BoxWithConstraints
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        views.forEach { v ->
            val on = v == selected
            Column(Modifier.width(IntrinsicSize.Max).clickable { onSelect(v) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    v.label, fontSize = 14.sp, maxLines = 1, softWrap = false,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
                Spacer(Modifier.fillMaxWidth().height(2.dp).background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent))
            }
        }
    }
}

/** The game on show, with arrows to the ones beside it. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun GamePicker(games: List<GameAnalytics>, index: Int, youLabel: String, cpuLabel: String, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val game = games.getOrNull(index) ?: return
    fun label(g: GameAnalytics) = "Game ${g.gameNumber} (${g.scoreBefore.getOrElse(0) { 0 }}-${g.scoreBefore.getOrElse(1) { 0 }})"
    // The wheel over the picker goes through the games, one for each notch.
    var turned by remember { mutableStateOf(0f) }
    val wheel = Modifier.onPointerEvent(PointerEventType.Scroll) { event ->
        val change = event.changes.firstOrNull() ?: return@onPointerEvent
        if (games.size < 2 || change.scrollDelta.y == 0f) return@onPointerEvent
        event.changes.forEach { it.consume() }
        val (step, rest) = wheelStep(turned, change.scrollDelta.y)
        turned = rest
        val to = (index + step).coerceIn(0, games.lastIndex)
        if (to != index) onSelect(games[to].gameNumber)
    }
    Row(wheel, verticalAlignment = Alignment.CenterVertically) {
        if (games.size > 1) ToolButton(Icons.AutoMirrored.Filled.NavigateBefore, "Previous game", enabled = index > 0, iconOnly = true) { onSelect(games[index - 1].gameNumber) }
        Box {
            TextButton(onClick = { open = true }, enabled = games.size > 1, contentPadding = PaddingValues(start = 8.dp, end = 2.dp)) {
                Text(label(game), maxLines = 1)
                if (games.size > 1) Icon(Icons.Default.ArrowDropDown, "Choose game", Modifier.size(20.dp))
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                games.forEach { g ->
                    val entry = formatGameMenuEntry(g, youLabel, cpuLabel)
                    val selected = g.gameNumber == game.gameNumber
                    // Not a menu item, whose height and width are fixed: long names must be whole.
                    Row(
                        Modifier.fillMaxWidth().clickable { open = false; onSelect(g.gameNumber) }.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                            Text(entry.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(Modifier.padding(start = 12.dp).size(20.dp)) { if (selected) Icon(Icons.Default.Check, "Shown", Modifier.size(20.dp)) }
                    }
                }
            }
        }
        if (games.size > 1) ToolButton(Icons.AutoMirrored.Filled.NavigateNext, "Next game", enabled = index < games.lastIndex, iconOnly = true) { onSelect(games[index + 1].gameNumber) }
    }
}

/** The buttons at the bottom right, the main one last; Delete stands apart at the left. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryButtons(actions: SummaryActions, table: (() -> String?)?) {
    if (actions.onPrimary == null && actions.onReview == null && actions.onReviewMarked == null && actions.onEndSession == null &&
        actions.onQuiz == null && actions.onDelete == null && !actions.copy
    ) return
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.onDelete?.let { TextButton(colors = com.boldblot.backgammonplyground.ui.controls.dangerColors(), onClick = it) { Text("Delete") } }
        FlowRow(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (actions.copy) OutlinedButton(onClick = { table?.invoke()?.let(PositionShare::text) }, enabled = table != null) { Text("Copy") }
            actions.onQuiz?.let { OutlinedButton(onClick = it, enabled = actions.quizEnabled) { Text("Quiz this match") } }
            actions.onReviewMarked?.let { OutlinedButton(onClick = it, enabled = actions.reviewMarkedEnabled) { Text("Review marked") } }
            actions.onReview?.let { OutlinedButton(onClick = it, enabled = actions.reviewEnabled) { Text(actions.reviewLabel ?: "Review") } }
            actions.onEndSession?.let { OutlinedButton(onClick = it) { Text("End session") } }
            actions.onPrimary?.let { Button(onClick = it) { Text(actions.primaryLabel.orEmpty()) } }
        }
    }
}
