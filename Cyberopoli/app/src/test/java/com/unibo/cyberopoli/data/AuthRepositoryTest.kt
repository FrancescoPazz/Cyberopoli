package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.models.auth.AuthResponse
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.repositories.auth.AuthRepository
import com.unibo.cyberopoli.testing.FakeSupabase
import com.unibo.cyberopoli.testing.guestSession
import io.github.jan.supabase.auth.auth
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryTest {
    private val supabase = FakeSupabase(withAuth = true)
    private val repository = AuthRepository(supabase.client)

    @Test
    fun aTakenGuestNameIsRejectedBeforeSigningIn() =
        runTest {
            supabase.answer(HttpMethod.Post, "rpc/is_username_taken", "true")

            val result = repository.signInAnonymously("Ada").single()

            assertEquals(AuthResponse.Failure("username_taken"), result)
            assertTrue(supabase.requests(HttpMethod.Post, "/auth/v1/signup").isEmpty())
        }

    @Test
    fun aGuestWhoseProfileCannotBeSavedIsSignedOutAgain() =
        runTest {
            // The name was free at the check, then someone else took it before the profile was saved.
            supabase.answer(HttpMethod.Post, "rpc/is_username_taken", "false")
            supabase.answer(HttpMethod.Post, "/auth/v1/signup", guestSession)
            supabase.answer(
                HttpMethod.Post,
                "users",
                """{"code":"23505","message":"duplicate key value violates unique constraint \"users_username_key\""}""",
                HttpStatusCode.Conflict,
            )
            supabase.answer(HttpMethod.Post, "/auth/v1/logout", "", HttpStatusCode.NoContent)

            val result = repository.signInAnonymously("Ada").single()

            assertTrue(result is AuthResponse.Failure)
            assertEquals(1, supabase.requests(HttpMethod.Post, "/auth/v1/logout").size)
            assertNull(supabase.client.auth.currentSessionOrNull())
        }

    @Test
    fun loggingInWithGoogleAgainLeavesTheProfileAsItIs() =
        runTest {
            repository.createProfileIfMissing(User(id = "ada", name = "Ada", surname = "Lovelace", username = "ada"))

            val request = supabase.requests(HttpMethod.Post, "users").single()
            val preferences = request.headers.getAll("Prefer").toString()
            assertTrue(preferences, "resolution=ignore-duplicates" in preferences)
        }

    @Test
    fun aNetworkErrorDuringSignUpIsReportedNotThrown() =
        runTest {
            supabase.answer(HttpMethod.Post, "rpc/is_username_taken", """{"message":"upstream timeout"}""", HttpStatusCode.GatewayTimeout)

            val result = repository.signUp(null, null, "ada", "ada@test.it", "Passw0rd!").single()

            assertTrue(result is AuthResponse.Failure)
        }
}
