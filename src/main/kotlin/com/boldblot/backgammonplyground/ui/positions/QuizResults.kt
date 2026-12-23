package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.core.LabelChange
import com.boldblot.backgammonplyground.core.Labels
import com.boldblot.backgammonplyground.core.MyAnswer
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.QuizAnswer
import com.boldblot.backgammonplyground.core.QuizLabelReport
import com.boldblot.backgammonplyground.core.QuizStats
import com.boldblot.backgammonplyground.core.QuizTally
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.data.AppJson
import com.boldblot.backgammonplyground.data.QuizAnswerEntity
import com.boldblot.backgammonplyground.data.QuizVerdict
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.ErrorPill
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.components.err
import com.boldblot.backgammonplyground.ui.components.errWithUnit
import com.boldblot.backgammonplyground.ui.components.fmt

/** The kept answers as the statistics count them. */
internal fun quizAnswerOf(e: QuizAnswerEntity): QuizAnswer {
    val given = e.answer?.let { a -> runCatching { AppJson.decodeFromString<MyAnswer>(a) }.getOrNull() }
    return QuizAnswer(
        e.at, e.positionId, runCatching { QuizAnswer.Verdict.valueOf(e.verdict) }.getOrDefault(QuizAnswer.Verdict.NEUTRAL),
        e.error, e.cube, e.match, timedOut = given?.timedOut == true, repeat = given?.repeat == true,
    )
}

/** The cards of the round that cost the most, one per position, dearest first: answered, and neither right nor a repeat that didn't count. */
internal fun dearest(cards: List<QuizCard>, most: Int): List<QuizCard> = cards
    .filter { !it.result.practice && !it.result.timedOut && !it.result.right && it.result.error > 0f }
    .sortedByDescending { it.result.error / it.result.factor }.distinctBy { it.position.id }.take(most)

/** The labels of the round just ended. Only a quiz of My positions whose answers were kept changes the numbers over all quizzes. */
private suspend fun labelReport(app: PlyGroundApp, st: QuizState): QuizLabelReport {
    val cards = st.history.filter { !it.result.practice }
    val shown: (String) -> Boolean = { k -> k in st.settings.visible(setOf(k)) }
    val own = !st.friend && !st.detached && !st.setQuiz && !st.unrecorded
    val all = if (st.friend) emptyList() else QuizStats.forStats(app.positions.quizAnswers().map(::quizAnswerOf), st.countRepeats)
    val labels = HashMap<Long, Set<String>>()
    if (!st.friend) app.positions.positions(null).forEach { labels[it.id] = it.labels }
    // What this quiz sent to Learned is no longer among them.
    if (own) st.history.forEach { labels[it.position.id] = it.position.labels }
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        val round = if (own) emptyList() else cards.mapIndexed { i, c ->
            QuizAnswer(0, i.toLong(), QuizAnswer.Verdict.valueOf(c.result.verdict.name), 0f, cube = c.result.cube != null, match = false)
        }
        QuizStats.labelReport(
            all, since = if (own) st.startedAt else Long.MAX_VALUE, labels = labels, shown = shown,
            apart = round, apartLabels = cards.withIndex().associate { (i, c) -> i.toLong() to c.position.labels },
        )
    }
}

/**
 * The end of a quiz, in the board's place: how it went, what each label's share of right answers did, the strong and weak labels over all
 * quizzes, and the dearest mistakes.
 */
@Composable
internal fun QuizResults(st: QuizState, app: PlyGroundApp, onOpen: (Long) -> Unit, onLabel: (String) -> Unit) {
    val report by produceState<QuizLabelReport?>(null, st.startedAt, st.answered) { value = labelReport(app, st) }
    Column(
        Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow).desktopVerticalScroll().padding(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Score(st)
        report?.let { r ->
            if (r.changes.isNotEmpty()) Changes(r.changes, onLabel)
            if (r.strong.isNotEmpty() || r.weak.isNotEmpty()) StrongAndWeak(r, onLabel)
        }
        Mistakes(st, onOpen)
    }
}

