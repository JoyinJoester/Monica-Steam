package takagi.ru.monica.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField as MaterialOutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation

private val TextFieldValueStateSaver: Saver<TextFieldValue, Any> = TextFieldValue.Saver

/**
 * Global text-field wrapper for Monica forms.
 *
 * Why: The Material3 expressive stack can occasionally lose cursor/selection scrolling
 * behavior for long single-line strings when using the String overload directly.
 * This wrapper keeps an internal TextFieldValue to preserve cursor/selection state
 * while remaining API-compatible with existing call sites.
 */
@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = TextStyle.Default,
    label: (@Composable (() -> Unit))? = null,
    placeholder: (@Composable (() -> Unit))? = null,
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null,
    prefix: (@Composable (() -> Unit))? = null,
    suffix: (@Composable (() -> Unit))? = null,
    supportingText: (@Composable (() -> Unit))? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    saveTextState: Boolean = true,
) {
    val textState = if (saveTextState) rememberSaveable(stateSaver = TextFieldValueStateSaver) {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    } else remember {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    }
    var fieldValue by textState

    // An input and an external reset can happen before the next frame, returning value
    // to the previous effect key. Always render the authoritative value, even then.
    val displayedValue = if (value == fieldValue.text) fieldValue else TextFieldValue(
        text = value,
        selection = TextRange(fieldValue.selection.start.coerceIn(0, value.length),
            fieldValue.selection.end.coerceIn(0, value.length)),
    )
    SideEffect {
        if (fieldValue != displayedValue) fieldValue = displayedValue
    }

    MaterialOutlinedTextField(
        value = displayedValue,
        onValueChange = { newValue ->
            val previousText = fieldValue.text
            fieldValue = newValue
            // Keep cursor/selection-only updates local to avoid expensive parent
            // state updates while dragging the cursor handle near field edges.
            if (newValue.text != previousText) {
                onValueChange(newValue.text)
            }
        },
        modifier = modifier.then(rememberBringIntoViewOnFocusModifier()),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = credentialTextStyle(textStyle, keyboardOptions, visualTransformation),
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors,
    )
}

@Composable
fun OutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = TextStyle.Default,
    label: (@Composable (() -> Unit))? = null,
    placeholder: (@Composable (() -> Unit))? = null,
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null,
    prefix: (@Composable (() -> Unit))? = null,
    suffix: (@Composable (() -> Unit))? = null,
    supportingText: (@Composable (() -> Unit))? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
) {
    MaterialOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.then(rememberBringIntoViewOnFocusModifier()),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = credentialTextStyle(textStyle, keyboardOptions, visualTransformation),
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors,
    )
}

private fun credentialTextStyle(style: TextStyle, options: KeyboardOptions, transformation: VisualTransformation): TextStyle {
    val protocolField = transformation is androidx.compose.ui.text.input.PasswordVisualTransformation ||
        options.keyboardType in setOf(androidx.compose.ui.text.input.KeyboardType.Password,
            androidx.compose.ui.text.input.KeyboardType.NumberPassword,
            androidx.compose.ui.text.input.KeyboardType.Email, androidx.compose.ui.text.input.KeyboardType.Uri)
    return if (protocolField && style.textDirection == androidx.compose.ui.text.style.TextDirection.Unspecified)
        style.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr) else style
}
