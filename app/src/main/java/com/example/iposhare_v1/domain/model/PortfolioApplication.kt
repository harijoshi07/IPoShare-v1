package com.example.iposhare_v1.domain.model

import kotlinx.datetime.Instant

data class PortfolioApplicationId(
    val accountId: PortfolioAccountId,
    val source: PortfolioApplicationSource,
    val remoteId: Long,
)

data class PortfolioApplicationSummary(
    val id: PortfolioApplicationId,
    val companyName: String,
    val symbol: String,
    val shareGroupName: String?,
    val shareTypeName: String?,
    val subGroupName: String?,
    val statusName: String,
    val outcome: PortfolioApplicationOutcome,
    val detail: PortfolioApplicationDetail?,
)

data class PortfolioApplicationDetail(
    val id: PortfolioApplicationId,
    val appliedAt: Instant,
    val issueClosedAt: Instant?,
    val appliedUnits: Long,
    val receivedUnits: Long?,
    val amount: Money,
    val accountTypeName: String?,
    val registeredBranchName: String?,
    val action: String?,
    val stageName: String?,
    val statusName: String,
    val statusDescription: String?,
    val remarks: String?,
    val reason: String?,
    val outcome: PortfolioApplicationOutcome,
)

enum class PortfolioApplicationSource {
    Current,
    Migrated,
}

enum class PortfolioApplicationOutcome {
    Pending,
    Allotted,
    Rejected,
    Unknown,
}
