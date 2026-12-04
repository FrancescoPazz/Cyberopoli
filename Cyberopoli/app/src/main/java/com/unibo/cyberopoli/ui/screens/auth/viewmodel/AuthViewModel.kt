package com.unibo.cyberopoli.ui.screens.auth.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unibo.cyberopoli.data.models.auth.AuthErrorContext
import com.unibo.cyberopoli.data.models.auth.AuthResponse
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.data.repositories.auth.IAuthRepository
import com.unibo.cyberopoli.util.logErrors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: IAuthRepository,
) : ViewModel() {
    // A failure (e.g. no network) shows as an error instead of leaving the form loading or closing the app.
    private val errors = logErrors("AuthViewModel") { _authState.value = AuthState.Error(it.message ?: "Unexpected error") }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState

    init {
        viewModelScope.launch(errors) {
            authRepository.authState().collect { state ->
                _authState.value = state
            }
        }
    }

    fun login(
        email: String,
        password: String,
    ) {
        viewModelScope.launch(errors) {
            _authState.value = AuthState.Loading
            authRepository
                .signIn(
                    email.trim(),
                    password,
                ).collect { resp ->
                    when (resp) {
                        is AuthResponse.Success -> {
                            _authState.value = AuthState.Authenticated
                        }

                        is AuthResponse.Failure -> {
                            _authState.value = AuthState.Error(resp.message, AuthErrorContext.LOGIN)
                        }
                    }
                }
        }
    }

    fun signUp(
        name: String?,
        surname: String?,
        username: String,
        email: String,
        password: String,
    ) {
        viewModelScope.launch(errors) {
            _authState.value = AuthState.Loading
            authRepository
                .signUp(
                    name?.trim(),
                    surname?.trim(),
                    username.trim(),
                    email.trim(),
                    password,
                ).collect { resp ->
                    when (resp) {
                        is AuthResponse.Success -> {
                            _authState.value = AuthState.RegistrationSuccess
                        }

                        is AuthResponse.Failure -> {
                            _authState.value = AuthState.Error(resp.message, AuthErrorContext.SIGNUP)
                        }
                    }
                }
        }
    }

    fun loginGoogle(context: Context) {
        viewModelScope.launch(errors) {
            _authState.value = AuthState.Loading
            authRepository.signInWithGoogle(context).collect { resp ->
                when (resp) {
                    is AuthResponse.Success -> {
                        _authState.value = AuthState.Authenticated
                    }

                    is AuthResponse.Failure -> {
                        _authState.value =
                            AuthState.Error(resp.message, AuthErrorContext.GOOGLE_AUTH)
                    }
                }
            }
        }
    }

    /** [onSuccess] runs only once the guest exists, so the UI can move on to scanning. */
    fun loginAnonymously(
        name: String,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch(errors) {
            _authState.value = AuthState.Loading
            authRepository
                .signInAnonymously(
                    name.trim(),
                ).collect { resp ->
                    when (resp) {
                        is AuthResponse.Success -> {
                            _authState.value = AuthState.AnonymousAuthenticated
                            onSuccess()
                        }

                        is AuthResponse.Failure -> {
                            _authState.value =
                                AuthState.Error(resp.message, AuthErrorContext.ANONYMOUS_LOGIN)
                        }
                    }
                }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch(errors) {
            val resp =
                authRepository
                    .resetPassword(
                        email.trim(),
                    ).single()
            if (resp is AuthResponse.Success) {
                _authState.value = AuthState.Unauthenticated
            } else if (resp is AuthResponse.Failure) {
                _authState.value = AuthState.Error(resp.message, AuthErrorContext.PASSWORD_RESET)
            }
        }
    }

    private val emailForgotPassword = MutableStateFlow("")

    fun sendOTPCode(
        email: String,
        otp: String,
        newPassword: String,
    ) {
        viewModelScope.launch(errors) {
            val ok =
                authRepository
                    .sendOtp(
                        email.trim(),
                        otp.trim(),
                    ).single()
            if (ok is AuthResponse.Success) {
                emailForgotPassword.value = email
                _authState.value = AuthState.Authenticated
                changeForgottenPassword(newPassword)
            } else if (ok is AuthResponse.Failure) {
                _authState.value =
                    AuthState.Error(
                        "Impossible to send OTP code",
                        AuthErrorContext.OTP_VERIFICATION,
                    )
            }
        }
    }

    private fun changeForgottenPassword(newPassword: String) {
        viewModelScope.launch(errors) {
            val ok = authRepository.changeForgottenPassword(newPassword).single()
            if (ok is AuthResponse.Success) {
                _authState.value = AuthState.Authenticated
            } else if (ok is AuthResponse.Failure) {
                _authState.value =
                    AuthState.Error(
                        "Impossible to change password",
                        AuthErrorContext.PASSWORD_RESET,
                    )
            }
        }
    }

    fun logout() {
        viewModelScope.launch(errors) {
            val resp = authRepository.signOut().single()
            if (resp is AuthResponse.Success) {
                _authState.value = AuthState.Unauthenticated
            } else if (resp is AuthResponse.Failure) {
                _authState.value = AuthState.Error(resp.message)
            }
        }
    }
}
