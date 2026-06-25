package com.example.iposhare_v1.data.remote.globalime

import com.example.iposhare_v1.domain.model.ResultCheckProviderId
import com.example.iposhare_v1.domain.result.ResultCheckProviderRegistration

internal val GLOBAL_IME_RESULT_PROVIDER_ID = ResultCheckProviderId("global-ime")

internal val GLOBAL_IME_RESULT_PROVIDER_REGISTRATION =
    ResultCheckProviderRegistration(
        providerId = GLOBAL_IME_RESULT_PROVIDER_ID,
        issueManagerAliases = setOf(
            "Global IME Capital",
            "Global IME Capital Ltd",
            "Global IME Capital Limited",
            "Global I.M.E. Capital",
            "Global I.M.E. Capital Ltd",
            "Global I.M.E. Capital Limited",
        ),
    )
