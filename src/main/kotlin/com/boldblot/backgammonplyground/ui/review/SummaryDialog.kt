package com.boldblot.backgammonplyground.ui.review

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.GameRecordInput
import com.boldblot.backgammonplyground.core.GameSummary
import com.boldblot.backgammonplyground.core.MatchAnalytics
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.SummaryAnalytics
import com.boldblot.backgammonplyground.data.GameEntity
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.BoardColors
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A saved match as the summary shows it. */
internal class SavedSummary(
    val match: MatchEntity?,
    val games: List<Pair<GameEntity, GameSummary>>,
    val analytics: MatchAnalytics?,
    /** The user's name in an imported match, which may differ from the one set in Preferences. */
    val imported: String?,
)

/** The summary of match [matchId], null while it is first read; read again when [version] changes. */
@Composable
internal fun rememberSavedSummary(app: PlyGroundApp, matchId: Long, version: Any? = null): SavedSummary? {
    var saved by remember(matchId) { mutableStateOf<SavedSummary?>(null) }
    LaunchedEffect(matchId, version) {
        val t0 = System.currentTimeMillis()
        runCatching {
            withContext(Dispatchers.IO) {
                val imported = app.repository.importedPlayer(matchId)
                val m = app.repository.match(matchId)
                val sums = app.repository.gameSummaries(matchId)
                val states = app.repository.games(matchId).associate { it.first.number to it.second }
                val inputs = sums.map { (e, s) -> GameRecordInput(e.number, listOf(e.scoreBeforeHuman, e.scoreBeforeCpu), s, states[e.number]) }
                val a = if (m != null && inputs.isNotEmpty()) {
                    withContext(Dispatchers.Default) {
                        SummaryAnalytics.analyzeMatch(m.length, inputs, m.eloBefore, m.eloAfter)
                    }
                } else null
                SavedSummary(m, sums, a, imported)
            }
        }.onSuccess {
            saved = it
            AppLog.i("Saved summary opened: match=$matchId, games=${it.games.size}, computed in ${System.currentTimeMillis() - t0} ms")
        }.onFailure { e ->
            AppLog.error("Saved summary load failed for match $matchId", e)
            saved = SavedSummary(null, emptyList(), null, null)
        }
    }
    return saved
}

