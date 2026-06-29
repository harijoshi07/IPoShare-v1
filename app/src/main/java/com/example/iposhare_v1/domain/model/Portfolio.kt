package com.example.iposhare_v1.domain.model

import kotlinx.datetime.Instant

@JvmInline
value class PortfolioAccountId(val value: String)

@JvmInline
value class Money(val minorUnits: Long)

data class PortfolioSnapshot(
    val accounts: List<AccountPortfolio>,
)

data class AccountPortfolio(
    val accountId: PortfolioAccountId,
    val valuation: PortfolioValuation?,
    val valuationHistory: List<PortfolioValuationSnapshot>,
    val holdings: List<PortfolioHolding>,
    val transactions: List<PortfolioTransaction>,
    val applications: List<PortfolioApplicationSummary>,
    val syncStatus: PortfolioAccountSyncStatus,
)

data class PortfolioValuation(
    val capturedAt: Instant,
    val valueAtPreviousClose: Money,
    val valueAtLastTransactionPrice: Money,
)

data class PortfolioValuationSnapshot(
    val accountId: PortfolioAccountId,
    val recordedAt: Instant,
    val valueAtPreviousClose: Money,
    val valueAtLastTransactionPrice: Money,
)

data class PortfolioHolding(
    val accountId: PortfolioAccountId,
    val symbol: String,
    val companyName: String,
    val isin: String?,
    val currentUnits: Long,
    val freeUnits: Long?,
    val frozenUnits: Long?,
    val pledgedUnits: Long?,
    val dematPendingUnits: Long?,
    val lockedUnits: Long?,
    val previousClosingPrice: Money?,
    val lastTransactionPrice: Money?,
    val valueAtPreviousClose: Money?,
    val valueAtLastTransactionPrice: Money?,
    val remarks: String?,
)

data class PortfolioTransaction(
    val accountId: PortfolioAccountId,
    val symbol: String,
    val companyName: String,
    val occurredAt: Instant,
    val code: String,
    val description: String,
    val transactionUnits: Long,
    val creditUnits: Long,
    val debitUnits: Long,
    val balanceAfterUnits: Long,
)
