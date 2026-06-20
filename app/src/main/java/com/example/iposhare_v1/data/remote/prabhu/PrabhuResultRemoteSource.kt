package com.example.iposhare_v1.data.remote.prabhu

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val PRABHU_RESULT_URL =
    "https://www.prabhucapital.com/adminapi/v1/public/ipo-allotment"

internal class PrabhuResultRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun check(
        companyCode: String,
        boid: String,
    ): PrabhuResultFetchResult = try {
        val response = httpClient.get(PRABHU_RESULT_URL) {
            parameter("boid", boid)
            parameter("companyCode", companyCode)
        }
        when (response.status.value) {
            in 200..299 -> {
                val body = response.body<PrabhuResultResponse>()
                val allotments = body.data?.allotmentList
                if (
                    body.status == null ||
                    body.status !in 200..299 ||
                    allotments == null
                ) {
                    PrabhuResultFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
                } else {
                    PrabhuResultFetchResult.Success(allotments)
                }
            }
            in 400..499 ->
                PrabhuResultFetchResult.Failure(PrabhuRemoteError.InvalidRequest)
            else -> PrabhuResultFetchResult.Failure(
                PrabhuRemoteError.Http(response.status.value),
            )
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        PrabhuResultFetchResult.Failure(PrabhuRemoteError.Timeout)
    } catch (error: SerializationException) {
        PrabhuResultFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
    } catch (error: IOException) {
        PrabhuResultFetchResult.Failure(PrabhuRemoteError.Network)
    } catch (error: Exception) {
        PrabhuResultFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
    }
}

internal sealed interface PrabhuResultFetchResult {
    data class Success(
        val allotments: List<PrabhuAllotmentDto>,
    ) : PrabhuResultFetchResult

    data class Failure(val error: PrabhuRemoteError) : PrabhuResultFetchResult
}
