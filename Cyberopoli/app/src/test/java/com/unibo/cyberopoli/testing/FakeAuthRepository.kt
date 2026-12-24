package com.unibo.cyberopoli.testing

import android.content.Context
import com.unibo.cyberopoli.data.models.auth.AuthResponse
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.repositories.auth.IAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeAuthRepository : IAuthRepository {
    val state = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    var response: AuthResponse = AuthResponse.Success
    val calls = mutableListOf<String>()

    /** When set, every call throws it, like a repository that lets an error escape. */
    var failure: Exception? = null

    private fun answer(call: String) =
        flow {
            failure?.let { throw it }
            emit(response)
        }.also { calls += call }

    override fun authState() = state

    override fun signIn(
        email: String,
        password: String,
    ) = answer("signIn:$email")

    override fun signUp(
        name: String?,
        surname: String?,
        username: String,
        email: String,
        password: String,
    ) = answer("signUp:$username:$email")

    override fun signInAnonymously(username: String) = answer("anonymous:$username")

    override fun signInWithGoogle(context: Context) = answer("google")

    override fun signOut() = answer("signOut")

    override fun resetPassword(email: String) = answer("reset:$email")

    override fun sendOtp(
        email: String,
        otp: String,
    ) = answer("otp:$email:$otp")

    override fun changeForgottenPassword(newPassword: String) = answer("changePassword")

    override suspend fun currentUser(): User? = null
}
