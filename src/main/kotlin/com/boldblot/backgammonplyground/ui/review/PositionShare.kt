package com.boldblot.backgammonplyground.ui.review

import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand

import com.boldblot.backgammonplyground.showMessage
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Font
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle
import org.jetbrains.skia.Image
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.Typeface
import com.boldblot.backgammonplyground.FileDialogs
import androidx.compose.ui.graphics.asSkiaBitmap
import com.boldblot.backgammonplyground.core.TextDiagram
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.XgImport
import com.boldblot.backgammonplyground.core.Depth
import com.boldblot.backgammonplyground.ui.components.drawDepthIcon
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import com.boldblot.backgammonplyground.ui.controls.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.Board
import com.boldblot.backgammonplyground.core.CheckerAnalysis
import com.boldblot.backgammonplyground.core.CubeEval
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PositionAnalysis
import com.boldblot.backgammonplyground.data.ErrorUnit
import com.boldblot.backgammonplyground.ui.components.LocalErrorUnit
import com.boldblot.backgammonplyground.ui.components.err
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.DecisionMath
import com.boldblot.backgammonplyground.core.DecisionRecord
import com.boldblot.backgammonplyground.core.MoveNotation
import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.core.Severity
import com.boldblot.backgammonplyground.core.StudyPosition
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.ui.components.PlayedBestBar
import com.boldblot.backgammonplyground.ui.components.eq
import com.boldblot.backgammonplyground.ui.theme.Quality
import kotlinx.coroutines.launch

/**
 * What a review board shows: the position before or after the move ([after]), with the move's arrows or without
 * them ([arrows]). Two buttons turn them (see [ReviewViewChips]).
 */
enum class ReviewView(val arrows: Boolean, val after: Boolean) {
    ARROWS(true, false), BOARD(false, false), AFTER_ARROWS(true, true), AFTER(false, true);

    fun withArrows(on: Boolean) = of(on, after)
    fun withAfter(on: Boolean) = of(arrows, on)

    companion object {
        fun of(arrows: Boolean, after: Boolean) = entries.first { it.arrows == arrows && it.after == after }
    }
}

/**
 * The buttons that turn [ReviewView]: Arrows / Board (it names what a click shows), Before / After (After greyed
 * out for a decision without a move), then a Save chip that saves the position to My positions ([onSave]; none when
 * it cannot be saved), and a Deep dive chip ([onDeepDive]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReviewViewChips(view: ReviewView, hasMove: Boolean, onPick: (ReviewView) -> Unit, onSave: (() -> Unit)?, modifier: Modifier = Modifier, onDeepDive: (() -> Unit)? = null) {
    val after = view.after && hasMove
    FlowRow(
        modifier, horizontalArrangement = Arrangement.spacedBy(ChipGapH, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(ChipGapV),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        com.boldblot.backgammonplyground.ui.components.Tooltip(if (view.arrows) "Show the board alone, without the arrows" else "Show the plays as arrows") {
            AssistChip(onClick = { onPick(view.withArrows(!view.arrows)) }, label = { Text(if (view.arrows) "Board" else "Arrows", maxLines = 1, softWrap = false) })
        }
        com.boldblot.backgammonplyground.ui.components.Tooltip(if (after) "Show the position before the play" else "Show the position after the play") {
            AssistChip(
                onClick = { onPick(view.withAfter(!after)) }, enabled = hasMove,
                label = { Text(if (after) "Before" else "After", maxLines = 1, softWrap = false) },
            )
        }
        if (onSave != null) {
            AssistChip(
                onClick = onSave, label = { Text("Save") },
                leadingIcon = { Icon(Icons.Default.BookmarkAdd, null, Modifier.size(AssistChipDefaults.IconSize)) },
            )
        }
        if (onDeepDive != null) {
            AssistChip(
                onClick = onDeepDive, label = { Text("Deep dive", maxLines = 1, softWrap = false) },
                leadingIcon = { com.boldblot.backgammonplyground.ui.components.DeepDiveIcon(null, Modifier.size(AssistChipDefaults.IconSize)) },
            )
        }
    }
}

/**
 * Keeps the room of [content] when it is not [shown] (in landscape the board takes what is left, so
 * it would change size between decisions with and without a played/best bar).
 */
@Composable
fun KeepRoom(shown: Boolean, content: @Composable () -> Unit) {
    if (shown) content() else Box(Modifier.alpha(0f).clearAndSetSemantics {}) { content() }
}

/** The played/best bar's room, for [KeepRoom] on decisions without one. */
@Composable
fun EmptyPlayedBestBar() = PlayedBestBar("", null, Severity.NONE, "", null, Modifier.padding(top = 4.dp))

/**
 * The board of a review showing [view] of decision [d]: the position after the move chosen in the
 * list ([candidate]), or after the move played when none is chosen; otherwise the position itself.
 * Returns the board and whether it is the position after a move.
 */
fun reviewBoard(d: DecisionRecord, view: ReviewView, candidate: Int?): Pair<Board, Boolean> {
    if (!view.after) return d.board to false
    val chosen = candidate?.let { d.checker?.candidates?.getOrNull(it)?.move }
    // An illegal play's board is on the record: applyMove only makes legal steps.
    if (chosen == null) d.illegal?.let { return it.after to true }
    val move = chosen ?: d.reviewMove ?: return d.board to false
    return d.board.applyMove(d.player, move) to true
}

