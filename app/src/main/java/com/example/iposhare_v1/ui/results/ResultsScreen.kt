package com.example.iposhare_v1.ui.results

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.components.AppModalScrim
import com.example.iposhare_v1.ui.components.AppPullToRefresh
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
internal fun ResultsContent(
    uiState: ResultsUiState,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onApplyFilters: (ResultsStatusFilter, ResultsIssueTypeFilter) -> Unit,
    onBoidChange: (String) -> Unit,
    onSaveLocallyChange: (Boolean) -> Unit,
    onSaveLabelChange: (String) -> Unit,
    onSelectAllSavedAccounts: () -> Unit,
    onClearSavedAccountSelection: () -> Unit,
    onSavedAccountToggle: (String) -> Unit,
    onEditSavedAccount: (String) -> Unit,
    onSavedAccountEditBoidChange: (String) -> Unit,
    onSavedAccountEditLabelChange: (String) -> Unit,
    onSaveSavedAccountEdit: () -> Unit,
    onDismissSavedAccountEdit: () -> Unit,
    onDeleteSavedAccount: (String) -> Unit,
    onUseSavedAccount: (String) -> Boolean,
    onPrepareForAnotherBoid: () -> Unit,
    onSaveSuccessfulBoid: () -> Unit,
    onOpenResultCheck: (String) -> Boolean,
    onCloseResultCheck: () -> Unit,
    onCheckSingleResult: () -> Unit,
    onCancelSingleResult: () -> Unit,
    onCheckSelectedSavedBoids: () -> Unit,
    onCancelBatchCheck: () -> Unit,
    onResetBatchCheck: () -> Unit,
    onBatchCdscFallbackRequested: () -> Unit,
    onRefresh: () -> Unit,
    cdscFallbackActive: Boolean,
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
    onResultCheckSheetActiveChange: (Boolean) -> Unit = {},
    onCdscFallbackRequested: () -> Unit = {},
) {
    var searchActive by rememberSaveable { mutableStateOf(false) }
    var filterSheetVisible by rememberSaveable { mutableStateOf(false) }
    var draftStatus by rememberSaveable { mutableStateOf(ResultFilters.first()) }
    var draftIssueType by rememberSaveable { mutableStateOf(ResultIssueTypeFilters.first()) }
    var resultSheetState by rememberSaveable { mutableStateOf<ResultCheckSheetState?>(null) }

    fun exitSearch() {
        searchActive = false
        onClearSearch()
        onSearchActiveChange(false)
    }
    fun openFilterSheet() {
        draftStatus = uiState.statusFilter.toLabel()
        draftIssueType = uiState.issueTypeFilter.toLabel()
        filterSheetVisible = true
        onFilterSheetActiveChange(true)
    }
    fun closeFilterSheet() {
        filterSheetVisible = false
        onFilterSheetActiveChange(false)
    }
    fun openResultCheckSheet(result: ResultIssue) {
        if (result.tone != ResultTone.Published) return

        if (!onOpenResultCheck(result.providerId)) return
        onSelectAllSavedAccounts()
        resultSheetState = if (uiState.savedAccounts.isEmpty()) {
            ResultCheckSheetState.BoidInput
        } else {
            ResultCheckSheetState.SavedAccounts
        }
        onResultCheckSheetActiveChange(true)
    }
    fun closeResultCheckSheet() {
        resultSheetState = null
        onClearSavedAccountSelection()
        onCloseResultCheck()
        onResultCheckSheetActiveChange(false)
    }

    BackHandler(enabled = searchActive) {
        exitSearch()
    }
    BackHandler(enabled = filterSheetVisible && !searchActive) {
        closeFilterSheet()
    }
    BackHandler(enabled = resultSheetState != null && !searchActive && !cdscFallbackActive) {
        closeResultCheckSheet()
    }

    val visibleResults = uiState.visibleIssues.map { issue -> issue.toResultIssue() }
    val subtitle = resultsSubtitle(
        count = visibleResults.size,
        statusFilter = uiState.statusFilter.toLabel(),
        issueTypeFilter = uiState.issueTypeFilter.toLabel(),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (searchActive) {
                ResultsSearchTopBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onBackClick = { exitSearch() },
                )
            } else {
                ResultsTopBar(
                    subtitle = subtitle,
                    onSearchClick = {
                        searchActive = true
                        onSearchActiveChange(true)
                    },
                    onFilterClick = { openFilterSheet() },
                )
            }
            if (!searchActive) {
                ResultsFilters(
                    selectedStatus = uiState.statusFilter.toLabel(),
                    onStatusSelected = { label ->
                        onApplyFilters(label.toStatusFilter(), uiState.issueTypeFilter)
                    },
                )
            }
            AppPullToRefresh(
                isRefreshing = uiState.isRefreshing,
                enabled = !searchActive &&
                    !filterSheetVisible &&
                    resultSheetState == null &&
                    !cdscFallbackActive,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = if (searchActive) 16.dp else 14.dp,
                        end = 16.dp,
                        bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val showCatalogLoading = uiState.issues.isEmpty() &&
                        (
                            uiState.isInitialLoading ||
                                (uiState.isCatalogReady && uiState.isRefreshing)
                            )
                    val showCatalogError = uiState.issues.isEmpty() &&
                        uiState.refreshError != null &&
                        !showCatalogLoading
                    if (!uiState.isCatalogReady && !uiState.isInitialLoading) {
                        // Wait briefly for Room before showing an empty-cache loading state.
                    } else if (showCatalogLoading) {
                        item {
                            ResultsCatalogMessage(
                                message = "Loading public issues…",
                                isLoading = true,
                            )
                        }
                    } else if (showCatalogError) {
                        item {
                            ResultsCatalogMessage(
                                message = "Could not load public issues. Check your connection and reopen Results.",
                                isLoading = false,
                            )
                        }
                    } else if (searchActive && uiState.searchQuery.isBlank()) {
                        // Empty search canvas: the active field is enough guidance.
                    } else if (visibleResults.isEmpty()) {
                        item { EmptySearchResult() }
                    } else {
                        items(
                            items = visibleResults,
                            key = ResultIssue::providerId,
                        ) { result ->
                            ResultIssueCard(
                                result = result,
                                onActionClick = { openResultCheckSheet(result) },
                            )
                        }
                    }
                }
            }
        }
        if (filterSheetVisible) {
            AppModalScrim(onDismiss = { closeFilterSheet() })
            ResultsFilterSheet(
                selectedStatus = draftStatus,
                selectedIssueType = draftIssueType,
                onStatusSelected = { draftStatus = it },
                onIssueTypeSelected = { draftIssueType = it },
                onResetClick = {
                    draftStatus = ResultFilters.first()
                    draftIssueType = ResultIssueTypeFilters.first()
                },
                onApplyClick = {
                    onApplyFilters(
                        draftStatus.toStatusFilter(),
                        draftIssueType.toIssueTypeFilter(),
                    )
                    closeFilterSheet()
                },
                onCloseClick = { closeFilterSheet() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            )
        }
        val selectedResult = uiState.activeResultIssue?.toResultIssue()
        val activeResultSheetState = uiState.singleCheck.toSheetState()
            ?: uiState.batchCheck.toSheetState()
            ?: resultSheetState
        if (!cdscFallbackActive && selectedResult != null && activeResultSheetState != null) {
            val displayedBoid = uiState.activeSavedAccount?.ending ?: uiState.boid
            AppModalScrim(onDismiss = { closeResultCheckSheet() })
            ResultCheckSheet(
                state = activeResultSheetState,
                result = selectedResult,
                boid = displayedBoid,
                activeSavedAccount = uiState.activeSavedAccount,
                saveLocally = uiState.saveLocally,
                saveLabel = uiState.saveLabel,
                savedAccounts = uiState.savedAccounts,
                selectedAccountIds = uiState.selectedAccountIds,
                accountEdit = uiState.accountEdit,
                batchCheck = uiState.batchCheck,
                allottedQuantity = (uiState.singleCheck as? SingleResultCheckUiState.Allotted)
                    ?.quantity,
                fallbackReason = (
                    uiState.singleCheck as? SingleResultCheckUiState.ConfirmCdscFallback
                    )?.reason,
                onBoidChange = onBoidChange,
                onSaveLocallyChange = onSaveLocallyChange,
                onSaveLabelChange = onSaveLabelChange,
                onSavedAccountToggle = onSavedAccountToggle,
                onEditSavedAccount = onEditSavedAccount,
                onSavedAccountEditBoidChange = onSavedAccountEditBoidChange,
                onSavedAccountEditLabelChange = onSavedAccountEditLabelChange,
                onSaveSavedAccountEdit = onSaveSavedAccountEdit,
                onDismissSavedAccountEdit = onDismissSavedAccountEdit,
                onDeleteSavedAccount = onDeleteSavedAccount,
                onPrimaryClick = {
                    when (activeResultSheetState) {
                        ResultCheckSheetState.BoidInput -> onCheckSingleResult()
                        ResultCheckSheetState.Allotted,
                        ResultCheckSheetState.NotAllotted,
                        ResultCheckSheetState.NotFound -> {
                            onSaveSuccessfulBoid()
                            closeResultCheckSheet()
                        }
                        ResultCheckSheetState.ConfirmCdscFallback -> {
                            onCdscFallbackRequested()
                        }
                        ResultCheckSheetState.SavedAccounts -> {
                            if (uiState.selectedAccountIds.size == 1) {
                                val accountId = uiState.selectedAccountIds.first()
                                if (onUseSavedAccount(accountId)) {
                                    onCheckSingleResult()
                                }
                            } else {
                                onCheckSelectedSavedBoids()
                            }
                        }
                        ResultCheckSheetState.BatchSummary -> closeResultCheckSheet()
                        ResultCheckSheetState.Checking,
                        ResultCheckSheetState.BatchChecking -> Unit
                    }
                },
                onSecondaryClick = {
                    when (activeResultSheetState) {
                        ResultCheckSheetState.Allotted,
                        ResultCheckSheetState.NotAllotted,
                        ResultCheckSheetState.NotFound -> {
                            onSaveSuccessfulBoid()
                            onPrepareForAnotherBoid()
                            resultSheetState = ResultCheckSheetState.BoidInput
                        }
                        ResultCheckSheetState.SavedAccounts -> {
                            onPrepareForAnotherBoid()
                            resultSheetState = ResultCheckSheetState.BoidInput
                        }
                        ResultCheckSheetState.BatchSummary -> {
                            val summary = uiState.batchCheck as? BatchResultCheckUiState.Summary
                            if (summary?.results?.any {
                                    result -> result.tone == BatchResultTone.Unresolved
                                } == true
                            ) {
                                onBatchCdscFallbackRequested()
                            } else {
                                onResetBatchCheck()
                                onSelectAllSavedAccounts()
                                resultSheetState = ResultCheckSheetState.SavedAccounts
                            }
                        }
                        ResultCheckSheetState.ConfirmCdscFallback,
                        ResultCheckSheetState.BoidInput -> closeResultCheckSheet()
                        ResultCheckSheetState.Checking -> {
                            onCancelSingleResult()
                            closeResultCheckSheet()
                        }
                        ResultCheckSheetState.BatchChecking -> onCancelBatchCheck()
                    }
                },
                onCloseClick = { closeResultCheckSheet() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            )
        }
    }
}

