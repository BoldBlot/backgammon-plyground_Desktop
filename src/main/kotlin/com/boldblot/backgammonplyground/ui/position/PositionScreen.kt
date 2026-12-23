package com.boldblot.backgammonplyground.ui.position

import com.boldblot.backgammonplyground.ui.components.ChipGapH
import com.boldblot.backgammonplyground.ui.components.ChipGapV
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.showMessage
import com.boldblot.backgammonplyground.ui.shell.BoardAndPanel
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand

import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.components.CubeSituation
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.ui.platform.LocalClipboardManager
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Remove
import com.boldblot.backgammonplyground.ui.controls.Button
import androidx.compose.material3.CircularProgressIndicator
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.boldblot.backgammonplyground.ui.controls.Switch
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.StudyPosition
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import com.boldblot.backgammonplyground.KeyActions
import com.boldblot.backgammonplyground.KeyHandler
import com.boldblot.backgammonplyground.core.FavouriteScores
import com.boldblot.backgammonplyground.core.QuickScore
import com.boldblot.backgammonplyground.core.ScoreSetup
import com.boldblot.backgammonplyground.ui.board.BoardPart
import com.boldblot.backgammonplyground.ui.components.Tooltip
import com.boldblot.backgammonplyground.ui.components.rowPointer
import com.boldblot.backgammonplyground.ui.controls.CompactTextField
import com.boldblot.backgammonplyground.ui.review.DragLine
import com.boldblot.backgammonplyground.ui.positions.SaveToPositionsDialog
import com.boldblot.backgammonplyground.core.BAR
import com.boldblot.backgammonplyground.core.DecisionKind
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.XgRules
import com.boldblot.backgammonplyground.ui.board.ArrowColors
import com.boldblot.backgammonplyground.ui.board.BoardColors
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.arrowsFor
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.AnalysisLevelPicker
import com.boldblot.backgammonplyground.ui.components.CandidateList
import com.boldblot.backgammonplyground.ui.components.CubeTable
import com.boldblot.backgammonplyground.ui.board.BoardWithNames
import com.boldblot.backgammonplyground.ui.board.TurnMark
import com.boldblot.backgammonplyground.ui.board.LocalPlayerName
import com.boldblot.backgammonplyground.ui.board.positionNames
import com.boldblot.backgammonplyground.ui.learning.RegisterLearning
import com.boldblot.backgammonplyground.ui.learning.StudyBoard
import com.boldblot.backgammonplyground.ui.learning.TempMapPanel
import com.boldblot.backgammonplyground.ui.learning.TempMode
import com.boldblot.backgammonplyground.ui.learning.TempRequest
import com.boldblot.backgammonplyground.ui.learning.afterScene
import com.boldblot.backgammonplyground.ui.learning.beforeScene
import com.boldblot.backgammonplyground.ui.learning.rememberTempMap

/**
 * Set up any position and analyze it: click the board to place checkers (left and right button for the two players), set who is on
 * roll, the dice (none = cube decision), the score and the cube on the board or in the panel, or type or paste an XGID or a
 * GNU Backgammon ID.
 */
@Composable
fun PositionScreen(vm: PositionViewModel) {
    val st by vm.state.collectAsState()
    val capture = com.boldblot.backgammonplyground.ui.review.rememberBoardCapture()
    LaunchedEffect(st.message) {
        val m = st.message ?: return@LaunchedEffect
        showMessage(m)
        vm.dismissMessage()
    }
    val colors = boardColorsFor(st.settings)
    PositionCommands(vm, st, capture)
    // Learning tools: the practice takes the side panel (changing the position closes it); the Temperature map has a window.
    val temp = rememberTempMap(vm.app)
    LaunchedEffect(st.board, st.onRoll, st.dice, st.matchLength, st.score, st.cube) { temp.close() }
    RegisterLearning(
        temp, st.settings.tempDepth, positionRequest(st, TempMode.MAP), positionRequest(st, TempMode.PRACTICE), positionRequest(st, TempMode.HITS),
    )
    // The text box of the position ID has the keys while it has the focus; a click elsewhere takes it away.
    var typing by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val leaveField = { if (typing) focus.clearFocus() }
    DisposableEffect(typing) {
        val held = typing
        if (held) KeyActions.hold()
        onDispose { if (held) KeyActions.release() }
    }
    KeyHandler(enabled = !temp.shown, help = listOf("Enter" to "Analyze the position")) { e ->
        if (e.type != KeyEventType.KeyDown || (e.key != Key.Enter && e.key != Key.NumPadEnter)) return@KeyHandler false
        vm.analyze()
        true
    }
    BoardAndPanel(
        panelRight = st.settings.railRight,
        board = { m -> EditorBoard(st, vm, colors, m.then(capture.modifier).pressLeaves(leaveField), temp.board().takeIf { temp.shown }) },
        views = com.boldblot.backgammonplyground.ui.shell.practiceTab(temp, com.boldblot.backgammonplyground.ui.shell.LocalShell.current), onView = { temp.front = false },
        under = { Column(Modifier.fillMaxWidth().pressLeaves(leaveField), horizontalAlignment = Alignment.CenterHorizontally) { UnderBoard(st, vm) } },
    ) {
        if (temp.shown) {
            TempMapPanel(temp, st.settings, Modifier.fillMaxSize())
            return@BoardAndPanel
        }
        Spacer(Modifier.height(4.dp))
        SetupAndResults(st, vm, colors, onTyping = { typing = it }, leaveField = leaveField)
    }
}

