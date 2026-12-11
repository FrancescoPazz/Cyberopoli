package com.unibo.cyberopoli.ui.screens.auth.view.composables

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.ui.components.CyberOutlinedTextField

@Composable
fun LoginCard(
    authState: State<AuthState?>,
    login: (email: String, password: String) -> Unit,
    googleLogin: (context: Context) -> Unit,
    sendResetEmail: (email: String) -> Unit,
    sendOtp: (email: String, otp: String, newPassword: String) -> Unit,
) {
    val context = LocalContext.current
    val email = rememberSaveable { mutableStateOf("") }
    val password = rememberSaveable { mutableStateOf("") }
    var isResetMode by rememberSaveable { mutableStateOf(false) }
    val otp = rememberSaveable { mutableStateOf("") }
    val newPassword = rememberSaveable { mutableStateOf("") }
    val confirmPassword = rememberSaveable { mutableStateOf("") }

    if (isResetMode) {
        ResetPasswordForm(
            email = email,
            otp = otp,
            newPassword = newPassword,
            confirmPassword = confirmPassword,
            isLoading = authState.value == AuthState.Loading,
            onSendResetEmail = { sendResetEmail(email.value.trim()) },
            sendOtp = { sendOtp(email.value.trim(), otp.value.trim(), newPassword.value.trim()) },
            onBack = { isResetMode = false },
        )
        return
    }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CyberOutlinedTextField(email, stringResource(R.string.email), imageVector = Icons.Default.Email, singleLine = true)
        CyberOutlinedTextField(password, stringResource(R.string.password), imageVector = Icons.Default.Lock, isPassword = true)
        Button(
            onClick = { login(email.value.trim(), password.value) },
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 48.dp),
            enabled = authState.value != AuthState.Loading,
        ) {
            Text(stringResource(R.string.login))
        }
        TextButton(onClick = { isResetMode = true }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.forgot_password))
        }
        GoogleSignInButton(onClick = { googleLogin(context) })
    }
}
