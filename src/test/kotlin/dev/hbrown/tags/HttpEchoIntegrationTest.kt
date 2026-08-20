package dev.hbrown.tags

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("integration")
class HttpEchoIntegrationTest {
    @Test
    fun `httpbingo accepts and echoes a real JSON request`() = runBlocking {
        val request = EchoRequest(
            message = "Hello from a live integration test",
            source = "junit-tag",
        )

        createHttpClient().use { httpClient ->
            val response = HttpEchoClient(httpClient).echo(request)

            assertEquals(request, response.json)
            assertTrue(response.url.endsWith("/anything/junit-tags"))
        }
    }
}
