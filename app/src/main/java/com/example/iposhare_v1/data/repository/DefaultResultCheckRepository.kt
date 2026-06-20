package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.remote.result.ResultCheckProviderAdapter
import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckProviderId
import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason
import com.example.iposhare_v1.domain.repository.ResultCheckRepository
import com.example.iposhare_v1.domain.result.ResultCheckProviderRegistry

internal class DefaultResultCheckRepository(
    private val providerRegistry: ResultCheckProviderRegistry,
    adapters: List<ResultCheckProviderAdapter>,
) : ResultCheckRepository {
    private val adaptersById: Map<ResultCheckProviderId, ResultCheckProviderAdapter> =
        adapters.associateBy(ResultCheckProviderAdapter::providerId).also { indexedAdapters ->
            require(indexedAdapters.size == adapters.size) {
                "Result-check provider IDs must be unique."
            }
        }

    override suspend fun check(request: ResultCheckRequest): ResultCheckOutcome {
        if (!request.isValid()) {
            return ResultCheckOutcome.Unavailable(
                ResultCheckUnavailableReason.InvalidRequest,
            )
        }

        val providerId = providerRegistry.resolve(request.issueManager)
            ?: return ResultCheckOutcome.UnsupportedProvider
        val adapter = adaptersById[providerId]
            ?: return ResultCheckOutcome.UnsupportedProvider
        return adapter.check(request)
    }
}

private val validBoid = Regex("^\\d{16}$")

private fun ResultCheckRequest.isValid(): Boolean =
    issueId.isNotBlank() &&
        companyName.isNotBlank() &&
        symbol.isNotBlank() &&
        validBoid.matches(boid)
