package com.boldblot.backgammonplyground.ui.stats

import com.boldblot.backgammonplyground.ui.components.chartDate
import com.boldblot.backgammonplyground.ui.components.dateText
import kotlinx.coroutines.flow.first
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.components.PanelTabs
import com.boldblot.backgammonplyground.data.MatchStatus
import com.boldblot.backgammonplyground.core.Profiles
import com.boldblot.backgammonplyground.core.Opponent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.BoxWithConstraints
import com.boldblot.backgammonplyground.ui.board.LocalPlayerName
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import androidx.compose.runtime.LaunchedEffect
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.saveable.rememberSaveable
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.DiceTotals
import com.boldblot.backgammonplyground.core.Elo
import com.boldblot.backgammonplyground.core.PerformanceTotals
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.data.MatchTypeFilter
import com.boldblot.backgammonplyground.data.PeriodFilter
import com.boldblot.backgammonplyground.data.StatsFilter
import com.boldblot.backgammonplyground.data.StatsReport
import com.boldblot.backgammonplyground.ui.components.GroupedBarChart
import com.boldblot.backgammonplyground.ui.components.Labelled
import com.boldblot.backgammonplyground.ui.components.LineChart
import com.boldblot.backgammonplyground.ui.components.fmt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StatsState(
    val loading: Boolean = true, val filter: StatsFilter = StatsFilter(), val report: StatsReport? = null,
    /** The opponents to choose from, most played first: key and name. */
    val opponents: List<Pair<String, String>> = emptyList(),
    /** The one chosen; null: all. */
    val opponent: String? = null,
    /** Each match's opponent, by name. */
    val names: Map<Long, String> = emptyMap(),
    val gate: StatsGate = StatsGate(),
)

class StatsViewModel(private val app: PlyGroundApp) : ViewModel() {
    private val _state = MutableStateFlow(StatsState())
    val state: StateFlow<StatsState> = _state.asStateFlow()

    init { load(StatsFilter()) }

    fun load(filter: StatsFilter, opponent: String? = _state.value.opponent) {
        _state.value = _state.value.copy(loading = true, filter = filter.copy(only = null), opponent = opponent)
        viewModelScope.launch {
            val settings = app.settings.settings.first()
            val stored = Profiles.decode(settings.playerProfilesJson)
            val me = settings.playerName.ifBlank { "Player" }
            val matches = app.repository.profileRawData().first
            // The other side of each match: a player's profile, or the computer's level.
            val against = matches.associate { m ->
                val other = Profiles.sides(m.cpuLevel, m.imported, me).second?.let { Profiles.profileOf(it, stored, me) }
                m.id to (other?.let { it.id to it.name } ?: ("cpu:${m.cpuLevel}" to Opponent.displayName(m.cpuLevel)))
            }
            val opponents = matches.filter { it.inStats && it.status == MatchStatus.FINISHED }
                .groupBy { against.getValue(it.id) }.entries.sortedByDescending { it.value.size }.map { it.key }.distinctBy { it.first }
            val chosen = opponent?.takeIf { key -> opponents.any { it.first == key } }
            val only = chosen?.let { key -> against.filterValues { it.first == key }.keys }
            val report = app.repository.stats(filter.copy(only = only))
            _state.value = StatsState(
                loading = false, filter = filter.copy(only = null), report = report,
                opponents = opponents, opponent = chosen, names = against.mapValues { it.value.second },
                gate = statsGate(matches),
            )
        }
    }

    /** "Count them": the imported matches the user plays in. */
    fun countImported() {
        val ids = _state.value.gate.uncounted
        viewModelScope.launch {
            app.repository.countInStats(ids)
            load(_state.value.filter)
        }
    }
}


private val MODES = listOf("Games", "Players", "Quiz")

