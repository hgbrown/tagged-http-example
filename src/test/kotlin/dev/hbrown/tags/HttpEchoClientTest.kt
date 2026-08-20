package dev.hbrown.tags

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HttpEchoClientTest {
    @Test
    fun `echo sends the expected request and maps the response`() = runBlocking {
        val expectedRequest = EchoRequest(
            message = "Hello from a fast test",
            source = "mock-engine",
        )

        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/anything/junit-tags", request.url.encodedPath)
            assertEquals(ContentType.Application.Json, request.body.contentType)

            val requestBody = request.body.toByteArray().decodeToString()
            assertTrue(requestBody.contains("Hello from a fast test"))
            assertTrue(requestBody.contains("mock-engine"))

            respond(
                content = """
                    {
                      "json": {
                        "message": "Hello from a fast test",
                        "source": "mock-engine"
                      },
                      "url": "https://httpbingo.org/anything/junit-tags"
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString(),
                ),
            )
        }

        createHttpClient(engine).use { httpClient ->
            val response = HttpEchoClient(httpClient).echo(expectedRequest)

            assertEquals(expectedRequest, response.json)
            assertEquals(
                "https://httpbingo.org/anything/junit-tags",
                response.url,
            )
        }
    }
}