/** Records what a board draws, so that it can be shared as a picture. */
class BoardCapture(val layer: GraphicsLayer) {
    /** For the board's modifier: draws it through [layer]. */
    val modifier: Modifier
        get() = Modifier.drawWithContent {
            layer.record { this@drawWithContent.drawContent() }
            drawLayer(layer)
        }

    /** Records into [layer] without drawing: for a hidden copy made only for a shared picture. */
    val recordOnly: Modifier
        get() = Modifier.drawWithContent { layer.record { this@drawWithContent.drawContent() } }

    suspend fun image(): ImageBitmap = layer.toImageBitmap()
}

@Composable
fun rememberBoardCapture(): BoardCapture = BoardCapture(rememberGraphicsLayer())

/** The player's name for a shared picture, or null while none is set (Preferences, Data). */
@Composable
private fun chosenName(): String? =
    com.boldblot.backgammonplyground.LocalApp.current?.settings?.settings?.collectAsState(initial = null)?.value?.chosenName

/**
 * The File and Edit menus' entries for decision [d]: its XGID, the board as shown ([capture]), and the board
 * with the top five plays (or the cube table). [title] heads the picture ("5-point match · score 2-1").
 */
@Composable
fun ShareCommands(
    d: DecisionRecord, matchLength: Int, jacoby: Boolean, title: String, capture: BoardCapture,
    /** The match's opponent ([com.boldblot.backgammonplyground.core.MatchState.cpuLevel]): whose name marks its decisions. */
    opponent: String,
) {
    val name = chosenName()
    val watched = Opponent.watchedNames(opponent)
    val mine = d.player == Player.HUMAN
    // Who made the marked decision.
    val tag = when {
        watched != null -> if (mine) watched.first else watched.second
        mine -> name ?: "played"
        else -> Opponent.displayName(opponent)
    }
    val study = StudyPosition.of(d, matchLength, jacoby)
    ShareCommands(
        study?.let { PositionIds.toXgid(it.setup.copy(doubled = it.doubled)) }, title,
        PositionShare.analysisLines(d, XgRules.errorFactor(matchLength)), capture, playedTag = tag,
        analysisLabel = (d.checker?.label ?: d.cubeEval?.label)?.ifBlank { null },
        flipped = d.player == Player.CPU,
    )
}

/**
 * The same for a saved position [p]: its XGID, the board as shown, and the board with the top five plays or the cube
 * actions of [analysis]; [answerIndex] / [answerCube] mark the player's answer, tagged with their name ("you" without one,
 * and always for [friend]'s answers).
 */
@Composable
fun ShareCommands(
    p: StudyPosition, analysis: PositionAnalysis?, answerIndex: Int?, answerCube: DecisionKind?, capture: BoardCapture,
    noAnalysis: (() -> Unit)? = null, friend: Boolean = false,
) {
    val name = chosenName().takeUnless { friend }
    val lines = analysis?.let {
        PositionShare.analysisLines(
            p.board, Player.HUMAN, it.checker, it.cube, response = p.doubled, beavers = p.beavers,
            playedIndex = answerIndex, playedKind = answerCube, factor = XgRules.errorFactor(p.setup.matchLength),
        )
    }.orEmpty()
    val label = analysis?.shownLabel?.ifBlank { null }
    ShareCommands(
        PositionIds.toXgid(p.setup.copy(doubled = p.doubled)), PositionShare.title(p, com.boldblot.backgammonplyground.ui.components.LocalScoreAway.current),
        lines, capture, playedTag = name ?: "you", analysisLabel = label, noAnalysis = noAnalysis,
    )
}

