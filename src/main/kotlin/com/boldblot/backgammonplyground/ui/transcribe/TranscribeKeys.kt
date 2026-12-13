package com.boldblot.backgammonplyground.ui.transcribe

import androidx.compose.ui.input.key.Key

/**
 * Everything that can be done while transcribing, with its key: eXtreme Gammon's where XG has one. The keys and the
 * Transcription menu are both made from this list. A [group] starts a new part of the menu.
 */
enum class TAction(val label: String, val key: Key? = null, val ctrl: Boolean = false, val group: Boolean = false) {
    CONFIRM("End turn", Key.Enter),
    DOUBLE("Double", Key.D),
    TAKE("Take", Key.A),
    DROP("Drop", Key.P),
    BEAVER("Beaver", Key.B),
    RESIGN("Resign…", Key.R, ctrl = true),
    TAKE_BACK("Take back last turn…", Key.T, group = true),
    UNDO("Undo", Key.Z, ctrl = true),
    ILLEGAL("Enter illegal move…", Key.I),
    EDIT("Edit position", Key.E),
    FAN("Fan…", Key.F),
    RANDOM("Random dice", Key.R),
    HINT("Help for this decision", Key.H),
    PREVIOUS("Previous turn", Key.PageDown, group = true),
    NEXT("Next turn", Key.PageUp),
    GAME_START("Start of game", Key.MoveHome),
    GAME_END("End of game", Key.MoveEnd),
    MATCH_START("Start of match", Key.MoveHome, ctrl = true),
    MATCH_END("End of match", Key.MoveEnd, ctrl = true),
    SCORE("Change score…", group = true),
    NEXT_GAME("Start next game…"),
    BEARS_OFF_LEFT("Home boards on the left", Key.DirectionLeft, ctrl = true, group = true),
    BEARS_OFF_RIGHT("Home boards on the right", Key.DirectionRight, ctrl = true),
    PIPS("Pip count", Key.RightBracket, ctrl = true),
    NEW("New transcription…", Key.T, ctrl = true, group = true),
    SAVE("Save to library", Key.S, ctrl = true),
}

/** Other keys for some of the actions: ours from before, and XG's second ones. */
private val aliases = listOf(
    Triple(Key.NumPadEnter, false, TAction.CONFIRM),
    Triple(Key.D, true, TAction.DOUBLE),
    Triple(Key.H, true, TAction.HINT),
    Triple(Key.Backspace, false, TAction.UNDO),
    Triple(Key.DirectionUp, false, TAction.PREVIOUS),
    Triple(Key.DirectionDown, false, TAction.NEXT),
)

fun transcriptionAction(key: Key, ctrl: Boolean): TAction? =
    TAction.entries.firstOrNull { it.key == key && it.ctrl == ctrl } ?: aliases.firstOrNull { it.first == key && it.second == ctrl }?.third

private val digitKeys = listOf(
    listOf(Key.Zero, Key.NumPad0), listOf(Key.One, Key.NumPad1), listOf(Key.Two, Key.NumPad2), listOf(Key.Three, Key.NumPad3),
    listOf(Key.Four, Key.NumPad4), listOf(Key.Five, Key.NumPad5), listOf(Key.Six, Key.NumPad6), listOf(Key.Seven, Key.NumPad7),
    listOf(Key.Eight, Key.NumPad8), listOf(Key.Nine, Key.NumPad9),
)

/** The number on [key], or null. */
fun digitOf(key: Key): Int? = digitKeys.indexOfFirst { key in it }.takeIf { it >= 0 }
