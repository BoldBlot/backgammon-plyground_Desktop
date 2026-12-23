package com.boldblot.backgammonplyground.ui.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ChipColors
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.data.ControlSize

/*
 * The app's buttons, chips, switches, menus and dialogs. They have Material's names and parameters, so a screen only imports them from
 * here instead of androidx.compose.material3. Their size follows Preferences → Display → Size of buttons and lists.
 */

/** The sizes of the controls: made for the mouse, or as large as Material's for a touch screen. */
data class ControlMetrics(
    val button: Dp, val chip: Dp, val menuRow: Dp, val iconButton: Dp,
    val buttonPadding: PaddingValues, val textButtonPadding: PaddingValues, val corner: Dp, val checkboxes: Boolean,
) {
    val shape: Shape get() = RoundedCornerShape(corner)

    companion object {
        val COMPACT = ControlMetrics(
            button = 30.dp, chip = 28.dp, menuRow = 28.dp, iconButton = 30.dp,
            buttonPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp), textButtonPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            corner = 6.dp, checkboxes = true,
        )
        val COMFORTABLE = ControlMetrics(
            button = 40.dp, chip = 32.dp, menuRow = 44.dp, iconButton = 40.dp,
            buttonPadding = ButtonDefaults.ContentPadding, textButtonPadding = ButtonDefaults.TextButtonContentPadding,
            corner = 8.dp, checkboxes = false,
        )

        fun of(size: ControlSize): ControlMetrics = when (size) {
            ControlSize.COMPACT -> COMPACT
            ControlSize.COMFORTABLE -> COMFORTABLE
        }
    }
}

val LocalControls = staticCompositionLocalOf { ControlMetrics.COMPACT }

@Composable
fun Button(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape = LocalControls.current.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(), border: BorderStroke? = null,
    contentPadding: PaddingValues = LocalControls.current.buttonPadding, content: @Composable RowScope.() -> Unit,
) {
    val c = LocalControls.current
    RegisterDialogButton(enabled, onClick)
    androidx.compose.material3.Button(onClick, modifier.heightIn(min = c.button), enabled, shape, colors, border = border, contentPadding = contentPadding, content = content)
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape = LocalControls.current.shape,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(), border: BorderStroke? = null,
    contentPadding: PaddingValues = LocalControls.current.buttonPadding, content: @Composable RowScope.() -> Unit,
) {
    val c = LocalControls.current
    RegisterDialogButton(enabled, onClick)
    androidx.compose.material3.FilledTonalButton(onClick, modifier.heightIn(min = c.button), enabled, shape, colors, border = border, contentPadding = contentPadding, content = content)
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape = LocalControls.current.shape,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(), border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = LocalControls.current.buttonPadding, content: @Composable RowScope.() -> Unit,
) {
    val c = LocalControls.current
    RegisterDialogButton(enabled, onClick)
    androidx.compose.material3.OutlinedButton(onClick, modifier.heightIn(min = c.button), enabled, shape, colors, border = border, contentPadding = contentPadding, content = content)
}

/** Red, for a button that deletes: filled among a dialog's buttons, else only its text. */
@Composable
fun dangerColors(): ButtonColors = ButtonDefaults.textButtonColors(contentColor = androidx.compose.material3.MaterialTheme.colorScheme.error)

/** A text button; among a dialog's buttons it is drawn as a real button: filled where Enter presses it, else outlined. */
@Composable
fun TextButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape = LocalControls.current.shape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(), border: BorderStroke? = null,
    contentPadding: PaddingValues = LocalControls.current.textButtonPadding, content: @Composable RowScope.() -> Unit,
) {
    val c = LocalControls.current
    val row = LocalDialogButtons.current
    if (row != null) {
        RegisterDialogButton(enabled, onClick)
        val m = modifier.heightIn(min = c.button).keepsEnter()
        val scheme = androidx.compose.material3.MaterialTheme.colorScheme
        val danger = colors.contentColor == scheme.error
        if (row.isDefault) androidx.compose.material3.Button(
            onClick, m, enabled, shape, if (danger) ButtonDefaults.buttonColors(containerColor = scheme.error, contentColor = scheme.onError) else ButtonDefaults.buttonColors(),
            contentPadding = c.buttonPadding, content = content,
        )
        else androidx.compose.material3.OutlinedButton(onClick, m, enabled, shape, contentPadding = c.buttonPadding, content = content)
        return
    }
    androidx.compose.material3.TextButton(onClick, modifier.heightIn(min = c.button), enabled, shape, colors, border = border, contentPadding = contentPadding, content = content)
}

