package com.example.iposhare_v1.ui.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.model.SavedApplicant
import com.example.iposhare_v1.domain.repository.ApplicantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

internal class PortfolioViewModel(
    applicantRepository: ApplicantRepository,
) : ViewModel() {
    private val localState = MutableStateFlow(PortfolioLocalState())

    val uiState: StateFlow<PortfolioUiState> = combine(
        applicantRepository.observeApplicants(),
        localState,
    ) { applicants, local ->
        applicants.toPortfolioUiState(local)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PortfolioUiState(),
    )

    fun selectHomeAccount(accountId: String?) {
        localState.update { it.copy(selectedAccountId = accountId) }
    }

    fun openApplicationFilters() {
        localState.update {
            it.copy(
                applicationFilterDraft = it.applicationFilters,
                activeSheet = PortfolioSheet.ApplicationFilters,
            )
        }
    }

    fun selectApplicationFilterAccount(accountId: String?) {
        localState.update {
            it.copy(applicationFilterDraft = it.applicationFilterDraft.copy(accountId = accountId))
        }
    }

    fun selectApplicationOutcome(outcome: PortfolioApplicationOutcome?) {
        localState.update {
            it.copy(applicationFilterDraft = it.applicationFilterDraft.copy(outcome = outcome))
        }
    }

    fun resetApplicationFilterDraft() {
        localState.update { it.copy(applicationFilterDraft = PortfolioApplicationFilters()) }
    }

    fun applyApplicationFilters() {
        localState.update {
            it.copy(
                applicationFilters = it.applicationFilterDraft,
                activeSheet = null,
            )
        }
    }

    fun openHoldingFilters() {
        localState.update {
            it.copy(
                holdingFilterDraft = it.holdingFilters,
                activeSheet = PortfolioSheet.HoldingFilters,
            )
        }
    }

    fun selectHoldingFilterAccount(accountId: String?) {
        localState.update {
            it.copy(holdingFilterDraft = it.holdingFilterDraft.copy(accountId = accountId))
        }
    }

    fun selectHoldingSort(sort: PortfolioHoldingSort) {
        localState.update {
            it.copy(holdingFilterDraft = it.holdingFilterDraft.copy(sort = sort))
        }
    }

    fun resetHoldingFilterDraft() {
        localState.update { it.copy(holdingFilterDraft = PortfolioHoldingFilters()) }
    }

    fun applyHoldingFilters() {
        localState.update {
            it.copy(
                holdingFilters = it.holdingFilterDraft,
                activeSheet = null,
            )
        }
    }

    fun dismissFilterSheet() {
        localState.update { it.copy(activeSheet = null) }
    }
}

private data class PortfolioLocalState(
    val selectedAccountId: String? = null,
    val applicationFilters: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilters: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val applicationFilterDraft: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilterDraft: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val activeSheet: PortfolioSheet? = null,
)

private fun List<SavedApplicant>.toPortfolioUiState(
    local: PortfolioLocalState,
): PortfolioUiState {
    val accounts = map { applicant ->
        PortfolioAccountUiModel(
            id = applicant.id,
            displayName = applicant.name,
        )
    }
    if (accounts.isEmpty()) return PortfolioUiState()

    val accountIds = accounts.map { it.id }.toSet()
    val selectedAccountId = local.selectedAccountId?.takeIf { it in accountIds }
    val applicationFilters = local.applicationFilters.validated(accountIds)
    val holdingFilters = local.holdingFilters.validated(accountIds)
    val applicationDraft = local.applicationFilterDraft.validated(accountIds)
    val holdingDraft = local.holdingFilterDraft.validated(accountIds)
    val allState = portfolioSampleState(accounts = accounts)
    val homeState = portfolioSampleState(
        accounts = accounts,
        selectedAccountId = selectedAccountId,
    )
    val filteredApplications = allState.applications.filter { application ->
        (applicationFilters.accountId == null ||
            application.accountId == applicationFilters.accountId) &&
            (applicationFilters.outcome == null ||
                application.outcome == applicationFilters.outcome)
    }
    val accountHoldings = allState.holdings.filter { holding ->
        holdingFilters.accountId == null || holding.accountId == holdingFilters.accountId
    }
    val filteredHoldings = when (holdingFilters.sort) {
        PortfolioHoldingSort.ValueHighToLow ->
            accountHoldings.sortedByDescending {
                it.lastTransactionValue.numericPortfolioValue()
            }
        PortfolioHoldingSort.ValueLowToHigh ->
            accountHoldings.sortedBy {
                it.lastTransactionValue.numericPortfolioValue()
            }
    }
    val holdingApplications = allState.applications.filter { application ->
        holdingFilters.accountId == null || application.accountId == holdingFilters.accountId
    }

    return homeState.copy(
        filteredApplications = filteredApplications,
        filteredHoldings = filteredHoldings,
        holdingSummary = portfolioSummary(accountHoldings, holdingApplications),
        applicationFilters = applicationFilters,
        holdingFilters = holdingFilters,
        applicationFilterDraft = applicationDraft,
        holdingFilterDraft = holdingDraft,
        activeSheet = local.activeSheet,
    )
}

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
