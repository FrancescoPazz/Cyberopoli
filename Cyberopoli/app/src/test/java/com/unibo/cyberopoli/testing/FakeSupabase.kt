package com.unibo.cyberopoli.testing

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.RealtimeMessage
import io.github.jan.supabase.realtime.RealtimeProtocolVersion
import io.github.jan.supabase.realtime.websocket.RealtimeWebsocket
import io.github.jan.supabase.realtime.websocket.RealtimeWebsocketFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.headersOf
import io.ktor.websocket.Frame
import kotlinx.coroutines.awaitCancellation
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Supabase backed by canned answers; records every request it receives.
 * PostgREST requests are keyed by table (or `rpc/<function>`), auth requests by their path (`/auth/v1/...`).
 * Live lists bring their first rows only [withRealtime]; no change ever arrives after those.
 */
@OptIn(SupabaseInternal::class)
class FakeSupabase(
    withAuth: Boolean = false,
    withRealtime: Boolean = false,
) {
    data class Request(
        val method: HttpMethod,
        val table: String,
        val params: Parameters,
        val body: String,
        val headers: Headers,
    )

    // The mock engine records requests on its own threads while the test reads them.
    val requests: MutableList<Request> = CopyOnWriteArrayList()
    private val answers = mutableMapOf<Pair<HttpMethod, String>, ArrayDeque<Pair<String, HttpStatusCode>>>()

    /** Queues an answer for the next [method] request on [table]; unanswered requests get `[]` and 200. */
    fun answer(
        method: HttpMethod,
        table: String,
        json: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) {
        answers.getOrPut(method to table) { ArrayDeque() }.addLast(json to status)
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
                    val body = request.body.toByteArray().decodeToString()
                    requests += Request(request.method, table, request.url.parameters, body, request.headers)
                    val (json, status) = answers[request.method to table]?.removeFirstOrNull() ?: ("[]" to HttpStatusCode.OK)
                    respond(json, status, headersOf(HttpHeaders.ContentType, "application/json"))
                }
            install(Postgrest)
            // Needed to build the realtime flows; their connection fails harmlessly without a server.
            install(Realtime) {
                if (withRealtime) websocketFactory = SilentWebsocketFactory
            }
            if (withAuth) {
                // In memory, without Android storage or lifecycle callbacks, so it runs on the JVM.
                install(Auth) {
                    sessionManager = MemorySessionManager()
                    codeVerifierCache = MemoryCodeVerifierCache()
                    enableLifecycleCallbacks = false
                    autoLoadFromStorage = false
                    alwaysAutoRefresh = false
                }
            }
        }
}

/** Connects at once and never receives anything. */
@OptIn(SupabaseInternal::class)
private object SilentWebsocketFactory : RealtimeWebsocketFactory {
    override suspend fun create(url: String) =
        object : RealtimeWebsocket {
            override val hasIncomingMessages = true

            override fun makeRef() = "1"

            override suspend fun receive(): Frame = awaitCancellation()

            override suspend fun send(
                message: RealtimeMessage,
                vsn: RealtimeProtocolVersion,
            ) = Unit

            override suspend fun send(data: ByteArray) = Unit

            override suspend fun blockUntilDisconnect(): Unit = awaitCancellation()

            override fun disconnect() = Unit
        }
}
