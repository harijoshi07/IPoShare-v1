package com.example.iposhare_v1.data.remote.prabhu

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val PRABHU_COMPANIES_URL =
    "https://www.prabhucapital.com/adminapi/v1/public/ipo-allotment-company"

internal class PrabhuCompanyRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetchCompanies(): PrabhuCompanyFetchResult = try {
        val response = httpClient.get(PRABHU_COMPANIES_URL)
        if (response.status.value !in 200..299) {
            PrabhuCompanyFetchResult.Failure(
                PrabhuRemoteError.Http(response.status.value),
            )
        } else {
            val body = response.body<PrabhuCompanyResponse>()
            val companies = body.data?.companyList
            if (body.status == null || body.status !in 200..299 || companies == null) {
                PrabhuCompanyFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
            } else {
                val codes = companies.mapNotNull { company ->
                    company.companyCode?.trim()?.takeIf(String::isNotEmpty)
                }
                if (codes.size != companies.size) {
                    PrabhuCompanyFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
                } else {
                    PrabhuCompanyFetchResult.Success(
                        codes.distinct().map(::PrabhuCompany),
                    )
                }
            }
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        PrabhuCompanyFetchResult.Failure(PrabhuRemoteError.Timeout)
    } catch (error: SerializationException) {
        PrabhuCompanyFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
    } catch (error: IOException) {
        PrabhuCompanyFetchResult.Failure(PrabhuRemoteError.Network)
    } catch (error: Exception) {
        PrabhuCompanyFetchResult.Failure(PrabhuRemoteError.InvalidResponse)
    }
}

internal data class PrabhuCompany(val code: String)

internal sealed interface PrabhuCompanyFetchResult {
    data class Success(val companies: List<PrabhuCompany>) : PrabhuCompanyFetchResult
    data class Failure(val error: PrabhuRemoteError) : PrabhuCompanyFetchResult
}

internal sealed interface PrabhuRemoteError {
    data object Timeout : PrabhuRemoteError
    data object Network : PrabhuRemoteError
    data class Http(val statusCode: Int) : PrabhuRemoteError
    data object InvalidRequest : PrabhuRemoteError
    data object InvalidResponse : PrabhuRemoteError
}
