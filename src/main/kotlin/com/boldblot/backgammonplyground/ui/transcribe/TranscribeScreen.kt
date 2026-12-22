package com.boldblot.backgammonplyground.ui.transcribe

import androidx.compose.foundation.background
import com.boldblot.backgammonplyground.ui.components.CheckerIcon
import com.boldblot.backgammonplyground.ui.board.BoardColors
import com.boldblot.backgammonplyground.core.Turn
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.KeyHandler
import com.boldblot.backgammonplyground.core.CubeState
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.MoveNotation
import com.boldblot.backgammonplyground.core.OFF
import com.boldblot.backgammonplyground.core.Phase
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Scoring
import com.boldblot.backgammonplyground.core.TurnKind
import com.boldblot.backgammonplyground.core.WinType
import com.boldblot.backgammonplyground.ui.board.ArrowColors
import com.boldblot.backgammonplyground.ui.board.BoardView
import com.boldblot.backgammonplyground.ui.board.BoardWithNames
import com.boldblot.backgammonplyground.ui.board.DiceView
import com.boldblot.backgammonplyground.ui.board.TurnMark
import com.boldblot.backgammonplyground.ui.board.arrowsFor
import com.boldblot.backgammonplyground.ui.board.boardColorsFor
import com.boldblot.backgammonplyground.ui.components.PanelTitle
import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.game.GameViewModel
import com.boldblot.backgammonplyground.ui.shell.BoardAndPanel
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.LocalCommands
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand
import com.boldblot.backgammonplyground.ui.video.timeText

@Composable
fun TranscribeScreen(vm: TranscribeViewModel, gameVm: GameViewModel, askDetails: Boolean, onNew: () -> Unit) {
    val st by vm.state.collectAsState()
    var details by rememberSaveable { mutableStateOf(askDetails) }
    fun perform(a: TAction) {
        // The state now, not the one last drawn.
        val now = vm.state.value
        if (now.edit != null && a != TAction.EDIT && a != TAction.UNDO && a != TAction.CONFIRM) return
        when (a) {
            TAction.CONFIRM -> if (now.edit != null) vm.toggleEdit() else vm.confirm()
            TAction.DOUBLE -> vm.double()
            TAction.TAKE -> vm.take()
            TAction.DROP -> vm.drop()
            TAction.BEAVER -> vm.beaver()
            TAction.RESIGN -> vm.ask(TDialog.RESIGN)
            TAction.TAKE_BACK -> vm.ask(TDialog.TAKE_BACK)
            TAction.UNDO -> vm.undo()
            TAction.ILLEGAL -> if (now.play != null) vm.ask(TDialog.ILLEGAL) else vm.say("Type the dice of the turn first.")
            TAction.EDIT -> vm.toggleEdit()
            TAction.FAN -> vm.askFan()
            TAction.RANDOM -> vm.randomDice()
            TAction.HINT -> vm.toggleHint()
            TAction.PREVIOUS -> vm.stepMove(-1)
            TAction.NEXT -> vm.stepMove(1)
            TAction.GAME_START -> vm.gameStart()
            TAction.GAME_END -> vm.gameEnd()
            TAction.MATCH_START -> vm.matchStart()
            TAction.MATCH_END -> vm.matchEnd()
            TAction.SCORE -> vm.ask(TDialog.SCORE)
            TAction.NEXT_GAME -> vm.ask(TDialog.NEXT_GAME)
            TAction.BEARS_OFF_LEFT -> vm.setMirrored(true)
            TAction.BEARS_OFF_RIGHT -> vm.setMirrored(false)
            TAction.PIPS -> vm.togglePips()
            TAction.INSERT -> vm.insertHere()
            TAction.DELETE -> vm.delete()
            TAction.DELETE_FROM -> vm.deleteFrom()
            TAction.END_NOW -> vm.endNow()
            TAction.GAME_STARTS -> vm.gameStartsHere()
            TAction.ADD_VIDEO -> vm.showVideo()
            TAction.DETAILS -> details = true
            TAction.NEW -> onNew()
            TAction.SAVE -> if (now.transcript.turnCount > 0) vm.save(gameVm)
        }
    }
    val free = !details && st.dialog == null && !vm.video.filesOpen && !st.loading && st.failed == null
    // Not while a dialog is open: the keys are its letters and digits.
    KeyHandler(enabled = free, withCtrl = true, help = transcriptionKeyHelp(st.video, st.edit != null)) { keys(vm, st.video, it, ::perform) }
    val menu = LocalCommands.current
    val run by rememberUpdatedState(::perform)
    val setMirrored by rememberUpdatedState(vm::setMirrored)
    val mine = remember { TranscriptionMenu(free, st.transcript.mirrored, { setMirrored(it) }) { run(it) } }
    SideEffect {
        mine.enabled = free
        mine.mirrored = st.transcript.mirrored
        mine.unavailable = unavailable(st)
        mine.saveLabel = if (st.matchId == null) TAction.SAVE.label else "Save"
    }
    DisposableEffect(menu) {
        menu.transcription = mine
        onDispose { if (menu.transcription === mine) menu.transcription = null }
    }
    RegisterCommand(Cmd.UNDO, enabled = st.canUndo || st.entry.started) { vm.undo() }
    RegisterCommand(Cmd.PREVIOUS, enabled = st.turn > 0 || st.game > 0) { vm.stepMove(-1) }
    RegisterCommand(Cmd.NEXT, enabled = !st.atEnd) { vm.stepMove(1) }

    if (st.loading || st.failed != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            st.failed?.let { Text(it) } ?: CircularProgressIndicator()
        }
        return
    }
    BoardAndPanel(
        panelRight = st.settings.railRight,
        board = { m -> TranscribeBoard(vm, st, m) },
        under = { Prompt(vm, st) },
        video = vm.video.takeIf { st.video },
    ) {
        Panel(vm, st)
    }
    TranscribeAsked(vm, st)
    if (details) {
        DetailsDialog(
            st.transcript, st.blundersBoth,
            onDone = { t, both -> details = false; vm.setDetails(t, both) },
            onDismiss = { details = false },
        )
    }
}

