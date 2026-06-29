package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.PortfolioApplicationDetailEntity
import com.example.iposhare_v1.data.local.database.PortfolioApplicationEntity
import com.example.iposhare_v1.data.local.database.PortfolioAccountSyncEntity
import com.example.iposhare_v1.data.local.database.PortfolioDatasetSyncEntity
import com.example.iposhare_v1.data.local.database.PortfolioHoldingEntity
import com.example.iposhare_v1.data.local.database.PortfolioTransactionEntity
import com.example.iposhare_v1.data.local.database.PortfolioValuationSnapshotEntity
import com.example.iposhare_v1.domain.model.Money
import com.example.iposhare_v1.domain.model.AccountPortfolio
import com.example.iposhare_v1.domain.model.PortfolioAccountId
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetail
import com.example.iposhare_v1.domain.model.PortfolioApplicationId
import com.example.iposhare_v1.domain.model.PortfolioApplicationOutcome
import com.example.iposhare_v1.domain.model.PortfolioApplicationSource
import com.example.iposhare_v1.domain.model.PortfolioAccountSyncStatus
import com.example.iposhare_v1.domain.model.PortfolioDataset
import com.example.iposhare_v1.domain.model.PortfolioDatasetSyncStatus
import com.example.iposhare_v1.domain.model.PortfolioApplicationSummary
import com.example.iposhare_v1.domain.model.PortfolioHolding
import com.example.iposhare_v1.domain.model.PortfolioTransaction
import com.example.iposhare_v1.domain.model.PortfolioSnapshot
import com.example.iposhare_v1.domain.model.PortfolioSyncFailure
import com.example.iposhare_v1.domain.model.PortfolioValuation
import com.example.iposhare_v1.domain.model.PortfolioValuationSnapshot
import kotlinx.datetime.Instant

internal fun PortfolioHoldingEntity.toDomain(): PortfolioHolding = PortfolioHolding(
    accountId = PortfolioAccountId(accountId),
    symbol = symbol,
    companyName = companyName,
    isin = isin,
    currentUnits = currentUnits,
    freeUnits = freeUnits,
    frozenUnits = frozenUnits,
    pledgedUnits = pledgedUnits,
    dematPendingUnits = dematPendingUnits,
    lockedUnits = lockedUnits,
    previousClosingPrice = previousClosingPriceMinor?.let(::Money),
    lastTransactionPrice = lastTransactionPriceMinor?.let(::Money),
    valueAtPreviousClose = previousCloseValueMinor?.let(::Money),
    valueAtLastTransactionPrice = lastTransactionValueMinor?.let(::Money),
    remarks = remarks,
)

internal fun PortfolioTransactionEntity.toDomain(): PortfolioTransaction =
    PortfolioTransaction(
        accountId = PortfolioAccountId(accountId),
        symbol = symbol,
        companyName = companyName,
        occurredAt = Instant.fromEpochMilliseconds(occurredAtEpochMillis),
        code = code,
        description = description,
        transactionUnits = transactionUnits,
        creditUnits = creditUnits,
        debitUnits = debitUnits,
        balanceAfterUnits = balanceAfterUnits,
    )

internal fun PortfolioValuationSnapshotEntity.toDomain(): PortfolioValuationSnapshot =
    PortfolioValuationSnapshot(
        accountId = PortfolioAccountId(accountId),
        recordedAt = Instant.fromEpochMilliseconds(recordedAtEpochMillis),
        valueAtPreviousClose = Money(previousCloseValueMinor),
        valueAtLastTransactionPrice = Money(lastTransactionValueMinor),
    )

internal fun PortfolioApplicationEntity.toDomain(
    detail: PortfolioApplicationDetailEntity?,
): PortfolioApplicationSummary {
    val id = PortfolioApplicationId(
        accountId = PortfolioAccountId(accountId),
        source = PortfolioApplicationSource.valueOf(source),
        remoteId = remoteId,
    )
    return PortfolioApplicationSummary(
        id = id,
        companyName = companyName,
        symbol = symbol,
        shareGroupName = shareGroupName,
        shareTypeName = shareTypeName,
        subGroupName = subGroupName,
        statusName = statusName,
        outcome = PortfolioApplicationOutcome.valueOf(outcome),
        detail = detail?.toDomain(id),
    )
}

