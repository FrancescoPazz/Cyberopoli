package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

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
) {
    val shape = RoundedCornerShape(20.dp)
    val modifier = Modifier.fillMaxWidth().clip(shape)
    val label: @Composable () -> Unit = {
        Text(
            buildAnnotatedString {
                append(placeholder)
                if (isRequired) {
                    append(" ")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append("*")
                    }
                }
            },
        )
    }
    val leadingIcon: @Composable () -> Unit = {
        imageVector?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
            )
        }
    }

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
            label = { label() },
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            shape = shape,
            modifier = modifier,
        )
    } else {
        OutlinedTextField(
            value = value.value,
            onValueChange = onValueChange,
            label = label,
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            shape = shape,
            modifier = modifier,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
        )
    }
}
