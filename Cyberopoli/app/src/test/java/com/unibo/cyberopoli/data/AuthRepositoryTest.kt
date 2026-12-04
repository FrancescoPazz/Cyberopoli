package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.models.auth.AuthResponse
import com.unibo.cyberopoli.data.repositories.auth.AuthRepository
import com.unibo.cyberopoli.testing.FakeSupabase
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

    private val anonymousSession =
        """
        {"access_token":"token","token_type":"bearer","expires_in":3600,"refresh_token":"refresh",
         "user":{"id":"8f2b1c4e-0000-4000-8000-000000000001","aud":"authenticated","role":"authenticated",
                 "is_anonymous":true,"app_metadata":{},"user_metadata":{"name":"Ada"},
                 "created_at":"2026-12-04T10:00:00Z","updated_at":"2026-12-04T10:00:00Z"}}
        """.trimIndent()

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
            supabase.answer(HttpMethod.Post, "/auth/v1/signup", anonymousSession)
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
    fun aNetworkErrorDuringSignUpIsReportedNotThrown() =
        runTest {
            supabase.answer(HttpMethod.Post, "rpc/is_username_taken", """{"message":"upstream timeout"}""", HttpStatusCode.GatewayTimeout)

            val result = repository.signUp(null, null, "ada", "ada@test.it", "Passw0rd!").single()

            assertTrue(result is AuthResponse.Failure)
        }
}