internal fun PortfolioApplicationDetailEntity.toDomain(
    id: PortfolioApplicationId = PortfolioApplicationId(
        accountId = PortfolioAccountId(accountId),
        source = PortfolioApplicationSource.valueOf(source),
        remoteId = remoteId,
    ),
): PortfolioApplicationDetail = PortfolioApplicationDetail(
    id = id,
    appliedAt = Instant.fromEpochMilliseconds(appliedAtEpochMillis),
    issueClosedAt = issueClosedAtEpochMillis?.let { Instant.fromEpochMilliseconds(it) },
    appliedUnits = appliedUnits,
    receivedUnits = receivedUnits,
    amount = Money(amountMinor),
    accountTypeName = accountTypeName,
    registeredBranchName = registeredBranchName,
    action = action,
    stageName = stageName,
    statusName = statusName,
    statusDescription = statusDescription,
    remarks = remarks,
    reason = reason,
    outcome = PortfolioApplicationOutcome.valueOf(outcome),
)

internal data class PortfolioRecords(
    val holdings: List<PortfolioHoldingEntity>,
    val transactions: List<PortfolioTransactionEntity>,
    val applications: List<PortfolioApplicationEntity>,
    val details: List<PortfolioApplicationDetailEntity>,
)

internal data class PortfolioSynchronization(
    val accounts: List<PortfolioAccountSyncEntity>,
    val datasets: List<PortfolioDatasetSyncEntity>,
    val snapshots: List<PortfolioValuationSnapshotEntity>,
    val refreshingAccountIds: Set<String>,
)

internal fun portfolioSnapshot(
    records: PortfolioRecords,
    synchronization: PortfolioSynchronization,
): PortfolioSnapshot {
    val accountIds = buildSet {
        records.holdings.mapTo(this) { it.accountId }
        records.transactions.mapTo(this) { it.accountId }
        records.applications.mapTo(this) { it.accountId }
        synchronization.accounts.mapTo(this) { it.accountId }
        synchronization.datasets.mapTo(this) { it.accountId }
        synchronization.snapshots.mapTo(this) { it.accountId }
    }
    val detailsById = records.details.associateBy {
        Triple(it.accountId, it.source, it.remoteId)
    }
    val accountSync = synchronization.accounts.associateBy { it.accountId }
    val datasetSync = synchronization.datasets.groupBy { it.accountId }
    return PortfolioSnapshot(
        accounts = accountIds.sorted().map { accountId ->
            val valuationHistory = synchronization.snapshots
                .asSequence()
                .filter { it.accountId == accountId }
                .sortedBy { it.recordedAtEpochMillis }
                .map { it.toDomain() }
                .toList()
            val latestValuation = valuationHistory.lastOrNull()?.let { snapshot ->
                PortfolioValuation(
                    capturedAt = snapshot.recordedAt,
                    valueAtPreviousClose = snapshot.valueAtPreviousClose,
                    valueAtLastTransactionPrice = snapshot.valueAtLastTransactionPrice,
                )
            }
            val sync = accountSync[accountId]
            AccountPortfolio(
                accountId = PortfolioAccountId(accountId),
                valuation = latestValuation,
                valuationHistory = valuationHistory,
                holdings = records.holdings.filter { it.accountId == accountId }
                    .map { it.toDomain() },
                transactions = records.transactions.filter { it.accountId == accountId }
                    .map { it.toDomain() },
                applications = records.applications.filter { it.accountId == accountId }
                    .map { application ->
                        application.toDomain(
                            detailsById[
                                Triple(
                                    application.accountId,
                                    application.source,
                                    application.remoteId,
                                )
                            ],
                        )
                    },
                syncStatus = PortfolioAccountSyncStatus(
                    accountId = PortfolioAccountId(accountId),
                    isRefreshing = accountId in synchronization.refreshingAccountIds,
                    lastAttemptAt = sync?.lastAttemptAtEpochMillis
                        ?.let { Instant.fromEpochMilliseconds(it) },
                    lastSuccessfulFullSyncAt = sync?.lastSuccessfulFullSyncAtEpochMillis
                        ?.let { Instant.fromEpochMilliseconds(it) },
                    datasets = PortfolioDataset.entries.map { dataset ->
                        val state = datasetSync[accountId]
                            ?.firstOrNull { it.dataset == dataset.name }
                        PortfolioDatasetSyncStatus(
                            dataset = dataset,
                            lastSuccessfulSyncAt = state?.lastSuccessfulSyncAtEpochMillis
                                ?.let { Instant.fromEpochMilliseconds(it) },
                            failure = state?.failure?.let(PortfolioSyncFailure::valueOf),
                        )
                    },
                ),
            )
        },
    )
}
