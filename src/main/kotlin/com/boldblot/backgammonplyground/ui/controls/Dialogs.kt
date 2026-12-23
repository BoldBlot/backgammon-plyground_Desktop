package com.boldblot.backgammonplyground.ui.controls

import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boldblot.backgammonplyground.KeyActions

/** One button of a dialog's confirm slot. */
class DialogButton {
    var enabled by mutableStateOf(true)
    var onClick: () -> Unit = {}
}

/** The confirm slot of a dialog. With exactly one button there, that is the dialog's default: Enter presses it. */
class DialogButtons {
    private val buttons = mutableStateListOf<DialogButton>()
    val isDefault: Boolean get() = buttons.size == 1

    fun add(b: DialogButton) { buttons.add(b) }
    fun remove(b: DialogButton) { buttons.remove(b) }

    /** Presses the default button; false when there is none or it can't be pressed now. */
    fun press(): Boolean {
        val b = buttons.singleOrNull()?.takeIf { it.enabled } ?: return false
        b.onClick()
        return true
    }
}

/** What a dialog's content needs to know: the field that gets the focus first, and Enter from a one-line field. */
class DialogKeys(val confirm: () -> Boolean) {
    var firstField: FocusRequester? = null
    /** What has the focus and uses Enter itself: a button of the dialog, or a field of several lines. */
    var ownsEnter: Any? = null
}

/** Enter belongs to this while it has the focus, instead of pressing the dialog's main button. */
@Composable
internal fun Modifier.keepsEnter(): Modifier {
    val keys = LocalDialogKeys.current ?: return this
    val me = remember { Any() }
    DisposableEffect(keys) { onDispose { if (keys.ownsEnter === me) keys.ownsEnter = null } }
    return onFocusChanged { if (it.hasFocus) keys.ownsEnter = me else if (keys.ownsEnter === me) keys.ownsEnter = null }
}

/** Set among a dialog's buttons. In the dismiss slot it is one that never gets a default. */
val LocalDialogButtons = compositionLocalOf<DialogButtons?> { null }
private val LocalInConfirmSlot = compositionLocalOf { false }
private val LocalDialogKeys = compositionLocalOf<DialogKeys?> { null }

/** Whether this is in the main window, whose shortcuts must not run while a dialog of its own is open. */
val LocalMainWindow = staticCompositionLocalOf { false }

/** A button in a dialog's confirm slot tells the dialog, which makes it the default if it is the only one. */
@Composable
internal fun RegisterDialogButton(enabled: Boolean, onClick: () -> Unit) {
    if (!LocalInConfirmSlot.current) return
    val row = LocalDialogButtons.current ?: return
    val b = remember { DialogButton() }
    SideEffect { b.enabled = enabled; b.onClick = onClick }
    DisposableEffect(row) {
        row.add(b)
        onDispose { row.remove(b) }
    }
}

/** While this is shown in the main window, its keyboard shortcuts rest. */
@Composable
private fun HoldShortcuts() {
    if (!LocalMainWindow.current) return
    DisposableEffect(Unit) {
        KeyActions.hold()
        onDispose { KeyActions.release() }
    }
}

/**
 * A dialog: title, content, and its buttons at the bottom right, the main one last. Enter presses the main button when there is
 * exactly one in [confirmButton] (not with [enterConfirms] off: what can't be undone needs a click), Esc cancels, a click beside the dialog does nothing, and the first text field has the focus.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit, confirmButton: @Composable () -> Unit, modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null, title: (@Composable () -> Unit)? = null, text: (@Composable () -> Unit)? = null,
    maxWidth: Dp = 560.dp, enterConfirms: Boolean = true,
    properties: DialogProperties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = maxWidth <= 560.dp, scrimColor = Color.Black.copy(alpha = 0.25f)),
) {
    HoldShortcuts()
    Dialog(onDismissRequest, properties) {
        val confirm = remember { DialogButtons() }
        val dismiss = remember { DialogButtons() }
        val keys = remember { DialogKeys { enterConfirms && confirm.press() } }
        val root = remember { FocusRequester() }
        var focused by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            // A dialog that puts the focus somewhere itself does it in its first frame.
            withFrameNanos {}
            withFrameNanos {}
            if (!focused) runCatching { (keys.firstField ?: root).requestFocus() }
        }
        Surface(
            modifier = modifier.widthIn(min = 320.dp, max = maxWidth)
                .onFocusChanged { focused = it.hasFocus }
                // Before a chip or a checkbox that was clicked last: Enter is the main button's, the space bar theirs.
                .onPreviewKeyEvent { e ->
                    e.type == KeyEventType.KeyDown && (e.key == Key.Enter || e.key == Key.NumPadEnter) && keys.ownsEnter == null && keys.confirm()
                }
                .onKeyEvent { e ->
                    when {
                        // The dialog's own window handling closes it.
                        e.key == Key.Escape -> false
                        e.type == KeyEventType.KeyDown && (e.key == Key.Enter || e.key == Key.NumPadEnter) -> { keys.confirm(); true }
                        // Nothing gets past an open dialog to the menu bar's shortcuts.
                        else -> true
                    }
                }
                .focusRequester(root).focusable(),
            shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shadowElevation = 12.dp,
        ) {
            CompositionLocalProvider(LocalDialogKeys provides keys, LocalDialogButtons provides null, LocalInConfirmSlot provides false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    title?.let {
                        ProvideTextStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)) {
                            Box(Modifier.padding(bottom = 10.dp)) { it() }
                        }
                    }
                    text?.let {
                        ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                            Box(Modifier.weight(1f, fill = false).padding(bottom = 16.dp)) { it() }
                        }
                    }
                    FlowRow(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        dismissButton?.let { CompositionLocalProvider(LocalDialogButtons provides dismiss, content = it) }
                        CompositionLocalProvider(LocalDialogButtons provides confirm, LocalInConfirmSlot provides true, content = confirmButton)
                    }
                }
            }
        }
    }
}

/** In a dialog: the first field takes the focus when it opens, and Enter in a one-line field presses the main button. */
@Composable
private fun Modifier.dialogField(singleLine: Boolean): Modifier {
    val keys = LocalDialogKeys.current ?: return this
    val focus = remember { FocusRequester() }
    DisposableEffect(keys) {
        if (keys.firstField == null) keys.firstField = focus
        onDispose { if (keys.firstField === focus) keys.firstField = null }
    }
    val confirm by rememberUpdatedState(keys.confirm)
    return focusRequester(focus).then(if (singleLine) Modifier else Modifier.keepsEnter()).onPreviewKeyEvent { e ->
        singleLine && e.type == KeyEventType.KeyDown && (e.key == Key.Enter || e.key == Key.NumPadEnter) && confirm()
    }
}

