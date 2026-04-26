package org.example.project.network

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun createSupabaseHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys  = true
            coerceInputValues  = true
            isLenient          = true
        })
    }
    install(Logging) {
        level  = LogLevel.BODY
        logger = Logger.DEFAULT
    }
}
