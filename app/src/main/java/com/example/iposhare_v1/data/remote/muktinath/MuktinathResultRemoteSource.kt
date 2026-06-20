package com.example.iposhare_v1.data.remote.muktinath

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val MUKTINATH_RESULT_URL =
    "https://muktinathcapital.com/frontapi/en/ipo-allotment/filter"

internal class MuktinathResultRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun check(
        offeringId: Long,
        boid: String,
    ): MuktinathResultFetchResult = try {
        val response = httpClient.get(MUKTINATH_RESULT_URL) {
            parameter("companyId", offeringId)
            parameter("boidNumber", boid)
        }
        when (response.status.value) {
            in 200..299 -> MuktinathResultFetchResult.Success(response.body())
            in 400..499 -> MuktinathResultFetchResult.Failure(
                MuktinathResultRemoteError.InvalidRequest,
            )
            else -> MuktinathResultFetchResult.Failure(
                MuktinathResultRemoteError.Http(response.status.value),
            )
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        MuktinathResultFetchResult.Failure(MuktinathResultRemoteError.Timeout)
    } catch (error: SerializationException) {
        MuktinathResultFetchResult.Failure(MuktinathResultRemoteError.InvalidResponse)
    } catch (error: IOException) {
        MuktinathResultFetchResult.Failure(MuktinathResultRemoteError.Network)
    } catch (error: Exception) {
        MuktinathResultFetchResult.Failure(MuktinathResultRemoteError.InvalidResponse)
    }
}

internal sealed interface MuktinathResultFetchResult {
    data class Success(
        val response: MuktinathResultResponse,
    ) : MuktinathResultFetchResult

    data class Failure(
        val error: MuktinathResultRemoteError,
    ) : MuktinathResultFetchResult
}

internal sealed interface MuktinathResultRemoteError {
    data object InvalidRequest : MuktinathResultRemoteError
    data object Timeout : MuktinathResultRemoteError
    data object Network : MuktinathResultRemoteError
    data class Http(val statusCode: Int) : MuktinathResultRemoteError
    data object InvalidResponse : MuktinathResultRemoteError
}