/**
 * The app's one text field: as low as a button, the text in one size, its [label] above it and [supportingText] under it. The parameters
 * have Material's names.
 */
@Composable
fun OutlinedTextField(
    value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium, label: (@Composable () -> Unit)? = null, placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null, trailingIcon: (@Composable () -> Unit)? = null, supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false, visualTransformation: VisualTransformation = VisualTransformation.None, keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default, singleLine: Boolean = false, maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1, shape: Shape = LocalControls.current.shape, colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
) = FieldFrame(modifier.dialogField(singleLine), label, supportingText, isError) {
    val source = remember { MutableInteractionSource() }
    BasicTextField(
        value, onValueChange, Modifier.fillMaxWidth().fieldHeight(singleLine), enabled, readOnly, textStyle.merge(TextStyle(color = MaterialTheme.colorScheme.onSurface)),
        keyboardOptions, keyboardActions, singleLine, maxLines, minLines, visualTransformation, interactionSource = source, cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { inner -> FieldBox(value, inner, enabled, singleLine, isError, visualTransformation, source, placeholder, leadingIcon, trailingIcon, shape, colors) },
    )
}

@Composable
fun OutlinedTextField(
    value: TextFieldValue, onValueChange: (TextFieldValue) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium, label: (@Composable () -> Unit)? = null, placeholder: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null, isError: Boolean = false, keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default, singleLine: Boolean = false, maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1, shape: Shape = LocalControls.current.shape, colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
) = FieldFrame(modifier.dialogField(singleLine), label, supportingText, isError) {
    val source = remember { MutableInteractionSource() }
    BasicTextField(
        value, onValueChange, Modifier.fillMaxWidth().fieldHeight(singleLine), enabled, readOnly, textStyle.merge(TextStyle(color = MaterialTheme.colorScheme.onSurface)),
        keyboardOptions, keyboardActions, singleLine, maxLines, minLines, interactionSource = source, cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { inner -> FieldBox(value.text, inner, enabled, singleLine, isError, VisualTransformation.None, source, placeholder, null, null, shape, colors) },
    )
}

/** One line is as low as the app's buttons. */
@Composable
private fun Modifier.fieldHeight(singleLine: Boolean): Modifier = if (singleLine) height(LocalControls.current.button.coerceAtLeast(32.dp)) else this

/** The [label] above a field, in small text, and what stands under it. */
@Composable
private fun FieldFrame(
    modifier: Modifier, label: (@Composable () -> Unit)?, supportingText: (@Composable () -> Unit)?, isError: Boolean, field: @Composable () -> Unit,
) = Column(modifier.defaultMinSize(minWidth = 160.dp).widthIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    label?.let { CompositionLocalProvider(LocalContentColor provides if (isError) MaterialTheme.colorScheme.error else grey) { ProvideTextStyle(MaterialTheme.typography.labelMedium, it) } }
    field()
    supportingText?.let { CompositionLocalProvider(LocalContentColor provides if (isError) MaterialTheme.colorScheme.error else grey) { ProvideTextStyle(MaterialTheme.typography.bodySmall, it) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FieldBox(
    text: String, inner: @Composable () -> Unit, enabled: Boolean, singleLine: Boolean, isError: Boolean, transformation: VisualTransformation, source: MutableInteractionSource,
    placeholder: (@Composable () -> Unit)?, leadingIcon: (@Composable () -> Unit)?, trailingIcon: (@Composable () -> Unit)?, shape: Shape, colors: TextFieldColors,
) = OutlinedTextFieldDefaults.DecorationBox(
    value = text, innerTextField = inner, enabled = enabled, singleLine = singleLine, visualTransformation = transformation, interactionSource = source, isError = isError,
    placeholder = placeholder?.let { p -> { ProvideTextStyle(MaterialTheme.typography.bodyMedium, p) } }, leadingIcon = leadingIcon?.let { i -> { androidx.compose.foundation.layout.Box(Modifier.padding(start = 6.dp)) { i() } } }, trailingIcon = trailingIcon, colors = colors,
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = if (singleLine) 0.dp else 6.dp),
    container = { OutlinedTextFieldDefaults.Container(enabled, isError, source, colors = colors, shape = shape) },
)
