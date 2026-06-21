package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

private const val AUTH_URL = "https://webbackend.cdsc.com.np/api/meroShare/auth/"
private const val OWN_DETAIL_URL = "https://webbackend.cdsc.com.np/api/meroShare/ownDetail/"

internal class MeroShareVerificationRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun verify(
        clientId: Int,
        username: String,
        password: String,
    ): MeroShareVerificationResult {
        return try {
            val authResponse = httpClient.post(AUTH_URL) {
                contentType(ContentType.Application.Json)
                setBody(MeroShareAuthRequest(clientId, username, password))
            }
            if (authResponse.status.value !in 200..299) {
                return MeroShareVerificationResult.InvalidCredentials
            }

            val authBody = authResponse.body<JsonObject>()
            if (!authBody.indicatesSuccess()) {
                return MeroShareVerificationResult.InvalidCredentials
            }
            if (authBody.hasAccountBlocker()) {
                return MeroShareVerificationResult.AccountBlocked
            }
            val authorization = authResponse.headers[HttpHeaders.Authorization]
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: return MeroShareVerificationResult.InvalidCredentials

            val profileResponse = httpClient.get(OWN_DETAIL_URL) {
                header(HttpHeaders.Authorization, authorization)
            }
            if (profileResponse.status.value !in 200..299) {
                return MeroShareVerificationResult.InvalidCredentials
            }
            val normalizedName = profileResponse.body<MeroShareOwnDetailDto>()
                .name
                ?.trim()
                ?.replace(Regex("\\s+"), " ")
                .orEmpty()
            if (normalizedName.isEmpty()) {
                MeroShareVerificationResult.MissingProfileName
            } else {
                MeroShareVerificationResult.Verified(normalizedName)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpRequestTimeoutException) {
            MeroShareVerificationResult.NetworkFailure
        } catch (error: IOException) {
            MeroShareVerificationResult.NetworkFailure
        } catch (error: SerializationException) {
            MeroShareVerificationResult.InvalidResponse
        } catch (error: Exception) {
            MeroShareVerificationResult.InvalidResponse
        }
    }
}

private fun JsonObject.indicatesSuccess(): Boolean {
    val success = (this["success"] as? JsonPrimitive)?.booleanOrNull
    val statusPrimitive = this["status"] as? JsonPrimitive
    val statusCode = statusPrimitive?.intOrNull
    val statusText = statusPrimitive?.content?.trim()?.lowercase()
    val statusSucceeded =
        (statusCode != null && statusCode in 200..299) ||
            statusText == "success" ||
            statusText == "ok"
    return success != false && (success == true || statusSucceeded)
}

private fun JsonObject.hasAccountBlocker(): Boolean {
    return entries.any { (key, value) ->
        val normalizedKey = key.lowercase().filter(Char::isLetterOrDigit)
        val describesProtectedAccountState =
            "account" in normalizedKey ||
                "password" in normalizedKey ||
                "demat" in normalizedKey ||
                "meroshare" in normalizedKey ||
                "transactionpin" in normalizedKey
        val describesBlocker =
            "expired" in normalizedKey ||
                "changerequired" in normalizedKey ||
                "resetrequired" in normalizedKey
        describesProtectedAccountState && describesBlocker && value.isTrue()
    }
}

private fun JsonElement.isTrue(): Boolean =
    (this as? JsonPrimitive)?.booleanOrNull == true

internal sealed interface MeroShareVerificationResult {
    data class Verified(val name: String) : MeroShareVerificationResult
    data object InvalidCredentials : MeroShareVerificationResult
    data object AccountBlocked : MeroShareVerificationResult
    data object MissingProfileName : MeroShareVerificationResult
    data object NetworkFailure : MeroShareVerificationResult
    data object InvalidResponse : MeroShareVerificationResult
}
