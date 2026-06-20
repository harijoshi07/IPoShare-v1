package com.example.iposhare_v1.data.remote.muktinath

import com.example.iposhare_v1.data.remote.result.ResultCheckProviderAdapter
import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal class MuktinathResultAdapter(
    private val offeringSource: MuktinathOfferingRemoteSource,
    private val offeringResolver: MuktinathOfferingResolver,
    private val resultSource: MuktinathResultRemoteSource,
) : ResultCheckProviderAdapter {
    override val providerId = MUKTINATH_RESULT_PROVIDER_ID

    override suspend fun check(request: ResultCheckRequest): ResultCheckOutcome {
        val offerings = when (val result = offeringSource.fetchOfferings()) {
            is MuktinathOfferingFetchResult.Success -> result.offerings
            is MuktinathOfferingFetchResult.Failure -> {
                return ResultCheckOutcome.Unavailable(result.error.toUnavailableReason())
            }
        }
        val offeringId = when (
            val resolution = offeringResolver.resolve(request, offerings)
        ) {
            is MuktinathOfferingResolution.Resolved -> resolution.offeringId
            is MuktinathOfferingResolution.Unavailable -> {
                return ResultCheckOutcome.Unavailable(resolution.reason)
            }
        }

        return when (val result = resultSource.check(offeringId, request.boid)) {
            is MuktinathResultFetchResult.Success -> result.response.toOutcome()
            is MuktinathResultFetchResult.Failure -> {
                ResultCheckOutcome.Unavailable(result.error.toUnavailableReason())
            }
        }
    }
}

private fun MuktinathResultResponse.toOutcome(): ResultCheckOutcome {
    if (error != false) {
        return ResultCheckOutcome.Unavailable(
            if (error == null) {
                ResultCheckUnavailableReason.MalformedResponse
            } else {
                ResultCheckUnavailableReason.ProviderUnavailable
            },
        )
    }

    val resultData = data ?: return ResultCheckOutcome.NotFound
    return when (resultData.allotted) {
        null -> ResultCheckOutcome.NotFound
        false -> ResultCheckOutcome.NotAllotted
        true -> {
            val quantity = when (
                val result = resultData.allotmentDetail?.allottedQuantity.toQuantity()
            ) {
                QuantityResult.Absent -> null
                is QuantityResult.Valid -> result.value
                QuantityResult.Invalid -> {
                    return ResultCheckOutcome.Unavailable(
                        ResultCheckUnavailableReason.MalformedResponse,
                    )
                }
            }
            ResultCheckOutcome.Allotted(quantity)
        }
    }
}

private sealed interface QuantityResult {
    data object Absent : QuantityResult
    data class Valid(val value: Long) : QuantityResult
    data object Invalid : QuantityResult
}

private fun kotlinx.serialization.json.JsonElement?.toQuantity(): QuantityResult =
    when (this) {
        null, JsonNull -> QuantityResult.Absent
        is JsonPrimitive -> {
            val quantity = contentOrNull
                ?.trim()
                ?.replace(",", "")
                ?.toLongOrNull()
            if (quantity != null && quantity >= 0L) {
                QuantityResult.Valid(quantity)
            } else {
                QuantityResult.Invalid
            }
        }
        else -> QuantityResult.Invalid
    }

private fun MuktinathOfferingRemoteError.toUnavailableReason():
    ResultCheckUnavailableReason = when (this) {
    MuktinathOfferingRemoteError.Timeout -> ResultCheckUnavailableReason.Timeout
    MuktinathOfferingRemoteError.InvalidResponse ->
        ResultCheckUnavailableReason.MalformedResponse
    MuktinathOfferingRemoteError.Network,
    is MuktinathOfferingRemoteError.Http -> ResultCheckUnavailableReason.ProviderUnavailable
}

private fun MuktinathResultRemoteError.toUnavailableReason():
    ResultCheckUnavailableReason = when (this) {
    MuktinathResultRemoteError.InvalidRequest -> ResultCheckUnavailableReason.InvalidRequest
    MuktinathResultRemoteError.Timeout -> ResultCheckUnavailableReason.Timeout
    MuktinathResultRemoteError.InvalidResponse ->
        ResultCheckUnavailableReason.MalformedResponse
    MuktinathResultRemoteError.Network,
    is MuktinathResultRemoteError.Http -> ResultCheckUnavailableReason.ProviderUnavailable
}
