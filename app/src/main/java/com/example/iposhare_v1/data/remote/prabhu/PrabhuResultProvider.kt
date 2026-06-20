package com.example.iposhare_v1.data.remote.prabhu

import com.example.iposhare_v1.domain.model.ResultCheckProviderId
import com.example.iposhare_v1.domain.result.ResultCheckProviderRegistration

internal val PRABHU_RESULT_PROVIDER_ID = ResultCheckProviderId("prabhu")

internal val PRABHU_RESULT_PROVIDER_REGISTRATION =
    ResultCheckProviderRegistration(
        providerId = PRABHU_RESULT_PROVIDER_ID,
        issueManagerAliases = setOf(
            "Prabhu Capital",
            "Prabhu Capital Ltd",
            "Prabhu Capital Limited",
        ),
    )
