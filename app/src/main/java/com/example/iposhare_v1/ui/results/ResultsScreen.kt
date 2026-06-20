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
import androidx.compose.runtime.remember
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
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
    onResultCheckSheetActiveChange: (Boolean) -> Unit = {},
) {
    var searchActive by rememberSaveable { mutableStateOf(false) }
    var filterSheetVisible by rememberSaveable { mutableStateOf(false) }
    var draftStatus by rememberSaveable { mutableStateOf(ResultFilters.first()) }
    var draftIssueType by rememberSaveable { mutableStateOf(ResultIssueTypeFilters.first()) }
    var resultSheetState by rememberSaveable { mutableStateOf<ResultCheckSheetState?>(null) }
    var selectedResultId by rememberSaveable { mutableStateOf<String?>(null) }
    var boid by rememberSaveable { mutableStateOf("1301450000123456") }
    var captcha by rememberSaveable { mutableStateOf("") }
    var saveLocally by rememberSaveable { mutableStateOf(true) }
    var checkAttempt by rememberSaveable { mutableStateOf(0) }
    var nextOutcomeIndex by rememberSaveable { mutableStateOf(0) }
    var pendingOutcomeIndex by rememberSaveable { mutableStateOf(0) }
    var savedAccounts by remember { mutableStateOf(emptyList<SavedBoid>()) }
    var selectedAccountEndings by remember { mutableStateOf(emptySet<String>()) }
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

        selectedResultId = result.providerId
        selectedAccountEndings = savedAccounts.map { it.ending }.toSet()
        resultSheetState = if (savedAccounts.isEmpty()) {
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
        selectedResultId = null
        captcha = ""
        selectedAccountEndings = emptySet()
        batchRetryResolved = false
        onResultCheckSheetActiveChange(false)
    }
    fun saveCurrentBoid() {
        if (!saveLocally || boid.length < 4) return

        val ending = boid.takeLast(4)
        if (savedAccounts.none { it.ending == ending }) {
            savedAccounts = savedAccounts + SavedBoid(ending = ending)
        }
    }
    fun startChecking() {
        pendingOutcomeIndex = nextOutcomeIndex
        nextOutcomeIndex = (nextOutcomeIndex + 1) % ResultOutcomeStates.size
        checkAttempt += 1
        resultSheetState = ResultCheckSheetState.Checking
    }
    fun startBatchChecking() {
        if (selectedAccountEndings.isEmpty()) return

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
        if (resultSheetState == ResultCheckSheetState.Checking) {
            delay(900)
            resultSheetState = ResultOutcomeStates[pendingOutcomeIndex]
        } else if (resultSheetState == ResultCheckSheetState.BatchChecking) {
            delay(1_200)
            resultSheetState = ResultCheckSheetState.BatchSummary
        }
    }

    val allResults = uiState.issues.map { issue -> issue.toResultIssue() }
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
        val selectedResult = allResults.firstOrNull { result ->
            result.providerId == selectedResultId
        }
        val activeResultSheetState = resultSheetState
        if (selectedResult != null && activeResultSheetState != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x571F1C18))
                    .clickable(onClick = { closeResultCheckSheet() }),
            )
            ResultCheckSheet(
                state = activeResultSheetState,
                result = selectedResult,
                boid = boid,
                captcha = captcha,
                saveLocally = saveLocally,
                savedAccounts = savedAccounts,
                selectedAccountEndings = selectedAccountEndings,
                batchRetryResolved = batchRetryResolved,
                onBoidChange = { boid = it },
                onCaptchaChange = { captcha = it },
                onSaveLocallyChange = { saveLocally = it },
                onSavedAccountToggle = { ending ->
                    selectedAccountEndings = if (ending in selectedAccountEndings) {
                        selectedAccountEndings - ending
                    } else {
                        selectedAccountEndings + ending
                    }
                },
                onPrimaryClick = {
                    when (activeResultSheetState) {
                        ResultCheckSheetState.BoidInput,
                        ResultCheckSheetState.CaptchaRequired -> startChecking()
                        ResultCheckSheetState.SourceUnavailable -> startChecking()
                        ResultCheckSheetState.Allotted,
                        ResultCheckSheetState.NotAllotted -> {
                            saveCurrentBoid()
                            closeResultCheckSheet()
                        }
                        ResultCheckSheetState.SavedAccounts -> {
                            if (savedAccounts.size == 1) {
                                val account = savedAccounts.first()
                                if (account.ending in selectedAccountEndings) {
                                    boid = account.ending
                                    startChecking()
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
                        ResultCheckSheetState.CaptchaRequired -> captcha = ""
                        ResultCheckSheetState.Allotted,
                        ResultCheckSheetState.NotAllotted -> {
                            saveCurrentBoid()
                            boid = ""
                            captcha = ""
                            resultSheetState = ResultCheckSheetState.BoidInput
                        }
                        ResultCheckSheetState.SavedAccounts -> {
                            boid = ""
                            saveLocally = true
                            resultSheetState = ResultCheckSheetState.BoidInput
                        }
                        ResultCheckSheetState.BatchSummary -> {
                            if (batchRetryResolved) {
                                selectedAccountEndings = savedAccounts.map { it.ending }.toSet()
                                resultSheetState = ResultCheckSheetState.SavedAccounts
                            } else {
                                captcha = ""
                                resultSheetState = ResultCheckSheetState.BatchCaptcha
                            }
                        }
                        ResultCheckSheetState.SourceUnavailable,
                        ResultCheckSheetState.BoidInput,
                        ResultCheckSheetState.Checking,
                        ResultCheckSheetState.BatchChecking,
                        ResultCheckSheetState.BatchCaptcha -> closeResultCheckSheet()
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

private val ResultOutcomeStates = listOf(
    ResultCheckSheetState.Allotted,
    ResultCheckSheetState.NotAllotted,
    ResultCheckSheetState.SourceUnavailable,
)

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    IpoSharev1Theme {
        ResultsContent(
            uiState = ResultsUiState(isInitialLoading = false),
            onSearchQueryChange = {},
            onClearSearch = {},
            onApplyFilters = { _, _ -> },
        )
    }
}