/** What can't be done as things stand. The beaver is only there in money play after a double. */
private fun unavailable(st: TranscribeState): Set<TAction> = buildSet {
    if (st.saving || st.transcript.turnCount == 0) add(TAction.SAVE)
    if (st.transcript.length != 0 || st.at?.phase !in listOf(Phase.DOUBLED, Phase.BEAVERED)) add(TAction.BEAVER)
    if (st.current == null) { add(TAction.INSERT); add(TAction.DELETE) }
    if (st.turn >= st.turns.size) add(TAction.DELETE_FROM)
    if (!st.video) { add(TAction.END_NOW); add(TAction.GAME_STARTS) } else add(TAction.ADD_VIDEO)
}

private fun keys(vm: TranscribeViewModel, video: Boolean, e: KeyEvent, perform: (TAction) -> Unit): Boolean {
    val st = vm.state.value
    val digit = digitOf(e.key).takeIf { !e.isCtrlPressed }
    if (st.edit != null && !e.isCtrlPressed) {
        if (digit != null) vm.editSet(digit)
        else when (e.key) {
            Key.Plus, Key.NumPadAdd, Key.Equals -> vm.editAdd(1)
            Key.Minus, Key.NumPadSubtract -> vm.editAdd(-1)
            Key.Delete -> vm.editClear()
            Key.Insert -> vm.editStart()
            Key.Escape -> vm.cancelEdit()
            Key.E, Key.Enter, Key.NumPadEnter -> vm.toggleEdit()
            Key.Backspace -> vm.cancelEdit()
            else -> return false
        }
        return true
    }
    if (digit != null) {
        if (digit !in 1..6) return false
        vm.typeDie(digit)
        return true
    }
    transcriptionAction(e.key, e.isCtrlPressed)?.let { perform(it); return true }
    // The video.
    val player = vm.video.player.takeIf { video && !e.isCtrlPressed } ?: return false
    when (e.key) {
        Key.Spacebar -> player.playPause()
        Key.DirectionLeft -> if (e.isShiftPressed) player.jump(-1000) else player.step(false)
        Key.DirectionRight -> if (e.isShiftPressed) player.jump(1000) else player.step(true)
        else -> return false
    }
    return true
}

