package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.models.lobby.LobbyResponse
import com.unibo.cyberopoli.data.repositories.lobby.LobbyRepository
import com.unibo.cyberopoli.testing.FakeSupabase
import com.unibo.cyberopoli.testing.GUEST_ID
import com.unibo.cyberopoli.testing.guestSession
import com.unibo.cyberopoli.testing.user
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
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

private const val LOBBY_CREATED_AT = "2026-12-03T10:00:00"

class LobbyRepositoryTest {
    private val supabase = FakeSupabase()

    private fun TestScope.repository(client: SupabaseClient = supabase.client) =
        LobbyRepository(
            client,
            CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler) + CoroutineExceptionHandler { _, _ -> }),
        )

    private fun lobbyRow(status: String) = """[{"id":"ABCD","host_id":"host","status":"$status","created_at":"$LOBBY_CREATED_AT"}]"""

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
            val me = memberRow("me", LOBBY_CREATED_AT)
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
            assertTrue(filters, LOBBY_CREATED_AT in filters)
        }

    /**
     * A signed-in guest in the lobby ABCD with [members]; leaves it and returns what the server was asked.
     * With [readFails] the phone has seen the members, but it cannot read them again when it leaves.
     */
    private suspend fun TestScope.leaveLobby(
        isHost: Boolean,
        vararg members: String,
        readFails: Boolean = false,
    ): FakeSupabase {
        val signedIn = FakeSupabase(withAuth = true)
        signedIn.answer(HttpMethod.Post, "/auth/v1/signup", guestSession)
        signedIn.client.auth.signInAnonymously()
        signedIn.answer(HttpMethod.Get, "lobbies", "[]")
        signedIn.answer(HttpMethod.Get, "lobbies", lobbyRow("waiting"))
        signedIn.answer(HttpMethod.Get, "lobby_members", members.joinToString(",", "[", "]") { memberRow(it, LOBBY_CREATED_AT) })
        val repository = repository(signedIn.client)
        repository.createOrGetLobby("ABCD", user(GUEST_ID))
        if (readFails) {
            repository.fetchMembers()
            // Not a 503: the library would try again by itself.
            signedIn.answer(HttpMethod.Get, "lobby_members", "{}", HttpStatusCode.InternalServerError)
        }

        repository.leaveLobby(isHost)

        assertNull(repository.currentLobby.value)
        assertTrue(repository.currentLobbyMembers.value.isEmpty())
        return signedIn
    }

    /** The filters of the only request that deleted rows of [table]. */
    private fun FakeSupabase.deletedFrom(table: String) = requests(HttpMethod.Delete, table).single().params.toString()

    @Test
    fun aHostWhoLeavesHandsTheLobbyToAnotherMember() =
        runTest {
            val server = leaveLobby(isHost = true, GUEST_ID, "other")

            assertEquals("""{"host_id":"other"}""", server.requests(HttpMethod.Patch, "lobbies").single().body)
            assertTrue(server.requests(HttpMethod.Delete, "lobbies").isEmpty())
        }

    @Test
    fun aHostWhoLeavesLastDeletesTheLobby() =
        runTest {
            val server = leaveLobby(isHost = true, GUEST_ID)

            // The code alone is not enough: a lobby of another day can have the same one.
            val deleted = server.deletedFrom("lobbies")
            assertTrue(deleted, "id.eq.ABCD" in deleted && LOBBY_CREATED_AT in deleted)
            assertTrue(server.requests(HttpMethod.Patch, "lobbies").isEmpty())
        }

    @Test
    fun aHostWhoCannotReadTheMembersHandsTheLobbyToOneSeenBefore() =
        runTest {
            val server = leaveLobby(isHost = true, GUEST_ID, "other", readFails = true)

            assertTrue(server.requests(HttpMethod.Delete, "lobbies").isEmpty())
            assertEquals("""{"host_id":"other"}""", server.requests(HttpMethod.Patch, "lobbies").single().body)
        }

    @Test
    fun aHostWhoCannotReadTheMembersNeverDeletesTheLobby() =
        runTest {
            val server = leaveLobby(isHost = true, GUEST_ID, readFails = true)

            // Somebody may have joined since: the server deletes the lobby if nobody is left.
            assertTrue(server.requests(HttpMethod.Delete, "lobbies").isEmpty())
            assertTrue(GUEST_ID in server.deletedFrom("lobby_members"))
        }

    @Test
    fun whoLeavesTakesOnlyThemselvesOutOfTheLobbyAndTheMatch() =
        runTest {
            val server = leaveLobby(isHost = false, GUEST_ID, "other")

            assertTrue(server.requests(HttpMethod.Patch, "lobbies").isEmpty())
            assertTrue(server.requests(HttpMethod.Delete, "lobbies").isEmpty())
            for (table in listOf("lobby_members", "game_players")) {
                val deleted = server.deletedFrom(table)
                assertTrue(deleted, listOf("ABCD", LOBBY_CREATED_AT, GUEST_ID).all { it in deleted })
            }
        }
}
