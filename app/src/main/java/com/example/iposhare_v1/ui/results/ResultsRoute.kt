package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ResultsScreen(
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
    onResultCheckSheetActiveChange: (Boolean) -> Unit = {},
) {
    val viewModel = koinViewModel<ResultsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var cdscRequest by remember { mutableStateOf<CdscFallbackRequest?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.refreshOnFirstOpen()
    }

    Box(modifier = modifier.fillMaxSize()) {
        ResultsContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onClearSearch = viewModel::clearSearch,
            onApplyFilters = viewModel::applyFilters,
            onBoidChange = viewModel::onBoidChange,
            onSaveLocallyChange = viewModel::onSaveLocallyChange,
            onSelectAllSavedAccounts = viewModel::selectAllSavedAccounts,
            onClearSavedAccountSelection = viewModel::clearSavedAccountSelection,
            onSavedAccountToggle = viewModel::toggleSavedAccount,
            onUseSavedAccount = viewModel::useSavedAccount,
            onPrepareForAnotherBoid = viewModel::prepareForAnotherBoid,
            onSaveSuccessfulBoid = viewModel::saveBoidAfterSuccessfulLookup,
            onOpenResultCheck = viewModel::openResultCheck,
            onCloseResultCheck = viewModel::closeResultCheck,
            onCheckSingleResult = viewModel::checkSingleResult,
            onCancelSingleResult = viewModel::cancelSingleResult,
            onCheckSelectedSavedBoids = viewModel::checkSelectedSavedBoids,
            onCancelBatchCheck = viewModel::cancelBatchCheck,
            onResetBatchCheck = viewModel::resetBatchCheck,
            onBatchCdscFallbackRequested = {
                cdscRequest = viewModel.nextUnresolvedBatchRequest()
            },
            cdscFallbackActive = cdscRequest != null,
            onCdscFallbackRequested = {
                cdscRequest = viewModel.currentSingleFallbackRequest()
            },
            modifier = Modifier.fillMaxSize(),
            onSearchActiveChange = onSearchActiveChange,
            onFilterSheetActiveChange = onFilterSheetActiveChange,
            onResultCheckSheetActiveChange = onResultCheckSheetActiveChange,
        )
        cdscRequest?.let { request ->
            CdscFallbackScreen(
                request = request,
                onResult = { outcome, submittedBoid ->
                    viewModel.applyCdscResult(
                        request = request.copy(boid = submittedBoid),
                        outcome = outcome,
                    )
                    cdscRequest = null
                },
                onClose = { cdscRequest = null },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