@Composable
private fun TranscribeBoard(vm: TranscribeViewModel, st: TranscribeState, modifier: Modifier) {
    val s: GameState = st.at ?: st.gameReplay?.state ?: GameState()
    val entry = st.entry
    val play = st.play
    val current = st.current
    val colors = boardColorsFor(st.settings)
    val board = st.edit ?: play?.boardAfter(entry.steps) ?: s.board
    val actor = st.roller ?: if (s.phase == Phase.DOUBLED) s.responder else s.turn
    val dice = when {
        play != null -> DiceView(play.player, entry.order, dim(play.options.usedDice(entry.steps), entry.order, play.isComplete(entry.steps)))
        !entry.started && current?.kind == TurnKind.ROLL && current.dice != null -> DiceView(current.player, current.dice.highFirst)
        else -> null
    }
    val arrows = current?.takeIf { !entry.started && it.kind == TurnKind.ROLL }?.let { t ->
        t.move?.let { arrowsFor(t.player, it, ArrowColors.neutral) }
    }.orEmpty()
    val score = st.gameReplay?.score
    var hover by remember { mutableStateOf<Int?>(null) }
    // XG's move help: where the checker under the mouse would land, or a cross.
    var landing = emptySet<Int>()
    var cross: Int? = null
    val over = hover
    if (st.settings.moveHelp && st.edit == null && play != null && over != null && over != OFF && !play.isComplete(entry.steps)) {
        if (play.isPointTap(entry.steps, over)) {
            if (play.pointPlays(entry.steps, over).isNotEmpty()) landing = setOf(over)
        } else {
            val own = play.own(over)
            val step = play.options.tapStep(entry.steps, own, entry.order)
            if (step != null) landing = setOf(play.own(step.to))
            else if (board.count(play.player, own) > 0) cross = over
        }
    }
    val editing = st.edit != null
    val banner = st.settings.broadcastBanner
    val shownDice = dice?.values
    val toPlay = current?.player ?: actor
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
    if (banner) Banner(st, Player.CPU, shownDice.takeIf { dice?.owner == Player.CPU }, toPlay == Player.CPU)
    Box(Modifier.weight(1f, fill = false)) {
    val boardView: @Composable () -> Unit = {
        BoardView(
            board = board, modifier = modifier, colors = colors, mirrored = st.transcript.mirrored,
            dice = listOfNotNull(dice),
            cube = s.cube.takeIf { st.at != null } ?: CubeState(),
            cubeOffered = s.phase == Phase.DOUBLED,
            crawford = s.crawford, crawfordSign = st.settings.crawfordSign,
            dmp = score != null && Scoring.isDmp(st.transcript.length, score, s.crawford),
            pips = listOf(board.pipCount(Player.HUMAN), board.pipCount(Player.CPU)).takeIf { st.settings.showPips },
            movable = play?.movable(entry.steps).orEmpty().takeUnless { editing }.orEmpty(),
            arrows = if (editing) emptyList() else arrows,
            dragPlayer = actor,
            destinations = landing,
            cross = cross,
            onTap = vm::tap.takeUnless { editing },
            onDiceTap = vm::tapDice.takeUnless { editing },
            onDrag = vm::drag.takeUnless { editing },
            onRightClick = vm::rightClick.takeUnless { editing },
            onCtrlTap = vm::tapBoth.takeUnless { editing },
            onCubeTap = vm::double.takeUnless { editing || s.phase == Phase.DOUBLED },
            onHover = { target, barPlayer ->
                hover = target
                vm.editHover(target?.let { it to barPlayer })
            },
            onEditTap = if (editing) { target, slot, barPlayer -> vm.editTap(target, slot, barPlayer, Player.HUMAN) } else null,
            onEditRightTap = if (editing) { target, slot, barPlayer -> vm.editTap(target, slot, barPlayer, Player.CPU) } else null,
        )
    }
    if (banner) boardView() else BoardWithNames(
        st.transcript.names[0] to st.transcript.names[1], st.transcript.length, score, colors,
        current?.let { TurnMark(it.player) } ?: TurnMark.of(s), board = boardView,
    )
    }
    if (banner) Banner(st, Player.HUMAN, shownDice.takeIf { dice?.owner == Player.HUMAN }, toPlay == Player.HUMAN)
    }
}

