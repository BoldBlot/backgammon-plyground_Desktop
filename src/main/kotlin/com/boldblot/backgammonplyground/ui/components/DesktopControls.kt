package com.boldblot.backgammonplyground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Between chips in a row, and between the rows of chips that wrap. */
val ChipGapH = 10.dp
val ChipGapV = 8.dp

/** The bar on top of a window or pane: a title and its actions, in a desktop's height (no back arrow). */
@Composable
fun DesktopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            navigationIcon()
            ProvideTextStyle(MaterialTheme.typography.titleSmall) {
                Row(Modifier.weight(1f).padding(horizontal = 4.dp)) { title() }
            }
            actions()
        }
        HorizontalDivider()
    }
}

/** A small button of a toolbar: an icon with its name, or the icon alone when [iconOnly], which shows the name on hover. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ToolButton(icon: ImageVector, label: String, enabled: Boolean = true, selected: Boolean = false, iconOnly: Boolean = false, warn: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    var m = Modifier.height(32.dp)
    if (selected) m = m.background(MaterialTheme.colorScheme.secondaryContainer, shape)
    if (warn) m = m.background(MaterialTheme.colorScheme.error, shape)
    val button: @Composable () -> Unit = {
        Row(
            m.then(Modifier.clickable(enabled = enabled, onClick = onClick)).alpha(if (enabled) 1f else 0.38f).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, label, Modifier.size(18.dp), tint = if (warn) MaterialTheme.colorScheme.onError else androidx.compose.material3.LocalContentColor.current)
            if (!iconOnly) {
                Spacer(Modifier.width(5.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false, color = if (warn) MaterialTheme.colorScheme.onError else androidx.compose.ui.graphics.Color.Unspecified)
            }
        }
    }
    if (iconOnly) {
        androidx.compose.foundation.TooltipArea(
            tooltip = {
                Surface(shape = shape, color = MaterialTheme.colorScheme.inverseSurface) {
                    Text(label, color = MaterialTheme.colorScheme.inverseOnSurface, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            },
            delayMillis = 300,
        ) { button() }
    } else button()
}

/**
 * Toolbar Quick quiz button matching [ToolButton]'s 32 dp height:
 * [QuickQuizLook.PLAIN] = normal toolbar button; [QuickQuizLook.DUE] = solid [BrandRed] with white icon/text;
 * [QuickQuizLook.CLEAR] = white with a 1 dp green border and green icon/text.
 * When [count] is not null, shows the bold number in place of the [icon].
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun QuickQuizButton(
    icon: ImageVector,
    look: com.boldblot.backgammonplyground.ui.positions.QuickQuizLook,
    toAsk: Int,
    count: Int?,
    iconOnly: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    val green = androidx.compose.ui.graphics.Color(0xFF2E7D32)
    val tooltip = when (look) {
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.DUE -> "Quick quiz: $toAsk to review"
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.CLEAR -> "Quick quiz: nothing due"
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.PLAIN ->
            if (count != null) "Quick quiz: $count to review" else "Quick quiz"
    }
    val bg = when (look) {
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.DUE -> com.boldblot.backgammonplyground.ui.theme.BrandRed
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.CLEAR -> androidx.compose.ui.graphics.Color.White
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.PLAIN -> androidx.compose.ui.graphics.Color.Transparent
    }
    val fg = when (look) {
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.DUE -> androidx.compose.ui.graphics.Color.White
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.CLEAR -> green
        com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.PLAIN -> androidx.compose.material3.LocalContentColor.current
    }
    val content: @Composable () -> Unit = {
        Surface(
            shape = shape,
            color = bg,
            border = if (look == com.boldblot.backgammonplyground.ui.positions.QuickQuizLook.CLEAR) {
                androidx.compose.foundation.BorderStroke(1.dp, green)
            } else null,
            modifier = Modifier.height(32.dp).clickable(onClick = onClick),
        ) {
            Row(
                Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (count != null) {
                    Text(
                        count.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        color = fg,
                    )
                } else {
                    Icon(icon, tooltip, Modifier.size(18.dp), tint = fg)
                }
                if (!iconOnly) {
                    Spacer(Modifier.width(5.dp))
                    Text("Quick quiz", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false, color = fg)
                }
            }
        }
    }
    androidx.compose.foundation.TooltipArea(
        tooltip = {
            Surface(shape = shape, color = MaterialTheme.colorScheme.inverseSurface) {
                Text(tooltip, color = MaterialTheme.colorScheme.inverseOnSurface, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        },
        delayMillis = 300,
    ) { content() }
}

/** Tabs at the top of the side panel. */
@Composable
fun PanelTabs(names: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            names.forEachIndexed { i, name ->
                val on = i == selected
                Column(Modifier.weight(1f).clickable { onSelect(i) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                    Spacer(
                        Modifier.fillMaxWidth().height(2.dp)
                            .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** A heading inside the side panel. */
@Composable
fun PanelTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/**
 * The mouse on a row of a list or table: a press selects at once, a double click opens, the right button asks for its
 * menu. [onPress] gets whether Ctrl and Shift are held.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.rowPointer(onPress: (ctrl: Boolean, shift: Boolean) -> Unit, onOpen: () -> Unit = {}, onMenu: () -> Unit = {}): Modifier =
    onPointerEvent(PointerEventType.Press) { e ->
        when (e.button) {
            PointerButton.Secondary -> onMenu()
            PointerButton.Primary -> {
                if ((e.awtEventOrNull?.clickCount ?: 1) >= 2) onOpen()
                else onPress(e.keyboardModifiers.isCtrlPressed, e.keyboardModifiers.isShiftPressed)
            }
            else -> Unit
        }
    }

/** The selection after a press on a row, as desktop lists do it; [anchor] is where a Shift range starts. */
data class RowSelection<T>(val selected: Set<T> = emptySet(), val anchor: T? = null) {
    /** [clicked] pressed with these keys, the rows being in [order]. */
    fun press(clicked: T, order: List<T>, ctrl: Boolean, shift: Boolean): RowSelection<T> {
        val from = anchor?.let(order::indexOf) ?: -1
        val to = order.indexOf(clicked)
        return when {
            shift && from >= 0 && to >= 0 -> {
                val range = order.subList(minOf(from, to), maxOf(from, to) + 1).toSet()
                RowSelection(if (ctrl) selected + range else range, anchor)
            }
            ctrl -> RowSelection(if (clicked in selected) selected - clicked else selected + clicked, clicked)
            else -> RowSelection(setOf(clicked), clicked)
        }
    }

    /** The rows an action from [clicked]'s menu applies to: the selection when it is part of it, else that row alone. */
    fun targets(clicked: T): Set<T> = if (clicked in selected) selected else setOf(clicked)

    /** Selected rows that no longer exist are dropped. */
    fun keepOnly(rows: Collection<T>): RowSelection<T> =
        RowSelection(selected.intersect(rows.toSet()), anchor?.takeIf { it in rows })
}

/** The surface of the side panel. */
@Composable
fun PanelSurface(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxHeight().fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.Top, content = content)
    }
}