@Composable
fun IconButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    content: @Composable () -> Unit,
) {
    val c = LocalControls.current
    // A size of the caller's own comes first in the chain and wins.
    androidx.compose.material3.IconButton(onClick, modifier.size(c.iconButton), enabled, colors, shape = c.shape, content = content)
}

/** A chosen chip is lighter than whatever it stands on and has a clear outline, on a card as on the window. */
@Composable
private fun chosenColors(): SelectableChipColors = androidx.compose.material3.MaterialTheme.colorScheme.let { c ->
    FilterChipDefaults.filterChipColors(selectedContainerColor = c.primary.copy(alpha = 0.16f), selectedLabelColor = c.onSurface, selectedLeadingIconColor = c.onSurface, selectedTrailingIconColor = c.onSurface)
}

@Composable
private fun chosenBorder(enabled: Boolean, selected: Boolean): BorderStroke =
    if (selected && enabled) BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) else FilterChipDefaults.filterChipBorder(enabled, selected)

@Composable
fun FilterChip(
    selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null, trailingIcon: (@Composable () -> Unit)? = null, shape: Shape = LocalControls.current.shape,
    colors: SelectableChipColors = chosenColors(), border: BorderStroke? = chosenBorder(enabled, selected),
) {
    val c = LocalControls.current
    androidx.compose.material3.FilterChip(selected, onClick, label, modifier.heightIn(min = c.chip), enabled, leadingIcon, trailingIcon, shape, colors, border = border)
}

@Composable
fun AssistChip(
    onClick: () -> Unit, label: @Composable () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null, trailingIcon: (@Composable () -> Unit)? = null, shape: Shape = LocalControls.current.shape,
    colors: ChipColors = AssistChipDefaults.assistChipColors(), border: BorderStroke? = AssistChipDefaults.assistChipBorder(enabled),
) {
    val c = LocalControls.current
    androidx.compose.material3.AssistChip(onClick, label, modifier.heightIn(min = c.chip), enabled, leadingIcon, trailingIcon, shape, colors, border = border)
}

/** A checkbox, whatever the size of the controls. */
@Composable
fun Checkbox(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    androidx.compose.material3.Checkbox(checked, onCheckedChange, modifier, enabled)

/** On or off: a checkbox, or a switch with the comfortable size. */
@Composable
fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    if (LocalControls.current.checkboxes) androidx.compose.material3.Checkbox(checked, onCheckedChange, modifier, enabled)
    else androidx.compose.material3.Switch(checked, onCheckedChange, modifier, enabled = enabled)
}

/** A one-line text box as low as a button, for a row of settings. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CompactTextField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, isError: Boolean = false, textStyle: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current) {
    val c = LocalControls.current
    val source = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    androidx.compose.foundation.text.BasicTextField(
        value, onValueChange, modifier.height(c.button), singleLine = true, textStyle = textStyle.copy(color = scheme.onSurface),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(scheme.primary), interactionSource = source,
    ) { inner ->
        androidx.compose.material3.OutlinedTextFieldDefaults.DecorationBox(
            value = value, innerTextField = inner, enabled = true, singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.VisualTransformation.None, interactionSource = source, isError = isError,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            container = { androidx.compose.material3.OutlinedTextFieldDefaults.Container(true, isError, source, shape = c.shape) },
        )
    }
}

/** Material's progress bar without the gap and the dot at its end. */
@Composable
fun LinearProgressIndicator(
    progress: () -> Float, modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = androidx.compose.material3.ProgressIndicatorDefaults.linearColor,
) = androidx.compose.material3.LinearProgressIndicator(progress, modifier, color = color, gapSize = 0.dp, drawStopIndicator = {})

/** The same without a known end. */
@Composable
fun LinearProgressIndicator(modifier: Modifier = Modifier) = androidx.compose.material3.LinearProgressIndicator(modifier, gapSize = 0.dp)