@Composable
private fun Score(st: QuizState) {
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val missed = st.answered - st.right - st.neutral
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (st.answered == 0) "No answers" else "${st.right} of ${st.answered} right",
            style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold,
        )
        if (st.answered == 0) return@Column
        val parts = listOf(
            Triple(st.right, "right", QuizVerdict.RIGHT), Triple(st.neutral, "neutral", QuizVerdict.NEUTRAL), Triple(missed, "missed", QuizVerdict.WRONG),
        ).filter { it.first > 0 }
        Row(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(4.dp)), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            parts.forEach { (n, _, v) -> Box(Modifier.weight(n.toFloat()).fillMaxHeight().background(verdictChipColor(v))) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            parts.forEach { (n, name, v) -> Text("${verdictMark(v)} $n $name", color = verdictColor(v), style = MaterialTheme.typography.titleSmall) }
            if (st.timedOut > 0) Text("${st.timedOut} timed out", color = grey, style = MaterialTheme.typography.titleSmall)
            if (st.repeats > 0) Text("${st.repeats} repeat${if (st.repeats == 1) "" else "s"}", color = grey, style = MaterialTheme.typography.titleSmall)
        }
        // Cards that ran out have no play to value.
        val valued = st.answered - st.timedOut
        if (valued > 0) {
            // Beside it, what the original decisions (played in the game) lost on the same cards, where known.
            val original = st.history.filter { !it.result.practice }
                .mapNotNull { c -> c.position.played?.let { answerError(c.position.position, c.result.analysis, it) }?.div(factorOf(c.position.position)) }
            Text(
                "Average error: ${errWithUnit(st.totalError.toDouble() / valued, LocalErrorUnit.current)}" +
                    if (original.isNotEmpty()) " · as played in the games: ${errWithUnit(original.average(), LocalErrorUnit.current)}" + (if (original.size < st.answered) " (${original.size} known)" else "") else "",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun Title(text: String, note: String? = null) = Column {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Two lists side by side, or one under the other where it is narrow. */
@Composable
private fun Pair2(left: (@Composable ColumnScope.() -> Unit)?, right: (@Composable ColumnScope.() -> Unit)?) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val both = listOfNotNull(left, right)
    if (maxWidth < 560.dp || both.size == 1 && maxWidth < 760.dp) Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { both.forEach { Column(Modifier.fillMaxWidth(), content = it) } }
    else Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        both.forEach { Column(Modifier.weight(1f), content = it) }
        if (both.size == 1) Box(Modifier.weight(1f))
    }
}

/** "62%", or "62.4%" where the whole numbers would hide the change. */
internal fun changeText(before: Double, after: Double): Pair<String, String> {
    val digits = if (fmt(before * 100, 0) == fmt(after * 100, 0)) 1 else 0
    return "${fmt(before * 100, digits)}%" to "${fmt(after * 100, digits)}%"
}

@Composable
private fun Changes(all: List<LabelChange>, onLabel: (String) -> Unit) {
    val better = all.filter { (it.change ?: 0.0) > 0 }.sortedByDescending { it.change }
    val worse = all.filter { (it.change ?: 0.0) < 0 }.sortedBy { it.change }
    val first = all.filter { it.change == null }
    val same = all.filter { it.change == 0.0 }
    val apart = first.size == all.size
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Title(
            if (apart) "Labels in this quiz" else "What changed",
            if (apart) null else "The share of right answers over all your quizzes, before and after this one. Click a label to see its positions.",
        )
        if (better.isNotEmpty() || worse.isNotEmpty()) Pair2(
            better.takeIf { it.isNotEmpty() }?.let { l -> { Change("▲ Better", l, verdictColor(QuizVerdict.RIGHT), onLabel) } },
            worse.takeIf { it.isNotEmpty() }?.let { l -> { Change("▼ Worse", l, verdictColor(QuizVerdict.WRONG), onLabel) } },
        )
        fun list(l: List<LabelChange>) = l.joinToString(", ") { "${Labels.title(it.label)} (${it.quiz.right} of ${it.quiz.answered} right)" }
        val small = MaterialTheme.typography.bodySmall
        val grey = MaterialTheme.colorScheme.onSurfaceVariant
        if (apart) Text(list(first), style = MaterialTheme.typography.bodyMedium)
        else if (first.isNotEmpty()) Text("Answered for the first time: ${list(first)}", style = small, color = grey)
        if (same.isNotEmpty()) Text("No change: ${same.joinToString(", ") { Labels.title(it.label) }}", style = small, color = grey)
    }
}

