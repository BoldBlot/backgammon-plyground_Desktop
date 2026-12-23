package com.boldblot.backgammonplyground.ui.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.rememberCursorPositionProvider

/** A menu under its button; [atPointer]: where the mouse is, for the right button's menus. */
@Composable
fun DropdownMenu(
    expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier, offset: DpOffset = DpOffset.Zero,
    scrollState: ScrollState = rememberScrollState(), atPointer: Boolean = false, content: @Composable ColumnScope.() -> Unit,
) {
    // A border and a shadow, so that the menu stands out from the list behind it (GitHub #10).
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    if (!atPointer) {
        androidx.compose.material3.DropdownMenu(expanded, onDismissRequest, modifier, offset, scrollState, shape = LocalControls.current.shape, border = border, shadowElevation = 8.dp, content = content)
        return
    }
    if (!expanded) return
    Popup(popupPositionProvider = rememberCursorPositionProvider(), onDismissRequest = onDismissRequest, properties = PopupProperties(focusable = true)) {
        Surface(shape = LocalControls.current.shape, color = MenuDefaults.containerColor, border = border, shadowElevation = 8.dp) {
            Column(modifier.padding(vertical = 4.dp).width(IntrinsicSize.Max).verticalScroll(scrollState), content = content)
        }
    }
}

/** A line between two groups of a menu. */
@Composable
fun MenuDivider() = androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 4.dp))

/** A row of a menu, with its shortcut [keys] at the right if it has one. */
@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier, leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null, enabled: Boolean = true, colors: MenuItemColors = MenuDefaults.itemColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp), keys: String? = null,
) {
    val c = LocalControls.current
    androidx.compose.material3.DropdownMenuItem(
        text = { ProvideTextStyle(MaterialTheme.typography.bodyMedium, text) }, onClick = onClick, modifier = modifier.height(c.menuRow).widthIn(min = 160.dp),
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon ?: keys?.let { k -> { Text(k, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 24.dp)) } },
        enabled = enabled, colors = colors, contentPadding = contentPadding,
    )
}