/** How dim each of the two dice is: used ones go dim, a double's by halves. */
private fun dim(used: List<Int>, order: List<Int>, complete: Boolean): List<Float> = when {
    complete && used.isNotEmpty() -> listOf(1f, 1f)
    order.size == 2 && order[0] == order[1] -> listOf(minOf(used.size, 2) / 2f, maxOf(0, used.size - 2) / 2f)
    else -> order.map { if (it in used) 1f else 0f }
}

/** What to do now, under the board. */
@Composable
private fun Prompt(vm: TranscribeViewModel, st: TranscribeState) {
    val s = st.at
    val names = st.transcript.names
    val entry = st.entry
    val play = st.play
    val broken = st.gameReplay?.let { r -> r.broken?.let { it to r.problem } }
    val text = when {
        st.edit != null -> "Editing: left click for ${names[0]}, right click for ${names[1]}. 0–9, + and − set the point under the mouse, " +
            "Del clears, Ins the start position. E to finish, Esc to leave."
        st.resignedHere -> "${names[st.transcript.resigned!!]} gave up the match."
        s == null -> "A turn above does not fit."
        broken != null && st.turn == broken.first && !entry.started ->
            "Turn ${broken.first + 1} does not fit: ${broken.second} Enter it again, or delete from here."
        play != null && play.move(entry.steps) != null ->
            if (play.options.canMove) "Click the dice (or Enter, or type the next roll) to end the turn." else "No legal play: click the dice (or Enter)."
        play != null -> "${names[play.player]}: move the checkers (right click takes one back)."
        entry.started && s.phase == Phase.OPENING -> "Opening roll: ${entry.dice[0]} for ${names[0]}; now ${names[1]}'s die."
        entry.started -> "${names[s.turn]} rolled ${entry.dice[0]}, …"
        s.phase == Phase.OVER -> "The game is over."
        s.phase == Phase.DOUBLED -> "${names[s.responder]}: Take (A) or Drop (P)?"
        st.inserting -> "Inserting before this turn: type ${names[s.turn]}'s dice."
        st.current != null -> "Type new dice to enter this turn again."
        s.phase == Phase.OPENING -> "Opening roll: type ${names[0]}'s die (bottom), then ${names[1]}'s."
        else -> "Type ${names[s.turn]}'s dice."
    }
    Column(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text, style = MaterialTheme.typography.titleSmall)
        val phase = s?.phase
        DiceGrid(enabled = st.edit == null && !st.resignedHere && phase != null && phase != Phase.DOUBLED && phase != Phase.OVER, onRoll = vm::enterRoll)
    }
}

