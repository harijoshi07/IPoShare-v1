package com.example.iposhare_v1.ui.issues

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iposhare_v1.ui.components.AppPullToRefresh
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun IssuesScreen(
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
) {
    val viewModel = koinViewModel<IssuesViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is IssuesEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.onIssuesEntered()
    }
    LaunchedEffect(viewModel, uiState.isOnline) {
        viewModel.onConnectivityChanged(uiState.isOnline)
    }
    DisposableEffect(Unit) {
        onDispose { onSearchActiveChange(false) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        IssuesContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onClearSearch = viewModel::clearSearch,
            onStatusFilterChange = viewModel::onStatusFilterChange,
            onRefresh = viewModel::refresh,
            onSearchActiveChange = onSearchActiveChange,
            modifier = Modifier.fillMaxSize(),
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }
}

@Composable
internal fun IssuesContent(
    uiState: IssuesUiState,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onStatusFilterChange: (IssuesStatusFilter) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
) {
    var searchActive by rememberSaveable { mutableStateOf(false) }
    val currentSearchActiveChange by rememberUpdatedState(onSearchActiveChange)

    fun exitSearch() {
        searchActive = false
        onClearSearch()
    }

    LaunchedEffect(searchActive) {
        currentSearchActiveChange(searchActive)
    }
    BackHandler(enabled = searchActive) { exitSearch() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (searchActive) {
            IssuesSearchTopBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                onBackClick = { exitSearch() },
            )
        } else {
            IssuesTopBar(
                openCount = uiState.openCount,
                upcomingCount = uiState.upcomingCount,
                onSearchClick = {
                    searchActive = true
                },
            )
            IssuesFilters(
                selectedFilter = uiState.statusFilter,
                onFilterSelected = onStatusFilterChange,
            )
        }
        AppPullToRefresh(
            isRefreshing = uiState.isRefreshing,
            enabled = !searchActive,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            IssuesList(uiState = uiState, searchActive = searchActive)
        }
    }
}

@Composable
private fun IssuesList(
    uiState: IssuesUiState,
    searchActive: Boolean,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = if (searchActive) 16.dp else 14.dp,
            end = 16.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val showLoading = uiState.issues.isEmpty() &&
            (uiState.isInitialLoading || uiState.isCatalogReady && uiState.isRefreshing)
        val showError = uiState.issues.isEmpty() &&
            uiState.refreshError != null &&
            !showLoading

        when {
            !uiState.isCatalogReady && !uiState.isInitialLoading -> Unit
            showLoading -> item {
                IssuesCatalogMessage("Loading public issues…", isLoading = true)
            }
            showError -> item {
                IssuesCatalogMessage(
                    "Could not load public issues. Check your connection and reopen Issues.",
                    isLoading = false,
                )
            }
            uiState.visibleIssues.isEmpty() -> item {
                IssuesEmptyMessage(searchActive = searchActive)
            }
            else -> items(
                items = uiState.visibleIssues,
                key = IssueCardModel::providerId,
            ) { issue ->
                IssueCard(issue = issue)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IssuesContentPreview() {
    IpoSharev1Theme {
        IssuesContent(
            uiState = IssuesUiState(
                issues = PreviewIssues,
                visibleIssues = PreviewIssues,
                openCount = 1,
                upcomingCount = 1,
                isCatalogReady = true,
            ),
            onSearchQueryChange = {},
            onClearSearch = {},
            onStatusFilterChange = {},
            onRefresh = {},
        )
    }
}
