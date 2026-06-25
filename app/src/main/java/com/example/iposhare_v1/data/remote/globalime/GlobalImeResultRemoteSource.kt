package com.example.iposhare_v1.data.remote.globalime

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val GLOBAL_IME_RESULT_URL =
    "https://globalimecapital.com/api/v1/public/share-allotment-check"

internal class GlobalImeResultRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun check(
        companyId: Long,
        boid: String,
    ): GlobalImeResultFetchResult = try {
        val response = httpClient.post(GLOBAL_IME_RESULT_URL) {
            globalImePublicHeaders()
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(GlobalImeResultRequest(companyId = companyId, boid = boid))
        }
        response.toGlobalImeResult()
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        GlobalImeResultFetchResult.Failure(GlobalImeRemoteError.Timeout)
    } catch (error: ResponseException) {
        error.response.toGlobalImeResult()
    } catch (error: SerializationException) {
        GlobalImeResultFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
    } catch (error: IOException) {
        GlobalImeResultFetchResult.Failure(GlobalImeRemoteError.Network)
    } catch (error: Exception) {
        GlobalImeResultFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
    }
}

internal sealed interface GlobalImeResultFetchResult {
    data class Success(
        val allotments: List<GlobalImeAllotmentDto>,
    ) : GlobalImeResultFetchResult

    data object NotAllotted : GlobalImeResultFetchResult
    data class Failure(val error: GlobalImeRemoteError) : GlobalImeResultFetchResult
}

private val globalImeJson = Json {
    ignoreUnknownKeys = true
}

private suspend fun HttpResponse.toGlobalImeResult(): GlobalImeResultFetchResult {
    val statusCode = status.value
    val body = runCatching {
        globalImeJson.decodeFromString<GlobalImeResultResponse>(bodyAsText())
    }.getOrNull()

    if (body?.status == "error" && body.message.isGlobalImeNotAllottedMessage()) {
        return GlobalImeResultFetchResult.NotAllotted
    }
    if (statusCode !in 200..299) {
        return GlobalImeResultFetchResult.Failure(GlobalImeRemoteError.Http(statusCode))
    }

    val rows = body?.data
    return when {
        body?.status == "success" && rows != null ->
            GlobalImeResultFetchResult.Success(rows)
        body?.status == "error" ->
            GlobalImeResultFetchResult.NotAllotted
        else ->
            GlobalImeResultFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
    }
}

private fun String?.isGlobalImeNotAllottedMessage(): Boolean {
    val normalized = orEmpty().lowercase()
    return "boid did not match" in normalized ||
        "no ipo/fpo allotment found" in normalized ||
        "no ipo fpo allotment found" in normalized ||
        "no allotment found" in normalized
}