/** Offers [xgid] as text (if any), the board picture, and the board with [lines] (if any). */
@Composable
fun ShareCommands(
    xgid: String?, title: String, lines: List<PositionShare.Line>, capture: BoardCapture, playedTag: String = "played",
    /** "PureTD 3-ply, pruned": the engine and depth of [lines], printed under them. */
    analysisLabel: String? = null,
    /** Without [lines]: the top-5 entry still works and calls this (analyze first, or say why not). */
    noAnalysis: (() -> Unit)? = null,
    /** [xgid] is written from the opponent's side, who decides here; on the board they are at the top. */
    flipped: Boolean = false,
) {
    com.boldblot.backgammonplyground.ui.shell.ShowPosition(xgid, flipped)
    val scope = rememberCoroutineScope()
    val unit = LocalErrorUnit.current
    val chances = com.boldblot.backgammonplyground.ui.components.LocalShareChances.current
    // The players' checkers beside their scores in the picture's heading, in the board's colours.
    val app = com.boldblot.backgammonplyground.LocalApp.current
    val settings = app?.settings?.settings?.collectAsState(initial = null)?.value
    val checkers = settings?.let { com.boldblot.backgammonplyground.ui.board.boardColorsFor(it) }?.let {
        PositionShare.ScoreCheckers(it.human.toArgb(), it.humanRim.toArgb(), it.cpu.toArgb(), it.cpuRim.toArgb())
    }
    RegisterCommand(Cmd.COPY_POSITION, enabled = xgid != null) { xgid?.let { PositionShare.text(PositionText.of(it, lines, analysisLabel, PositionText.PROGRAM)) } }
    RegisterCommand(Cmd.COPY_XGID, enabled = xgid != null) { xgid?.let { PositionShare.text(it) } }
    RegisterCommand(Cmd.COPY_DIAGRAM, enabled = xgid != null) { xgid?.let { PositionShare.diagram(it) } }
    suspend fun board() = PositionShare.withAnalysis(capture.image().asSkiaBitmap(), title, emptyList(), null, unit, checkers = checkers)
    RegisterCommand(Cmd.SAVE_BOARD) { scope.launch { PositionShare.runShare("board") { PositionShare.image(board(), "board") } } }
    RegisterCommand(Cmd.COPY_BOARD) { scope.launch { PositionShare.runShare("board") { PositionShare.copyImage(board()) } } }
    RegisterCommand(Cmd.SAVE_TOP5, enabled = lines.isNotEmpty() || noAnalysis != null) {
        if (lines.isEmpty()) noAnalysis?.invoke()
        else scope.launch { PositionShare.analysisImage(capture, title, lines, xgid, unit, playedTag, analysisLabel, checkers, chances) }
    }
    // Without an analysis there is nothing to copy yet.
    RegisterCommand(Cmd.COPY_TOP5, enabled = lines.isNotEmpty()) {
        scope.launch { PositionShare.analysisImage(capture, title, lines, xgid, unit, playedTag, analysisLabel, checkers, chances, copy = true) }
    }
}

/** A share menu entry, with a button that puts the same on the clipboard instead. */
@Composable
fun ShareItem(text: String, onShare: () -> Unit, onCopy: (() -> Unit)?, leading: (@Composable () -> Unit)? = null) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onShare,
        leadingIcon = leading,
        trailingIcon = onCopy?.let { copy -> { IconButton(onClick = copy) { Icon(Icons.Default.ContentCopy, "Copy to clipboard") } } },
    )
}

/** Sharing positions as text or pictures (Messenger, WhatsApp, email…). */
object PositionShare {
    /** The players' checker colours (ARGB), drawn beside their scores in the heading. */
    data class ScoreCheckers(val human: Int, val humanRim: Int, val cpu: Int, val cpuRim: Int)

    /** One row of the analysis under a shared board: a play or cube action, its equity and its error. */
    data class Line(val text: String, val equity: Float, val diff: Float, val severity: Severity, val played: Boolean, val tag: String? = null,
        /** "Win 62.3% (G 18.1% B 1.2%) · Lose 37.7% (G 12.0% B 0.3%)": drawn under the row when the picture asks for chances. */
        val chances: String? = null,
        /** A line of text under all the rows (a cube decision's chances), not a row: it has no equity and no highlight. */
        val note: Boolean = false,
        /** The encoded depth ([Depth.code]) of a candidate move, drawn as a depth icon at the left of the row. */
        val plies: Int? = null,
        /** The dots of the "XG" icon drawn instead, for a play one of XG's Rollers evaluated ([XgImport.rollerDots]). */
        val xg: Int? = null,
        /** The play is from XG's opening book: a book icon is drawn ([XgImport.isBook]). */
        val book: Boolean = false,
        /** The play was rolled out by XG: a die icon is drawn ([XgImport.isRollout]). */
        val rollout: Boolean = false,
        /** The same depth in words ("4-ply", "T-Roller 48"), for the copied text. */
        val depth: String? = null,
        /** The chances behind [chances] (win, gammon, backgammon, lose gammon, lose backgammon; the deciding player's), for the copied text. */
        val probs: List<Float>? = null)

    /** Shared pictures dark (Settings, Display: "Shared pictures"), set from the settings by the app. */
    @Volatile var darkPictures = false
    private val background get() = if (darkPictures) rgb(0x30, 0x30, 0x30) else rgb(0xFF, 0xFF, 0xFF)
    private val ink get() = if (darkPictures) rgb(0xEE, 0xEE, 0xEE) else rgb(0x22, 0x22, 0x22)
    private val inkGrey get() = if (darkPictures) rgb(0xAA, 0xAA, 0xAA) else rgb(0x66, 0x66, 0x66)

    /** Puts [text] on the clipboard. */
    fun text(text: String) {
        java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(java.awt.datatransfer.StringSelection(text), null)
        showMessage("Copied to the clipboard.")
    }

    /** Puts the XGID [xgid] on the clipboard as a text diagram. */
    fun diagram(xgid: String) {
        val text = runCatching { TextDiagram.of(xgid) }.onFailure { AppLog.error("Text diagram of $xgid failed", it) }.getOrNull()
        if (text == null) { showMessage("The diagram could not be made."); return }
        AppLog.i("Copy text diagram $xgid")
        text(text)
    }

