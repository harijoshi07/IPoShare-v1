package com.example.iposhare_v1.data.remote.globalime

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val GLOBAL_IME_COMPANIES_URL =
    "https://globalimecapital.com/api/v1/public/companies"
private const val GLOBAL_IME_SHARE_ALLOTMENT_TYPE = "share-allotment-check"

internal class GlobalImeCompanyRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetchCompanies(): GlobalImeCompanyFetchResult = try {
        val response = httpClient.get(GLOBAL_IME_COMPANIES_URL) {
            globalImePublicHeaders()
            parameter("type", GLOBAL_IME_SHARE_ALLOTMENT_TYPE)
        }
        if (response.status.value !in 200..299) {
            GlobalImeCompanyFetchResult.Failure(
                GlobalImeRemoteError.Http(response.status.value),
            )
        } else {
            val body = response.body<GlobalImeCompanyResponse>()
            val companies = body.data
            if (body.status != "success" || companies == null) {
                GlobalImeCompanyFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
            } else {
                val mapped = companies.mapNotNull { company ->
                    val id = company.id
                    val name = company.name?.trim()?.takeIf(String::isNotEmpty)
                    if (
                        id == null ||
                        name == null ||
                        company.type != GLOBAL_IME_SHARE_ALLOTMENT_TYPE
                    ) {
                        null
                    } else {
                        GlobalImeCompany(
                            id = id,
                            name = name,
                            slug = company.slug?.trim().orEmpty(),
                        )
                    }
                }
                if (mapped.size != companies.size) {
                    GlobalImeCompanyFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
                } else {
                    GlobalImeCompanyFetchResult.Success(mapped.distinctBy(GlobalImeCompany::id))
                }
            }
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        GlobalImeCompanyFetchResult.Failure(GlobalImeRemoteError.Timeout)
    } catch (error: SerializationException) {
        GlobalImeCompanyFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
    } catch (error: IOException) {
        GlobalImeCompanyFetchResult.Failure(GlobalImeRemoteError.Network)
    } catch (error: Exception) {
        GlobalImeCompanyFetchResult.Failure(GlobalImeRemoteError.InvalidResponse)
    }
}

internal data class GlobalImeCompany(
    val id: Long,
    val name: String,
    val slug: String,
)

internal sealed interface GlobalImeCompanyFetchResult {
    data class Success(val companies: List<GlobalImeCompany>) : GlobalImeCompanyFetchResult
    data class Failure(val error: GlobalImeRemoteError) : GlobalImeCompanyFetchResult
}

internal sealed interface GlobalImeRemoteError {
    data object Timeout : GlobalImeRemoteError
    data object Network : GlobalImeRemoteError
    data class Http(val statusCode: Int) : GlobalImeRemoteError
    data object InvalidRequest : GlobalImeRemoteError
    data object InvalidResponse : GlobalImeRemoteError
}

internal fun io.ktor.client.request.HttpRequestBuilder.globalImePublicHeaders() {
    header("Accept", "application/json")
    header("User-Agent", GLOBAL_IME_USER_AGENT)
    header("Referer", "https://globalimecapital.com/results")
    header("Origin", "https://globalimecapital.com")
}

private const val GLOBAL_IME_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36"
