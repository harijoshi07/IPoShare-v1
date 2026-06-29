package com.example.iposhare_v1.ui.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.model.PortfolioAccountId
import com.example.iposhare_v1.domain.model.PortfolioRefreshPolicy
import com.example.iposhare_v1.domain.repository.ApplicantRepository
import com.example.iposhare_v1.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class PortfolioViewModel(
    applicantRepository: ApplicantRepository,
    private val portfolioRepository: PortfolioRepository,
) : ViewModel() {
    private val localState = MutableStateFlow(PortfolioLocalState())
    private val applicants = applicantRepository.observeApplicants().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    val uiState: StateFlow<PortfolioUiState> = combine(
        applicants,
        portfolioRepository.observePortfolio(),
        localState,
    ) { savedApplicants, snapshot, local ->
        toPortfolioUiState(savedApplicants, snapshot, local)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PortfolioUiState(isSampleData = false),
    )

    init {
        viewModelScope.launch {
            applicants
                .map { savedApplicants ->
                    savedApplicants.map { PortfolioAccountId(it.id) }
                }
                .distinctUntilChanged()
                .collect { accountIds ->
                    if (accountIds.isNotEmpty()) {
                        portfolioRepository.refresh(
                            accountIds = accountIds,
                            policy = PortfolioRefreshPolicy.IfStale(),
                        )
                    }
                }
        }
    }

    fun refresh() {
        val accountIds = uiState.value.accounts.map { PortfolioAccountId(it.id) }
        if (accountIds.isEmpty()) return
        viewModelScope.launch {
            portfolioRepository.refresh(accountIds, PortfolioRefreshPolicy.Force)
        }
    }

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

internal data class PortfolioLocalState(
    val selectedAccountId: String? = null,
    val applicationFilters: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilters: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val applicationFilterDraft: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilterDraft: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val activeSheet: PortfolioSheet? = null,
)