    /** Puts [image] on the clipboard, as a picture. */
    fun copyImage(image: Image) {
        runCatching {
            val data = image.encodeToData(EncodedImageFormat.PNG, 100) ?: error("no data")
            val picture = javax.imageio.ImageIO.read(data.bytes.inputStream()) ?: error("unreadable")
            java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(PictureSelection(picture), null)
        }.onFailure { AppLog.error("The picture could not be copied", it); showMessage("The picture could not be made."); return }
        AppLog.i("Copied a picture")
        showMessage("Copied to the clipboard.")
    }

    private class PictureSelection(private val picture: java.awt.image.BufferedImage) : java.awt.datatransfer.Transferable {
        override fun getTransferDataFlavors() = arrayOf(java.awt.datatransfer.DataFlavor.imageFlavor)
        override fun isDataFlavorSupported(flavor: java.awt.datatransfer.DataFlavor) = flavor == java.awt.datatransfer.DataFlavor.imageFlavor
        override fun getTransferData(flavor: java.awt.datatransfer.DataFlavor): Any =
            if (isDataFlavorSupported(flavor)) picture else throw java.awt.datatransfer.UnsupportedFlavorException(flavor)
    }

    /** Asks where to save [image] as a PNG called PlyGround-[name].png. */
    fun image(image: Image, name: String) {
        val file = FileDialogs.save("Save picture", "PlyGround-$name.png") ?: return
        runCatching {
            val data = image.encodeToData(EncodedImageFormat.PNG, 100) ?: error("no data")
            file.writeBytes(data.bytes)
        }.onFailure { showMessage("The picture could not be made."); return }
        showMessage("Saved ${file.name}.")
    }

    /** Runs a share or copy action, logging and reporting any unexpected failure (rethrowing cancellation). */
    suspend fun runShare(kind: String, notify: (String) -> Unit = ::showMessage, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (t: Throwable) {
            AppLog.error("Share ($kind) failed", t)
            notify("Could not share the picture.")
        }
    }

    /** Saves the board as [capture] shows it with [lines] (the top 5 or the cube actions) under it. */
    suspend fun analysisImage(
        capture: BoardCapture, title: String, lines: List<Line>, xgid: String?, unit: ErrorUnit,
        playedTag: String = "played", analysisLabel: String? = null, checkers: ScoreCheckers? = null, chances: Boolean = false,
        /** To the clipboard instead of a file. */
        copy: Boolean = false,
    ) = runShare("analysis") {
        val img = withAnalysis(capture.image().asSkiaBitmap(), title, lines, xgid, unit, playedTag, analysisLabel, checkers, chances)
        if (copy) copyImage(img) else image(img, "analysis")
    }

    /** The analysis of decision [d] for a shared picture (see the other [analysisLines]). */
    fun analysisLines(d: DecisionRecord, factor: Float): List<Line> {
        if (d.kind.isRaccoonDecision) return emptyList()
        return analysisLines(
            d.board, d.player, d.checker, d.cubeEval, response = d.kind.isResponse, beavers = d.beavers || d.kind == DecisionKind.BEAVER,
            playedIndex = d.reviewIndex, playedKind = d.reviewKind, factor = factor,
        )
    }

    /**
     * The analysis for a shared picture: the five best plays of [checker] (and the one played, [playedIndex],
     * if it is not among them), or else the cube actions of [cube] ([response]: take / pass, otherwise the
     * doubler's). [playedKind] marks the cube action taken; with [playedAnswer] (Analyze Position's whole cube
     * decision, "Double, take") the row of that answer is marked, at the level of the whole decision's error.
     * Empty without an analysis.
     */
    fun analysisLines(
        board: Board, player: Int, checker: CheckerAnalysis?, cube: CubeEval?, response: Boolean, beavers: Boolean,
        playedIndex: Int?, playedKind: DecisionKind?, factor: Float, playedAnswer: DecisionKind? = null,
        /** Another play to list even past the top five (it is marked in a second set of lines, see [marked]). */
        alsoIndex: Int? = null,
    ): List<Line> {
        fun line(text: String, equity: Float, best: Float, played: Boolean) =
            Line(text, equity, equity - best, XgRules.severity((best - equity) * factor), played)
        val a = checker
        if (a != null && a.candidates.isNotEmpty()) {
            val shown = (a.candidates.indices.take(5) + listOfNotNull(playedIndex, alsoIndex).filter { it >= 5 && it < a.candidates.size }).distinct().sorted()
            return shown.map { i ->
                val c = a.candidates[i]
                line("${i + 1}. ${MoveNotation.format(board, player, c.move)}", c.equity, a.bestEquity, i == playedIndex)
                    .copy(chances = chancesText(c.probs), plies = c.plies, xg = XgImport.rollerDots(c, a), book = XgImport.isBook(c, a), rollout = XgImport.isRollout(c, a), depth = Depth.of(c.plies).copy(incomplete = false).label(cube = true),
                        probs = c.probs.takeIf { it.size >= 5 })
            }
        }
        val e = cube ?: return emptyList()
        if (response) {
            // As in XG, a take decision shows the doubler's rows; the answer's row carries the taker's error.
            val beaverRow = beavers || playedKind == DecisionKind.BEAVER
            val optimal = if (e.cubeAvailable) maxOf(e.noDouble, DecisionMath.afterDouble(e, beaverRow)) else DecisionMath.afterDouble(e, beaverRow)
            fun answer(text: String, kind: DecisionKind, value: Float) = line(text, value, optimal, playedKind == kind)
                .let { if (it.played) it.copy(severity = XgRules.severity(DecisionMath.takeError(e, kind, beaverRow) * factor)) else it }
            return listOfNotNull(
                if (e.cubeAvailable) line("No double", e.noDouble, optimal, false) else null,
                answer("Double, take", DecisionKind.TAKE, e.doubleTake),
                answer("Double, pass", DecisionKind.PASS, e.doublePass),
                if (beaverRow) answer("Double, beaver", DecisionKind.BEAVER, 2 * e.doubleTake) else null,
                chancesText(e.probs)?.let { chancesNote(it, e.probs) },
            )
        }
        val best = maxOf(e.noDouble, DecisionMath.afterDouble(e, beavers))
        val doubled = playedKind == DecisionKind.DOUBLE
        val takeRow = if (doubled && playedAnswer != null) playedAnswer == DecisionKind.TAKE else e.doubleTake <= e.doublePass
        val lines = listOf(
            line("No double", e.noDouble, best, playedKind == DecisionKind.NO_DOUBLE),
            line("Double, take", e.doubleTake, best, doubled && takeRow),
            line("Double, pass", e.doublePass, best, doubled && !takeRow),
        )
        // The chances of the position are one line under all the rows, not under No double.
        val note = chancesText(e.probs)?.let { chancesNote(it, e.probs) }
        if (!doubled || playedAnswer == null) return lines + listOfNotNull(note)
        val whole = (DecisionMath.doubleError(e, doubled = true, beavers = beavers) + DecisionMath.takeError(e, playedAnswer, beavers)) * factor
        return lines.map { if (it.played) it.copy(severity = XgRules.severity(whole)) else it } + listOfNotNull(note)
    }

