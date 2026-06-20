package com.example.iposhare_v1.data.network

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.statement.request
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val CONNECT_TIMEOUT_MILLIS = 15_000L
private const val REQUEST_TIMEOUT_MILLIS = 30_000L
private const val SOCKET_TIMEOUT_MILLIS = 30_000L
private const val NETWORK_LOG_TAG = "Network"

private val MetadataLogging = createClientPlugin("MetadataLogging") {
    onRequest { request, _ ->
        Logger.i(tag = NETWORK_LOG_TAG) {
            "HTTP request method=${request.method.value} host=${request.url.host}"
        }
    }

    onResponse { response ->
        Logger.i(tag = NETWORK_LOG_TAG) {
            "HTTP response method=${response.request.method.value} " +
                "host=${response.request.url.host} status=${response.status.value}"
        }
    }
}

internal fun createHttpClient(): HttpClient = HttpClient(OkHttp) {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
            },
        )
    }
    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        socketTimeoutMillis = SOCKET_TIMEOUT_MILLIS
    }
    install(MetadataLogging)
}
