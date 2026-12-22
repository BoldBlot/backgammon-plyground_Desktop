package com.boldblot.backgammonplyground.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * The line between a list and its preview: beside it ([vertical]) or under it. [onDrag] gets how far it was dragged
 * towards the preview's far side, in dp (negative makes the preview larger); [onEnd] once let go.
 */
@Composable
fun SplitLine(vertical: Boolean, onDrag: (Float) -> Unit, onEnd: () -> Unit) {
    val density = LocalDensity.current.density
    val drag by rememberUpdatedState(onDrag)
    val end by rememberUpdatedState(onEnd)
    val cursor = if (vertical) java.awt.Cursor.E_RESIZE_CURSOR else java.awt.Cursor.N_RESIZE_CURSOR
    Box(
        (if (vertical) Modifier.width(7.dp).fillMaxHeight() else Modifier.fillMaxWidth().height(7.dp))
            .pointerHoverIcon(PointerIcon(java.awt.Cursor(cursor)))
            .pointerInput(vertical) {
                detectDragGestures(onDragEnd = { end() }) { change, d -> change.consume(); drag((if (vertical) d.x else d.y) / density) }
            },
        contentAlignment = Alignment.Center,
    ) { if (vertical) VerticalDivider() else HorizontalDivider() }
}
