package com.boldblot.backgammonplyground

import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberUpdatedState

/** True when the window is wider than tall: the landscape layouts. Set from the window's size in Main.kt. */
val LocalLandscape = compositionLocalOf { true }

/**
 * Esc in a separate window or dialog: the handlers of that window, innermost last. The main window uses Compose's own back
 * handling, which doesn't reach the other windows.
 */
class EscapeStack {
    private val stack = ArrayList<() -> Unit>()
    fun add(h: () -> Unit) { stack.add(h) }
    fun remove(h: () -> Unit) { stack.remove(h) }
    /** Runs the innermost handler; true if there was one. */
    fun handle(): Boolean = stack.lastOrNull()?.let { it(); true } ?: false
}

val LocalEscape = compositionLocalOf<EscapeStack?> { null }

/**
 * Esc / back. The innermost enabled handler runs first, and in the main window the navigation's pop of the view runs last, so
 * Esc cancels a prompt before it leaves the view.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    val escape = LocalEscape.current
    if (escape == null) {
        androidx.compose.ui.backhandler.BackHandler(enabled = enabled, onBack = onBack)
    } else {
        val current = rememberUpdatedState(onBack)
        DisposableEffect(escape, enabled) {
            val h: () -> Unit = { current.value() }
            if (enabled) escape.add(h)
            onDispose { escape.remove(h) }
        }
    }
}

/** Keyboard shortcuts of the screen on show: the innermost enabled handler gets a key first (see [KeyHandler]). */
object KeyActions {
    class Handler(
        val withCtrl: Boolean,
        /** What the handler's keys do, for the list of shortcuts: keys to description. */
        val help: () -> List<Pair<String, String>> = { emptyList() },
        val onKey: (androidx.compose.ui.input.key.KeyEvent) -> Boolean,
    )

    private val stack = ArrayList<Handler>()
    private var held = 0

    /** While a dialog of the main window is open, no handler gets a key ([hold] and [release] come in pairs). */
    fun hold() { held++ }
    fun release() { held-- }
    val onHold: Boolean get() = held > 0

    fun add(h: Handler) { stack.add(h) }
    fun remove(h: Handler) { stack.remove(h) }

    /** The keys of the handlers on now, innermost first. */
    fun help(): List<Pair<String, String>> = stack.asReversed().flatMap { it.help() }

    /** Offers a key press to the handlers, innermost first; true if one used it. With Ctrl, only those that asked. */
    fun handle(e: androidx.compose.ui.input.key.KeyEvent): Boolean =
        !onHold && stack.asReversed().any { (it.withCtrl || !e.isCtrlPressed) && it.onKey(e) }
}

/**
 * Registers [onKey] for key presses while this is in the composition and [enabled]. It returns true for the keys it uses.
 * Dialogs are their own windows, so while one is open the main window gets no keys. Only for screens without text fields.
 */
@Composable
fun KeyHandler(
    enabled: Boolean = true, withCtrl: Boolean = false, help: List<Pair<String, String>> = emptyList(),
    onKey: (androidx.compose.ui.input.key.KeyEvent) -> Boolean,
) {
    val current = rememberUpdatedState(onKey)
    val keys = rememberUpdatedState(help)
    DisposableEffect(enabled) {
        val h = KeyActions.Handler(withCtrl, { keys.value }) { current.value(it) }
        if (enabled) KeyActions.add(h)
        onDispose { KeyActions.remove(h) }
    }
}
