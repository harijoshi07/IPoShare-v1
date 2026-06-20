package com.example.iposhare_v1.ui.results

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ResultsScreen(
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
    onResultCheckSheetActiveChange: (Boolean) -> Unit = {},
    onCdscFallbackRequested: (String) -> Unit = {},
) {
    val viewModel = koinViewModel<ResultsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.refreshOnFirstOpen()
    }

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
            viewModel.nextUnresolvedBatchBoid()?.let(onCdscFallbackRequested)
        },
        onCdscFallbackRequested = {
            viewModel.currentSingleBoidForFallback()?.let(onCdscFallbackRequested)
        },
        modifier = modifier,
        onSearchActiveChange = onSearchActiveChange,
        onFilterSheetActiveChange = onFilterSheetActiveChange,
        onResultCheckSheetActiveChange = onResultCheckSheetActiveChange,
    )
}
