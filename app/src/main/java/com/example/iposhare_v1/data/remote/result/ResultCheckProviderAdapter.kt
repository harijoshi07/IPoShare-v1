package com.example.iposhare_v1.data.remote.result

import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckProviderId
import com.example.iposhare_v1.domain.model.ResultCheckRequest

internal interface ResultCheckProviderAdapter {
    val providerId: ResultCheckProviderId

    suspend fun check(request: ResultCheckRequest): ResultCheckOutcome
}
