package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ResultsScreen(
    modifier: Modifier = Modifier,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
    onResultCheckSheetActiveChange: (Boolean) -> Unit = {},
    onCdscModalActiveChange: (Boolean) -> Unit = {},
) {
    val viewModel = koinViewModel<ResultsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ResultsEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.onResultsEntered()
    }
    LaunchedEffect(viewModel, uiState.isOnline) {
        viewModel.onConnectivityChanged(uiState.isOnline)
    }
    val cdscModalActive = uiState.cdscFlow !is CdscFlowUiState.Idle
    LaunchedEffect(cdscModalActive) {
        onCdscModalActiveChange(cdscModalActive)
    }
    DisposableEffect(Unit) {
        onDispose {
            onSearchActiveChange(false)
            onFilterSheetActiveChange(false)
            onResultCheckSheetActiveChange(false)
            onCdscModalActiveChange(false)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ResultsContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onClearSearch = viewModel::clearSearch,
            onApplyFilters = viewModel::applyFilters,
            onBoidChange = viewModel::onBoidChange,
            onSaveLocallyChange = viewModel::onSaveLocallyChange,
            onSaveLabelChange = viewModel::onSaveLabelChange,
            onSelectAllSavedAccounts = viewModel::selectAllSavedAccounts,
            onClearSavedAccountSelection = viewModel::clearSavedAccountSelection,
            onSavedAccountToggle = viewModel::toggleSavedAccount,
            onEditSavedAccount = viewModel::openSavedAccountEdit,
            onSavedAccountEditBoidChange = viewModel::onSavedAccountEditBoidChange,
            onSavedAccountEditLabelChange = viewModel::onSavedAccountEditLabelChange,
            onSaveSavedAccountEdit = viewModel::saveSavedAccountEdit,
            onDismissSavedAccountEdit = viewModel::dismissSavedAccountEdit,
            onDeleteSavedAccount = viewModel::deleteSavedAccount,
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
            onBatchCdscFallbackRequested = viewModel::openBatchCdscSelection,
            onRefresh = viewModel::refresh,
            cdscFallbackActive = cdscModalActive,
            onCdscFallbackRequested = viewModel::openSingleCdscSelection,
            modifier = Modifier.fillMaxSize(),
            onSearchActiveChange = onSearchActiveChange,
            onFilterSheetActiveChange = onFilterSheetActiveChange,
            onResultCheckSheetActiveChange = onResultCheckSheetActiveChange,
        )
        when (val cdscFlow = uiState.cdscFlow) {
            CdscFlowUiState.Idle -> Unit
            is CdscFlowUiState.Selecting -> CdscAccountSelectionScreen(
                companyName = uiState.activeResultIssue?.companyName.orEmpty(),
                state = cdscFlow,
                onAccountToggle = viewModel::toggleCdscAccount,
                onManualBoidChange = viewModel::onCdscManualBoidChange,
                onStart = viewModel::startCdscChecks,
                onClose = viewModel::closeCdscFlow,
                modifier = Modifier.fillMaxSize(),
            )
            is CdscFlowUiState.Active -> key(
                cdscFlow.currentIndex,
                cdscFlow.currentAccount.selectionId,
            ) {
                CdscFallbackScreen(
                    state = cdscFlow,
                    onResult = viewModel::recordCdscResult,
                    onNextAccount = viewModel::checkNextCdscAccount,
                    onDone = {
                        viewModel.finishCdscChecks()
                        onResultCheckSheetActiveChange(false)
                    },
                    onClose = viewModel::closeCdscFlow,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }
}