@Composable
fun StatsScreen(
    vm: StatsViewModel,
    app: com.boldblot.backgammonplyground.PlyGroundApp,
    quizFirst: Boolean = false,
    onOpenFolder: (Long) -> Unit = {},
    onOpenLabel: (String) -> Unit = {},
    onOpenMatch: (Long) -> Unit = {},
) {
    val st by vm.state.collectAsState()
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    // 0 = Games, 1 = Players, 2 = Quiz
    var mode by rememberSaveable { mutableStateOf(if (quizFirst) 2 else 0) }
    var selectedPlayerId by rememberSaveable { mutableStateOf<String?>(null) }
    // Coming back to this window: games may have finished meanwhile.
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) { if (focused) vm.load(st.filter) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(300.dp)) {
                PanelTabs(MODES, mode) { i ->
                    mode = i
                    if (i != 1) selectedPlayerId = null
                }
            }
            Spacer(Modifier.weight(1f))
            if (mode == 0) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = shell.statsDashboard, onClick = { shell.statisticsLook(true) }, label = { Text("Dashboard") })
                FilterChip(selected = !shell.statsDashboard, onClick = { shell.statisticsLook(false) }, label = { Text("Two columns") })
            }
        }
        HorizontalDivider()
        when (mode) {
            2 -> com.boldblot.backgammonplyground.ui.positions.QuizStatsBody(app, onOpenFolder, onOpenLabel)
            1 -> PlayersBody(app = app, selectedProfileId = selectedPlayerId, onSelectProfile = { selectedPlayerId = it }, onOpenMatch = onOpenMatch)
            else -> if (!st.loading && st.gate.blocked) NothingCounted(st.gate, vm::countImported) else {
                Filters(st, vm)
                if (!st.loading && st.gate.uncounted.isNotEmpty()) UncountedLine(st.gate.uncounted.size, vm::countImported)
                Box(Modifier.fillMaxSize()) {
                    val r = st.report
                    if (st.loading || r == null) {
                        CircularProgressIndicator(Modifier.align(Alignment.Center))
                    } else {
                        BoxWithConstraints(Modifier.fillMaxSize()) {
                            val width = maxWidth
                            Column(Modifier.fillMaxSize().desktopVerticalScroll().padding(horizontal = 12.dp)) {
                                if (shell.statsDashboard) Dashboard(r, st.names, width, onOpenMatch) else Cards(r, st.names, width, onOpenMatch)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Filters(st: StatsState, vm: StatsViewModel) {
    val f = st.filter
    FlowRow(
        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(ChipGapV),
    ) {
        PickList("Type", MatchTypeFilter.entries.map { it to it.label }, f.type) { vm.load(f.copy(type = it)) }
        PickList("Opponent", listOf<Pair<String?, String>>(null to "All") + st.opponents, st.opponent) { vm.load(f, it) }
        PickList("Period", PeriodFilter.entries.map { it to it.label }, f.period) { vm.load(f.copy(period = it)) }
    }
}

/** In place of the figures, where there is nothing to make them from. */
@Composable
private fun NothingCounted(gate: StatsGate, onCount: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(gate.blockText(), style = MaterialTheme.typography.bodyLarge)
        if (gate.uncounted.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onCount) { Text("Count them") }
        }
    }
}

@Composable
private fun UncountedLine(n: Int, onCount: () -> Unit) {
    Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(uncountedText(n) + ".", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onCount) { Text("Count them") }
    }
}

/** A choice of one in a short list, opening under its button. */
@Composable
internal fun <T> PickList(name: String, options: List<Pair<T, String>>, chosen: T, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }) {
            Text("$name: ${options.firstOrNull { it.first == chosen }?.second ?: "All"}", maxLines = 1)
            Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(18.dp))
        }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            options.forEach { (value, label) -> DropdownMenuItem(text = { Text(label) }, onClick = { open = false; onPick(value) }) }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun Hero(value: String, caption: String) {
    Column {
        Text(value, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(caption, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun pctOf(a: Int, b: Int) = if (b == 0) "–" else "${fmt(100.0 * a / b)}%"

/** The key figures, the PR graph large, then the rest in as many columns as the width holds. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Dashboard(r: StatsReport, names: Map<Long, String>, width: Dp, onOpenMatch: (Long) -> Unit) {
    val h = r.human
    val tiles = listOf(
        "PR" to (h.pr?.let { fmt(it, 2) } ?: "–"),
        "Checker PR" to (h.checkerPr?.let { fmt(it, 2) } ?: "–"),
        "Cube PR" to (h.cubePr?.let { fmt(it, 2) } ?: "–"),
        "XG Elo" to (h.pr?.let { fmt(XgRules.eloEquivalent(it), 0) } ?: "–"),
        "Matches won (${pctOf(r.matchesWon, r.matchesPlayed)})" to "${r.matchesWon} of ${r.matchesPlayed}",
        "Games won (${pctOf(r.gamesWon, r.gamesPlayed)})" to "${r.gamesWon} of ${r.gamesPlayed}",
        "Net luck per game" to (if (r.gamesPlayed == 0) "–" else fmt((h.luck - r.cpu.luck) / r.gamesPlayed, 3)),
    )
    val inRow = if (width >= 940.dp) tiles.size else 4
    FlowRow(
        Modifier.fillMaxWidth().padding(vertical = 6.dp), maxItemsInEachRow = inRow,
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tiles.forEach { (name, value) ->
            Card(Modifier.weight(1f)) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    PrSection(r, names, 300.dp, onOpenMatch)
    val parts: List<@Composable () -> Unit> = listOf(
        { PerformanceSection(r, tiles = true); ResultsSection(r, tiles = true) },
        { RatingSection(r, names, onOpenMatch); LuckSection(r, tiles = true) },
        { Section("Dice") { DiceSection(r.humanDice, r.cpuDice) } },
    )
    when {
        width >= 1100.dp -> Columns(parts)
        width >= 800.dp -> Columns(listOf({ parts[0](); parts[2]() }, parts[1]))
        else -> parts.forEach { it() }
    }
}

/** The cards in two columns, or one where the window is narrow. */
@Composable
private fun Cards(r: StatsReport, names: Map<Long, String>, width: Dp, onOpenMatch: (Long) -> Unit) {
    val left: @Composable () -> Unit = { PerformanceSection(r); RatingSection(r, names, onOpenMatch); ResultsSection(r) }
    val right: @Composable () -> Unit = { PrSection(r, names, 180.dp, onOpenMatch); LuckSection(r); Section("Dice") { DiceSection(r.humanDice, r.cpuDice) } }
    if (width >= 800.dp) Columns(listOf(left, right))
    else {
        PerformanceSection(r); PrSection(r, names, 180.dp, onOpenMatch); RatingSection(r, names, onOpenMatch)
        ResultsSection(r); LuckSection(r); Section("Dice") { DiceSection(r.humanDice, r.cpuDice) }
    }
}

@Composable
internal fun Columns(parts: List<@Composable () -> Unit>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        parts.forEach { part -> Column(Modifier.weight(1f)) { part() } }
    }
}

@Composable
private fun PerformanceSection(r: StatsReport, tiles: Boolean = false) {
    val h = r.human
    // [tiles]: the figures the Dashboard's tiles show are not repeated here.
    Section("Performance (XG PR)") {
        if (tiles) {
            Text(
                h.pr?.let { XgRules.ratingName(it) } ?: "No analyzed decisions yet",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Hero(h.pr?.let { fmt(it, 2) } ?: "–", h.pr?.let { XgRules.ratingName(it) } ?: "No analyzed decisions yet")
            }
            Spacer(Modifier.height(8.dp))
            Labelled("Checker play PR", h.checkerPr?.let { fmt(it, 2) } ?: "–")
            Labelled("Cube PR", h.cubePr?.let { fmt(it, 2) } ?: "–")
        }
        Labelled("Decisions (checker / cube)", "${h.checkerDecisions} / ${h.cubeDecisions}")
        Labelled("Checker errors / blunders", "${h.checkerErrors} / ${h.checkerBlunders}")
        Labelled("Double errors / blunders", "${h.doubleErrors} / ${h.doubleBlunders}")
        Labelled("Take errors / blunders", "${h.takeErrors} / ${h.takeBlunders}")
        Labelled("Error rate (NJ/GNUBG, mEMG per move)", r.njErrorRate?.let { fmt(it, 1) } ?: "–")
        if (!tiles) h.pr?.let { Labelled("XG Elo equivalent", fmt(XgRules.eloEquivalent(it), 0)) }
        Labelled("Computer PR (same games)", r.cpu.pr?.let { fmt(it, 2) } ?: "–")
        Text(
            "PR = 500 × average equity lost per non-obvious decision (XG definition). Lower is better.",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** "12 Mar 2026 · vs Anna", for the point of a graph. */
private fun tip(time: Long, match: Long?, names: Map<Long, String>): String =
    dateText(time) + names[match]?.let { " · vs $it" }.orEmpty()

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrSection(r: StatsReport, names: Map<Long, String>, height: Dp, onOpenMatch: (Long) -> Unit) {
    if (r.prHistory.size < 2) return
    val h = r.human
    Section("PR per match") {
        var kind by rememberSaveable { mutableStateOf(PrKind.TOTAL) }
        var windowXp by rememberSaveable { mutableStateOf(0) }
        FlowRow(Modifier.padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
            PrKind.entries.forEach { k -> FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k.label) }) }
            Spacer(Modifier.width(12.dp))
            listOf(0, 50, 100, 200, 500).forEach { xp ->
                FilterChip(selected = windowXp == xp, onClick = { windowXp = xp }, label = { Text(if (xp == 0) "Per match" else "Last $xp XP") })
            }
        }
        val points = if (windowXp > 0) {
            com.boldblot.backgammonplyground.data.rollingXpPrPoints(r.prHistory, windowXp, kind.ordinal)
        } else {
            r.prHistory.mapNotNull { p -> k(kind, p)?.let { p to it } }
        }
        val avg = when (kind) {
            PrKind.TOTAL -> h.pr
            PrKind.CHECKER -> h.checkerPr
            PrKind.CUBE -> h.cubePr
        }
        if (points.size >= 2) {
            LineChart(
                values = points.map { it.second },
                labels = points.map { chartDate(it.first.time) },
                valueFormat = { fmt(it, 1) },
                reference = avg,
                referenceLabel = avg?.let { "average ${fmt(it, 1)}" },
                tips = points.map { tip(it.first.time, it.first.matchId, names) },
                onPick = { i -> points.getOrNull(i)?.let { onOpenMatch(it.first.matchId) } },
                height = height,
            )
        } else {
            Text("Not enough matches with ${kind.label.lowercase()} decisions yet.", style = MaterialTheme.typography.bodyMedium)
        }
        if (windowXp > 0) {
            Text(
                "Decision-weighted PR over the last $windowXp match points (unlimited sessions skipped).",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (kind == PrKind.CUBE) {
            Text(
                "Matches without a cube decision are left out.",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RatingSection(r: StatsReport, names: Map<Long, String>, onOpenMatch: (Long) -> Unit) {
    Section("Rating (FIBS formula)") {
        Hero(fmt(r.elo, 0), "${Elo.title(r.elo)} · experience ${r.experience}")
        if (r.eloHistory.size >= 2) {
            Spacer(Modifier.height(8.dp))
            LineChart(
                values = r.eloHistory.map { it.second },
                labels = r.eloHistory.map { chartDate(it.first) },
                valueFormat = { fmt(it, 0) },
                tips = r.eloHistory.mapIndexed { i, p -> tip(p.first, r.eloMatches.getOrNull(i), names) },
                onPick = { i -> r.eloMatches.getOrNull(i)?.let(onOpenMatch) },
            )
        }
        Text(
            "Updated after every completed match against the computer (not unlimited sessions, nor matches you left out of the statistics).",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ResultsSection(r: StatsReport, tiles: Boolean = false) {
    Section("Results") {
        if (!tiles) {
            Labelled("Matches won", "${r.matchesWon} of ${r.matchesPlayed} (${pctOf(r.matchesWon, r.matchesPlayed)})")
            Labelled("Games won", "${r.gamesWon} of ${r.gamesPlayed} (${pctOf(r.gamesWon, r.gamesPlayed)})")
        }
        Labelled("Gammons won / lost", "${r.gammonsWon} / ${r.gammonsLost}")
        Labelled("Backgammons won / lost", "${r.backgammonsWon} / ${r.backgammonsLost}")
        if (r.moneyGames > 0) {
            val net = r.moneyPointsWon - r.moneyPointsLost
            Labelled("Unlimited: points won / lost", "${r.moneyPointsWon} / ${r.moneyPointsLost}")
            Labelled("Unlimited: net per game", fmt(net.toDouble() / r.moneyGames, 3))
        }
    }
}

@Composable
private fun LuckSection(r: StatsReport, tiles: Boolean = false) {
    val h = r.human
    Section("Luck") {
        LuckRows(LocalPlayerName.current, h, r.gamesPlayed)
        LuckRows("Computer", r.cpu, r.gamesPlayed)
        if (!tiles) Labelled("Net luck per game (you − computer)", if (r.gamesPlayed == 0) "–" else fmt((h.luck - r.cpu.luck) / r.gamesPlayed, 3))
        if (r.adjustedMatchGames > 0) Labelled(
            "Luck-adjusted result per match game (MWC)",
            com.boldblot.backgammonplyground.ui.game.luckAdjustedText(r.adjustedMatchSum / r.adjustedMatchGames, money = false) + " (${r.adjustedMatchGames} games)",
        )
        if (r.adjustedMoneyGames > 0) Labelled(
            "Luck-adjusted result per unlimited game",
            com.boldblot.backgammonplyground.ui.game.luckAdjustedText(r.adjustedMoneySum / r.adjustedMoneyGames, money = true) + " (${r.adjustedMoneyGames} games)",
        )
        Text(
            "Luck = equity of the roll's best play minus the average over all rolls (0-ply), for each player's " +
                "own rolls, so both players can be lucky; the net luck shows who was luckier.",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private enum class PrKind(val label: String) { TOTAL("Total"), CHECKER("Checker"), CUBE("Cube") }

private fun k(kind: PrKind, p: com.boldblot.backgammonplyground.data.PrPoint): Double? = when (kind) {
    PrKind.TOTAL -> p.pr
    PrKind.CHECKER -> p.checkerPr
    PrKind.CUBE -> p.cubePr
}

@Composable
private fun LuckRows(who: String, p: PerformanceTotals, games: Int) {
    Labelled("$who: luck per game", if (games == 0) "–" else fmt(p.luck / games, 3))
    Labelled("$who: luck per roll", if (p.rolls == 0) "–" else fmt(p.luck / p.rolls, 4))
}

@Composable
private fun DiceSection(you: DiceTotals, cpu: DiceTotals) {
    Labelled("Rolls (you / computer)", "${you.rolls} / ${cpu.rolls}")
    Labelled("Doubles (expected 16.7%)", "${pctOf(you.doubles, you.rolls)} / ${pctOf(cpu.doubles, cpu.rolls)}")
    Labelled(
        "Average pips per roll (expected 8.17)",
        "${if (you.rolls == 0) "–" else fmt(you.pips.toDouble() / you.rolls, 2)} / ${if (cpu.rolls == 0) "–" else fmt(cpu.pips.toDouble() / cpu.rolls, 2)}",
    )
    if (you.rolls + cpu.rolls == 0) return
    Spacer(Modifier.height(8.dp))
    Text("Rolls containing each number", style = MaterialTheme.typography.titleSmall)
    val playerName = LocalPlayerName.current
    fun share(d: DiceTotals) = d.faceCounts().map { if (d.rolls == 0) 0.0 else 100.0 * it / d.rolls }
    GroupedBarChart(
        groups = (1..6).map { it.toString() },
        series = listOf(playerName to share(you), "Computer" to share(cpu)),
        valueFormat = { "${fmt(it, 0)}%" },
        reference = 100.0 * 11 / 36,
        referenceLabel = "expected 30.6%",
        modifier = Modifier.padding(top = 6.dp),
    )
    var table by remember { mutableStateOf(false) }
    TextButton(onClick = { table = !table }) { Text(if (table) "Hide roll table" else "Show roll table") }
    if (table) RollTable(you, cpu)
}

@Composable
private fun RollTable(you: DiceTotals, cpu: DiceTotals) {
    Row(Modifier.fillMaxWidth()) {
        Text("Roll", Modifier.width(56.dp), style = MaterialTheme.typography.labelMedium)
        Text(LocalPlayerName.current, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
        Text("Computer", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
        Text("Expected", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
    }
    HorizontalDivider()
    for (a in 6 downTo 1) for (b in a downTo 1) {
        val expected = if (a == b) 1.0 / 36 else 2.0 / 36
        Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
            Text("$a-$b", Modifier.width(56.dp), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            Text("${you.count(a, b)} (${pctOf(you.count(a, b), you.rolls)})", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            Text("${cpu.count(a, b)} (${pctOf(cpu.count(a, b), cpu.rolls)})", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            Text("${fmt(expected * 100)}%", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        }
    }
}
