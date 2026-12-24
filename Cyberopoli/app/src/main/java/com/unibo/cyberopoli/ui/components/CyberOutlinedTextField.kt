package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

@Composable
fun CyberOutlinedTextField(
    value: MutableState<String>,
    placeholder: String,
    singleLine: Boolean = false,
    imageVector: ImageVector? = null,
    onValueChange: (String) -> Unit = { value.value = it },
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isRequired: Boolean = false,
    errorMessage: String? = null,
) {
    val shape = MaterialTheme.shapes.small
    val modifier = Modifier.fillMaxWidth()
    val leadingIcon: @Composable () -> Unit = {
        imageVector?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
            )
        }
    }

    // What is wrong with the text, written under the field.
    val errorIcon: (@Composable () -> Unit)? = errorMessage?.let { { Icon(Icons.Filled.Error, contentDescription = null) } }
    val errorText: (@Composable () -> Unit)? = errorMessage?.let { { Text(it) } }

    if (isPassword) {
        // Secure fields only accept a TextFieldState: keep it in sync with the caller's MutableState.
        val state = rememberTextFieldState(value.value)
        LaunchedEffect(state) {
            snapshotFlow { state.text.toString() }.collect { if (it != value.value) onValueChange(it) }
        }
        LaunchedEffect(value.value) {
            if (state.text.toString() != value.value) state.setTextAndPlaceCursorAtEnd(value.value)
        }
        OutlinedSecureTextField(
            state = state,
            label = { FieldLabel(placeholder, isRequired) },
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            trailingIcon = errorIcon,
            supportingText = errorText,
            isError = errorMessage != null,
            shape = shape,
            modifier = modifier,
        )
    } else {
        OutlinedTextField(
            value = value.value,
            onValueChange = onValueChange,
            label = { FieldLabel(placeholder, isRequired) },
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            trailingIcon = errorIcon,
            supportingText = errorText,
            isError = errorMessage != null,
            shape = shape,
            modifier = modifier,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
        )
    }
}

@Composable
private fun FieldLabel(
    text: String,
    isRequired: Boolean,
) {
    val requiredColor = MaterialTheme.colorScheme.error
    Text(
        buildAnnotatedString {
            append(text)
            if (isRequired) withStyle(SpanStyle(color = requiredColor)) { append(" *") }
        },
    )
}
