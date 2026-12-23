package com.boldblot.backgammonplyground.ui.stats

import com.boldblot.backgammonplyground.ui.components.chartDate
import com.boldblot.backgammonplyground.ui.components.dateText
import androidx.compose.foundation.background
import com.boldblot.backgammonplyground.data.rollingXpPrPoints
import com.boldblot.backgammonplyground.ui.components.RowSelection
import com.boldblot.backgammonplyground.ui.components.listKeys
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Merge
import androidx.compose.material.icons.filled.Search
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.Elo
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.PerformanceTotals
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PlayerProfile
import com.boldblot.backgammonplyground.core.ProfileRating
import com.boldblot.backgammonplyground.core.ProfileRatings
import com.boldblot.backgammonplyground.core.Profiles
import com.boldblot.backgammonplyground.core.RatingMatch
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.data.AppJson
import com.boldblot.backgammonplyground.data.GameEntity
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus
import com.boldblot.backgammonplyground.data.MatchTypeFilter
import com.boldblot.backgammonplyground.data.PeriodFilter
import com.boldblot.backgammonplyground.data.PrPoint
import com.boldblot.backgammonplyground.data.StatsFilter
import com.boldblot.backgammonplyground.data.aggregateStats
import com.boldblot.backgammonplyground.data.lastMatches
import com.boldblot.backgammonplyground.data.matchesInLastXp
import com.boldblot.backgammonplyground.ui.components.Labelled
import com.boldblot.backgammonplyground.ui.components.LineChart
import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.components.fmt
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import com.boldblot.backgammonplyground.ui.components.Tooltip
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Minimum analyzed decisions before showing XG rating equivalent on a player profile. */
const val PROFILE_ELO_MIN_DECISIONS = 50


private data class ProfileListRow(
    val profile: PlayerProfile,
    val matches: Int,
    val pr: Double?,
    val rating: ProfileRating?,
    val lastPlayedAt: Long?,
    /** The matches to a number of points this player won and lost against the user. */
    val beatMe: Int = 0,
    val lostToMe: Int = 0,
)

/** The columns of the list of players; [width] 0: the name's, which takes the rest. */
private enum class PlayerColumn(val title: String, val width: Int) {
    NAME("Name", 0), MATCHES("Matches", 72), PR("PR", 48), RATING("Rating", 60), AGAINST("Vs you", 64), PLAYED("Last played", 104),
}

/** The list by [column], the other way round with [down]; a player without a value comes last either way. */
private fun sortedRows(rows: List<ProfileListRow>, column: PlayerColumn, down: Boolean): List<ProfileListRow> {
    fun <T : Comparable<T>> by(value: (ProfileListRow) -> T?): List<ProfileListRow> {
        val (known, unknown) = rows.partition { value(it) != null }
        val up = known.sortedBy { value(it)!! }
        return (if (down) up.reversed() else up) + unknown
    }
    return when (column) {
        PlayerColumn.NAME -> by { it.profile.name.lowercase() }
        PlayerColumn.MATCHES -> by { it.matches }
        PlayerColumn.PR -> by { it.pr }
        PlayerColumn.RATING -> by { it.rating?.rating }
        PlayerColumn.AGAINST -> by { r -> (r.beatMe - r.lostToMe).takeIf { r.beatMe + r.lostToMe > 0 } }
        PlayerColumn.PLAYED -> by { it.lastPlayedAt }
    }
}

private data class LoadedPlayersData(
    val matches: List<MatchEntity>,
    val summaries: List<GameEntity>,
    val storedElo: Double,
    val storedExp: Int,
    val profiles: List<PlayerProfile>,
    val rows: List<ProfileListRow>,
    val ratings: Map<String, ProfileRating>,
    val allLibraryNames: List<String>,
)

private fun sideForProfile(
    m: MatchEntity,
    profile: PlayerProfile,
    stored: List<PlayerProfile>,
    playerName: String,
): Int? {
    val (s0, s1) = Profiles.sides(m.cpuLevel, m.imported, playerName)
    val id0 = s0?.let { Profiles.profileOf(it, stored, playerName).id }
    val id1 = s1?.let { Profiles.profileOf(it, stored, playerName).id }
    return when {
        id0 == profile.id -> Player.HUMAN
        id1 == profile.id -> Player.CPU
        else -> null
    }
}

