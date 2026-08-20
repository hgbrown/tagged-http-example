package dev.hbrown.tags

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.jackson.*

data class EchoRequest(
    val message: String,
    val source: String,
)

data class EchoResponse(
    val json: EchoRequest,
    val url: String,
)

class HttpEchoClient(
    private val httpClient: HttpClient,
    private val baseUrl: String = "https://httpbingo.org",
) {
    suspend fun echo(request: EchoRequest): EchoResponse {
        val response = httpClient.post("$baseUrl/anything/junit-tags") {
            accept(ContentType.Application.Json)
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        check(response.status.value in 200..299) {
            "HTTP echo request failed, status=[${response.status.value}]"
        }

        return response.body()
    }
}

fun createHttpClient(
    engine: HttpClientEngine = CIO.create(),
): HttpClient = HttpClient(engine) {
    install(ContentNegotiation) {
        jackson {
            registerKotlinModule()
            disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        }
    }
}
