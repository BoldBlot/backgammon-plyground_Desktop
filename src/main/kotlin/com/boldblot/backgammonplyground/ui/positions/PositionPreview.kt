package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.Move
import com.boldblot.backgammonplyground.core.MoveNotation
import com.boldblot.backgammonplyground.core.MyAnswer
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PositionAnalysis
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.core.StudyPosition
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.data.SavedPosition
import com.boldblot.backgammonplyground.data.Settings
import com.boldblot.backgammonplyground.ui.board.ArrowColors
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.arrowsFor
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.CandidateList
import com.boldblot.backgammonplyground.ui.components.CubeSituation
import com.boldblot.backgammonplyground.ui.components.CubeTable
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.PlayedBestBar
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll

/**
 * A position beside its list: the board, the play made and the best one with the error, the context, the labels and the
 * analysis. [extra] is what only some lists know of it (note, source, quiz answers); [show] puts a play on the board.
 */
@Composable
fun PositionPreview(
    settings: Settings, number: String, sp: StudyPosition, a: PositionAnalysis?, played: MyAnswer?, answer: MyAnswer?,
    /** Above the board: the folders it is in, where the list knows them. */
    top: (@Composable () -> Unit)? = null,
    extra: @Composable (show: (Move?) -> Unit) -> Unit,
) {
    val colors = boardColorsFor(settings)
    val checker = a?.checker
    fun indexOf(m: Move?): Int? = m?.let { candidateIndexFor(sp.board, checker?.candidates.orEmpty(), it) }
    val playedIdx = indexOf(played?.move)
    var selected by remember { mutableStateOf<Int?>(playedIdx ?: indexOf(answer?.move) ?: 0) }
    val best = checker?.candidates?.firstOrNull()
    val arrows = checker?.candidates?.getOrNull(selected ?: -1)?.let {
        arrowsFor(Player.HUMAN, it.move, ArrowColors.forSeverity(XgRules.severity((checker.bestEquity - it.equity) * factorOf(sp))))
    }.orEmpty()
    val show: (Move?) -> Unit = { m -> indexOf(m)?.let { selected = it } }
    Column(Modifier.fillMaxSize().desktopVerticalScroll().padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        top?.invoke()
        BoardView(
            board = sp.board, modifier = Modifier.fillMaxWidth().aspectRatio(1.38f), colors = colors, mirrored = settings.mirrorBoard,
            dice = listOfNotNull(sp.dice?.let { DiceView(Player.HUMAN, it.highFirst) }), cube = sp.setup.cube, cubeOffered = sp.doubled,
            pips = listOf(sp.board.pipCount(Player.HUMAN), sp.board.pipCount(Player.CPU)), arrows = arrows,
        )
        val error = played?.let { answerError(sp, a, it) }?.let { it / factorOf(sp) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(number, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            if (error != null) com.boldblot.backgammonplyground.ui.components.SeverityBadge(XgRules.severity(error * factorOf(sp)), error * factorOf(sp), factor = factorOf(sp))
        }
        if (settings.showPlayedBest && best != null) {
            val pc = playedIdx?.let { checker.candidates[it] }
            val loss = pc?.let { ((best.equity - it.equity) * factorOf(sp)).toFloat() }
            PlayedBestBar(
                playedText = pc?.let { MoveNotation.format(sp.board, Player.HUMAN, it.move) } ?: "not known",
                playedError = loss, playedSeverity = loss?.let { XgRules.severity(it) } ?: Severity.NONE,
                bestText = MoveNotation.format(sp.board, Player.HUMAN, best.move), bestEquity = best.equity.toFloat(),
                onPlayed = playedIdx?.let { i -> { selected = i } }, onBest = { selected = 0 },
            )
        } else if (played != null) {
            Text("Played: ${answerWithError(sp, a, played, LocalErrorUnit.current)}", style = MaterialTheme.typography.bodyMedium)
        }
        answer?.let { Text("★ My answer: ${answerText(sp, it)}", style = MaterialTheme.typography.bodyMedium) }
        ContextText(sp, colors, style = MaterialTheme.typography.labelMedium)
        extra(show)
        Spacer(Modifier.height(2.dp))
        when {
            checker != null -> CandidateList(
                board = sp.board, player = Player.HUMAN, analysis = checker, factor = factorOf(sp), highlightIndex = playedIdx, maxRows = 10,
                selectedIndex = selected, detailed = true, moverColor = colors.human, opponentColor = colors.cpu, moverRim = colors.humanRim,
                opponentRim = colors.cpuRim, onSelect = { i, _ -> selected = i }, checkIndex = indexOf(answer?.move), playedLabel = "played",
            )
            a?.cube != null -> CubeTable(
                a.cube, if (sp.doubled) DecisionKind.TAKE else null, factorOf(sp), sp.beavers, mine = answer?.cube, played = played?.cube,
                colors = colors, rollerHuman = !sp.doubled, mineAnswer = answer?.expect, playedAnswer = played?.expect,
                situation = CubeSituation(sp.board, sp.ctx()),
            )
            else -> Text("Not analyzed yet. Opening the position analyzes it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** The last quiz answer to a saved position (a click shows the play) and how often it was right and missed. */
@Composable
internal fun QuizHistory(cur: SavedPosition, show: (Move?) -> Unit) {
    val sp = cur.position
    cur.entity.lastRight?.let {
        Text(
            "Last quiz answer: " + (cur.lastAnswer?.let { a -> answerText(sp, a) + " · " } ?: "") + lastQuizText(cur) + lastAnswerErrorText(cur, LocalErrorUnit.current),
            style = MaterialTheme.typography.bodyMedium, color = verdictColor(lastVerdict(cur)),
            modifier = Modifier.padding(top = 2.dp).clickable(enabled = cur.lastAnswer?.move != null) { show(cur.lastAnswer?.move) },
        )
    }
    if (cur.entity.quizRight + cur.entity.quizWrong + cur.entity.quizNeutral > 0) {
        Text("Quiz answers: ${quizCountText(cur)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