/** A press anywhere on this, before what is pressed sees it, runs [leave]. */
private fun Modifier.pressLeaves(leave: () -> Unit): Modifier = pointerInput(leave) {
    awaitPointerEventScope {
        while (true) if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) leave()
    }
}

/** The setup on top and the results under it, with a line between them to drag; each scrolls on its own. */
@Composable
private fun ColumnScope.SetupAndResults(st: PositionState, vm: PositionViewModel, colors: BoardColors, onTyping: (Boolean) -> Unit, leaveField: () -> Unit) {
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    val density = LocalDensity.current.density
    var total by remember { mutableIntStateOf(1) }
    var setup by remember { mutableIntStateOf(0) }
    var share by remember(shell.setupShare) { mutableFloatStateOf(shell.setupShare.toFloat()) }
    Column(Modifier.weight(1f).fillMaxWidth().onSizeChanged { total = it.height.coerceAtLeast(1) }) {
        val size = if (share > 0f) Modifier.height((total * share / 100f / density).dp) else Modifier.heightIn(max = (total * 0.65f / density).dp)
        Box(size.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().desktopVerticalScroll().onSizeChanged { setup = it.height }.padding(end = 10.dp)) {
                Setup(st, vm, onTyping, leaveField)
            }
        }
        Column(Modifier.fillMaxWidth().pressLeaves(leaveField)) { AnalyzeRow(st, vm) }
        DragLine(
            onDrag = { dy ->
                val now = if (share > 0f) share else minOf(setup.toFloat(), total * 0.65f) / total * 100f
                share = (now + dy * density / total * 100f).coerceIn(15f, 85f)
            },
            onEnd = { if (share > 0f) { shell.setupShare = share.toInt(); shell.dragged() } },
        )
        Column(Modifier.weight(1f).fillMaxWidth().pressLeaves(leaveField).desktopVerticalScroll().padding(end = 10.dp)) {
            if (st.checker == null && st.cubeEval == null) {
                Text(
                    if (st.analyzing) "Analyzing…" else "Nothing analyzed yet. Set the position up, then press Analyze.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else Results(st, vm, colors)
        }
    }
}

@Composable
private fun AnalyzeRow(st: PositionState, vm: PositionViewModel) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = vm::analyze, enabled = !st.analyzing) {
            if (st.analyzing) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Analyzing…")
            } else Text("Analyze")
        }
        Spacer(Modifier.width(10.dp))
        Text(if (st.hasDice) "best moves" else "cube decision", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** What the menus and the toolbar can do with the position being set up. */
@Composable
private fun PositionCommands(vm: PositionViewModel, st: PositionState, capture: com.boldblot.backgammonplyground.ui.review.BoardCapture) {
    var importing by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf<StudyPosition?>(null) }
    RegisterCommand(Cmd.UNDO, enabled = st.canUndo) { vm.undo() }
    RegisterCommand(Cmd.COPY_GNU_ID) { com.boldblot.backgammonplyground.ui.review.PositionShare.text(vm.exportId(xgid = false)) }
    RegisterCommand(Cmd.IMPORT_XGID) { importing = true }
    val shell = com.boldblot.backgammonplyground.ui.shell.LocalShell.current
    RegisterCommand(Cmd.MET_TABLE) {
        val p = vm.state.value
        val points = if (p.matchLength > 0) (p.matchLength - p.score[Player.HUMAN]) to (p.matchLength - p.score[Player.CPU]) else null
        shell.met = com.boldblot.backgammonplyground.ui.components.MetRequest(points, postCrawford = p.crawfordPossible && !p.isCrawford)
    }
    RegisterCommand(Cmd.SAVE_POSITION, enabled = st.problem == null) { saving = vm.study() }
    RegisterCommand(Cmd.DEEP_DIVE, enabled = st.problem == null) { vm.deepDive() }
    // Analyze now is the screen's Best moves (or Cube decision); Stop ends a long search, marked incomplete.
    RegisterCommand(Cmd.ANALYZE_NOW, enabled = !st.analyzing && st.problem == null) { vm.analyze() }
    val engine = com.boldblot.backgammonplyground.LocalApp.current?.engine
    RegisterCommand(Cmd.STOP_ANALYSIS, enabled = st.analyzing && engine != null) { engine?.stopSearch() }
    // The XGID, the board, or the board with the top 5 (analyzed first when there is no analysis yet).
    val unit = com.boldblot.backgammonplyground.ui.components.LocalErrorUnit.current
    val scope = rememberCoroutineScope()
    val away = com.boldblot.backgammonplyground.ui.components.LocalScoreAway.current
    fun shareTitle() = vm.study()?.let { com.boldblot.backgammonplyground.ui.review.PositionShare.title(it, away) } ?: "Position"
        // The decision entered is marked in the picture, with its error level.
    fun shareLines(s: PositionState) = com.boldblot.backgammonplyground.ui.review.PositionShare.analysisLines(
            s.board, s.onRoll, s.checker, s.cubeEval, response = s.isOffered, beavers = false,
            playedIndex = s.playIndex, playedKind = s.cubeChoice?.kind, factor = XgRules.errorFactor(s.matchLength),
            playedAnswer = s.cubeChoice?.answer,
    )
    fun shareLabel(s: PositionState) = (s.checker?.label ?: s.cubeEval?.label)?.ifBlank { null }
    com.boldblot.backgammonplyground.ui.review.ShareCommands(
        xgid = vm.exportId(xgid = true), title = shareTitle(), lines = shareLines(st), capture = capture,
                    analysisLabel = shareLabel(st), playedTag = "decision",
        noAnalysis = {
            val job = vm.analyze()
            if (job != null) scope.launch {
                job.join()
                val s = vm.state.value
                val lines = shareLines(s)
                if (lines.isNotEmpty()) com.boldblot.backgammonplyground.ui.review.PositionShare.analysisImage(
                    capture, shareTitle(), lines, vm.exportId(xgid = true), unit, playedTag = "decision", analysisLabel = shareLabel(s),
                )
            }
        },
    )
    saving?.let { SaveToPositionsDialog(vm.app, it, "Analyze Position") { saving = null } }
    if (importing) PositionIdImportDialog(onDismiss = { importing = false }, read = vm::import)
}