private suspend fun loadPlayersData(
    app: PlyGroundApp,
    storedProfiles: List<PlayerProfile>,
    playerName: String,
): LoadedPlayersData = withContext(Dispatchers.Default) {
    val (matches, summaries, storedEloPair) = app.repository.profileRawData()
    val t0 = System.nanoTime()
    val ratingMatches = matches
        .filter { it.status == MatchStatus.FINISHED }
        .map { RatingMatch(it.id, it.playedOrStarted, it.length, it.winner, it.cpuLevel, it.imported) }
    val ratings = ProfileRatings.replay(ratingMatches, storedProfiles, playerName)
    val elapsedMs = (System.nanoTime() - t0) / 1_000_000L
    val profiles = Profiles.collect(
        matches.map { it.cpuLevel to it.imported },
        storedProfiles,
        playerName,
    )
    AppLog.i("Profiles: replayed ratings for ${ratingMatches.size} matches and ${profiles.size} profiles in $elapsedMs ms")

    val libraryNames = LinkedHashSet<String>()
    val meName = playerName.trim().ifEmpty { "Player" }
    for (m in matches) {
        val (s0, s1) = Profiles.sides(m.cpuLevel, m.imported, meName)
        s0?.takeIf { it.isNotBlank() }?.let { libraryNames += it }
        s1?.takeIf { it.isNotBlank() }?.let { libraryNames += it }
    }

    val rows = profiles.map { prof ->
        val relevant = matches.filter { m ->
            if (m.status != MatchStatus.FINISHED) return@filter false
            if (prof.isMe && !m.inStats) return@filter false
            sideForProfile(m, prof, storedProfiles, meName) != null
        }
        var totalError = 0.0
        var decisions = 0
        for (m in relevant) {
            val side = sideForProfile(m, prof, storedProfiles, meName) ?: continue
            val raw = if (side == Player.HUMAN) m.humanPerformance else m.cpuPerformance
            val perf = raw?.let { runCatching { AppJson.decodeFromString<PerformanceTotals>(it) }.getOrNull() } ?: continue
            totalError += perf.totalError
            decisions += perf.decisions
        }
        val pr = if (decisions > 0) XgRules.PR_SCALE * totalError / decisions else null
        var beatMe = 0
        var lostToMe = 0
        if (!prof.isMe) for (m in relevant) {
            if (m.length == 0 || !m.inStats || m.winner == null) continue
            val side = sideForProfile(m, prof, storedProfiles, meName) ?: continue
            val (s0, s1) = Profiles.sides(m.cpuLevel, m.imported, meName)
            val other = (if (side == Player.HUMAN) s1 else s0) ?: continue
            if (!Profiles.profileOf(other, storedProfiles, meName).let { it.isMe || Profiles.isMeName(other, storedProfiles, meName) }) continue
            if (m.winner == side) beatMe++ else lostToMe++
        }
        ProfileListRow(
            beatMe = beatMe,
            lostToMe = lostToMe,
            profile = prof,
            matches = relevant.size,
            pr = pr,
            rating = ratings[prof.id],
            lastPlayedAt = relevant.maxOfOrNull { it.playedOrStarted },
        )
    }.sortedWith(compareByDescending<ProfileListRow> { it.profile.isMe }.thenByDescending { it.matches }.thenBy { it.profile.name.lowercase() })

    LoadedPlayersData(
        matches = matches,
        summaries = summaries,
        storedElo = storedEloPair.first,
        storedExp = storedEloPair.second,
        profiles = profiles,
        rows = rows,
        ratings = ratings,
        allLibraryNames = libraryNames.sortedBy { it.lowercase() },
    )
}

