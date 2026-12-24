package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.repositories.ranking.RankingRepository
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Shows how to test a Supabase repository against canned PostgREST responses. */
class RankingRepositoryTest {
    @Test
    fun loadsUsersOrderedByTotalScore() =
        runTest {
            var requested: Url? = null
            val supabase =
                createSupabaseClient("https://test.supabase.co", "anon-key") {
                    httpEngine =
                        MockEngine { request ->
                            requested = request.url
                            respond(
                                """[{"id":"u1","username":"ada","total_score":90},{"id":"u2","username":"bob","total_score":40}]""",
                                headers = headersOf(HttpHeaders.ContentType, "application/json"),
                            )
                        }
                    install(Postgrest)
                }

            val ranking = RankingRepository(supabase).loadRanking()

            assertEquals(listOf("ada", "bob"), ranking?.map { it.username })
            assertEquals("/rest/v1/users", requested!!.encodedPath)
            assertTrue(requested!!.parameters["order"]!!.startsWith("total_score.desc"))
        }
}