/** Both dice at a click: a row for the first die, a column for the second. The roll under the pointer is lit. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DiceGrid(enabled: Boolean, onRoll: (Int, Int) -> Unit) {
    var over by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val line = MaterialTheme.colorScheme.outlineVariant
    Column(Modifier.padding(top = 4.dp).border(1.dp, line)) {
        for (first in 1..6) Row {
            for (second in 1..6) {
                val roll = first to second
                val lit = enabled && over == roll
                Box(
                    Modifier.size(width = 44.dp, height = 22.dp)
                        .background(if (lit) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                        .border(0.5.dp, line)
                        .onPointerEvent(PointerEventType.Enter) { over = roll }
                        .onPointerEvent(PointerEventType.Exit) { if (over == roll) over = null }
                        .clickable(enabled = enabled) { onRoll(first, second) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$first-$second", style = MaterialTheme.typography.labelMedium,
                        color = when {
                            lit -> MaterialTheme.colorScheme.onPrimary
                            !enabled -> MaterialTheme.colorScheme.outline
                            first == second -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

/** A row of the turn list. */
private sealed interface Line {
    data class Game(val g: Int) : Line
    data class Turn(val g: Int, val k: Int) : Line
    /** The turn to be entered next. */
    data class Next(val g: Int, val k: Int) : Line
    /** The match was given up. */
    data class GaveUp(val player: Int) : Line
}

private fun lines(st: TranscribeState): List<Line> = buildList {
    for ((g, game) in st.transcript.games.withIndex()) {
        add(Line.Game(g))
        for (k in game.turns.indices) add(Line.Turn(g, k))
        if (g == st.transcript.games.lastIndex && st.replay.winner == null) add(Line.Next(g, game.turns.size))
    }
    st.transcript.resigned?.let { add(Line.GaveUp(it)) }
}

/** The turn as the dialogs write it: the roll and the play, or what was done with the cube. */
internal fun turnText(st: TranscribeState, g: Int, k: Int): String {
    val turn = st.transcript.games[g].turns[k]
    val text = playText(st, g, k)
    return if (turn.kind == TurnKind.ROLL) "${turn.dice}: $text" else text
}

/** What was done in a turn, without its roll (the list has that in a column of its own). */
private fun playText(st: TranscribeState, g: Int, k: Int): String {
    val turn = st.transcript.games[g].turns[k]
    val before = st.replay.games[g].before.getOrNull(k)
    return when (turn.kind) {
        TurnKind.ROLL -> when {
            before == null -> ""
            turn.illegal != null -> if (turn.illegal.steps.isEmpty()) "illegal: board set up by hand"
                else MoveNotation.formatLoose(before.board, turn.player, turn.illegal.steps) + " (illegal)"
            turn.move == null -> "—"
            else -> runCatching { MoveNotation.format(before.board, turn.player, turn.move) }.getOrDefault("?")
        }
        TurnKind.DOUBLE -> "Doubles to ${(before?.cube?.value ?: 1) * 2}"
        TurnKind.TAKE -> "Takes"
        TurnKind.DROP -> "Drops"
        TurnKind.BEAVER -> "Beavers"
        TurnKind.RESIGN -> "Resigns " + when (turn.resign) {
            WinType.GAMMON -> "a gammon"
            WinType.BACKGAMMON -> "a backgammon"
            else -> "a single game"
        }
    }
}

/**
 * The number of each of a game's [turns], as in a match file: a turn of the player who began and the other's after it
 * share it. An answer to a double belongs to the doubler's turn, a resignation to the turn it ends.
 */
