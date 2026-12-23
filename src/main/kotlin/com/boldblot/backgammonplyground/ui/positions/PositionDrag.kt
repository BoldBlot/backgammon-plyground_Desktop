package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

/** What is being dragged over the folder tree of My positions: positions, or a folder to another place. */
class PositionDrag {
    var positions by mutableStateOf<Set<Long>>(emptySet())
    var folder by mutableStateOf<Long?>(null)
    /** Ctrl held: the positions are copied, not moved. */
    var copy by mutableStateOf(false)
    /** Where the pointer is, in the window; null: nothing is being dragged. */
    var at by mutableStateOf<Offset?>(null)
    /** The folder under the pointer. */
    var over by mutableStateOf<Long?>(null)
    /** Where the folders of the tree are, in the window. */
    val targets = HashMap<Long, Rect>()
    /** A drop on a folder: of positions, or of a folder. */
    var onDrop: (Long) -> Unit = {}

    fun moveTo(at: Offset, ctrl: Boolean) {
        copy = ctrl
        this.at = at
        over = targets.entries.firstOrNull { it.value.contains(at) && it.key != folder }?.key
    }

    fun drop() {
        over?.let(onDrop)
        cancel()
    }

    fun cancel() {
        positions = emptySet(); folder = null; over = null; copy = false; at = null
    }

    /** What a drop would do, to show at the pointer: [folders] are the names of the tree's; [from] whether they leave the folder on show; [errors] new errors, saved. */
    fun text(folders: Map<Long, String>, from: Boolean, errors: Boolean): String {
        val to = over?.let { folders[it] }
        folder?.let { return "Folder \u201c${folders[it].orEmpty()}\u201d" }
        val what = if (positions.size == 1) "1 position" else "${positions.size} positions"
        if (to == null) return "$what: drop on a folder"
        val verb = if (errors) "Save" else if (!from) "Add" else if (copy) "Copy" else "Move"
        return "$verb $what to \u201c$to\u201d"
    }

    fun target(id: Long): Modifier = Modifier.onGloballyPositioned { targets[id] = it.boundsInWindow() }
}

/**
 * Drags from here into [drag]'s tree: [start] fills in what is dragged once the mouse has moved. [click] is a press
 * let go without moving.
 */
fun Modifier.dragSource(drag: PositionDrag?, start: () -> Unit, click: () -> Unit = {}): Modifier = composed {
    if (drag == null) return@composed this
    val begin = rememberUpdatedState(start)
    val still = rememberUpdatedState(click)
    var place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    onGloballyPositioned { place[0] = it }.pointerInput(drag) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
            var dragging = false
            try {
                while (true) {
                    val e = awaitPointerEvent()
                    val c = e.changes.firstOrNull { it.id == down.id } ?: break
                    if (!c.pressed) break
                    if (!dragging && (c.position - down.position).getDistance() > viewConfiguration.touchSlop.coerceAtLeast(6f)) {
                        dragging = true
                        begin.value()
                    }
                    if (dragging) {
                        c.consume()
                        place[0]?.takeIf { it.isAttached }?.let { drag.moveTo(it.localToWindow(c.position), e.keyboardModifiers.isCtrlPressed) }
                    }
                }
                if (dragging) drag.drop() else still.value()
            } finally {
                if (dragging) drag.cancel()
            }
        }
    }
}
