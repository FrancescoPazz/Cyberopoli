package com.unibo.cyberopoli.testing

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.Parameters
import io.ktor.http.headersOf

/** Supabase backed by canned PostgREST answers; records every request it receives. */
class FakeSupabase {
    data class Request(
        val method: HttpMethod,
        val table: String,
        val params: Parameters,
        val body: String,
    )

    val requests = mutableListOf<Request>()
    private val answers = mutableMapOf<Pair<HttpMethod, String>, ArrayDeque<String>>()

    /** Queues a JSON answer for the next [method] request on [table]; unanswered requests get `[]`. */
    fun answer(
        method: HttpMethod,
        table: String,
        json: String,
    ) {
        answers.getOrPut(method to table) { ArrayDeque() }.addLast(json)
    }

    fun requests(
        method: HttpMethod,
        table: String,
    ) = requests.filter { it.method == method && it.table == table }

    val client: SupabaseClient =
        createSupabaseClient("https://test.supabase.co", "anon-key") {
            httpEngine =
                MockEngine { request ->
                    val table = request.url.encodedPath.removePrefix("/rest/v1/")
                    requests += Request(request.method, table, request.url.parameters, request.body.toByteArray().decodeToString())
                    val json = answers[request.method to table]?.removeFirstOrNull() ?: "[]"
                    respond(json, headers = headersOf(HttpHeaders.ContentType, "application/json"))
                }
            install(Postgrest)
            // Needed to build the realtime flows; their connection fails harmlessly without a server.
            install(Realtime)
        }
}
