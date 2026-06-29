package com.example.iposhare_v1.ui.portfolio

import com.example.iposhare_v1.domain.model.AccountPortfolio
import com.example.iposhare_v1.domain.model.PortfolioApplicationOutcome as DomainApplicationOutcome
import com.example.iposhare_v1.domain.model.PortfolioApplicationSource
import com.example.iposhare_v1.domain.model.PortfolioDataset
import com.example.iposhare_v1.domain.model.PortfolioSnapshot
import com.example.iposhare_v1.domain.model.PortfolioSyncFailure
import com.example.iposhare_v1.domain.model.SavedApplicant

internal fun toPortfolioUiState(
    applicants: List<SavedApplicant>,
    snapshot: PortfolioSnapshot,
    local: PortfolioLocalState,
): PortfolioUiState {
    val accountData = snapshot.accounts.associateBy { it.accountId.value }
    val accounts = applicants.map { applicant ->
        PortfolioAccountUiModel(
            id = applicant.id,
            displayName = applicant.name,
        )
    }
    if (accounts.isEmpty()) return PortfolioUiState(isSampleData = false)

    val accountIds = accounts.map { it.id }.toSet()
    val cachedAccounts = applicants.map { applicant ->
        accountData[applicant.id].toCachedAccount(applicant.id)
    }
    return PortfolioUiState(
        accounts = accounts,
        cachedAccounts = cachedAccounts,
        selectedAccountId = local.selectedAccountId?.takeIf { it in accountIds },
        applicationFilters = local.applicationFilters.validated(accountIds),
        holdingFilters = local.holdingFilters.validated(accountIds),
        applicationFilterDraft = local.applicationFilterDraft.validated(accountIds),
        holdingFilterDraft = local.holdingFilterDraft.validated(accountIds),
        activeSheet = local.activeSheet,
        isRefreshing = cachedAccounts.any { it.syncStatus.isRefreshing },
        refreshError = cachedAccounts.toRefreshError(),
        isSampleData = false,
    )
}

private fun AccountPortfolio?.toCachedAccount(
    accountId: String,
): PortfolioCachedAccountUiModel {
    val account = this
    return PortfolioCachedAccountUiModel(
        accountId = accountId,
        previousCloseValueMinor = account?.valuation?.valueAtPreviousClose?.minorUnits,
        lastTransactionValueMinor = account?.valuation?.valueAtLastTransactionPrice?.minorUnits,
        valuationHistory = account?.valuationHistory.orEmpty().map { valuation ->
            PortfolioCachedValuationUiModel(
                recordedAtEpochMillis = valuation.recordedAt.toEpochMilliseconds(),
                previousCloseValueMinor = valuation.valueAtPreviousClose.minorUnits,
                lastTransactionValueMinor = valuation.valueAtLastTransactionPrice.minorUnits,
            )
        },
        holdings = account?.holdings.orEmpty().map { holding ->
            PortfolioCachedHoldingUiModel(
                symbol = holding.symbol,
                companyName = holding.companyName,
                balanceUnits = holding.currentUnits,
                previousClosePriceMinor = holding.previousClosingPrice?.minorUnits,
                lastTransactionPriceMinor = holding.lastTransactionPrice?.minorUnits,
                previousCloseValueMinor = holding.valueAtPreviousClose?.minorUnits,
                lastTransactionValueMinor = holding.valueAtLastTransactionPrice?.minorUnits,
            )
        },
        transactions = account?.transactions.orEmpty().map { transaction ->
            PortfolioCachedTransactionUiModel(
                symbol = transaction.symbol,
                companyName = transaction.companyName,
                occurredAtEpochMillis = transaction.occurredAt.toEpochMilliseconds(),
                code = transaction.code,
                description = transaction.description,
                transactionUnits = transaction.transactionUnits,
                creditUnits = transaction.creditUnits,
                debitUnits = transaction.debitUnits,
                balanceAfterUnits = transaction.balanceAfterUnits,
            )
        },
        applications = account?.applications.orEmpty().map { application ->
            PortfolioCachedApplicationUiModel(
                source = application.id.source.toUiModel(),
                remoteId = application.id.remoteId,
                companyName = application.companyName,
                symbol = application.symbol,
                shareGroupName = application.shareGroupName,
                shareTypeName = application.shareTypeName,
                subGroupName = application.subGroupName,
                statusName = application.statusName,
                outcome = application.outcome.toUiModel(),
                detail = application.detail?.let { detail ->
                    PortfolioCachedApplicationDetailUiModel(
                        appliedAtEpochMillis = detail.appliedAt.toEpochMilliseconds(),
                        issueClosedAtEpochMillis = detail.issueClosedAt?.toEpochMilliseconds(),
                        appliedUnits = detail.appliedUnits,
                        receivedUnits = detail.receivedUnits,
                        amountMinor = detail.amount.minorUnits,
                        statusDescription = detail.statusDescription,
                        remarks = detail.remarks,
                        reason = detail.reason,
                    )
                },
            )
        },
        syncStatus = PortfolioAccountSyncUiModel(
            isRefreshing = account?.syncStatus?.isRefreshing == true,
            lastAttemptAtEpochMillis = account?.syncStatus?.lastAttemptAt?.toEpochMilliseconds(),
            lastSuccessfulFullSyncAtEpochMillis = account?.syncStatus
                ?.lastSuccessfulFullSyncAt
                ?.toEpochMilliseconds(),
            datasets = account?.syncStatus?.datasets.orEmpty().map { dataset ->
                PortfolioDatasetSyncUiModel(
                    dataset = dataset.dataset.toUiModel(),
                    lastSuccessfulSyncAtEpochMillis = dataset.lastSuccessfulSyncAt
                        ?.toEpochMilliseconds(),
                    failure = dataset.failure?.toUiModel(),
                )
            },
        ),
    )
}

private fun List<PortfolioCachedAccountUiModel>.toRefreshError(): PortfolioRefreshError? {
    val failures = flatMap { account ->
        account.syncStatus.datasets.mapNotNull { it.failure }
    }
    return when {
        failures.any {
            it == PortfolioSyncFailureUiModel.CredentialsUnavailable ||
                it == PortfolioSyncFailureUiModel.AuthenticationExpired
        } -> PortfolioRefreshError.AuthenticationFailed
        failures.isNotEmpty() -> PortfolioRefreshError.SyncFailed
        else -> null
    }
}

private fun PortfolioDataset.toUiModel(): PortfolioDatasetUiModel =
    PortfolioDatasetUiModel.valueOf(name)

private fun PortfolioSyncFailure.toUiModel(): PortfolioSyncFailureUiModel =
    PortfolioSyncFailureUiModel.valueOf(name)

private fun PortfolioApplicationSource.toUiModel(): PortfolioApplicationSourceUiModel =
    PortfolioApplicationSourceUiModel.valueOf(name)

private fun DomainApplicationOutcome.toUiModel(): PortfolioCachedApplicationOutcomeUiModel =
    PortfolioCachedApplicationOutcomeUiModel.valueOf(name)

private fun PortfolioApplicationFilters.validated(
    accountIds: Set<String>,
): PortfolioApplicationFilters = copy(
    accountId = accountId?.takeIf { it in accountIds },
)

private fun PortfolioHoldingFilters.validated(
    accountIds: Set<String>,
): PortfolioHoldingFilters = copy(
    accountId = accountId?.takeIf { it in accountIds },
)
