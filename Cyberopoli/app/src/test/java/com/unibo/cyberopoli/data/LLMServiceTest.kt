package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.services.LLMService
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LLMServiceTest {
    private fun service(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        onRequest: (String, String) -> Unit = { _, _ -> },
    ) = LLMService(
        baseUrl = "http://llm.test",
        engine =
            MockEngine { request ->
                onRequest(request.url.toString(), request.body.toByteArray().decodeToString())
                respond(body, status)
            },
    )

    @Test
    fun joinsStreamedFragmentsAndKeepsOnlyTheJsonArray() =
        runTest {
            val ndjson =
                """
                {"response":"Here you go: [{\"titleRes\":\"Doom","done":false}

                not json at all
                {"response":"scrolling\",\"points\":3}] enjoy","done":true}
                """.trimIndent()

            val result = service(ndjson).generate(model = "m", prompt = "p")

            assertEquals("""[{"titleRes":"Doomscrolling","points":3}]""", result)
        }

    @Test
    fun postsModelAndPromptToTheGenerateEndpoint() =
        runTest {
            var url = ""
            var body = ""
            service("""{"response":"[]"}""") { u, b ->
                url = u
                body = b
            }.generate(model = "llama3", prompt = "hello")

            assertEquals("http://llm.test/api/generate", url)
            assertTrue(body.contains("\"model\":\"llama3\"") && body.contains("\"prompt\":\"hello\""))
        }

    @Test
    fun failsOnHttpErrors() =
        runTest {
            val error = runCatching { service("boom", HttpStatusCode.InternalServerError).generate("m", "p") }.exceptionOrNull()
            assertTrue(error is IllegalStateException && error.message!!.contains("500"))
        }
}
