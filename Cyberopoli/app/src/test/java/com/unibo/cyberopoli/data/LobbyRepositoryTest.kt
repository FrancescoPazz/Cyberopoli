package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.models.lobby.LobbyResponse
import com.unibo.cyberopoli.data.repositories.lobby.LobbyRepository
import com.unibo.cyberopoli.testing.FakeSupabase
import com.unibo.cyberopoli.testing.user
import io.github.jan.supabase.SupabaseClient
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LobbyRepositoryTest {
    private val supabase = FakeSupabase()

    private fun TestScope.repository(client: SupabaseClient = supabase.client) =
        LobbyRepository(
            client,
            CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler) + CoroutineExceptionHandler { _, _ -> }),
        )

    private fun lobbyRow(status: String) = """[{"id":"ABCD","host_id":"host","status":"$status","created_at":"2026-12-03T10:00:00"}]"""

    private fun memberRow(
        userId: String,
        lobbyCreatedAt: String,
    ) = """{"lobby_id":"ABCD","lobby_created_at":"$lobbyCreatedAt","user_id":"$userId",
        "users":{"id":"$userId","username":"$userId"}}"""

    @Test
    fun aLobbyAlreadyInProgressCannotBeJoined() =
        runTest {
            supabase.answer(HttpMethod.Get, "lobbies", lobbyRow("in_progress"))
            val repository = repository()

            assertEquals(LobbyResponse.AlreadyStarted, repository.createOrGetLobby("ABCD", user("me")))
            assertNull(repository.currentLobby.value)
        }

    @Test
    fun aWaitingLobbyIsReused() =
        runTest {
            supabase.answer(HttpMethod.Get, "lobbies", "[]")
            supabase.answer(HttpMethod.Get, "lobbies", lobbyRow("waiting"))
            val repository = repository()

            assertEquals(LobbyResponse.Success, repository.createOrGetLobby("ABCD", user("me")))
            assertEquals("host", repository.currentLobby.value?.hostId)
            assertTrue(supabase.requests(HttpMethod.Post, "lobbies").isEmpty())
        }

    @Test
    fun aNewCodeCreatesALobbyHostedByTheUser() =
        runTest {
            supabase.answer(HttpMethod.Get, "lobbies", "[]")
            supabase.answer(HttpMethod.Get, "lobbies", "[]")
            supabase.answer(
                HttpMethod.Post,
                "lobbies",
                """[{"id":"ABCD","host_id":"me","status":"waiting","created_at":"2026-12-03T10:00:00"}]""",
            )
            val repository = repository()

            assertEquals(LobbyResponse.Success, repository.createOrGetLobby("ABCD", user("me")))
            val insert = supabase.requests(HttpMethod.Post, "lobbies").single().body
            assertTrue(insert.contains("\"host_id\":\"me\"") && insert.contains("\"status\":\"waiting\""))
            assertEquals("me", repository.currentLobby.value?.hostId)
        }

    @Test
    fun aCodeUsedBeforeShowsOnlyTheMembersOfTheNewLobby() =
        runTest {
            val supabase = FakeSupabase(withRealtime = true)
            val me = memberRow("me", "2026-12-03T10:00:00")
            supabase.answer(HttpMethod.Get, "lobbies", "[]")
            supabase.answer(HttpMethod.Get, "lobbies", lobbyRow("waiting"))
            // The live list only knows the code: it also brings who played with it another day.
            supabase.answer(HttpMethod.Get, "lobby_members", "[${memberRow("old", "2026-11-01T10:00:00")},$me]")
            supabase.answer(HttpMethod.Get, "lobby_members", "[$me]")
            val repository = repository(supabase.client)

            repository.createOrGetLobby("ABCD", user("me"))

            val members = repository.currentLobbyMembers.first { it.isNotEmpty() }
            assertEquals(listOf("me"), members.map { it.userId })
            val lastRequest = supabase.requests(HttpMethod.Get, "lobby_members").last()
            val filters = lastRequest.params.toString()
            assertTrue(filters, "2026-12-03T10:00:00" in filters)
        }
}