@Composable
private fun ColumnScope.Change(title: String, rows: List<LabelChange>, colour: Color, onLabel: (String) -> Unit) {
    Text(title, color = colour, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 2.dp))
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    rows.forEach { c ->
        val (before, after) = changeText(c.before.rate ?: 0.0, c.after.rate ?: 0.0)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).clickable { onLabel(c.label) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(Labels.title(c.label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${c.quiz.right} of ${c.quiz.answered}", Modifier.width(58.dp), style = MaterialTheme.typography.bodySmall, color = grey, textAlign = TextAlign.End, maxLines = 1)
            Text("$before →", Modifier.width(72.dp), style = MaterialTheme.typography.bodyMedium, color = grey, textAlign = TextAlign.End, maxLines = 1)
            Text(after, Modifier.padding(start = 6.dp).width(48.dp), style = MaterialTheme.typography.bodyMedium, color = colour, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun StrongAndWeak(r: QuizLabelReport, onLabel: (String) -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    val rate = r.overall.rate ?: 0.0
    Title("Over all your quizzes", "Labels with at least ${QuizStats.MIN_FOLDER} answers, against your ${fmt(rate * 100, 0)}% right in all (the line in each bar).")
    Pair2(
        r.weak.takeIf { it.isNotEmpty() }?.let { l -> { Rates("Weak points", l, rate, QuizVerdict.WRONG, onLabel) } },
        r.strong.takeIf { it.isNotEmpty() }?.let { l -> { Rates("Strong points", l, rate, QuizVerdict.RIGHT, onLabel) } },
    )
}

@Composable
private fun ColumnScope.Rates(title: String, rows: List<Pair<String, QuizTally>>, overall: Double, verdict: QuizVerdict, onLabel: (String) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 2.dp))
    val colour = verdictChipColor(verdict)
    rows.forEach { (label, t) ->
        val rate = (t.rate ?: 0.0).toFloat()
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).clickable { onLabel(label) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(Labels.title(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.width(96.dp).height(8.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                Box(Modifier.width(96.dp * rate).fillMaxHeight().background(colour))
                Box(Modifier.padding(start = 95.dp * overall.toFloat()).width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.onSurface))
            }
            Text("${fmt(rate * 100.0, 0)}% of ${t.answered}", Modifier.width(88.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End, maxLines = 1)
        }
    }
}

@Composable
private fun Mistakes(st: QuizState, onOpen: (Long) -> Unit) {
    val cards = dearest(st.history, 3)
    if (cards.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Title(if (cards.size == 1) "The mistake" else "The costliest mistakes")
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            cards.forEach { c -> Mistake(c, st.settings, Modifier.weight(1f), if (st.detached || c.result.deleted || c.result.removed != null) null else ({ onOpen(c.position.id) })) }
            repeat(3 - cards.size) { Box(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Mistake(c: QuizCard, settings: Settings, modifier: Modifier, onOpen: (() -> Unit)?) {
    val p = c.position.position
    val r = c.result
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier.clip(shape).border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape).clickable(enabled = onOpen != null) { onOpen?.invoke() }.padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        BoardView(
            board = p.board, modifier = Modifier.fillMaxWidth().aspectRatio(1.38f), colors = boardColorsFor(settings), mirrored = settings.mirrorBoard,
            dice = listOfNotNull(p.dice?.let { DiceView(Player.HUMAN, it.highFirst) }), cube = p.setup.cube, cubeOffered = p.doubled, showNumbers = false,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("You: " + (r.youText ?: r.cubeAnswer?.label ?: decisionText(p, r.move, r.cube)), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            ErrorPill(err(-r.error / r.factor, LocalErrorUnit.current), r.severity.takeIf { it != Severity.NONE } ?: Severity.INACCURACY, mono = true)
        }
        val best = r.bestText ?: r.bestCubeAnswer?.label ?: decisionText(p, r.bestMove, r.bestCube)
        Text("Best: $best", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
