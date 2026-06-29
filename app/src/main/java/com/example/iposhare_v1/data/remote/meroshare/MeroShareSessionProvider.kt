package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestBuilder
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

private const val AUTH_URL = "https://webbackend.cdsc.com.np/api/meroShare/auth/"
private const val OWN_DETAIL_URL = "https://webbackend.cdsc.com.np/api/meroShare/ownDetail/"

internal class MeroShareSessionProvider(
    private val httpClient: HttpClient,
) {
    suspend fun <T> withSession(
        clientId: Int,
        username: String,
        password: String,
        block: suspend (MeroShareSession) -> T,
    ): MeroShareSessionResult<T> {
        val authentication = authenticate(clientId, username, password)
        return when (authentication) {
            is Authentication.Ready ->
                MeroShareSessionResult.Success(block(authentication.session))
            Authentication.InvalidCredentials -> MeroShareSessionResult.InvalidCredentials
            Authentication.AccountBlocked -> MeroShareSessionResult.AccountBlocked
            Authentication.NetworkFailure -> MeroShareSessionResult.NetworkFailure
            Authentication.InvalidResponse -> MeroShareSessionResult.InvalidResponse
        }
    }

    private suspend fun authenticate(
        clientId: Int,
        username: String,
        password: String,
    ): Authentication {
        return try {
            val authResponse = httpClient.post(AUTH_URL) {
                contentType(ContentType.Application.Json)
                setBody(MeroShareAuthRequest(clientId, username, password))
            }
            if (authResponse.status.value in setOf(400, 401, 403)) {
                return Authentication.InvalidCredentials
            }
            if (authResponse.status.value !in 200..299) {
                return Authentication.NetworkFailure
            }

            val authBody = authResponse.body<JsonObject>()
            if (!authBody.indicatesSuccess()) {
                return Authentication.InvalidCredentials
            }
            if (authBody.hasAccountBlocker()) {
                return Authentication.AccountBlocked
            }
            val authorization = authResponse.headers[HttpHeaders.Authorization]
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: return Authentication.InvalidResponse

            val profileResponse = httpClient.get(OWN_DETAIL_URL) {
                header(HttpHeaders.Authorization, authorization)
            }
            if (profileResponse.status.value in setOf(401, 403)) {
                return Authentication.InvalidCredentials
            }
            if (profileResponse.status.value !in 200..299) {
                return Authentication.NetworkFailure
            }
            val profile = profileResponse.body<MeroShareOwnDetailDto>()
            Authentication.Ready(
                MeroShareSession(
                    authorization = authorization,
                    profile = MeroShareProfile(
                        id = profile.id,
                        name = profile.name.normalizeOptional(),
                        clientCode = profile.clientCode.normalizeOptional(),
                        boid = profile.boid.normalizeOptional(),
                        demat = profile.demat.normalizeOptional(),
                    ),
                ),
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpRequestTimeoutException) {
            Authentication.NetworkFailure
        } catch (error: IOException) {
            Authentication.NetworkFailure
        } catch (error: SerializationException) {
            Authentication.InvalidResponse
        } catch (error: Exception) {
            Authentication.InvalidResponse
        }
    }
}

internal class MeroShareSession internal constructor(
    private val authorization: String,
    val profile: MeroShareProfile,
) {
    fun authorize(request: HttpRequestBuilder) {
        request.header(HttpHeaders.Authorization, authorization)
    }
}

internal class MeroShareProfile internal constructor(
    val id: Long?,
    val name: String?,
    val clientCode: String?,
    val boid: String?,
    val demat: String?,
)

internal sealed interface MeroShareSessionResult<out T> {
    data class Success<T>(val value: T) : MeroShareSessionResult<T>
    data object InvalidCredentials : MeroShareSessionResult<Nothing>
    data object AccountBlocked : MeroShareSessionResult<Nothing>
    data object NetworkFailure : MeroShareSessionResult<Nothing>
    data object InvalidResponse : MeroShareSessionResult<Nothing>
}

private sealed interface Authentication {
    data class Ready(val session: MeroShareSession) : Authentication
    data object InvalidCredentials : Authentication
    data object AccountBlocked : Authentication
    data object NetworkFailure : Authentication
    data object InvalidResponse : Authentication
}

private fun JsonObject.indicatesSuccess(): Boolean {
    val success = (this["success"] as? JsonPrimitive)?.booleanOrNull
    val statusPrimitive = (this["statusCode"] ?: this["status"]) as? JsonPrimitive
    val statusCode = statusPrimitive?.intOrNull
    val statusText = statusPrimitive?.content?.trim()?.lowercase()
    val statusSucceeded =
        (statusCode != null && statusCode in 200..299) ||
            statusText == "success" ||
            statusText == "ok"
    return success != false && (success == true || statusSucceeded)
}

private fun JsonObject.hasAccountBlocker(): Boolean {
    val blockerKeys = setOf(
        "accountExpired",
        "changePassword",
        "dematExpired",
        "isTransactionPINNotSetBefore",
        "isTransactionPINReset",
        "passwordExpired",
    )
    return blockerKeys.any { key -> this[key]?.isTrue() == true }
}

private fun JsonElement.isTrue(): Boolean =
    (this as? JsonPrimitive)?.booleanOrNull == true

private fun String?.normalizeOptional(): String? =
    this?.trim()?.replace(Regex("\\s+"), " ")?.takeIf(String::isNotEmpty)
