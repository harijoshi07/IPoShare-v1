package com.example.iposhare_v1.data.remote.muktinath

import com.example.iposhare_v1.domain.model.ResultCheckProviderId
import com.example.iposhare_v1.domain.result.ResultCheckProviderRegistration

internal val MUKTINATH_RESULT_PROVIDER_ID = ResultCheckProviderId("muktinath")

internal val MUKTINATH_RESULT_PROVIDER_REGISTRATION =
    ResultCheckProviderRegistration(
        providerId = MUKTINATH_RESULT_PROVIDER_ID,
        issueManagerAliases = setOf(
            "Muktinath Capital",
            "Muktinath Capital Ltd",
            "Muktinath Capital Limited",
        ),
    )
