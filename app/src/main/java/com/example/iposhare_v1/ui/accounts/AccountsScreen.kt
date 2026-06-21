package com.example.iposhare_v1.ui.accounts

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountsScreen(
    modifier: Modifier = Modifier,
    onApplicantSetupActiveChange: (Boolean) -> Unit = {},
    onApplicantModalActiveChange: (Boolean) -> Unit = {},
) {
    val viewModel = koinViewModel<AccountsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val setupActive = uiState.destination == AccountsDestination.AddApplicant
    val modalActive = uiState.dpPickerVisible || uiState.editingApplicantId != null
    val currentSetupChange by rememberUpdatedState(onApplicantSetupActiveChange)
    val currentModalChange by rememberUpdatedState(onApplicantModalActiveChange)

    LaunchedEffect(viewModel) {
        viewModel.onEntered()
        viewModel.effects.collect { effect ->
            when (effect) {
                is AccountsEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(setupActive) { currentSetupChange(setupActive) }
    LaunchedEffect(modalActive) { currentModalChange(modalActive) }
    DisposableEffect(Unit) {
        onDispose {
            currentSetupChange(false)
            currentModalChange(false)
        }
    }

    BackHandler(uiState.editingApplicantId != null) { viewModel.dismissEdit() }
    BackHandler(uiState.dpPickerVisible && uiState.editingApplicantId == null) {
        viewModel.dismissDpPicker()
    }
    BackHandler(setupActive && !modalActive) { viewModel.closeSetup() }

    Box(modifier = modifier.fillMaxSize()) {
        AccountsContent(
            uiState = uiState,
            onAddApplicant = viewModel::startAdding,
            onBack = viewModel::closeSetup,
            onOpenDpPicker = viewModel::openDpPicker,
            onDismissDpPicker = viewModel::dismissDpPicker,
            onParticipantQueryChange = viewModel::updateParticipantQuery,
            onParticipantSelected = viewModel::selectParticipant,
            onUseSelectedParticipant = viewModel::useSelectedParticipant,
            onRetryParticipants = viewModel::retryParticipants,
            onUsernameChange = viewModel::updateUsername,
            onPasswordChange = viewModel::updatePassword,
            onCrnChange = viewModel::updateCrn,
            onMpinChange = viewModel::updateMpin,
            onSaveApplicant = viewModel::saveNewApplicant,
            onEditApplicant = viewModel::editApplicant,
            onDismissEdit = viewModel::dismissEdit,
            onSaveEdit = viewModel::saveEditedApplicant,
            onDeleteEdit = viewModel::deleteEditedApplicant,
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
internal fun AccountsContent(
    uiState: AccountsUiState,
    onAddApplicant: () -> Unit,
    onBack: () -> Unit,
    onOpenDpPicker: () -> Unit,
    onDismissDpPicker: () -> Unit,
    onParticipantQueryChange: (String) -> Unit,
    onParticipantSelected: (Int) -> Unit,
    onUseSelectedParticipant: () -> Unit,
    onRetryParticipants: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onCrnChange: (String) -> Unit,
    onMpinChange: (String) -> Unit,
    onSaveApplicant: () -> Unit,
    onEditApplicant: (String) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveEdit: () -> Unit,
    onDeleteEdit: () -> Unit,
) {
    when (uiState.destination) {
        AccountsDestination.Home -> if (uiState.applicants.isEmpty()) {
            EmptyAccountsScreen(onAddApplicant = onAddApplicant)
        } else {
            SavedApplicantsScreen(
                applicants = uiState.applicants,
                editingApplicantId = uiState.editingApplicantId,
                editDraft = uiState.draft,
                isSaving = uiState.isSaving,
                onAddApplicant = onAddApplicant,
                onEditApplicant = onEditApplicant,
                onDismissEdit = onDismissEdit,
                onPasswordChange = onPasswordChange,
                onCrnChange = onCrnChange,
                onMpinChange = onMpinChange,
                onSaveEdit = onSaveEdit,
                onDeleteEdit = onDeleteEdit,
            )
        }
        AccountsDestination.AddApplicant -> ApplicantSetupScreen(
            state = uiState,
            onBack = onBack,
            onOpenDpPicker = onOpenDpPicker,
            onDismissDpPicker = onDismissDpPicker,
            onParticipantQueryChange = onParticipantQueryChange,
            onParticipantSelected = onParticipantSelected,
            onUseSelectedParticipant = onUseSelectedParticipant,
            onRetryParticipants = onRetryParticipants,
            onUsernameChange = onUsernameChange,
            onPasswordChange = onPasswordChange,
            onCrnChange = onCrnChange,
            onMpinChange = onMpinChange,
            onSaveApplicant = onSaveApplicant,
        )
    }
}
