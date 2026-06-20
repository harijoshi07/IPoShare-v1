package com.example.iposhare_v1.data.remote.prabhu

import com.example.iposhare_v1.data.remote.result.ResultCheckProviderAdapter
import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal class PrabhuResultAdapter(
    private val companySource: PrabhuCompanyRemoteSource,
    private val companyResolver: PrabhuCompanyResolver,
    private val resultSource: PrabhuResultRemoteSource,
) : ResultCheckProviderAdapter {
    override val providerId = PRABHU_RESULT_PROVIDER_ID

    override suspend fun check(request: ResultCheckRequest): ResultCheckOutcome {
        val companies = when (val result = companySource.fetchCompanies()) {
            is PrabhuCompanyFetchResult.Success -> result.companies
            is PrabhuCompanyFetchResult.Failure -> {
                return ResultCheckOutcome.Unavailable(result.error.toReason())
            }
        }
        val companyCode = when (
            val resolution = companyResolver.resolve(request, companies)
        ) {
            is PrabhuCompanyResolution.Resolved -> resolution.companyCode
            is PrabhuCompanyResolution.Unavailable -> {
                return ResultCheckOutcome.Unavailable(resolution.reason)
            }
        }

        return when (val result = resultSource.check(companyCode, request.boid)) {
            is PrabhuResultFetchResult.Success ->
                result.allotments.toOutcome(companyCode, request.boid)
            is PrabhuResultFetchResult.Failure ->
                ResultCheckOutcome.Unavailable(result.error.toReason())
        }
    }
}

private fun List<PrabhuAllotmentDto>.toOutcome(
    companyCode: String,
    boid: String,
): ResultCheckOutcome {
    if (isEmpty()) return ResultCheckOutcome.NotFound
    val matchingRows = filter { row ->
        row.boid == boid && row.companyCode == companyCode
    }
    if (matchingRows.size != 1 || matchingRows.size != size) {
        return malformedOutcome()
    }
    val quantity = (matchingRows.single().qty as? JsonPrimitive)
        ?.contentOrNull
        ?.trim()
        ?.replace(",", "")
        ?.toLongOrNull()
        ?.takeIf { value -> value > 0L }
        ?: return malformedOutcome()
    return ResultCheckOutcome.Allotted(quantity)
}

private fun PrabhuRemoteError.toReason(): ResultCheckUnavailableReason = when (this) {
    PrabhuRemoteError.InvalidRequest -> ResultCheckUnavailableReason.InvalidRequest
    PrabhuRemoteError.Timeout -> ResultCheckUnavailableReason.Timeout
    PrabhuRemoteError.InvalidResponse -> ResultCheckUnavailableReason.MalformedResponse
    PrabhuRemoteError.Network,
    is PrabhuRemoteError.Http -> ResultCheckUnavailableReason.ProviderUnavailable
}

private fun malformedOutcome() = ResultCheckOutcome.Unavailable(
    ResultCheckUnavailableReason.MalformedResponse,
)
