package com.example.iposhare_v1.data.remote.muktinath

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val MUKTINATH_OFFERINGS_URL =
    "https://muktinathcapital.com/frontapi/en/ipo-allotment"

internal class MuktinathOfferingRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetchOfferings(): MuktinathOfferingFetchResult = try {
        val response = httpClient.get(MUKTINATH_OFFERINGS_URL)
        if (response.status.value !in 200..299) {
            MuktinathOfferingFetchResult.Failure(
                MuktinathOfferingRemoteError.Http(response.status.value),
            )
        } else {
            val offerings = response.body<List<MuktinathOfferingDto>>()
            if (offerings.any { offering -> offering.id <= 0L || offering.name.isBlank() }) {
                MuktinathOfferingFetchResult.Failure(
                    MuktinathOfferingRemoteError.InvalidResponse,
                )
            } else {
                MuktinathOfferingFetchResult.Success(
                    offerings.map { offering ->
                        MuktinathOffering(
                            id = offering.id,
                            name = offering.name.trim(),
                        )
                    },
                )
            }
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        MuktinathOfferingFetchResult.Failure(MuktinathOfferingRemoteError.Timeout)
    } catch (error: SerializationException) {
        MuktinathOfferingFetchResult.Failure(MuktinathOfferingRemoteError.InvalidResponse)
    } catch (error: IOException) {
        MuktinathOfferingFetchResult.Failure(MuktinathOfferingRemoteError.Network)
    } catch (error: Exception) {
        MuktinathOfferingFetchResult.Failure(MuktinathOfferingRemoteError.InvalidResponse)
    }
}

internal sealed interface MuktinathOfferingFetchResult {
    data class Success(
        val offerings: List<MuktinathOffering>,
    ) : MuktinathOfferingFetchResult

    data class Failure(
        val error: MuktinathOfferingRemoteError,
    ) : MuktinathOfferingFetchResult
}

internal sealed interface MuktinathOfferingRemoteError {
    data object Timeout : MuktinathOfferingRemoteError
    data object Network : MuktinathOfferingRemoteError
    data class Http(val statusCode: Int) : MuktinathOfferingRemoteError
    data object InvalidResponse : MuktinathOfferingRemoteError
}