    private fun chancesNote(text: String, probs: List<Float>) = Line("Chances: $text", 0f, 0f, Severity.NONE, false, note = true, probs = probs)

    /** [probs] seen from the other side. */
    private fun swapped(probs: List<Float>) = listOf(1f - probs[0], probs[3], probs[4], probs[1], probs[2])

    /** [probs] (win, gammon, backgammon, lose gammon, lose backgammon; the roller's) as text; [swap]: seen from the other side. */
    fun chancesText(probs: List<Float>, swap: Boolean = false): String? {
        if (probs.size < 5) return null
        val q = if (swap) swapped(probs) else probs
        val (win, lose) = com.boldblot.backgammonplyground.ui.components.odds(q)
        return "Win $win · Lose $lose"
    }

    /**
     * The analysis lines of saved position [p] with two decisions marked, each with its own tag: what was played in
     * the game ([played], "played") and my answer ([mine], "my answer"); a row that is both carries both tags.
     */
    fun marked(
        p: com.boldblot.backgammonplyground.core.StudyPosition, a: com.boldblot.backgammonplyground.core.PositionAnalysis,
        played: com.boldblot.backgammonplyground.core.MyAnswer?, mine: com.boldblot.backgammonplyground.core.MyAnswer?,
    ): List<Line> {
        fun index(ans: com.boldblot.backgammonplyground.core.MyAnswer?): Int? {
            val m = ans?.move ?: return null
            val target = p.board.applyMove(Player.HUMAN, m)
            return a.checker?.candidates?.indexOfFirst { p.board.applyMove(Player.HUMAN, it.move) == target }?.takeIf { it >= 0 }
        }
        val factor = XgRules.errorFactor(p.setup.matchLength)
        fun lines(ans: com.boldblot.backgammonplyground.core.MyAnswer?, also: Int?) = analysisLines(
            p.board, Player.HUMAN, a.checker, a.cube, response = p.doubled, beavers = p.beavers,
            playedIndex = index(ans), playedKind = ans?.cube, factor = factor, playedAnswer = ans?.expect, alsoIndex = also,
        )
        val first = lines(played, index(mine))
        val second = lines(mine, index(played))
        return first.zip(second) { x, y ->
            when {
                x.played && y.played -> x.copy(tag = "played, my answer")
                x.played -> x.copy(tag = "played")
                y.played -> y.copy(tag = "my answer")
                else -> x
            }
        }
    }

    /** The regular font of the pictures. Linux's font manager has no unnamed default, so "sans-serif" is asked for by name. */
    internal fun pictureFace(style: FontStyle): Typeface =
        FontMgr.default.matchFamilyStyle(null, style) ?: FontMgr.default.matchFamilyStyle("sans-serif", style) ?: Typeface.makeEmpty()

    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    private fun paint(argb: Int, mode: PaintMode = PaintMode.FILL, width: Float = 1f) =
        Paint().apply { color = argb; isAntiAlias = true; this.mode = mode; strokeWidth = width }

    private fun Canvas.string(t: String, x: Float, y: Float, font: Font, p: Paint, alignRight: Boolean = false) =
        drawString(t, if (alignRight) x - font.measureTextWidth(t) else x, y, font, p)

