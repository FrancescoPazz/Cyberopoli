package com.unibo.cyberopoli.ui.screens.auth.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.CyberOutlinedTextField

@Composable
fun ResetPasswordForm(
    email: MutableState<String>,
    otp: MutableState<String>,
    newPassword: MutableState<String>,
    confirmPassword: MutableState<String>,
    isLoading: Boolean,
    onSendResetEmail: () -> Unit,
    sendOtp: () -> Unit,
    onBack: () -> Unit,
) {
    val passwordsMatch = newPassword.value == confirmPassword.value
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.reset_password_title), style = MaterialTheme.typography.titleMedium)
        CyberOutlinedTextField(email, stringResource(R.string.email), imageVector = Icons.Default.Email, singleLine = true)
        CyberOutlinedButton(
            onClick = onSendResetEmail,
            modifier = Modifier.fillMaxWidth(),
            enabled = email.value.isNotBlank() && !isLoading,
        ) {
            Text(stringResource(R.string.send_reset_email))
        }
        CyberOutlinedTextField(
            value = otp,
            placeholder = stringResource(R.string.enter_otp),
            imageVector = Icons.Default.LockReset,
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
        )
        CyberOutlinedTextField(newPassword, stringResource(R.string.new_password), imageVector = Icons.Default.Lock, isPassword = true)
        CyberOutlinedTextField(
            value = confirmPassword,
            placeholder = stringResource(R.string.password_confirm),
            imageVector = Icons.Default.Lock,
            isPassword = true,
            errorMessage = if (confirmPassword.value.isEmpty() || passwordsMatch) null else stringResource(R.string.password_not_match),
        )
        Button(
            onClick = sendOtp,
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 48.dp),
            enabled = otp.value.isNotBlank() && newPassword.value.isNotBlank() && passwordsMatch && !isLoading,
        ) {
            Text(stringResource(R.string.reset_password_title))
        }
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.back_to_login)) }
    }
}
