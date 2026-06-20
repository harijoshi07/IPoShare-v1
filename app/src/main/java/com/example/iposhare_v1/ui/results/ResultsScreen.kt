package com.example.iposhare_v1.ui.results

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme
import kotlinx.coroutines.delay

@Composable
internal fun ResultsContent(
    uiState: ResultsUiState,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onApplyFilters: (ResultsStatusFilter, ResultsIssueTypeFilter) -> Unit,
    onBoidChange: (String) -> Unit,
    onSaveLocallyChange: (Boolean) -> Unit,
    onSelectAllSavedAccounts: () -> Unit,
    onClearSavedAccountSelection: () -> Unit,
    onSavedAccountToggle: (String) -> Unit,
    onUseSavedAccount: (String) -> Boolean,
    onPrepareForAnotherBoid: () -> Unit,
    onSaveSuccessfulBoid: () -> Unit,
    onOpenResultCheck: (String) -> Unit,
    onCloseResultCheck: () -> Unit,
    onCheckSingleResult: () -> Unit,
    onCancelSingleResult: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
    onResultCheckSheetActiveChange: (Boolean) -> Unit = {},
    onCdscFallbackRequested: (String) -> Unit = {},
) {
    var searchActive by rememberSaveable { mutableStateOf(false) }
    var filterSheetVisible by rememberSaveable { mutableStateOf(false) }
    var draftStatus by rememberSaveable { mutableStateOf(ResultFilters.first()) }
    var draftIssueType by rememberSaveable { mutableStateOf(ResultIssueTypeFilters.first()) }
    var resultSheetState by rememberSaveable { mutableStateOf<ResultCheckSheetState?>(null) }
    var captcha by rememberSaveable { mutableStateOf("") }
    var checkAttempt by rememberSaveable { mutableStateOf(0) }
    var batchRetryResolved by rememberSaveable { mutableStateOf(false) }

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

        onOpenResultCheck(result.providerId)
        onSelectAllSavedAccounts()
        resultSheetState = if (uiState.savedAccounts.isEmpty()) {
            ResultCheckSheetState.BoidInput
        } else {
            ResultCheckSheetState.SavedAccounts
        }
        captcha = ""
        batchRetryResolved = false
        onResultCheckSheetActiveChange(true)
    }
    fun closeResultCheckSheet() {
        resultSheetState = null
        captcha = ""
        onClearSavedAccountSelection()
        onCloseResultCheck()
        batchRetryResolved = false
        onResultCheckSheetActiveChange(false)
    }
    fun startBatchChecking() {
        if (uiState.selectedAccountIds.isEmpty()) return

        checkAttempt += 1
        resultSheetState = ResultCheckSheetState.BatchChecking
    }

    BackHandler(enabled = searchActive) {
        exitSearch()
    }
    BackHandler(enabled = filterSheetVisible && !searchActive) {
        closeFilterSheet()
    }
    BackHandler(enabled = resultSheetState != null && !searchActive) {
        closeResultCheckSheet()
    }

    LaunchedEffect(resultSheetState, checkAttempt) {
        if (resultSheetState == ResultCheckSheetState.BatchChecking) {
            delay(1_200)
            resultSheetState = ResultCheckSheetState.BatchSummary
        }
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
                    (uiState.isInitialLoading || uiState.isRefreshing)
                val showCatalogError = uiState.issues.isEmpty() &&
                    uiState.refreshError != null &&
                    !showCatalogLoading
                if (showCatalogLoading) {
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
        if (filterSheetVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x571F1C18))
                    .clickable(onClick = { closeFilterSheet() }),
            )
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
        val activeResultSheetState = uiState.singleCheck.toSheetState() ?: resultSheetState
        if (selectedResult != null && activeResultSheetState != null) {
            val displayedBoid = uiState.activeSavedBoidEnding ?: uiState.boid
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x571F1C18))
                    .clickable(onClick = { closeResultCheckSheet() }),
            )
            ResultCheckSheet(
                state = activeResultSheetState,
                result = selectedResult,
                boid = displayedBoid,
                captcha = captcha,
                saveLocally = uiState.saveLocally,
                savedAccounts = uiState.savedAccounts,
                selectedAccountIds = uiState.selectedAccountIds,
                batchRetryResolved = batchRetryResolved,
                allottedQuantity = (uiState.singleCheck as? SingleResultCheckUiState.Allotted)
                    ?.quantity,
                fallbackReason = (
                    uiState.singleCheck as? SingleResultCheckUiState.ConfirmCdscFallback
                    )?.reason,
                onBoidChange = onBoidChange,
                onCaptchaChange = { captcha = it },
                onSaveLocallyChange = onSaveLocallyChange,
                onSavedAccountToggle = onSavedAccountToggle,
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
                            onCdscFallbackRequested(displayedBoid)
                            closeResultCheckSheet()
                        }
                        ResultCheckSheetState.SavedAccounts -> {
                            if (uiState.selectedAccountIds.size == 1) {
                                val accountId = uiState.selectedAccountIds.first()
                                if (onUseSavedAccount(accountId)) {
                                    onCheckSingleResult()
                                }
                            } else {
                                startBatchChecking()
                            }
                        }
                        ResultCheckSheetState.BatchSummary -> closeResultCheckSheet()
                        ResultCheckSheetState.BatchCaptcha -> {
                            batchRetryResolved = true
                            captcha = ""
                            startBatchChecking()
                        }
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
                            captcha = ""
                            resultSheetState = ResultCheckSheetState.BoidInput
                        }
                        ResultCheckSheetState.SavedAccounts -> {
                            onPrepareForAnotherBoid()
                            resultSheetState = ResultCheckSheetState.BoidInput
                        }
                        ResultCheckSheetState.BatchSummary -> {
                            if (batchRetryResolved) {
                                onSelectAllSavedAccounts()
                                resultSheetState = ResultCheckSheetState.SavedAccounts
                            } else {
                                captcha = ""
                                resultSheetState = ResultCheckSheetState.BatchCaptcha
                            }
                        }
                        ResultCheckSheetState.ConfirmCdscFallback,
                        ResultCheckSheetState.BoidInput,
                        ResultCheckSheetState.BatchChecking,
                        ResultCheckSheetState.BatchCaptcha -> closeResultCheckSheet()
                        ResultCheckSheetState.Checking -> {
                            onCancelSingleResult()
                            closeResultCheckSheet()
                        }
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
            onSelectAllSavedAccounts = {},
            onClearSavedAccountSelection = {},
            onSavedAccountToggle = {},
            onUseSavedAccount = { false },
            onPrepareForAnotherBoid = {},
            onSaveSuccessfulBoid = {},
            onOpenResultCheck = {},
            onCloseResultCheck = {},
            onCheckSingleResult = {},
            onCancelSingleResult = {},
        )
    }
}