    /** [board] under [title], with the analysis [lines] and the [xgid] below it (if any), on a white card. */
    fun withAnalysis(
        board: Bitmap, title: String, allLines: List<Line>, xgid: String?, unit: ErrorUnit = ErrorUnit.EQ, playedTag: String = "played",
        analysisLabel: String? = null, checkers: ScoreCheckers? = null, chances: Boolean = false,
    ): Image {
        val w = board.width
        val pad = w / 30f
        val text = w / 30f
        val small = text * 0.7f
        val top = pad + text * 1.45f
        // The chances note of a cube decision is only drawn when the picture asks for chances.
        val shown = if (chances) allLines else allLines.filterNot { it.note }
        val label = analysisLabel?.takeIf { shown.isNotEmpty() }?.let(::netLabel)
        val credit = label?.let(::creditLine)
        if (shown.isNotEmpty()) AppLog.i("Picture: analysis '${label ?: ""}', credit '${credit ?: ""}', tag '${shown.firstOrNull { it.played }?.let { it.tag ?: playedTag } ?: ""}'")
        // The footer: "Analysis: …" with boldblot.com at its right end (pictures with an analysis).
        val footer = shown.isNotEmpty()
        // A row is a block (its highlight): the play's line, the chances line under it if any, with room above and below.
        val gap = text * 0.3f
        fun block(l: Line) = if (l.note) text * 1.2f else if (chances && l.chances != null) text * 2.65f else text * 1.75f
        val below = (if (shown.isNotEmpty()) pad + shown.sumOf { (block(it) + gap).toDouble() }.toFloat() + text * 0.4f else 0f) + (if (footer) small * 1.6f else 0f) + (if (credit != null) small * 1.4f else 0f) +
            (if (xgid != null) small * 2 else 0f) + pad / 2
        val h = (top + board.height + below).toInt()
        val surface = Surface.makeRasterN32Premul(w, h)
        val c = surface.canvas
        c.clear(background)
        val dark = ink
        val grey = inkGrey
        val sansFace = pictureFace(FontStyle.NORMAL)
        val boldFace = pictureFace(FontStyle.BOLD)
        val monoFace = FontMgr.default.matchFamilyStyle("monospace", FontStyle.NORMAL) ?: sansFace
        val sans = Font(sansFace, text)
        val bold = Font(boldFace, text)
        val smallSans = Font(sansFace, small)
        val smallMono = Font(monoFace, small)
        val chancesFont = Font(sansFace, small * 0.9f)
        val mono = Font(monoFace, text)
        val iconH = text * 0.95f
        val iconW = iconH * (12f / 14f)
        val iconGap = text * 0.45f
        drawTitle(c, title, pad, pad + text, bold, paint(dark), checkers)
        c.drawImage(Image.makeFromBitmap(board), 0f, top)
        var y = top + board.height + pad
        for (l in shown) {
            val rowH = block(l)
            val mid = y + rowH / 2 + text * 0.35f
            if (l.note) {
                c.string(l.text, pad, mid, smallSans, paint(grey))
                y += rowH + gap
                continue
            }
            val rowTint = if (l.played) tint(Quality.row(l.severity).toArgb()) else background
            if (l.played) {
                // The decision made: a tint of its error level's colour behind the play and its chances, and the level in its tag.
                c.drawRect(Rect(pad / 2, y, w - pad / 2, y + rowH), paint(rowTint))
            }
            val withChances = chances && l.chances != null
            // The play's line; with chances under it, the pair is centred in the block, and the equity beside both.
            val line1 = if (withChances) y + text * 1.15f else mid
            val textX = if (l.plies != null) pad + iconW + iconGap else pad
            l.plies?.let { drawDepthIcon(c, Depth.of(it), pad, line1 - text * 0.35f - iconH / 2f, iconW, iconH, dark, rowTint, xg = l.xg, book = l.book, rollout = l.rollout) }
            val row = l.text + if (l.played) "   (${l.tag ?: playedTag} · ${l.severity.label})" else ""
            var font = if (l.played) bold else sans
            // A long name in the tag: the line is set smaller rather than run into the equity.
            val room = w - pad - text * 5.5f - mono.measureTextWidth(eq(l.equity)) - text * 0.4f - textX
            val wide = font.measureTextWidth(row)
            if (wide > room) font = Font(if (l.played) boldFace else sansFace, text * room / wide)
            c.string(row, textX, line1, font, paint(dark))
            c.string(eq(l.equity), w - pad - text * 5.5f, mid, mono, paint(dark), alignRight = true)
            if (l.diff < -0.0005f) {
                c.string(err(l.diff, unit), w - pad, mid, mono, paint(Quality.color(l.severity, darkPictures).toArgb()), alignRight = true)
            } else if (l.diff > 0.0005f) {
                // The gain of an answer the opponent would wrongly allow, as in XG: grey, never an error colour.
                c.string(err(l.diff, unit), w - pad, mid, mono, paint(grey), alignRight = true)
            }
            if (withChances) c.string(l.chances!!, if (l.plies != null) textX else pad + text * 1.2f, line1 + small * 1.45f, chancesFont, paint(grey))
            y += rowH + gap
        }
        y += text * 0.4f
        if (footer) {
            y += small * 0.1f
            if (label != null) {
                // A long label (", prefilter" after a T-Roller's) would run into the site's name: drawn smaller then.
                val caption = "Analysis: $label"
                val scale = footerLabelScale(smallSans.measureTextWidth(caption), smallSans.measureTextWidth(SITE), w - 2 * pad, small)
                c.string(caption, pad, y, if (scale < 1f) Font(sansFace, small * scale) else smallSans, paint(grey))
            }
            c.string(SITE, w - pad, y, smallSans, paint(grey), alignRight = true)
            if (credit != null) {
                y += small * 1.4f
                c.string(credit, pad, y, smallSans, paint(grey))
            }
            y += small * 1.6f
        }
        if (xgid != null) {
            y += small * 0.5f
            c.string(xgid, pad, y, smallMono, paint(grey))
        }
        return surface.makeImageSnapshot()
    }

