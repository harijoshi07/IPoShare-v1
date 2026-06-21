package com.example.iposhare_v1.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardScreen(
    onIssuesClick: () -> Unit,
    onResultsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<DashboardViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DashboardEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.onDashboardEntered()
    }
    LaunchedEffect(viewModel, uiState.isOnline) {
        viewModel.onConnectivityChanged(uiState.isOnline)
    }

    Box(modifier = modifier.fillMaxSize()) {
        DashboardContent(
            uiState = uiState,
            onIssuesClick = onIssuesClick,
            onResultsClick = onResultsClick,
            onRefresh = viewModel::refresh,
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
internal fun DashboardContent(
    uiState: DashboardUiState,
    onIssuesClick: () -> Unit,
    onResultsClick: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        DashboardTopBar(
            isRefreshing = uiState.isRefreshing || uiState.isInitialLoading,
            onRefresh = onRefresh,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            item {
                LatestEventCard(
                    hero = uiState.hero,
                    onIssuesClick = onIssuesClick,
                    onResultsClick = onResultsClick,
                )
            }
            item {
                SummaryStrip(
                    openCount = uiState.openCount,
                    recentResultCount = uiState.recentResultCount,
                    applicantCount = uiState.applicantCount,
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            item {
                FeatureList(
                    features = uiState.features,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    IpoSharev1Theme {
        DashboardContent(
            uiState = DashboardUiState(
                hero = DashboardHero(
                    eyebrow = "Latest result",
                    title = "Mabilung Energy result published",
                    description = "Check the published result or browse 2 issues still open.",
                    primaryAction = DashboardHeroAction.Results,
                    secondaryAction = DashboardHeroAction.Issues,
                ),
                openCount = 2,
                recentResultCount = 1,
                features = dashboardFeatures(
                    openCount = 2,
                    recentResultCount = 1,
                    applicantCount = 0,
                ),
                isCatalogReady = true,
            ),
            onIssuesClick = {},
            onResultsClick = {},
            onRefresh = {},
        )
    }
}
