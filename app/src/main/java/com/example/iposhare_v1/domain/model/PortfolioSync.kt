package com.example.iposhare_v1.domain.model

import kotlinx.datetime.Instant

const val PORTFOLIO_STALE_AFTER_MILLIS = 15L * 60 * 1_000

data class PortfolioAccountSyncStatus(
    val accountId: PortfolioAccountId,
    val isRefreshing: Boolean,
    val lastAttemptAt: Instant?,
    val lastSuccessfulFullSyncAt: Instant?,
    val datasets: List<PortfolioDatasetSyncStatus>,
)

data class PortfolioDatasetSyncStatus(
    val dataset: PortfolioDataset,
    val lastSuccessfulSyncAt: Instant?,
    val failure: PortfolioSyncFailure?,
)

enum class PortfolioDataset {
    Holdings,
    Transactions,
    CurrentApplications,
    MigratedApplications,
}

enum class PortfolioSyncFailure {
    CredentialsUnavailable,
    AuthenticationExpired,
    Network,
    InvalidResponse,
    Unknown,
}

sealed interface PortfolioRefreshPolicy {
    data object Force : PortfolioRefreshPolicy

    data class IfStale(
        val maxAgeMillis: Long = PORTFOLIO_STALE_AFTER_MILLIS,
    ) : PortfolioRefreshPolicy
}

data class PortfolioRefreshResult(
    val accounts: List<PortfolioAccountRefreshResult>,
)

data class PortfolioAccountRefreshResult(
    val accountId: PortfolioAccountId,
    val outcome: PortfolioAccountRefreshOutcome,
    val datasets: List<PortfolioDatasetRefreshResult>,
)

data class PortfolioDatasetRefreshResult(
    val dataset: PortfolioDataset,
    val outcome: PortfolioDatasetRefreshOutcome,
    val completedAt: Instant?,
    val failure: PortfolioSyncFailure?,
)

enum class PortfolioAccountRefreshOutcome {
    Refreshed,
    PartiallyRefreshed,
    Failed,
    SkippedFresh,
}

enum class PortfolioDatasetRefreshOutcome {
    Refreshed,
    PreservedAfterFailure,
    SkippedFresh,
}

enum class PortfolioApplicationDetailSyncPolicy {
    Progressive,
    ManualRefresh,
}

data class PortfolioApplicationDetailSyncResult(
    val outcomes: List<PortfolioApplicationDetailSyncEntry>,
)

data class PortfolioApplicationDetailSyncEntry(
    val id: PortfolioApplicationId,
    val outcome: PortfolioApplicationDetailSyncOutcome,
)

sealed interface PortfolioApplicationDetailSyncOutcome {
    data object Cached : PortfolioApplicationDetailSyncOutcome
    data object Loaded : PortfolioApplicationDetailSyncOutcome
    data object TransientFailure : PortfolioApplicationDetailSyncOutcome
    data object AuthenticationFailure : PortfolioApplicationDetailSyncOutcome
    data object Unavailable : PortfolioApplicationDetailSyncOutcome
}