    /** [top] (the board card), a legend of the followed plays (colour, text), and [chart] scaled to the same width, on the picture's ground. */
    fun stack(top: Image, legend: List<Pair<Int, String>>, chart: Bitmap): Image {
        val w = top.width
        val text = w / 30f
        val pad = w / 30f
        val row = text * 1.5f
        val legendH = if (legend.isEmpty()) 0f else pad + legend.size * row
        val scale = w.toFloat() / chart.width
        val chartH = chart.height * scale
        val surface = Surface.makeRasterN32Premul(w, (top.height + legendH + chartH + pad).toInt())
        val c = surface.canvas
        c.clear(background)
        c.drawImage(top, 0f, 0f)
        val font = Font(pictureFace(FontStyle.NORMAL), text)
        legend.forEachIndexed { i, (colour, label) ->
            val y = top.height + pad + i * row + text
            c.drawCircle(pad + text * 0.4f, y - text * 0.35f, text * 0.4f, paint(colour))
            c.drawString(label, pad + text * 1.3f, y, font, paint(ink))
        }
        c.drawImageRect(Image.makeFromBitmap(chart), Rect(0f, top.height + legendH, w.toFloat(), top.height + legendH + chartH))
        return surface.makeImageSnapshot()
    }

    /**
     * The credit under an analysis label: PureTD's search in PlyGround is Bold Blot's, and so are the games it plays out
     * (T-Roller, the roller). Nothing for 1-ply (the network alone) or for another program's analysis.
     */
    fun creditLine(label: String): String? = when {
        !label.startsWith("PureTD") -> null
        ROLLER.containsMatchIn(label) -> "Search and roller by Bold Blot"
        (SEARCH_PLIES.find(label)?.groupValues?.get(1)?.toInt() ?: 1) >= 2 -> "Search by Bold Blot"
        else -> null
    }

    private val ROLLER = Regex("""T-Roller|\b\d/\d+/\d+\b""")
    private val SEARCH_PLIES = Regex("""(\d)-ply""")

    /** The site named at the foot of a picture with an analysis. */
    const val SITE = "boldblot.com"

    /**
     * The scale (1 when it fits) at which the footer's analysis label, [labelWidth] wide at full size, is drawn so that it ends at
     * least [gap] before the site's name, [siteWidth] wide at the right end of the [lineWidth] between the margins.
     */
    fun footerLabelScale(labelWidth: Float, siteWidth: Float, lineWidth: Float, gap: Float): Float {
        val room = lineWidth - siteWidth - gap
        return if (labelWidth <= room) 1f else (room / labelWidth).coerceAtLeast(0f)
    }

    /**
     * An analysis label as a shared picture prints it: PureTD's network named either way, "PureTD 5L 3-ply"
     * for the wide network (recorded as plain "PureTD") beside "PureTD 4L 3-ply" for the compact one.
     */
    fun netLabel(label: String): String = PLAIN_PURETD.replace(label, "PureTD 5L")

    private val PLAIN_PURETD = Regex("""^PureTD(?! 4L\b)(?=\s|,|$)""")

    /** [argb] lightened most of the way to white: the background of the decision made. */
    private fun tint(argb: Int): Int {
        // Light: most of the way to white; dark: most of the way to the dark grey background.
        fun mix(c: Int) = if (darkPictures) c + ((0x30 - c) * 0.72f).toInt() else c + ((255 - c) * 0.82f).toInt()
        return rgb(mix((argb shr 16) and 0xFF), mix((argb shr 8) and 0xFF), mix(argb and 0xFF))
    }

