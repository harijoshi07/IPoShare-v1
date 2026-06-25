package com.example.iposhare_v1.data.remote.globalime

import com.example.iposhare_v1.data.remote.result.ResultCheckProviderAdapter
import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal class GlobalImeResultAdapter(
    private val companySource: GlobalImeCompanyRemoteSource,
    private val companyResolver: GlobalImeCompanyResolver,
    private val resultSource: GlobalImeResultRemoteSource,
) : ResultCheckProviderAdapter {
    override val providerId = GLOBAL_IME_RESULT_PROVIDER_ID

    override suspend fun check(request: ResultCheckRequest): ResultCheckOutcome {
        val companies = when (val result = companySource.fetchCompanies()) {
            is GlobalImeCompanyFetchResult.Success -> result.companies
            is GlobalImeCompanyFetchResult.Failure -> {
                val fallbackCompanyId = request.resolveKnownCompanyId()
                    ?: return ResultCheckOutcome.Unavailable(result.error.toReason())
                return checkResolvedCompany(fallbackCompanyId, request)
            }
        }
        val companyId = when (
            val resolution = companyResolver.resolve(request, companies)
        ) {
            is GlobalImeCompanyResolution.Resolved -> resolution.companyId
            is GlobalImeCompanyResolution.Unavailable -> {
                return ResultCheckOutcome.Unavailable(resolution.reason)
            }
        }

        return checkResolvedCompany(companyId, request)
    }

    private suspend fun checkResolvedCompany(
        companyId: Long,
        request: ResultCheckRequest,
    ): ResultCheckOutcome =
        when (val result = resultSource.check(companyId, request.boid)) {
            is GlobalImeResultFetchResult.Success ->
                result.allotments.toOutcome(request.boid)
            GlobalImeResultFetchResult.NotAllotted -> ResultCheckOutcome.NotAllotted
            is GlobalImeResultFetchResult.Failure ->
                ResultCheckOutcome.Unavailable(result.error.toReason())
        }
}

private fun List<GlobalImeAllotmentDto>.toOutcome(boid: String): ResultCheckOutcome {
    if (isEmpty()) return ResultCheckOutcome.NotFound
    val matchingRows = filter { row -> row.boid.toText() == boid }
    if (matchingRows.size != 1 || matchingRows.size != size) {
        return malformedOutcome()
    }

    val quantity = matchingRows.single().allottedKitta
        .toText()
        ?.trim()
        ?.replace(",", "")
        ?.toLongOrNull()
    return if (quantity != null && quantity > 0L) {
        ResultCheckOutcome.Allotted(quantity)
    } else {
        ResultCheckOutcome.NotAllotted
    }
}

private fun GlobalImeRemoteError.toReason(): ResultCheckUnavailableReason = when (this) {
    GlobalImeRemoteError.InvalidRequest -> ResultCheckUnavailableReason.InvalidRequest
    GlobalImeRemoteError.Timeout -> ResultCheckUnavailableReason.Timeout
    GlobalImeRemoteError.InvalidResponse -> ResultCheckUnavailableReason.MalformedResponse
    GlobalImeRemoteError.Network,
    is GlobalImeRemoteError.Http -> ResultCheckUnavailableReason.ProviderUnavailable
}

private fun malformedOutcome() = ResultCheckOutcome.Unavailable(
    ResultCheckUnavailableReason.MalformedResponse,
)

private fun Any?.toText(): String? =
    (this as? JsonPrimitive)?.contentOrNull

private fun ResultCheckRequest.resolveKnownCompanyId(): Long? {
    val normalizedCompany = companyName.lowercase().normalizeGlobalImePaints()
    val normalizedAnnouncement = announcementUrl.orEmpty().lowercase()
    if (!normalizedCompany.contains("sarvottam") || !normalizedCompany.contains("paint")) {
        return null
    }
    return if (Regex("\\bforeign\\b|\\bfei\\b").containsMatchIn(normalizedAnnouncement)) {
        GLOBAL_IME_SARVOTTAM_PAINTS_FOREIGN_ID
    } else {
        GLOBAL_IME_SARVOTTAM_PAINTS_GENERAL_ID
    }
}

private const val GLOBAL_IME_SARVOTTAM_PAINTS_GENERAL_ID = 177L
private const val GLOBAL_IME_SARVOTTAM_PAINTS_FOREIGN_ID = 175L

private fun String.normalizeGlobalImePaints(): String =
    replace(Regex("\\bpains\\b"), "paints")
        .replace(Regex("\\bpanits\\b"), "paints")
        .replace(Regex("\\bpain\\b"), "paint")