private fun resultsSubtitle(
    count: Int,
    statusFilter: String,
    issueTypeFilter: String,
): String {
    if (statusFilter == "All" && issueTypeFilter == "All types") {
        return "$count closed issues"
    }

    val statusLabel = when (statusFilter) {
        "All" -> null
        "Expected soon" -> "expected soon"
        else -> statusFilter.lowercase()
    }
    val typeLabel = when (issueTypeFilter) {
        "All types" -> null
        else -> issueTypeFilter.lowercase()
    }

    return listOfNotNull(count.toString(), statusLabel, typeLabel).joinToString(" ")
}

private fun SingleResultCheckUiState.toSheetState(): ResultCheckSheetState? = when (this) {
    SingleResultCheckUiState.Idle -> null
    SingleResultCheckUiState.Checking -> ResultCheckSheetState.Checking
    is SingleResultCheckUiState.Allotted -> ResultCheckSheetState.Allotted
    SingleResultCheckUiState.NotAllotted -> ResultCheckSheetState.NotAllotted
    SingleResultCheckUiState.NotFound -> ResultCheckSheetState.NotFound
    is SingleResultCheckUiState.ConfirmCdscFallback ->
        ResultCheckSheetState.ConfirmCdscFallback
}

private fun BatchResultCheckUiState.toSheetState(): ResultCheckSheetState? = when (this) {
    BatchResultCheckUiState.Idle -> null
    is BatchResultCheckUiState.Checking -> ResultCheckSheetState.BatchChecking
    is BatchResultCheckUiState.Summary -> ResultCheckSheetState.BatchSummary
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    IpoSharev1Theme {
        ResultsContent(
            uiState = ResultsUiState(isInitialLoading = false),
            onSearchQueryChange = {},
            onClearSearch = {},
            onApplyFilters = { _, _ -> },
            onBoidChange = {},
            onSaveLocallyChange = {},
            onSaveLabelChange = {},
            onSelectAllSavedAccounts = {},
            onClearSavedAccountSelection = {},
            onSavedAccountToggle = {},
            onEditSavedAccount = {},
            onSavedAccountEditBoidChange = {},
            onSavedAccountEditLabelChange = {},
            onSaveSavedAccountEdit = {},
            onDismissSavedAccountEdit = {},
            onDeleteSavedAccount = {},
            onUseSavedAccount = { false },
            onPrepareForAnotherBoid = {},
            onSaveSuccessfulBoid = {},
            onOpenResultCheck = { true },
            onCloseResultCheck = {},
            onCheckSingleResult = {},
            onCancelSingleResult = {},
            onCheckSelectedSavedBoids = {},
            onCancelBatchCheck = {},
            onResetBatchCheck = {},
            onBatchCdscFallbackRequested = {},
            onRefresh = {},
            cdscFallbackActive = false,
        )
    }
}