    /**
     * [title] at ([x], [y]); with [checkers], a checker of each player's colour before their score
     * ("5-point match · ● 2–1 ●", your score by your checker), as on the screens.
     */
    private fun drawTitle(c: Canvas, title: String, x: Float, y: Float, font: Font, ink: Paint, checkers: ScoreCheckers?) {
        val m = SCORE.find(title)
        if (checkers == null || m == null) {
            c.drawString(title, x, y, font, ink)
            return
        }
        val size = font.size
        val r = size * 0.36f
        var at = x
        fun text(t: String) { c.drawString(t, at, y, font, ink); at += font.measureTextWidth(t) }
        fun checker(colour: Int, rimColour: Int) {
            val cx = at + r
            val cy = y - size * 0.35f
            c.drawCircle(cx, cy, r, paint(colour))
            c.drawCircle(cx, cy, r, paint(rimColour, PaintMode.STROKE, size * 0.07f))
            at += 2 * r + size * 0.2f
        }
        text(title.substring(0, m.range.first))
        checker(checkers.human, checkers.humanRim)
        text(if (m.groupValues[1].isNotEmpty()) "${m.groupValues[1]}\u2013${m.groupValues[2]}" else "${m.groupValues[3]}-away, ${m.groupValues[4]}-away")
        at += size * 0.2f
        checker(checkers.cpu, checkers.cpuRim)
        text(title.substring(m.range.last + 1).trimStart().let { if (it.isEmpty()) it else " $it" })
    }

    /** "5-point match · 2-1", or with [away] "3-away, 4-away" (Preferences → Display). */
    private fun scoreHeading(matchLength: Int, score: List<Int>, away: Boolean): String = when {
        matchLength == 0 -> "Unlimited game"
        away -> "${matchLength - score[0]}-away, ${matchLength - score[1]}-away"
        else -> "$matchLength-point match · ${score[0]}-${score[1]}"
    }

    /** The score in a heading: "2-1" after "N-point match · ". */
    private val SCORE = Regex("""(?<=match · )(\d+)-(\d+)|(\d+)-away, (\d+)-away""")

    /** The heading of a shared picture of saved position [p], as for a decision. */
    fun title(p: StudyPosition, away: Boolean = false): String = buildString {
        val s = p.setup
        append(scoreHeading(s.matchLength, s.score, away))
        if (s.crawford) append(" Crawford")
        if (s.cube.value > 1) append(" · Cube ${s.cube.value}")
        p.dice?.let { append(" · Roll $it") }
        if (p.doubled) append(" · Doubled")
    }

    /** "5-point match · 2-1 · Cube 2 · Roll 64" (or "Unlimited game"), the heading of a shared picture. */
    fun title(d: DecisionRecord, matchLength: Int, away: Boolean = false): String = buildString {
        append(scoreHeading(matchLength, d.score, away))
        if (d.crawford) append(" Crawford")
        if (d.cube.value > 1) append(" · Cube ${d.cube.value}")
        d.dice?.let { append(" · Roll $it") }
    }
}

/**
 * The menu items that share one position: its XGID, the board as a picture, and the board with the top plays (or the cube
 * actions) of [analysis]. For places without the File menu's commands (the Deep dive window).
 */
@Composable
fun SharePositionItems(
    p: StudyPosition, analysis: PositionAnalysis?, answerIndex: Int?, answerCube: DecisionKind?, capture: BoardCapture,
    onDone: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val unit = LocalErrorUnit.current
    val chances = com.boldblot.backgammonplyground.ui.components.LocalShareChances.current
    val away = com.boldblot.backgammonplyground.ui.components.LocalScoreAway.current
    val lines = analysis?.let {
        PositionShare.analysisLines(
            p.board, Player.HUMAN, it.checker, it.cube, response = p.doubled, beavers = p.beavers,
            playedIndex = answerIndex, playedKind = answerCube, factor = XgRules.errorFactor(p.setup.matchLength),
        )
    }.orEmpty()
    val label = analysis?.shownLabel?.ifBlank { null }
    val tag = chosenName() ?: "you"
    val xgid = PositionIds.toXgid(p.setup.copy(doubled = p.doubled))
    val title = PositionShare.title(p, away)
    val settings = com.boldblot.backgammonplyground.LocalApp.current?.settings?.settings?.collectAsState(initial = null)?.value
    val checkers = settings?.let { com.boldblot.backgammonplyground.ui.board.boardColorsFor(it) }?.let {
        PositionShare.ScoreCheckers(it.human.toArgb(), it.humanRim.toArgb(), it.cpu.toArgb(), it.cpuRim.toArgb())
    }
    com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem(
        text = { Text("Copy position") }, onClick = { onDone(); PositionShare.text(PositionText.of(xgid, lines, label, PositionText.PROGRAM)) },
    )
    com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem(text = { Text("Copy XGID") }, onClick = { onDone(); PositionShare.text(xgid) })
    com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem(text = { Text("Copy text diagram") }, onClick = { onDone(); PositionShare.diagram(xgid) })
    suspend fun board() = PositionShare.withAnalysis(capture.image().asSkiaBitmap(), title, emptyList(), null, unit, checkers = checkers)
    ShareItem(
        "Save the board as a picture…",
        onShare = { onDone(); scope.launch { PositionShare.runShare("board") { PositionShare.image(board(), "board") } } },
        onCopy = { onDone(); scope.launch { PositionShare.runShare("board") { PositionShare.copyImage(board()) } } },
    )
    if (lines.isNotEmpty()) ShareItem(
        "Save the board with the top plays…",
        onShare = { onDone(); scope.launch { PositionShare.analysisImage(capture, title, lines, xgid, unit, tag, label, checkers, chances) } },
        onCopy = { onDone(); scope.launch { PositionShare.analysisImage(capture, title, lines, xgid, unit, tag, label, checkers, chances, copy = true) } },
    )
}
