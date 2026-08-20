package dev.hbrown.tags

import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    createHttpClient().use { httpClient ->
        val response = HttpEchoClient(httpClient).echo(
            EchoRequest(
                message = "Hello from Kotlin",
                source = "tagged-http-example",
            ),
        )

        println("HTTP service echoed: ${response.json.message}")
        println("request URL: ${response.url}")
    }
}
