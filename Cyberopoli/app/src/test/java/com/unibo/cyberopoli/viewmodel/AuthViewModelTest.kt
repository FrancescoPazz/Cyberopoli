package com.unibo.cyberopoli.viewmodel

import com.unibo.cyberopoli.data.models.auth.AuthErrorContext
import com.unibo.cyberopoli.data.models.auth.AuthResponse
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.testing.FakeAuthRepository
import com.unibo.cyberopoli.testing.MainDispatcherRule
import com.unibo.cyberopoli.ui.screens.auth.viewmodel.AuthViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val repository = FakeAuthRepository()
    private val viewModel by lazy { AuthViewModel(repository) }

    @Test
    fun followsTheSessionStateOfTheRepository() {
        repository.state.value = AuthState.Authenticated
        assertEquals(AuthState.Authenticated, viewModel.authState.value)
    }

    @Test
    fun loginTrimsTheEmail() {
        viewModel.login("  me@test.it ", "pw")
        assertEquals(listOf("signIn:me@test.it"), repository.calls)
    }

    @Test
    fun successfulLoginAuthenticates() {
        viewModel.login("me@test.it", "pw")
        assertEquals(AuthState.Authenticated, viewModel.authState.value)
    }

    @Test
    fun failedLoginReportsTheLoginContext() {
        repository.response = AuthResponse.Failure("invalid_credentials")
        viewModel.login("me@test.it", "pw")
        assertEquals(AuthState.Error("invalid_credentials", AuthErrorContext.LOGIN), viewModel.authState.value)
    }

    @Test
    fun failedSignUpReportsTheSignUpContext() {
        repository.response = AuthResponse.Failure("user_already_exists")
        viewModel.signUp(" Ada ", null, " ada ", " ada@test.it ", "pw")
        assertEquals(listOf("signUp:ada:ada@test.it"), repository.calls)
        assertEquals(AuthState.Error("user_already_exists", AuthErrorContext.SIGNUP), viewModel.authState.value)
    }

    @Test
    fun anonymousLoginAuthenticatesAsGuestAndContinues() {
        var continued = 0
        viewModel.loginAnonymously(" guest ") { continued++ }
        assertEquals(listOf("anonymous:guest"), repository.calls)
        assertEquals(AuthState.AnonymousAuthenticated, viewModel.authState.value)
        assertEquals(1, continued)
    }

    @Test
    fun aTakenGuestNameKeepsTheUserOnTheSignInScreen() {
        repository.response = AuthResponse.Failure("username_taken")
        var continued = 0
        viewModel.loginAnonymously("Ada") { continued++ }
        assertEquals(AuthState.Error("username_taken", AuthErrorContext.ANONYMOUS_LOGIN), viewModel.authState.value)
        assertEquals(0, continued)
    }

    @Test
    fun validOtpChangesTheForgottenPassword() {
        viewModel.sendOTPCode("me@test.it", " 123456 ", "new-pw")
        assertEquals(listOf("otp:me@test.it:123456", "changePassword"), repository.calls)
        assertEquals(AuthState.Authenticated, viewModel.authState.value)
    }

    @Test
    fun invalidOtpDoesNotChangeThePassword() {
        repository.response = AuthResponse.Failure("otp_expired")
        viewModel.sendOTPCode("me@test.it", "000000", "new-pw")
        assertTrue("changePassword" !in repository.calls)
        assertEquals(AuthErrorContext.OTP_VERIFICATION, (viewModel.authState.value as AuthState.Error).context)
    }

    @Test
    fun logoutEndsTheSession() {
        repository.state.value = AuthState.Authenticated
        viewModel.logout()
        assertEquals(AuthState.Unauthenticated, viewModel.authState.value)
    }

    @Test
    fun anUnexpectedErrorIsShownInsteadOfCrashing() =
        runTest(main.dispatcher) {
            repository.failure = IllegalStateException("network down")
            viewModel.logout()
            assertEquals(AuthState.Error("network down"), viewModel.authState.value)
        }
}