/** The sheet for a saved match, with the names it was played under. */
@Composable
internal fun SavedSummarySheet(
    saved: SavedSummary, match: MatchEntity, analytics: MatchAnalytics, settings: Settings?, actions: SummaryActions,
    initialGameNumber: Int?, startWithMatch: Boolean, view: SummaryViewKind,
    onModeChange: (Boolean) -> Unit, onGameChange: (Int) -> Unit, onViewChange: (SummaryViewKind) -> Unit,
    onGo: ((gameNumber: Int, decisionIndex: Int?) -> Unit)? = null,
    marked: Pair<Int, Int>? = null,
    /** After a session: how many mistakes it had. */
    mistakes: Int? = null,
) {
    val watched = Opponent.watchedNames(match.cpuLevel)
    val youLabel = watched?.first ?: saved.imported ?: settings?.chosenName ?: "You"
    val cpuLabel = watched?.second ?: Opponent.displayName(match.cpuLevel)
    SummarySheet(
        match = analytics,
        games = analytics.games,
        initialGameNumber = initialGameNumber,
        startWithMatch = startWithMatch && allowsMatch(match, analytics),
        allowMatchSwitch = allowsMatch(match, analytics),
        matchLength = match.length,
        colors = settings?.let { boardColorsFor(it) } ?: BoardColors.gray(),
        youLabel = youLabel,
        cpuLabel = cpuLabel,
        winnerName = match.winner?.let { if (it == Player.HUMAN) youLabel else cpuLabel },
        actions = actions,
        initialView = view,
        onModeChange = onModeChange,
        onGameChange = onGameChange,
        onViewChange = onViewChange,
        onGo = onGo,
        marked = marked,
        summaryBanners = {
            if (mistakes != null) {
                Text(
                    when (mistakes) {
                        0 -> "No errors or blunders this session. Well played!"
                        1 -> "You made 1 error or blunder this session."
                        else -> "You made $mistakes errors and blunders this session."
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (match.recordsCleared || analytics.games.none { it.hasRecords }) {
                Text(
                    "Move-by-move records were cleared; only summary and basic dice totals are kept.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

private fun allowsMatch(match: MatchEntity, analytics: MatchAnalytics) = analytics.games.size > 1 || match.status != MatchStatus.IN_PROGRESS

/**
 * The summary of a saved match in a window of its own: game [gameNumber] (null: the last one) or the whole match /
 * session, with XG-style Summary, Game per Game, Match progression, Winning chances, Equity, Errors, Luck and Dice views.
 */
@Composable
fun SavedSummaryDialog(
    app: PlyGroundApp,
    matchId: Long,
    gameNumber: Int?,
    startWithMatch: Boolean,
    onDismiss: () -> Unit,
    /** A money session just ended in "after the match" training: a review of its mistakes (from game n). */
    onReviewMistakes: ((Int) -> Unit)? = null,
    /** With [onReviewMistakes]: offers Delete for the session; called once it is deleted. */
    onDeleted: (() -> Unit)? = null,
    /** Offers "Quiz this match" (the game quiz's menu). */
    onQuiz: (() -> Unit)? = null,
    /** Counts the requests to open the summary: each one brings its window to the front. */
    raise: Int = 0,
    /** Set where the board shows this match: a click in a chart goes there. */
    onGo: ((gameNumber: Int, decisionIndex: Int?) -> Unit)? = null,
    /** The game number and decision index on the board. */
    marked: Pair<Int, Int>? = null,
    /** Shows the summary as a sub-tab of the match's review (null: it can't, as when a game has just ended). */
    onBack: (() -> Unit)? = null,
) {
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    var deleting by rememberSaveable { mutableStateOf(false) }
    var savedMode by rememberSaveable(matchId, startWithMatch) { mutableIntStateOf(-1) }
    var savedGame by rememberSaveable(matchId, gameNumber) { mutableIntStateOf(-1) }
    var savedViewOrdinal by rememberSaveable(matchId) { mutableIntStateOf(SummaryViewKind.SUMMARY.ordinal) }
    val saved = rememberSavedSummary(app, matchId)
    val settings by app.settings.settings.collectAsState(initial = null)
    // Shown as a session ends, Enter is "Done".
    val ended = onReviewMistakes != null

    com.boldblot.backgammonplyground.ui.shell.SummaryWindow(onClose = onDismiss, raise = raise, onEnter = {
        if (ended && !deleting && saved != null) { onDismiss(); true } else false
    }, onBack = onBack) {
        if (deleting) {
            DeleteMatchDialog(app, matchId, onDismiss = { deleting = false }) {
                deleting = false
                onDeleted?.invoke()
            }
        }
        if (saved == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@SummaryWindow
        }
        val m = saved.match
        val a = saved.analytics
        if (m == null || a == null || a.games.isEmpty()) {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Summary") },
                text = { Text("No finished games yet.") },
                confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
            )
            return@SummaryWindow
        }

        val mistakeGame = if (ended) saved.games.firstOrNull { it.second.performance[0].mistakes > 0 }?.first?.number else null
        val actions = SummaryActions(
            primaryLabel = if (ended) "Done" else null,
            onPrimary = if (ended) onDismiss else null,
            reviewLabel = if (mistakeGame != null) "Review my mistakes" else null,
            // What leads on happens on the main board, which comes forward.
            onReview = mistakeGame?.let { gNum -> { shell.bringMainForward(); onReviewMistakes?.invoke(gNum) } },
            onQuiz = if (onQuiz != null && saved.games.isNotEmpty()) ({ shell.bringMainForward(); onQuiz() }) else null,
            onDelete = if (ended && onDeleted != null && m.status != MatchStatus.IN_PROGRESS) ({ deleting = true }) else null,
            copy = !ended,
        )

        SavedSummarySheet(
            saved, m, a, settings, actions,
            initialGameNumber = savedGame.takeIf { n -> a.games.any { it.gameNumber == n } } ?: gameNumber,
            startWithMatch = if (savedMode == -1) startWithMatch else savedMode == 1,
            view = SummaryViewKind.entries.getOrElse(savedViewOrdinal) { SummaryViewKind.SUMMARY },
            onModeChange = { savedMode = if (it) 1 else 0 },
            onGameChange = { savedGame = it },
            onViewChange = { savedViewOrdinal = it.ordinal },
            onGo = onGo,
            marked = marked,
            mistakes = if (ended) saved.games.sumOf { it.second.performance[0].mistakes } else null,
        )
    }
}

/**
 * Deletes match [matchId]: it leaves history, statistics and the Match Library; with [errors] its errors also
 * leave New errors, and the positions filed from them leave My positions.
 */
suspend fun deleteMatchEverywhere(app: PlyGroundApp, matchId: Long, errors: Boolean) {
    if (errors) {
        // Every error that could have been filed (the New errors minimum is never below an error).
        app.positions.removeFiled(app.repository.errorPositions(matchId, com.boldblot.backgammonplyground.core.Severity.ERROR))
        app.repository.removeBlundersOf(matchId)
    }
    app.queue.forget(matchId)
    app.repository.deleteMatch(matchId)
    app.deletedMatches.tryEmit(matchId)
}

/** "Delete this match?" with "Also delete its errors" (ticked); [onDeleted] after [deleteMatchEverywhere], or [onConfirm] instead to do it elsewhere. */
@Composable
fun DeleteMatchDialog(
    app: PlyGroundApp, matchId: Long, onDismiss: () -> Unit,
    onConfirm: ((errors: Boolean) -> Unit)? = null,
    /** More than one: the dialog asks about that many matches, and [onConfirm] deletes them. */
    count: Int = 1,
    /** [onConfirm]'s deletion can be undone. */
    undo: Boolean = false, onDeleted: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var errors by remember { mutableStateOf(true) }
    var working by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!working) onDismiss() },
        title = { Text(if (count > 1) "Delete $count matches?" else "Delete this match?") },
        text = {
            Column {
                Text("${if (count > 1) "Their" else "Its"} games leave the Match Library, your history and your statistics." + if (onConfirm != null && undo) " You can undo it for a few seconds." else " This cannot be undone.")
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp).toggleable(errors, role = Role.Checkbox) { errors = it },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = errors, onCheckedChange = null)
                    Text("Also delete ${if (count > 1) "their" else "its"} errors: from New errors, and the positions they made in My positions", Modifier.padding(start = 8.dp))
                }
            }
        },
        confirmButton = {
            TextButton(colors = com.boldblot.backgammonplyground.ui.controls.dangerColors(), enabled = !working, onClick = {
                if (onConfirm != null) { onConfirm(errors); return@TextButton }
                working = true
                scope.launch {
                    deleteMatchEverywhere(app, matchId, errors)
                    onDeleted()
                }
            }) { Text("Delete") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !working) { Text("Cancel") } },
    )
}
