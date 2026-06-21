package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val CAPITAL_URL = "https://webbackend.cdsc.com.np/api/meroShare/capital/"

internal class MeroShareCapitalRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetch(): MeroShareCapitalResult = try {
        val response = httpClient.get(CAPITAL_URL)
        if (response.status.value !in 200..299) {
            MeroShareCapitalResult.Failed
        } else {
            val participants = response.body<List<MeroShareCapitalDto>>()
                .filter { it.id > 0 && it.code.isNotBlank() && it.name.isNotBlank() }
                .distinctBy(MeroShareCapitalDto::id)
            if (participants.isEmpty()) {
                MeroShareCapitalResult.Failed
            } else {
                MeroShareCapitalResult.Success(participants)
            }
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        MeroShareCapitalResult.Failed
    } catch (error: IOException) {
        MeroShareCapitalResult.Failed
    } catch (error: SerializationException) {
        MeroShareCapitalResult.Failed
    } catch (error: Exception) {
        MeroShareCapitalResult.Failed
    }
}

internal sealed interface MeroShareCapitalResult {
    data class Success(val participants: List<MeroShareCapitalDto>) : MeroShareCapitalResult
    data object Failed : MeroShareCapitalResult
}
