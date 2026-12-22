package com.boldblot.backgammonplyground.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint

/** Where a key takes the cursor of a list. */
enum class ListMove { UP, DOWN, LEFT, RIGHT, HOME, END, PAGE_UP, PAGE_DOWN }

/**
 * The row [move] goes to from row [at] (-1: none) of [count]; rows stand [columns] in a line and a page is [page] rows.
 * Null when the list is empty.
 */
fun movedIndex(at: Int, count: Int, move: ListMove, page: Int, columns: Int = 1): Int? {
    if (count <= 0) return null
    if (move == ListMove.HOME) return 0
    if (move == ListMove.END) return count - 1
    if (at !in 0 until count) return if (move == ListMove.UP || move == ListMove.PAGE_UP || move == ListMove.LEFT) count - 1 else 0
    val to = at + when (move) {
        ListMove.UP -> -columns
        ListMove.DOWN -> columns
        ListMove.LEFT -> -1
        ListMove.RIGHT -> 1
        ListMove.PAGE_UP -> -page.coerceAtLeast(1)
        ListMove.PAGE_DOWN -> page.coerceAtLeast(1)
        else -> 0
    }
    // Up and Down stay put past the first and the last line; a page stops at the ends.
    if ((move == ListMove.UP || move == ListMove.DOWN) && to !in 0 until count) return at
    return to.coerceIn(0, count - 1)
}

/** The selection after [move] in the rows [order]; with [shift] it extends from where it started. */
fun <T> RowSelection<T>.move(order: List<T>, move: ListMove, page: Int, shift: Boolean, columns: Int = 1): RowSelection<T> {
    val at = cursor?.let(order::indexOf) ?: -1
    val to = order.getOrNull(movedIndex(at, order.size, move, page, columns) ?: return this) ?: return this
    if (!shift) return RowSelection(setOf(to), to)
    val start = anchor?.takeIf { it in order } ?: cursor?.takeIf { it in order } ?: to
    val a = order.indexOf(start)
    val b = order.indexOf(to)
    return RowSelection(order.subList(minOf(a, b), maxOf(a, b) + 1).toSet(), start, to)
}

/**
 * The row whose name starts with the letters [typed]: from row [from] on (a single letter pressed again goes to the next
 * one), round the end. Null when none does.
 */
fun typeAhead(names: List<String>, from: Int, typed: String): Int? {
    if (typed.isEmpty() || names.isEmpty()) return null
    val same = typed.all { it.equals(typed[0], ignoreCase = true) }
    val prefix = if (same) typed.take(1) else typed
    val start = if (from < 0) 0 else if (same) from + 1 else from
    return names.indices.map { (start + it).mod(names.size) }.firstOrNull { names[it].startsWith(prefix, ignoreCase = true) }
}

private class Typed { var text = ""; var at = 0L }

/**
 * The keys of a list: arrows, Home, End and pages move the selection (Shift extends), Enter opens, Delete deletes, Ctrl+A
 * selects all, Esc clears, and typed letters jump to the row whose [name] starts with them. The list has the keys while
 * [focus] does: request it when the list is shown and when a row is pressed.
 */
fun <T> Modifier.listKeys(
    focus: FocusRequester, order: List<T>, selection: RowSelection<T>, onSelect: (RowSelection<T>) -> Unit,
    onOpen: (T) -> Unit, onDelete: (Set<T>) -> Unit = {}, name: ((T) -> String)? = null, page: () -> Int = { 10 }, columns: Int = 1,
    /** Esc clears the selection; off where a row is always the one shown, so that Esc goes on. */
    clears: Boolean = true,
): Modifier = composed {
    val typed = remember { Typed() }
    focusRequester(focus).onKeyEvent { e ->
        if (e.type != KeyEventType.KeyDown || e.isAltPressed || e.isMetaPressed) return@onKeyEvent false
        val move = when (e.key) {
            Key.DirectionUp -> ListMove.UP
            Key.DirectionDown -> ListMove.DOWN
            Key.DirectionLeft -> ListMove.LEFT.takeIf { columns > 1 }
            Key.DirectionRight -> ListMove.RIGHT.takeIf { columns > 1 }
            Key.MoveHome -> ListMove.HOME
            Key.MoveEnd -> ListMove.END
            Key.PageUp -> ListMove.PAGE_UP
            Key.PageDown -> ListMove.PAGE_DOWN
            else -> null
        }
        when {
            move != null && !e.isCtrlPressed -> { onSelect(selection.move(order, move, page(), e.isShiftPressed, columns)); true }
            e.isCtrlPressed -> if (e.key == Key.A) { onSelect(RowSelection(order.toSet(), order.firstOrNull(), order.lastOrNull())); true } else false
            e.key == Key.Enter || e.key == Key.NumPadEnter -> {
                val at = selection.cursor?.takeIf { it in selection.selected } ?: selection.selected.singleOrNull()
                if (at != null) onOpen(at)
                at != null
            }
            e.key == Key.Delete -> { if (selection.selected.isNotEmpty()) onDelete(selection.selected); selection.selected.isNotEmpty() }
            e.key == Key.Escape -> { val any = clears && selection.selected.isNotEmpty(); if (any) onSelect(RowSelection()); any }
            else -> {
                val c = e.utf16CodePoint.toChar()
                if (name == null || !(c.isLetterOrDigit() || (c == ' ' && typed.text.isNotEmpty()))) false
                else {
                    val now = System.currentTimeMillis()
                    typed.text = if (now - typed.at > 900) c.toString() else typed.text + c
                    typed.at = now
                    val found = typeAhead(order.map(name), selection.cursor?.let(order::indexOf) ?: -1, typed.text)
                    if (found != null) onSelect(RowSelection(setOf(order[found]), order[found]))
                    true
                }
            }
        }
    }.focusable()
}