/**
 * Import a position as XG or GNU Backgammon write it: an XGID, or a Position ID with its Match ID.
 * [read] takes the text and returns an error message, or null when it was read (the dialog closes).
 */
@Composable
fun PositionIdImportDialog(onDismiss: () -> Unit, read: (String) -> String?) {
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    fun import() {
        error = read(text)
        if (error == null) onDismiss()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import a position") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Paste an XGID from eXtreme Gammon, or a GNU Backgammon Position ID with its Match ID.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = text, onValueChange = { text = it; error = null },
                    label = { Text("XGID or GNU ID") }, minLines = 2, maxLines = 4,
                    isError = error != null,
                    supportingText = { Text(error ?: "XGID=-b----E-C---eE---c-e----B-:0:0:1:00:0:0:0:0:10  ·  4HPwATDgc/ABMA:cAkAAAAAAAAA") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(onClick = { clipboard.getText()?.text?.let { text = it; error = null } }) {
                    Icon(Icons.Default.ContentPaste, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Paste")
                }
            }
        },
        confirmButton = { TextButton(onClick = ::import, enabled = text.isNotBlank()) { Text("Import") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun EditorBoard(st: PositionState, vm: PositionViewModel, colors: BoardColors, modifier: Modifier, study: StudyBoard? = null) {
    if (study != null) {
        // The Temperature map's position, or a roll's play: nothing to edit.
        BoardWithNames("Player 1" to "Player 2", st.matchLength, st.score, colors, TurnMark(st.onRoll)) {
            BoardView(
                board = study.board, modifier = modifier, colors = colors, mirrored = st.settings.mirrorBoard,
                dice = listOfNotNull(study.dice), cube = study.cube, crawford = study.crawford, crawfordSign = st.settings.crawfordSign,
                dmp = study.dmp, pips = listOf(study.board.pipCount(Player.HUMAN), study.board.pipCount(Player.CPU)),
            )
        }
        return
    }
    val a = st.checker
    val play = st.play?.takeIf { !it.isEmpty }
    val arrows = if (a != null && a.candidates.isNotEmpty()) {
        val i = st.selected.coerceIn(0, a.candidates.lastIndex)
        val c = a.candidates[i]
        val sev = XgRules.severity((a.bestEquity - c.equity) * XgRules.errorFactor(st.matchLength))
        arrowsFor(st.onRoll, c.move, if (i == 0) ArrowColors.best else ArrowColors.forSeverity(sev))
    } else if (play != null) arrowsFor(st.onRoll, play, ArrowColors.neutral)
    else emptyList()
    // "Your play" while a play is being entered: the board takes moves of the player on roll, not edits.
    val entering = st.playMode && st.hasDice && st.play == null
    val board = st.shownBoard
    // What was clicked on the board or beside it, for its list at the pointer.
    var pick by remember { mutableStateOf<Pick?>(null) }
    val editing = !st.playMode
    val shownDice = if (st.hasDice) listOf(st.dice[0]!!, st.dice[1]!!).sortedDescending() else emptyList()
    // The cube decision is made on the board (chips over it); the panel only says so.
    BoardWithNames(
        "Player 1" to "Player 2", st.matchLength, st.score, colors, if (st.isOffered) TurnMark(Player.other(st.onRoll), answer = true) else TurnMark(st.onRoll),
        onName = if (editing) { p -> vm.setOnRoll(p) } else null,
        onScore = if (editing) { p -> pick = Pick.Score(p) } else null,
    ) {
        Box(modifier) {
            BoardView(
                board = board, modifier = Modifier.fillMaxSize(), colors = colors, mirrored = st.settings.mirrorBoard,
                dice = if (st.hasDice) listOf(DiceView(st.onRoll, shownDice)) else emptyList(),
                cube = if (st.isCrawford) com.boldblot.backgammonplyground.core.CubeState() else st.cube,
                cubeOffered = st.isOffered,
                pips = listOf(board.pipCount(Player.HUMAN), board.pipCount(Player.CPU)),
                arrows = if (entering) emptyList() else arrows,
                movable = if (entering) st.entry?.movable(st.steps).orEmpty() else emptySet(),
                onTap = if (entering) vm::tapPlay else null,
                onDrag = if (entering) vm::dragPlay else null,
                onRightClick = if (entering) vm::undoPlayStep else null,
                dragPlayer = st.onRoll,
                onEditTap = if (editing) { target, slot, barPlayer -> vm.clickPoint(target, slot, barPlayer, Player.HUMAN) } else null,
                onEditRightTap = if (editing) { target, slot, barPlayer -> vm.clickPoint(target, slot, barPlayer, Player.CPU) } else null,
                onEditSwipe = if (editing) { target, delta, barPlayer -> if (target == BAR) vm.swipeBar(barPlayer, delta) else vm.swipePoint(target, delta) } else null,
                onPartTap = if (editing) { part ->
                    pick = when (part) {
                        is BoardPart.Die -> Pick.Die(st.dice.indexOf(shownDice[part.index]))
                        BoardPart.Roll -> Pick.Roll
                        BoardPart.Cube -> Pick.Cube
                    }
                } else null,
            )
            if (st.playMode && st.entry == null) CubeChips(st, vm, Modifier.align(Alignment.Center))
            pick?.let { PickList(it, st, vm) { pick = null } }
        }
    }
}

/** What a click on the board asks to choose. */
private sealed interface Pick {
    data class Die(val index: Int) : Pick
    data object Roll : Pick
    data object Cube : Pick
    data class Score(val player: Int) : Pick
}

/** The list at the pointer for [pick]. */
@Composable
private fun PickList(pick: Pick, st: PositionState, vm: PositionViewModel, close: () -> Unit) {
    fun choose(action: () -> Unit) { close(); action() }
    @Composable
    fun item(text: String, action: () -> Unit) = DropdownMenuItem(text = { Text(text) }, onClick = { choose(action) })
    @Composable
    fun cell(text: String, action: () -> Unit) = TextButton(
        onClick = { choose(action) }, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp),
    ) { Text(text, maxLines = 1) }
    DropdownMenu(true, onDismissRequest = close, atPointer = true) {
        when (pick) {
            is Pick.Die -> {
                for (v in 1..6) item("$v") { vm.setDie(pick.index, v) }
                item("No dice") { vm.clearDice() }
            }
            Pick.Roll -> for (a in 1..6) Row(Modifier.padding(horizontal = 4.dp)) {
                for (b in 1..6) cell("$a$b") { vm.setRoll(a, b) }
            }
            Pick.Cube -> if (st.isCrawford) item("No doubling in the Crawford game") {} else {
                Row(Modifier.padding(horizontal = 4.dp)) { for (v in listOf(2, 4, 8, 16)) cell("$v") { vm.setCube(v, st.cube.owner) } }
                Row(Modifier.padding(horizontal = 4.dp)) { for (v in listOf(32, 64)) cell("$v") { vm.setCube(v, st.cube.owner) } }
                HorizontalDivider()
                item("Centred (1)") { vm.setCube(1, -1) }
                // A cube that was in the middle is turned once to have an owner.
                item("Player 1's") { vm.setCube(maxOf(2, st.cube.value), Player.HUMAN) }
                item("Player 2's") { vm.setCube(maxOf(2, st.cube.value), Player.CPU) }
                item(if (st.isOffered) "Not offered" else "Offered") { vm.offerCube(!st.isOffered) }
            }
            is Pick.Score -> {
                for (v in 0 until st.matchLength) item("$v (${st.matchLength - v}-away)") { vm.setScore(pick.player, v) }
                if (st.matchLength > 0) HorizontalDivider()
                Text("Match length", Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                item("Unlimited game") { vm.setMatchLength(0) }
                for (row in (1..25).chunked(5)) Row(Modifier.padding(horizontal = 4.dp)) {
                    for (n in row) cell("$n") { vm.setMatchLength(n) }
                }
            }
        }
    }
}

/** The cube decision as chips over the board: No double / Double, or Take / Pass when the cube is offered. */
@Composable
private fun CubeChips(st: PositionState, vm: PositionViewModel, modifier: Modifier) {
    val choices = when {
        st.isOffered -> listOf(com.boldblot.backgammonplyground.core.CubeChoice.TAKE, com.boldblot.backgammonplyground.core.CubeChoice.PASS)
        st.canDouble -> listOf(com.boldblot.backgammonplyground.core.CubeChoice.NO_DOUBLE, com.boldblot.backgammonplyground.core.CubeChoice.DOUBLE)
        else -> return
    }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { c ->
            FilterChip(
                selected = st.cubeChoice == c, onClick = { vm.setCubeChoice(if (st.cubeChoice == c) null else c) }, label = { Text(c.label) },
                colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnderBoard(st: PositionState, vm: PositionViewModel) {
    // Setting the position up, or entering the decision made in it.
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        listOf(false to "Set up", true to "Your decision").forEach { (on, label) ->
            com.boldblot.backgammonplyground.ui.controls.FilterChip(selected = st.playMode == on, onClick = { vm.setPlayMode(on) }, label = { Text(label, maxLines = 1) })
        }
    }
    if (st.playMode) {
        DecisionRow(st, vm)
        return
    }
    FlowRow(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(ChipGapH), verticalArrangement = Arrangement.spacedBy(ChipGapV)) {
        val small = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
        OutlinedButton(onClick = vm::clear, contentPadding = small) { Text("Clear board", maxLines = 1) }
        OutlinedButton(onClick = vm::startPosition, contentPadding = small) { Text("Starting position", maxLines = 1) }
        OutlinedButton(onClick = vm::swapSides, contentPadding = small) { Text("Swap sides", maxLines = 1) }
        OutlinedButton(onClick = vm::undo, enabled = st.canUndo, contentPadding = small) { Text("Undo", maxLines = 1) }
    }
}

/** "Your decision": the play being entered (with Undo and Clear), or the cube decision as chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DecisionRow(st: PositionState, vm: PositionViewModel) {
    val decider = if (st.isOffered) Player.other(st.onRoll) else st.onRoll
    val who = if (decider == Player.HUMAN) "Your" else "Your opponent's"
    val hint = MaterialTheme.typography.labelSmall
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val factor = XgRules.errorFactor(st.matchLength)
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        val e = st.entry
        if (e != null) {
            val shown = when {
                st.play?.isEmpty == true -> "no legal move"
                st.play != null -> com.boldblot.backgammonplyground.core.MoveNotation.format(st.board, st.onRoll, st.play)
                st.steps.isNotEmpty() -> com.boldblot.backgammonplyground.core.MoveNotation.format(st.board, st.onRoll, com.boldblot.backgammonplyground.core.Move(st.steps)) + " …"
                else -> "–"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$who play: ", style = MaterialTheme.typography.labelLarge)
                Text(shown, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                // Its error, once the analysis has it.
                val a = st.checker
                val i = st.playIndex
                if (a != null && i != null) {
                    val diff = a.candidates[i].equity - a.bestEquity
                    val sev = XgRules.severity(-diff * factor)
                    if (diff < -0.0005f) com.boldblot.backgammonplyground.ui.components.ErrorPill(com.boldblot.backgammonplyground.ui.components.errText(diff), sev, style = MaterialTheme.typography.bodySmall, mono = true)
                    else Text(sev.label, style = MaterialTheme.typography.labelLarge, color = com.boldblot.backgammonplyground.ui.theme.Quality.color(sev, com.boldblot.backgammonplyground.ui.theme.isDarkTheme()))
                }
                TextButton(onClick = vm::undoPlayStep, enabled = st.steps.isNotEmpty() && !st.analyzing) { Text("Undo") }
                TextButton(onClick = vm::clearDecision, enabled = st.steps.isNotEmpty() && !st.analyzing) { Text("Clear") }
            }
            Text(
                if (st.play == null) "Click a checker of the player on roll to move it (the higher die first), or drag it; click an empty point to make it. " +
                    "Analyze then always includes this play, searched as deeply as the best plays."
                else "Analyze includes this play, searched as deeply as the best plays.",
                style = hint, color = grey,
            )
        } else {
            Text("$who cube decision", style = MaterialTheme.typography.labelLarge)
            val canChoose = st.isOffered || st.canDouble
            if (!canChoose) {
                Text("The player on roll can't double here.", style = hint, color = grey)
            } else {
                Text("Choose on the board" + if (st.isOffered) ": take or pass." else ": No double or Double.", style = hint, color = grey)
                st.cubeEval?.let { ev -> st.cubeChoice?.let { c ->
                    val err = c.error(ev)
                    val sev = XgRules.severity(err * factor)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${c.label}: ", style = MaterialTheme.typography.bodyMedium)
                        if (err > 0.0005f) com.boldblot.backgammonplyground.ui.components.ErrorPill(com.boldblot.backgammonplyground.ui.components.errText(-err), sev, style = MaterialTheme.typography.bodySmall, mono = true)
                        else Text(sev.label, style = MaterialTheme.typography.labelLarge, color = com.boldblot.backgammonplyground.ui.theme.Quality.color(sev, com.boldblot.backgammonplyground.ui.theme.isDarkTheme()))
                    }
                } }
            }
        }
    }
}

/** The position's ID and everything about it but the checkers, in rows. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Setup(st: PositionState, vm: PositionViewModel, onTyping: (Boolean) -> Unit, leaveField: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        IdRow(st, vm, onTyping)
        Column(Modifier.fillMaxWidth().pressLeaves(leaveField), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SetupRow("Score") {
                MatchPicker(st.matchLength, vm::setMatchLength)
                Spacer(Modifier.width(8.dp))
                if (st.matchLength == 0) Check("Jacoby", st.jacoby, vm::setJacoby)
                else if (st.crawfordPossible) Check("Crawford", st.crawford, vm::setCrawford)
            }
            if (st.matchLength > 0) SetupRow("") {
                ScoreStepper("P1", st.score[0], st.matchLength) { vm.setScore(Player.HUMAN, it) }
                Spacer(Modifier.width(10.dp))
                ScoreStepper("P2", st.score[1], st.matchLength) { vm.setScore(Player.CPU, it) }
            }
            QuickScoreRow(st, vm)
            SetupRow("Turn") {
                listOf(Player.HUMAN to "Player 1", Player.CPU to "Player 2").forEach { (p, label) ->
                    FilterChip(selected = st.onRoll == p, onClick = { vm.setOnRoll(p) }, label = { Text(label) })
                    Spacer(Modifier.width(6.dp))
                }
            }
            SetupRow("Dice") {
                DiePicker(st.dice[0]) { vm.setDie(0, it) }
                Spacer(Modifier.width(6.dp))
                DiePicker(st.dice[1]) { vm.setDie(1, it) }
                Spacer(Modifier.width(8.dp))
                if (st.dice.any { it != null }) TextButton(onClick = vm::clearDice) { Text("No dice") }
                else Text("None: cube decision", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!st.isCrawford) {
                SetupRow("Cube") {
                    CubePicker(st.cube.value) { v -> vm.setCube(v, st.cube.owner) }
                    Spacer(Modifier.width(8.dp))
                    if (st.cube.value > 1) {
                        listOf(Player.HUMAN to "Player 1's", Player.CPU to "Player 2's").forEach { (p, label) ->
                            FilterChip(selected = st.cube.owner == p, onClick = { vm.setCube(st.cube.value, p) }, label = { Text(label) })
                            Spacer(Modifier.width(6.dp))
                        }
                    } else Text("centred", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // A cube decision: the whole decision of the player on roll, or a double already offered (take or pass).
                if (!st.hasDice) SetupRow("") {
                    listOf(false to "On roll decides", true to "Double offered").forEach { (on, label) ->
                        FilterChip(selected = st.offered == on, onClick = { vm.setOffered(on) }, label = { Text(label) })
                        Spacer(Modifier.width(6.dp))
                    }
                }
            }
            com.boldblot.backgammonplyground.ui.shell.ShowLevels(st.checkerDepth, st.cubeDepth)
            // The analysis settings sit behind a button; the line beside it states what Analyze will run with.
            var settingsOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
            TextButton(onClick = { settingsOpen = !settingsOpen }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Icon(Icons.Default.Tune, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Analysis settings")
                Icon(if (settingsOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null, Modifier.size(18.dp))
            }
            Text(
                if (st.hasDice) "${st.engine.label} · checker play ${st.checkerDepth.label()}" else "${st.engine.label} · cube ${st.cubeDepth.label(cube = true)}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            if (settingsOpen) {
                AnalysisLevelPicker(
                    engine = st.engine, onEngine = vm::setEngine,
                    checker = st.checkerDepth, cube = st.cubeDepth, onChange = vm::setLevel, match = st.matchLength > 0,
                    showChecker = st.hasDice, showCube = !st.hasDice,
                )
            }
        }
    }
}

/**
 * The XGID of the position on the board, to copy, or to type or paste another over: Enter, or leaving the box after a change, sets it.
 * A GNU ID is read too.
 */
@Composable
private fun IdRow(st: PositionState, vm: PositionViewModel, onTyping: (Boolean) -> Unit) {
    val id = remember(st.edited) { vm.exportId(xgid = true) }
    // What was typed and not yet set.
    var typed by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(id) { typed = null; error = null }
    DisposableEffect(Unit) { onDispose { onTyping(false) } }
    fun set(text: String): Boolean {
        error = vm.import(text.trim())
        typed = if (error == null) null else text
        return error == null
    }
    SetupRow("ID") {
        CompactTextField(
            typed ?: id, { typed = it.takeIf { t -> t != id }; error = null },
            Modifier.weight(1f).onFocusChanged {
                onTyping(it.isFocused)
                if (!it.isFocused && error == null) typed?.let(::set)
            }.onPreviewKeyEvent { e ->
                if (e.key != Key.Enter && e.key != Key.NumPadEnter) return@onPreviewKeyEvent false
                if (e.type == KeyEventType.KeyDown && (typed?.let(::set) != false)) focus.clearFocus()
                true
            },
            isError = error != null, textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        )
        Tooltip("Paste a position (XGID or GNU ID)") {
            IconButton(onClick = {
                val text = clipboard.getText()?.text
                if (text.isNullOrBlank()) com.boldblot.backgammonplyground.showMessage("The clipboard has no text.") else set(text)
            }) { Icon(Icons.Default.ContentPaste, "Paste", Modifier.size(18.dp)) }
        }
        Tooltip("Copy the XGID") {
            IconButton(onClick = { com.boldblot.backgammonplyground.ui.review.PositionShare.text(id) }) { Icon(Icons.Default.ContentCopy, "Copy", Modifier.size(18.dp)) }
        }
    }
    error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
}

/** U, D, S and G as eXtreme Gammon has them, then the scores saved (right-click removes one). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickScoreRow(st: PositionState, vm: PositionViewModel) {
    val scope = rememberCoroutineScope()
    val away = com.boldblot.backgammonplyground.ui.components.LocalScoreAway.current
    val saved = remember(st.settings.favouriteScores) { FavouriteScores.decode(st.settings.favouriteScores) }
    fun change(f: (List<ScoreSetup>) -> List<ScoreSetup>) {
        scope.launch { vm.app.settings.update { it.copy(favouriteScores = FavouriteScores.encode(f(FavouriteScores.decode(it.favouriteScores)))) } }
    }
    val now = ScoreSetup(st.matchLength, if (st.matchLength == 0) listOf(0, 0) else st.score, st.isCrawford)
    val small = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
    SetupRow("Quick") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            QuickScore.entries.forEach { q ->
                Tooltip(q.tooltip) {
                    OutlinedButton(onClick = { vm.setMatch(q.setup(st.matchLength, st.onRoll)) }, modifier = Modifier.width(36.dp), contentPadding = PaddingValues(0.dp)) { Text(q.letter) }
                }
            }
            saved.forEach { m ->
                Tooltip("Saved score (right-click to remove)") {
                    OutlinedButton(
                        onClick = { vm.setMatch(m) }, contentPadding = small,
                        modifier = Modifier.rowPointer(onPress = { _, _ -> }, onMenu = { change { it - m } }),
                    ) { Text(m.label(away), maxLines = 1) }
                }
            }
            if (now !in saved && saved.size < FavouriteScores.MAX) TextButton(onClick = { change { FavouriteScores.add(it, now) } }, contentPadding = small) { Text("Save this score", maxLines = 1) }
        }
    }
}

/** A setting on one row: its name in a narrow column, then what sets it. */
@Composable
private fun SetupRow(label: String, content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(48.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
private fun Check(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(checked, onChange, modifier = Modifier.padding(end = 6.dp))
    Text(label, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun Results(st: PositionState, vm: PositionViewModel, colors: BoardColors) {
    val factor = XgRules.errorFactor(st.matchLength)
    val who = if (st.onRoll == Player.HUMAN) "Player 1 is" else "Player 2 is"
    // Plays picked together for Evaluate; Esc drops them.
    val picked = remember(st.board, st.onRoll, st.dice) { com.boldblot.backgammonplyground.ui.components.PickedPlays() }
    com.boldblot.backgammonplyground.BackHandler(enabled = st.checker != null && picked.rows.selected.isNotEmpty()) { picked.clear() }
    st.checker?.takeIf { it.candidates.isNotEmpty() }?.let { a ->
        HorizontalDivider()
        val several = picked.moves(a)
        // The button is above the list, so it is in view, in a line of fixed height: the rows stay under the mouse as plays are picked.
        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$who on roll · ${listOf(st.dice[0]!!, st.dice[1]!!).sortedDescending().joinToString("")}",
                Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
            )
            if (several.size >= 2) {
                com.boldblot.backgammonplyground.ui.components.EvaluateButton(several.size, !st.analyzing, st.settings, st.matchLength > 0) { vm.evaluateMoves(it, several) }
            }
        }
        CandidateList(
            board = st.board, player = st.onRoll, analysis = a, factor = factor, highlightIndex = st.playIndex, playedLabel = "decision",
            maxRows = 10, selectedIndex = st.selected.takeIf { it >= 0 }, detailed = true,
            moverColor = if (st.onRoll == Player.HUMAN) colors.human else colors.cpu,
            opponentColor = if (st.onRoll == Player.HUMAN) colors.cpu else colors.human,
            moverRim = if (st.onRoll == Player.HUMAN) colors.humanRim else colors.cpuRim,
            opponentRim = if (st.onRoll == Player.HUMAN) colors.cpuRim else colors.humanRim,
            onSelect = { i, _ -> picked.click(a, i, st.selected); vm.select(i) },
            onDeepen = { i, _ -> vm.deepen(i) },
            marked = picked.indices(a),
            // The board shows the row clicked last.
            onMultiSelect = { i, ctrl, shift, listed ->
                val on = picked.press(a, i, ctrl, shift, listed, st.selected)
                if (on != (st.selected == i)) vm.select(i)
            },
            onLevel = { i, level -> vm.evaluateMoves(com.boldblot.backgammonplyground.ui.components.levelRequest(st.settings, st.matchLength > 0, level), picked.targets(a, i)) },
            levels = com.boldblot.backgammonplyground.ui.components.evaluationLevels(st.matchLength > 0 && st.settings.analysisEngine.current == com.boldblot.backgammonplyground.core.EngineKind.PURETD),
        )
    }
    st.cubeEval?.let { e ->
        HorizontalDivider()
        val choice = st.cubeChoice
        val situation = vm.study()?.let { CubeSituation(it.board, it.ctx()) }
        if (st.isOffered) {
            Text(if (st.onRoll == Player.CPU) "Player 2 doubles: take or pass?" else "Player 1 doubles: does Player 2 take or pass?", style = MaterialTheme.typography.titleSmall)
            CubeTable(
                e, DecisionKind.TAKE, factor, mine = choice?.takeIf { it.isResponse }?.kind, mineLabel = "decision",
                colors = boardColorsFor(st.settings), rollerHuman = st.onRoll == Player.HUMAN, situation = situation,
            )
            return
        }
        if (st.onRoll == Player.CPU) {
            Text("If Player 2 doubles: take or pass?", style = MaterialTheme.typography.titleSmall)
            CubeTable(e, DecisionKind.TAKE, factor, colors = boardColorsFor(st.settings), rollerHuman = false, situation = situation)
            Text("Player 2's cube decision", style = MaterialTheme.typography.titleSmall)
        } else {
            Text("Player 1's cube decision", style = MaterialTheme.typography.titleSmall)
        }
        CubeTable(
            e, null, factor, mine = choice?.takeIf { !it.isResponse }?.kind, mineAnswer = choice?.answer, mineLabel = "decision",
            colors = boardColorsFor(st.settings), rollerHuman = st.onRoll == Player.HUMAN,
            // With the opponent on roll the two tables are the same position: one pair of buttons, on the first.
            situation = situation.takeIf { st.onRoll != Player.CPU },
        )
    }
}

@Composable
private fun DiePicker(value: Int?, onPick: (Int?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            Modifier.size(28.dp)
                .background(if (value == null) MaterialTheme.colorScheme.surfaceContainerHigh else Color(0xFFF7F3EA), RoundedCornerShape(6.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                .clickable { open = true },
            contentAlignment = Alignment.Center,
        ) {
            Text(value?.toString() ?: "–", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                color = if (value == null) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF222222))
        }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            for (v in 1..6) DropdownMenuItem(text = { Text("$v") }, onClick = { open = false; onPick(v) })
            DropdownMenuItem(text = { Text("No die") }, onClick = { open = false; onPick(null) })
        }
    }
}

@Composable
private fun MatchPicker(length: Int, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }) { Text(if (length == 0) "Unlimited game" else "$length-point match") }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Unlimited game") }, onClick = { open = false; onPick(0) })
            for (n in 1..25) DropdownMenuItem(text = { Text("$n-point match") }, onClick = { open = false; onPick(n) })
        }
    }
}

@Composable
private fun CubePicker(value: Int, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }) { Text(if (value == 1) "Cube 1" else "Cube $value") }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            for (v in listOf(1, 2, 4, 8, 16, 32, 64)) DropdownMenuItem(text = { Text("$v") }, onClick = { open = false; onPick(v) })
        }
    }
}

@Composable
private fun ScoreStepper(label: String, value: Int, length: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        IconButton(onClick = { onChange(value - 1) }, enabled = value > 0, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Remove, "Less", Modifier.size(18.dp)) }
        Text("$value", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        IconButton(onClick = { onChange(value + 1) }, enabled = value < length - 1, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Add, "More", Modifier.size(18.dp)) }
        Text("${length - value}-away", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** What the Temperature map is about here: the position before its roll, and after the play entered or picked. */
private fun positionRequest(st: PositionState, mode: TempMode): TempRequest? {
    if (st.problem != null) return null
    val ctx = st.ctx()
    val rolled = if (st.hasDice) com.boldblot.backgammonplyground.core.Dice(st.dice[0]!!, st.dice[1]!!) else null
    val move = if (st.hasDice) st.play ?: st.checker?.candidates?.getOrNull(st.selected)?.move else null
    return TempRequest(
        beforeScene(st.board, ctx, rolled, names = false), move?.let { afterScene(st.board, ctx, it, names = false) }, "Before roll",
        "analyze position", startAfter = mode != TempMode.MAP || st.play != null, mode = mode,
    )
}