internal fun transcriptNumbers(turns: List<Turn>): List<Int> {
    var first: Int? = null
    var before: Int? = null
    var n = 1
    return turns.map { t ->
        val onRoll = when (t.kind) {
            TurnKind.TAKE, TurnKind.DROP, TurnKind.BEAVER -> Player.other(t.player)
            TurnKind.RESIGN -> before ?: t.player
            else -> t.player
        }
        if (first == null) first = onRoll
        if (onRoll == first && before != null && before != first) n++
        before = onRoll
        n
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.Panel(vm: TranscribeViewModel, st: TranscribeState) {
    val t = st.transcript
    val colors = boardColorsFor(st.settings)
    PanelTitle("${t.names[0]} vs ${t.names[1]}")
    val score = st.gameReplay?.score ?: st.replay.score
    Text(
        (if (t.length == 0) "Money game" else "${t.length}-point match") +
            "  ·  game ${t.number(st.game)}  ·  ${score[0]} : ${score[1]}" + if (st.gameReplay?.crawford == true) "  ·  Crawford" else "",
        style = MaterialTheme.typography.labelMedium,
    )
    if (st.unsaved) Text("Not saved to the library", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    st.message?.let {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(it, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = vm::dismissMessage) { Text("OK") }
        }
    }
    st.hint?.let { HintBox(vm, it) }
    HorizontalDivider(Modifier.padding(top = 6.dp))
    TurnList(vm, st, colors, Modifier.weight(1f).fillMaxWidth())
}

@Composable
private fun TurnList(
    vm: TranscribeViewModel, st: TranscribeState, colors: BoardColors, modifier: Modifier,
) {
    val lines = remember(st.transcript, st.replay) { lines(st) }
    val list = rememberLazyListState()
    val selected = lines.indexOfFirst { (it is Line.Turn && it.g == st.game && it.k == st.turn) || (it is Line.Next && it.g == st.game && it.k == st.turn) }
    // The turn on the board stays in sight.
    LaunchedEffect(selected, lines.size) {
        val visible = list.layoutInfo.visibleItemsInfo
        if (selected >= 0 && (visible.size < 3 || selected <= visible.first().index || selected >= visible.last().index - 1)) {
            list.scrollToItem((selected - visible.size / 2).coerceAtLeast(0))
        }
    }
    val manyFiles = st.transcript.files.size > 1
    val numbers = remember(st.transcript) { st.transcript.games.map { transcriptNumbers(it.turns) } }
    ScrollingLazyColumn(modifier, state = list) {
        items(lines) { line ->
            when (line) {
                is Line.Game -> {
                    val score = st.replay.games[line.g].score
                    Text(
                        "Game ${st.transcript.number(line.g)}  (${score[0]} : ${score[1]})",
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                    )
                }
                is Line.GaveUp -> Text(
                    "${st.transcript.names[line.player]} gives up the match",
                    style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                )
                is Line.Next -> Row(
                    Modifier.fillMaxWidth()
                        .background(if (st.game == line.g && st.turn == line.k) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { vm.select(line.g, line.k) }.padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    TurnNumber("")
                    Text("▸ next turn", style = MaterialTheme.typography.bodyMedium)
                }
                is Line.Turn -> {
                    val turn = st.transcript.games[line.g].turns[line.k]
                    val broken = st.replay.games[line.g].broken
                    val selectedHere = st.game == line.g && st.turn == line.k
                    Row(
                        Modifier.fillMaxWidth()
                            .background(
                                when {
                                    selectedHere -> MaterialTheme.colorScheme.secondaryContainer
                                    broken == line.k -> MaterialTheme.colorScheme.errorContainer
                                    else -> androidx.compose.ui.graphics.Color.Transparent
                                },
                            )
                            .clickable { vm.select(line.g, line.k) }.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // The turn's number, once: at its first row.
                        val number = numbers[line.g].getOrNull(line.k)
                        TurnNumber(if (number != null && number != numbers[line.g].getOrNull(line.k - 1)) "$number" else "")
                        val mine = turn.player == Player.HUMAN
                        CheckerIcon(if (mine) colors.human else colors.cpu, rim = if (mine) colors.humanRim else colors.cpuRim)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (turn.kind == TurnKind.ROLL) turn.dice?.toString().orEmpty() else "", Modifier.width(26.dp),
                            fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            playText(st, line.g, line.k), style = MaterialTheme.typography.bodyMedium, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                            color = if (broken != null && line.k > broken) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                        )
                        turn.end?.let {
                            Text((if (manyFiles) "${it.file + 1}· " else "") + timeText(it.ms), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TurnNumber(text: String) = Text(
    text, Modifier.width(24.dp).padding(end = 6.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1,
    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.End,
)