/** Players tab inside Statistics: searchable list of profiles, with a detail page per profile. */
@Composable
fun PlayersBody(
    app: PlyGroundApp,
    selectedProfileId: String?,
    onSelectProfile: (String?) -> Unit,
    onOpenMatch: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings by app.settings.settings.collectAsState(initial = null)
    val s = settings ?: return Box(modifier.fillMaxSize()) { CircularProgressIndicator(Modifier.align(Alignment.Center)) }
    val stored = remember(s.playerProfilesJson) { Profiles.decode(s.playerProfilesJson) }
    val playerName = s.playerName.ifBlank { "Player" }
    val scope = rememberCoroutineScope()

    var data by remember { mutableStateOf<LoadedPlayersData?>(null) }
    LaunchedEffect(s.playerProfilesJson, playerName) {
        data = loadPlayersData(app, stored, playerName)
    }

    val loaded = data ?: return Box(modifier.fillMaxSize()) { CircularProgressIndicator(Modifier.align(Alignment.Center)) }

    var query by rememberSaveable { mutableStateOf("") }
    // The column the list is sorted by; null: me first, then the most played.
    var sortBy by rememberSaveable { mutableStateOf<String?>(null) }
    var sortDown by rememberSaveable { mutableStateOf(false) }
    val filtered = remember(loaded.rows, query, sortBy, sortDown) {
        val q = Profiles.normalize(query)
        val found = if (q.isEmpty()) loaded.rows
        else loaded.rows.filter { r ->
            Profiles.normalize(r.profile.name).contains(q) ||
                r.profile.aliases.any { Profiles.normalize(it).contains(q) }
        }
        PlayerColumn.entries.firstOrNull { it.name == sortBy }?.let { sortedRows(found, it, sortDown) } ?: found
    }

    val listPane: @Composable (Modifier, String?) -> Unit = { m, activeId ->
        Column(m.padding(horizontal = 12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search players") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = if (query.isNotEmpty()) {
                    { IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, "Clear") } }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                PlayerColumn.entries.forEach { c ->
                    val on = sortBy == c.name
                    val header: @Composable () -> Unit = {
                        PlayerCell(
                            c, c.title + if (on) (if (sortDown) " ▼" else " ▲") else "",
                            Modifier.clickable {
                                // Names start at A, figures at the most.
                                if (on) sortDown = !sortDown else { sortBy = c.name; sortDown = c != PlayerColumn.NAME && c != PlayerColumn.PR }
                            }.padding(vertical = 6.dp),
                            bold = on, muted = true,
                        )
                    }
                    if (c == PlayerColumn.RATING) Tooltip("All matches") { header() } else header()
                }
            }
            HorizontalDivider()
            // The list's keys: arrows move the highlight (with a profile open, the page follows), Enter opens.
            val ids = filtered.map { it.profile.id }
            val focus = remember { androidx.compose.ui.focus.FocusRequester() }
            var picked by remember(activeId) { mutableStateOf(activeId) }
            val state = androidx.compose.foundation.lazy.rememberLazyListState()
            LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
            LaunchedEffect(picked) {
                val i = ids.indexOf(picked)
                val seen = state.layoutInfo.visibleItemsInfo
                if (i >= 0 && seen.isNotEmpty() && (i <= seen.first().index || i >= seen.last().index)) {
                    state.scrollToItem(if (i <= seen.first().index) i else (i - seen.size + 2).coerceAtLeast(0))
                }
            }
            ScrollingLazyColumn(
                Modifier.weight(1f).listKeys(
                    focus, ids, RowSelection(setOfNotNull(picked), picked),
                    onSelect = { sel -> sel.cursor?.let { picked = it; if (activeId != null) onSelectProfile(it) } },
                    onOpen = { onSelectProfile(it) }, name = { id -> filtered.firstOrNull { it.profile.id == id }?.profile?.name.orEmpty() },
                    page = { (state.layoutInfo.visibleItemsInfo.size - 1).coerceAtLeast(1) },
                ),
                state,
            ) {
                items(filtered, key = { it.profile.id }) { row ->
                    val selected = row.profile.id == picked
                    val name = row.profile.name + if (row.profile.isMe) " (me)" else ""
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable { runCatching { focus.requestFocus() }; picked = row.profile.id; onSelectProfile(row.profile.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PlayerColumn.entries.forEach { c ->
                            val text = when (c) {
                                PlayerColumn.NAME -> name
                                PlayerColumn.MATCHES -> "${row.matches}"
                                PlayerColumn.PR -> row.pr?.let { fmt(it, 1) } ?: "–"
                                PlayerColumn.RATING -> row.rating?.let { fmt(it.rating, 0) } ?: "–"
                                PlayerColumn.AGAINST -> if (row.beatMe + row.lostToMe == 0) "–" else "${row.beatMe}–${row.lostToMe}"
                                PlayerColumn.PLAYED -> row.lastPlayedAt?.let { dateText(it) } ?: "–"
                            }
                            PlayerCell(c, text, bold = c == PlayerColumn.NAME && row.profile.isMe)
                        }
                    }
                }
            }
        }
    }

    val saveProfiles: (List<PlayerProfile>, String) -> Unit = { next, logMsg ->
        AppLog.i(logMsg)
        scope.launch {
            app.settings.update { it.copy(playerProfilesJson = Profiles.encode(next)) }
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val twoPane = maxWidth >= 800.dp
        val activeProfile = if (selectedProfileId != null) {
            loaded.profiles.firstOrNull { it.id == selectedProfileId }
        } else if (twoPane) {
            loaded.profiles.firstOrNull()
        } else {
            null
        }
        if (selectedProfileId != null && loaded.profiles.none { it.id == selectedProfileId }) {
            LaunchedEffect(selectedProfileId) { onSelectProfile(null) }
        }
        val listWidth = (maxWidth * 0.55f).coerceIn(460.dp, 640.dp)
        if (twoPane) {
            Row(Modifier.fillMaxSize()) {
                listPane(Modifier.width(listWidth).fillMaxHeight(), activeProfile?.id)
                VerticalDivider()
                if (activeProfile != null) {
                    ProfileDetailPage(
                        profile = activeProfile,
                        stored = stored,
                        allProfiles = loaded.profiles,
                        allLibraryNames = loaded.allLibraryNames,
                        allMatches = loaded.matches,
                        allSummaries = loaded.summaries,
                        playerName = playerName,
                        libraryMax = s.libraryMax,
                        storedElo = if (activeProfile.isMe) loaded.storedElo else null,
                        storedExp = if (activeProfile.isMe) loaded.storedExp else null,
                        replayedRating = loaded.ratings[activeProfile.id],
                        onOpenMatch = onOpenMatch,
                        onSaveProfiles = saveProfiles,
                        onRemoved = { onSelectProfile(null) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                } else {
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        Text("No players yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else if (activeProfile != null) {
            Column(Modifier.fillMaxSize()) {
                TextButton(onClick = { onSelectProfile(null) }, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text("← All players")
                }
                ProfileDetailPage(
                    profile = activeProfile,
                    stored = stored,
                    allProfiles = loaded.profiles,
                    allLibraryNames = loaded.allLibraryNames,
                    allMatches = loaded.matches,
                    allSummaries = loaded.summaries,
                    playerName = playerName,
                    libraryMax = s.libraryMax,
                    storedElo = if (activeProfile.isMe) loaded.storedElo else null,
                    storedExp = if (activeProfile.isMe) loaded.storedExp else null,
                    replayedRating = loaded.ratings[activeProfile.id],
                    onOpenMatch = onOpenMatch,
                    onSaveProfiles = saveProfiles,
                    onRemoved = { onSelectProfile(null) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        } else {
            listPane(Modifier.fillMaxSize(), null)
        }
    }
}

/** One cell of the list of players. */
@Composable
private fun androidx.compose.foundation.layout.RowScope.PlayerCell(
    column: PlayerColumn, text: String, modifier: Modifier = Modifier, bold: Boolean = false, muted: Boolean = false,
) {
    Text(
        text, (if (column.width == 0) Modifier.weight(1f) else Modifier.width(column.width.dp)).then(modifier),
        style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
        fontWeight = if (bold) FontWeight.SemiBold else null,
        color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        textAlign = if (column.width == 0) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.End,
    )
}

@Composable
private fun ProfileDetailPage(
    profile: PlayerProfile,
    stored: List<PlayerProfile>,
    allProfiles: List<PlayerProfile>,
    allLibraryNames: List<String>,
    allMatches: List<MatchEntity>,
    allSummaries: List<GameEntity>,
    playerName: String,
    libraryMax: Int,
    storedElo: Double?,
    storedExp: Int?,
    replayedRating: ProfileRating?,
    onOpenMatch: (Long) -> Unit,
    onSaveProfiles: (List<PlayerProfile>, String) -> Unit,
    onRemoved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(StatsFilter()) }
    var editing by remember { mutableStateOf(false) }

    val profileMatchesAll = remember(allMatches, profile, stored, playerName) {
        allMatches.filter { m ->
            if (m.status != MatchStatus.FINISHED) return@filter false
            if (profile.isMe && !m.inStats) return@filter false
            sideForProfile(m, profile, stored, playerName) != null
        }
    }
    val hasUnknownDates = remember(profileMatchesAll) {
        profileMatchesAll.any { it.imported && it.playedAt == null }
    }
    val since = filter.period.days?.let { System.currentTimeMillis() - it * 86_400_000L }
    val xpIds = filter.period.xp?.let { xp ->
        matchesInLastXp(profileMatchesAll, xp) { it.playedOrStarted }
    } ?: filter.period.matches?.let { n -> lastMatches(profileMatchesAll, n) { it.playedOrStarted } }
    val matchMap = remember(profileMatchesAll) { profileMatchesAll.associateBy { it.id } }
    fun included(m: MatchEntity): Boolean {
        if (filter.type == MatchTypeFilter.MATCHES && m.length == 0) return false
        if (filter.type == MatchTypeFilter.MONEY && m.length != 0) return false
        if (xpIds != null && m.id !in xpIds) return false
        if (since != null && m.playedOrStarted < since) return false
        return true
    }

    val filteredMatches = remember(profileMatchesAll, filter) {
        profileMatchesAll.filter(::included).sortedWith(compareByDescending<MatchEntity> { it.playedOrStarted }.thenByDescending { it.id })
    }
    val agg = remember(matchMap, allSummaries, filter, stored, playerName) {
        aggregateStats(
            matches = matchMap,
            summaries = allSummaries,
            included = ::included,
            sideOf = { m -> sideForProfile(m, profile, stored, playerName) },
            since = null,
            usePlayedAt = true,
        )
    }
    val realMatches = filteredMatches.filter { it.length > 0 }
    val matchesWon = realMatches.count { m ->
        val side = sideForProfile(m, profile, stored, playerName)
        side != null && m.winner == side
    }
    val xp = realMatches.sumOf { it.length }

    val prHistory = remember(filteredMatches, profile, stored, playerName) {
        filteredMatches.reversed().mapNotNull { m ->
            val side = sideForProfile(m, profile, stored, playerName) ?: return@mapNotNull null
            val raw = if (side == Player.HUMAN) m.humanPerformance else m.cpuPerformance
            val p = raw?.let { runCatching { AppJson.decodeFromString<PerformanceTotals>(it) }.getOrNull() }
            val pr = p?.pr ?: return@mapNotNull null
            PrPoint(m.playedOrStarted, pr, p.checkerPr, p.cubePr, m.length, totals = p, matchId = m.id)
        }
    }

    val matchAt = remember(profileMatchesAll) { profileMatchesAll.associate { it.playedOrStarted to it.id } }
    fun pointTip(id: Long): String {
        val m = matchMap[id] ?: return ""
        val side = sideForProfile(m, profile, stored, playerName) ?: Player.HUMAN
        val (s0, s1) = Profiles.sides(m.cpuLevel, m.imported, playerName)
        return dateText(m.playedOrStarted) + " · vs " + ((if (side == Player.HUMAN) s1 else s0) ?: Opponent.displayName(m.cpuLevel))
    }

    Column(modifier.fillMaxSize()) {
        // Filter chips + Edit button
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (profile.aliases.isNotEmpty()) {
                    Text("Also: ${profile.aliases.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            AssistChip(
                onClick = { editing = true },
                leadingIcon = { Icon(Icons.Default.Edit, null, Modifier.size(16.dp)) },
                label = { Text("Edit") },
            )
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(ChipGapV),
        ) {
            PickList("Type", MatchTypeFilter.entries.map { it to it.label }, filter.type) { filter = filter.copy(type = it) }
            PickList("Period", PeriodFilter.entries.map { it to it.label }, filter.period) { filter = filter.copy(period = it) }
        }
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            // Two columns where each can still hold its figures and charts.
            val wide = maxWidth - 24.dp >= 680.dp
            Column(
                Modifier.fillMaxSize().desktopVerticalScroll().padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val perf = agg.player
                // The chart's choices, kept when the layout changes.
                var kind by rememberSaveable { mutableStateOf(0) }
                var windowXp by rememberSaveable { mutableStateOf(0) }

                // Rating card
                val rating: @Composable () -> Unit = {
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Rating (FIBS formula)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                                ratingFigures(storedElo, storedExp, replayedRating?.rating, replayedRating?.experience).forEach { f ->
                                    Column {
                                        Text(f.name, style = MaterialTheme.typography.labelLarge)
                                        Text(fmt(f.rating, 0), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                                        Text("${Elo.title(f.rating)} · experience ${f.experience}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            val history = replayedRating?.history.orEmpty()
                            if (history.size >= 2) {
                                Spacer(Modifier.height(8.dp))
                                LineChart(
                                    values = history.map { it.second },
                                    labels = history.map { chartDate(it.first) },
                                    valueFormat = { fmt(it, 0) },
                                    tips = history.map { p -> matchAt[p.first]?.let(::pointTip) ?: dateText(p.first) },
                                    onPick = { i -> history.getOrNull(i)?.let { matchAt[it.first] }?.let(onOpenMatch) },
                                )
                            }
                            if (libraryMax > 0) {
                                Text(
                                    "Note: the library limit ($libraryMax matches) deletes old matches, so ratings can differ from an uncapped library.",
                                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            if (hasUnknownDates) {
                                Text(
                                    "Some imported matches have date unknown, ordered by import.",
                                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                }

                // Performance card
                val performance: @Composable () -> Unit = {
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Performance (XG PR)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text(perf.pr?.let { fmt(it, 2) } ?: "–", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                            Text(perf.pr?.let { XgRules.ratingName(it) } ?: "No analyzed decisions", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Labelled("Checker play PR", perf.checkerPr?.let { fmt(it, 2) } ?: "–")
                            Labelled("Cube PR", perf.cubePr?.let { fmt(it, 2) } ?: "–")
                            Labelled("Decisions (checker / cube)", "${perf.checkerDecisions} / ${perf.cubeDecisions}")
                            Labelled("Checker errors / blunders", "${perf.checkerErrors} / ${perf.checkerBlunders}")
                            Labelled("Double errors / blunders", "${perf.doubleErrors} / ${perf.doubleBlunders}")
                            Labelled("Take errors / blunders", "${perf.takeErrors} / ${perf.takeBlunders}")
                            if (perf.pr != null && perf.decisions >= PROFILE_ELO_MIN_DECISIONS) {
                                Labelled("XG Elo equivalent", fmt(XgRules.eloEquivalent(perf.pr!!), 0))
                            } else if (perf.decisions > 0) {
                                Text(
                                    "XG Elo equivalent is shown after at least $PROFILE_ELO_MIN_DECISIONS analyzed decisions (${perf.decisions} so far).",
                                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // PR Chart card
                val prChart: @Composable () -> Unit = {
                    if (prHistory.size >= 2) {
                        Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("PR per match", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Total", "Checker", "Cube").forEachIndexed { i, lbl ->
                                        FilterChip(selected = kind == i, onClick = { kind = i }, label = { Text(lbl) })
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                                    items(listOf(0, 50, 100, 200, 500)) { w ->
                                        FilterChip(selected = windowXp == w, onClick = { windowXp = w }, label = { Text(if (w == 0) "Per match" else "Last $w XP") })
                                    }
                                }
                                val pts = if (windowXp > 0) rollingXpPrPoints(prHistory, windowXp, kind)
                                else prHistory.mapNotNull { p ->
                                    val v = when (kind) { 1 -> p.checkerPr; 2 -> p.cubePr; else -> p.pr }
                                    v?.let { p to it }
                                }
                                val avg = when (kind) { 1 -> perf.checkerPr; 2 -> perf.cubePr; else -> perf.pr }
                                if (pts.size >= 2) {
                                    LineChart(
                                        values = pts.map { it.second },
                                        labels = pts.map { chartDate(it.first.time) },
                                        valueFormat = { fmt(it, 1) },
                                        tips = pts.map { pointTip(it.first.matchId) },
                                        onPick = { i -> pts.getOrNull(i)?.let { onOpenMatch(it.first.matchId) } },
                                        reference = avg,
                                        referenceLabel = avg?.let { "average ${fmt(it, 1)}" },
                                    )
                                } else {
                                    Text("Not enough matches yet.", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // Results & Luck card
                val results: @Composable () -> Unit = {
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Results & luck", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            val pct = { a: Int, b: Int -> if (b == 0) "–" else "${fmt(100.0 * a / b)}%" }
                            Labelled("Matches won", "$matchesWon of ${realMatches.size} (${pct(matchesWon, realMatches.size)})")
                            Labelled("XP played", "$xp pts")
                            Labelled("Games won", "${agg.gamesWon} of ${agg.gamesPlayed} (${pct(agg.gamesWon, agg.gamesPlayed)})")
                            Labelled("Gammons won / lost", "${agg.gammonsWon} / ${agg.gammonsLost}")
                            Labelled("Backgammons won / lost", "${agg.backgammonsWon} / ${agg.backgammonsLost}")
                            if (agg.moneyGames > 0) {
                                Labelled("Unlimited: points won / lost", "${agg.moneyPointsWon} / ${agg.moneyPointsLost}")
                            }
                            if (agg.gamesPlayed > 0) {
                                Labelled("Luck per game", fmt(perf.luck / agg.gamesPlayed, 3))
                                Labelled("Net luck per game", fmt((perf.luck - agg.opponent.luck) / agg.gamesPlayed, 3))
                            }
                            if (agg.adjustedMatchGames > 0) Labelled(
                                "Luck-adjusted / match game (MWC)",
                                com.boldblot.backgammonplyground.ui.game.luckAdjustedText(agg.adjustedMatchSum / agg.adjustedMatchGames, money = false),
                            )
                            if (agg.adjustedMoneyGames > 0) Labelled(
                                "Luck-adjusted / unlimited game",
                                com.boldblot.backgammonplyground.ui.game.luckAdjustedText(agg.adjustedMoneySum / agg.adjustedMoneyGames, money = true),
                            )
                        }
                    }
                }

                // Match list
                val matchList: @Composable () -> Unit = {
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Matches (${filteredMatches.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            if (filteredMatches.isEmpty()) {
                                Text("No matches in this filter.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                filteredMatches.forEachIndexed { idx, m ->
                                    if (idx > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp))
                                    val side = sideForProfile(m, profile, stored, playerName) ?: Player.HUMAN
                                    val (s0, s1) = Profiles.sides(m.cpuLevel, m.imported, playerName)
                                    val oppName = (if (side == Player.HUMAN) s1 else s0) ?: Opponent.displayName(m.cpuLevel)
                                    val score = if (side == Player.HUMAN) "${m.humanScore}–${m.cpuScore}" else "${m.cpuScore}–${m.humanScore}"
                                    val res = when {
                                        m.length == 0 -> "Unlimited"
                                        m.winner == side -> "Won"
                                        m.winner != null -> "Lost"
                                        else -> "–"
                                    }
                                    val perfRaw = if (side == Player.HUMAN) m.humanPerformance else m.cpuPerformance
                                    val pr = perfRaw?.let { runCatching { AppJson.decodeFromString<PerformanceTotals>(it).pr }.getOrNull() }
                                    val dateStr = if (m.imported && m.playedAt == null) "date unknown" else dateText(m.playedOrStarted)
                                    Row(
                                        Modifier.fillMaxWidth().clickable { onOpenMatch(m.id) }.padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text("vs $oppName · ${if (m.length == 0) "Unlimited" else "${m.length}-pt"} ($score)", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("$dateStr · $res" + if (m.recordsCleared) " · records cleared" else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(pr?.let { "PR ${fmt(it, 1)}" } ?: "–", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                Column(Modifier.widthIn(max = if (wide) 1440.dp else 720.dp)) {
                    // Read down the left column, then down the right.
                    if (wide) Columns(listOf({ rating(); performance() }, { prChart(); results(); matchList() }))
                    else {
                        rating(); performance(); prChart(); results(); matchList()
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (editing) {
        ProfileEditDialog(
            profile = profile,
            stored = stored,
            allProfiles = allProfiles,
            allLibraryNames = allLibraryNames,
            onDismiss = { editing = false },
            onSave = { next, msg ->
                editing = false
                onSaveProfiles(next, msg)
            },
            onRemoved = {
                editing = false
                onRemoved()
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileEditDialog(
    profile: PlayerProfile,
    stored: List<PlayerProfile>,
    allProfiles: List<PlayerProfile>,
    allLibraryNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<PlayerProfile>, String) -> Unit,
    onRemoved: () -> Unit,
) {
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var aliasInput by remember(profile.id) { mutableStateOf("") }
    var merging by remember { mutableStateOf(false) }

    val availableNames = remember(allLibraryNames, profile) {
        val owned = profile.allNormalized()
        allLibraryNames.filter { Profiles.normalize(it) !in owned }
    }
    val mergeTargets = remember(allProfiles, profile) {
        allProfiles.filter { it.id != profile.id }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(0.94f),
        title = { Text("Edit profile") },
        text = {
            Column(Modifier.desktopVerticalScroll(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (profile.aliases.isNotEmpty()) {
                    Text("Aliases", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        profile.aliases.forEach { alias ->
                            InputChip(
                                selected = false,
                                onClick = {
                                    val next = Profiles.removeAlias(stored, profile.id, alias)
                                    onSave(next, "Profiles: removed alias from ${profile.id} (remaining=${next.firstOrNull { it.id == profile.id }?.aliases?.size ?: 0})")
                                },
                                label = { Text(alias) },
                                trailingIcon = { Icon(Icons.Default.Close, "Remove alias", Modifier.size(16.dp)) },
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = aliasInput,
                        onValueChange = { aliasInput = it.take(40) },
                        label = { Text("Add alias") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        enabled = aliasInput.isNotBlank(),
                        onClick = {
                            val next = Profiles.addAlias(stored, profile.id, aliasInput, profile.name)
                            onSave(next, "Profiles: added alias to ${profile.id} (count=${next.size})")
                        },
                    ) { Icon(Icons.Default.Add, "Add alias") }
                }
                if (availableNames.isNotEmpty()) {
                    Text("From library:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        availableNames.take(12).forEach { libName ->
                            AssistChip(
                                onClick = {
                                    val next = Profiles.addAlias(stored, profile.id, libName, profile.name)
                                    onSave(next, "Profiles: added library alias to ${profile.id} (count=${next.size})")
                                },
                                label = { Text(libName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!profile.isMe) OutlinedButton(
                        onClick = {
                            val next = Profiles.setMe(stored, profile.id, profile.name)
                            onSave(next, "Profiles: marked ${profile.id} as me")
                        },
                    ) { Text("This is me") }
                    if (mergeTargets.isNotEmpty()) OutlinedButton(onClick = { merging = !merging }) {
                        Icon(Icons.Default.Merge, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Merge…")
                    }
                }
                if (merging) {
                    Text("Merge another profile into this one:", style = MaterialTheme.typography.labelSmall)
                    mergeTargets.forEach { other ->
                        TextButton(
                            onClick = {
                                val next = Profiles.merge(stored, profile.id, profile.name, other)
                                onSave(next, "Profiles: merged ${other.id} into ${profile.id} (stored=${next.size})")
                            },
                        ) { Text(other.name) }
                    }
                }
                if (stored.any { it.id == profile.id && !it.isRemoved }) {
                    TextButton(
                        onClick = {
                            val next = Profiles.remove(stored, profile.id)
                            onSave(next, "Profiles: removed ${profile.id} (tombstone, stored=${next.size})")
                            onRemoved()
                        },
                    ) {
                        Icon(Icons.Default.Delete, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(4.dp))
                        Text("Remove profile", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val next = Profiles.rename(stored, profile.id, name, profile.name)
                    onSave(next, "Profiles: renamed ${profile.id} (stored=${next.size})")
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
