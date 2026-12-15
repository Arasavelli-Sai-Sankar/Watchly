
package com.watchly
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object TmdbClient {

    private val token: String =
        System.getenv("TMDB_READ_ACCESS_TOKEN")
            ?: error("TMDB_READ_ACCESS_TOKEN environment variable is missing")

    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }

        defaultRequest {
            header("Authorization", "Bearer $token")
            accept(ContentType.Application.Json)
        }
    }

    const val BASE_URL = "https://api.themoviedb.org/3"
}
