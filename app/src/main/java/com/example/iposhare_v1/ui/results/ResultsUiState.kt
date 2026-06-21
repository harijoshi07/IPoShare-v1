package com.example.iposhare_v1.ui.results

import com.example.iposhare_v1.domain.model.PublicIssue

internal data class ResultsUiState(
    val issues: List<PublicIssue> = emptyList(),
    val visibleIssues: List<PublicIssue> = emptyList(),
    val isCatalogReady: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = false,
    val refreshError: ResultsRefreshError? = null,
    val searchQuery: String = "",
    val statusFilter: ResultsStatusFilter = ResultsStatusFilter.All,
    val issueTypeFilter: ResultsIssueTypeFilter = ResultsIssueTypeFilter.All,
    val boid: String = "",
    val activeSavedAccount: SavedBoidAccount? = null,
    val saveLocally: Boolean = true,
    val saveLabel: String = "",
    val savedAccounts: List<SavedBoidAccount> = emptyList(),
    val selectedAccountIds: Set<String> = emptySet(),
    val accountEdit: SavedAccountEditUiState = SavedAccountEditUiState.Closed,
    val activeResultIssue: PublicIssue? = null,
    val singleCheck: SingleResultCheckUiState = SingleResultCheckUiState.Idle,
    val batchCheck: BatchResultCheckUiState = BatchResultCheckUiState.Idle,
    val cdscFlow: CdscFlowUiState = CdscFlowUiState.Idle,
)

internal sealed interface SavedAccountEditUiState {
    data object Closed : SavedAccountEditUiState

    data class Editing(
        val accountId: String,
        val boid: String,
        val label: String,
        val boidError: String? = null,
        val labelError: String? = null,
        val generalError: String? = null,
        val isSaving: Boolean = false,
    ) : SavedAccountEditUiState
}

internal sealed interface ResultsEffect {
    data class ShowSnackbar(val message: String) : ResultsEffect
}

internal enum class ResultsStatusFilter {
    All,
    Published,
    ExpectedSoon,
    Pending,
}

internal enum class ResultsIssueTypeFilter {
    All,
    Ipo,
    Fpo,
    RightShare,
    MutualFund,
    Debenture,
}

internal enum class ResultsRefreshError {
    CacheUnavailable,
    RefreshFailed,
}

internal sealed interface SingleResultCheckUiState {
    data object Idle : SingleResultCheckUiState
    data object Checking : SingleResultCheckUiState
    data class Allotted(val quantity: Long?) : SingleResultCheckUiState
    data object NotAllotted : SingleResultCheckUiState
    data object NotFound : SingleResultCheckUiState
    data class ConfirmCdscFallback(
        val reason: CdscFallbackReason,
    ) : SingleResultCheckUiState
}

internal enum class CdscFallbackReason {
    UnsupportedProvider,
    InvalidRequest,
    OfferingNotFound,
    AmbiguousOffering,
    Timeout,
    MalformedResponse,
    ProviderUnavailable,
    Unknown,
}

internal sealed interface CdscFlowUiState {
    data object Idle : CdscFlowUiState

    data class Selecting(
        val origin: CdscFlowOrigin,
        val savedAccounts: List<SavedBoidAccount>,
        val selectedIds: Set<String>,
        val manualBoid: String,
        val notice: CdscSelectionNotice? = null,
    ) : CdscFlowUiState {
        val canStart: Boolean =
            savedAccounts.any { account ->
                savedCdscSelectionId(account.id) in selectedIds
            } ||
                (
                    MANUAL_CDSC_SELECTION_ID in selectedIds &&
                        manualBoid.length == 16
                    )
    }

    data class Active(
        val origin: CdscFlowOrigin,
        val queue: List<CdscQueueAccount>,
        val currentIndex: Int,
        val request: CdscFallbackRequest,
        val outcome: CdscResultOutcome? = null,
    ) : CdscFlowUiState {
        val currentAccount: CdscQueueAccount = queue[currentIndex]
    }
}

internal enum class CdscSelectionNotice {
    SelectedAccountDeleted,
}

internal enum class CdscFlowOrigin {
    Single,
    Batch,
}

internal sealed interface BatchResultCheckUiState {
    data object Idle : BatchResultCheckUiState

    data class Checking(
        val currentIndex: Int,
        val totalCount: Int,
        val currentAccount: SavedBoidAccount,
        val completedResults: List<BatchResult>,
    ) : BatchResultCheckUiState

    data class Summary(
        val results: List<BatchResult>,
        val cancelled: Boolean,
    ) : BatchResultCheckUiState
}
