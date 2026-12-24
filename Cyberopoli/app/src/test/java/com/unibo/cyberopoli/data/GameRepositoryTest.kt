package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.repositories.game.GameRepository
import com.unibo.cyberopoli.data.services.LLMService
import com.unibo.cyberopoli.testing.FakeSupabase
import com.unibo.cyberopoli.testing.FakeUsageStatsHelper
import com.unibo.cyberopoli.testing.GUEST_ID
import com.unibo.cyberopoli.testing.guestSession
import com.unibo.cyberopoli.testing.lobby
import com.unibo.cyberopoli.testing.member
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRepositoryTest {
    private val supabase = FakeSupabase()
    private val usage = FakeUsageStatsHelper()
    private var llmCalls = 0
    private var llmAnswer = """{"response":"[]"}"""

    private fun llm(address: String = "http://llm.test") =
        LLMService(
            baseUrl = address,
            engine =
                MockEngine {
                    llmCalls++
                    respond(llmAnswer)
                },
        )

    // Realtime subscriptions cannot connect in tests: let them fail quietly in their own scope.
    private fun TestScope.repository(
        llm: LLMService = llm(),
        client: SupabaseClient = supabase.client,
    ) = GameRepository(
        client,
        llm,
        usage,
        CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler) + CoroutineExceptionHandler { _, _ -> }),
    )

    private val gameRow = """[{"lobby_id":"lobby-1","lobby_created_at":"2026-12-03T10:00:00","id":"g1","turn":"me"}]"""

    @Test
    fun withoutUsagePermissionNoEventsAreGenerated() =
        runTest {
            usage.permission = false
            assertTrue(repository().generateDigitalWellBeingStatements().isEmpty())
            assertEquals(0, llmCalls)
        }

    @Test
    fun withoutAnLlmAddressTheUsageDataStaysOnThePhone() =
        runTest {
            assertTrue(repository(llm(address = "")).generateDigitalWellBeingStatements().isEmpty())
            assertEquals(0, llmCalls)
        }

    @Test
    fun generatedEventsBecomeHackerStatements() =
        runTest {
            llmAnswer =
                """{"response":"```json\n[{\"titleRes\":\"Doomscrolling\",\"contentRes\":\"12 ore di TikTok\",\"points\":4}]\n```"}"""

            val statements = repository().generateDigitalWellBeingStatements()

            assertEquals(1, statements.size)
            assertEquals("Doomscrolling", statements[0].titleString)
            assertEquals("12 ore di TikTok", statements[0].contentString)
            assertEquals(4, statements[0].points)
        }

    @Test
    fun aBrokenLlmAnswerGivesNoEvents() =
        runTest {
            llmAnswer = """{"response":"sorry, I cannot help with that"}"""
            assertTrue(repository().generateDigitalWellBeingStatements().isEmpty())
        }

    @Test
    fun aHistoryThatCannotBeLoadedIsNotAnEmptyOne() =
        runTest {
            // Nobody is signed in: an empty list would tell the player they have never played.
            val signedOut = FakeSupabase(withAuth = true).client

            val result = runCatching { repository(client = signedOut).getGamesHistory() }

            assertEquals("No user found", result.exceptionOrNull()?.message)
        }

    private fun playerRow(
        winner: Boolean,
        user: String = "",
    ) = """{"lobby_id":"lobby-1","lobby_created_at":"2026-12-03T10:00:00","game_id":"g1","user_id":"$GUEST_ID",
        "score":77,"cell_position":8,"round":5,"winner":$winner$user}"""

    private fun userRow(
        score: Int,
        games: Int,
        wins: Int,
    ) = """{"id":"$GUEST_ID","username":"ada","total_score":$score,"total_games":$games,"total_wins":$wins}"""

    /** The totals that [GameRepository.saveUserProgress] writes for the guest at the end of a match. */
    private suspend fun FakeSupabase.savedTotals(repository: GameRepository): List<Int> {
        answer(HttpMethod.Post, "/auth/v1/signup", guestSession)
        client.auth.signInAnonymously()
        repository.createOrGetGame(lobby(), listOf(member(GUEST_ID)))
        repository.joinGame()

        repository.saveUserProgress()

        val saved = Json.decodeFromString<User>(requests(HttpMethod.Patch, "users").single().body)
        return listOf(saved.totalScore, saved.totalGames, saved.totalWins)
    }

    @Test
    fun aWinCountsAlsoOnThePhoneThatEndedTheMatch() =
        runTest {
            // That phone has already cleared the players: only the outcome written on its own row is left.
            val signedIn = FakeSupabase(withAuth = true)
            signedIn.answer(HttpMethod.Get, "games", gameRow)
            signedIn.answer(HttpMethod.Get, "game_players", "[${playerRow(winner = true)}]")
            signedIn.answer(HttpMethod.Get, "users", "[${userRow(score = 100, games = 2, wins = 1)}]")

            assertEquals(listOf(177, 3, 2), signedIn.savedTotals(repository(client = signedIn.client)))
        }

    @Test
    fun theTotalsAddUpFromWhatIsSavedNotFromTheCopyOfTheMatch() =
        runTest {
            // The copy that comes with the player is older than the match saved in the meantime.
            val old = ",\"users\":${userRow(score = 0, games = 0, wins = 0)}"
            val signedIn = FakeSupabase(withAuth = true)
            signedIn.answer(HttpMethod.Get, "games", gameRow)
            signedIn.answer(HttpMethod.Post, "game_players", "[${playerRow(winner = false, user = old)}]")
            signedIn.answer(HttpMethod.Get, "users", "[${userRow(score = 100, games = 2, wins = 1)}]")

            assertEquals(listOf(177, 3, 1), signedIn.savedTotals(repository(client = signedIn.client)))
        }

    @Test
    fun startingAGameCreatesItAndMarksTheLobbyInProgress() =
        runTest {
            supabase.answer(HttpMethod.Get, "games", "[]")
            supabase.answer(HttpMethod.Post, "games", gameRow)
            val repository = repository()

            repository.createOrGetGame(lobby(), listOf(member("me"), member("other")))

            assertEquals("g1", repository.currentGame.value?.id)
            assertEquals(1, supabase.requests(HttpMethod.Post, "games").size)
            assertTrue(
                supabase
                    .requests(HttpMethod.Post, "games")
                    .single()
                    .body
                    .contains("\"turn\":\"me\""),
            )
            assertTrue(
                supabase
                    .requests(HttpMethod.Patch, "lobbies")
                    .single()
                    .body
                    .contains("in_progress"),
            )
        }

    @Test
    fun joiningAStartedGameReusesIt() =
        runTest {
            supabase.answer(HttpMethod.Get, "games", gameRow)
            val repository = repository()

            repository.createOrGetGame(lobby(), listOf(member("other"), member("me")))

            assertEquals("me", repository.currentGame.value?.turn)
            assertTrue(supabase.requests(HttpMethod.Post, "games").isEmpty())
            assertTrue(supabase.requests(HttpMethod.Patch, "lobbies").isEmpty())
        }

    @Test
    fun passingTheTurnUpdatesTheGame() =
        runTest {
            supabase.answer(HttpMethod.Get, "games", gameRow)
            val repository = repository()
            repository.createOrGetGame(lobby(), listOf(member("me"), member("other")))

            repository.setNextTurn("other")

            val update = supabase.requests(HttpMethod.Patch, "games").single()
            assertTrue(update.body.contains("\"turn\":\"other\""))
            // Filters inside and { } travel as a single PostgREST "and=(...)" parameter.
            assertTrue(update.params["and"]!!.contains("id.eq.g1"))
            assertEquals("other", repository.currentGame.value?.turn)
        }
}
