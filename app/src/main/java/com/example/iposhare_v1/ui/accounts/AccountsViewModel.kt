package com.example.iposhare_v1.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.connectivity.ConnectivityMonitor
import com.example.iposhare_v1.domain.model.ApplicantCredentials
import com.example.iposhare_v1.domain.model.ApplicantUpdate
import com.example.iposhare_v1.domain.repository.ApplicantDeleteResult
import com.example.iposhare_v1.domain.repository.ApplicantMutationResult
import com.example.iposhare_v1.domain.repository.ApplicantRepository
import com.example.iposhare_v1.domain.repository.DepositoryParticipantRepository
import com.example.iposhare_v1.domain.repository.ParticipantRefreshResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DP_CACHE_MAX_AGE_MILLIS = 7 * 24 * 60 * 60 * 1_000L

internal class AccountsViewModel(
    private val applicantRepository: ApplicantRepository,
    private val participantRepository: DepositoryParticipantRepository,
    private val connectivityMonitor: ConnectivityMonitor,
) : ViewModel() {
    private val localState = MutableStateFlow(AccountsUiState())
    private val effectChannel = Channel<AccountsEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var participantRefreshJob: Job? = null

    val uiState = combine(
        applicantRepository.observeApplicants(),
        participantRepository.observeParticipants(),
        connectivityMonitor.isOnline,
        localState,
    ) { applicants, participants, isOnline, local ->
        local.copy(
            applicants = applicants.map { it.toUiModel() },
            participants = participants,
            isOnline = isOnline,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AccountsUiState(),
    )

    fun onEntered() {
        refreshParticipants(force = false)
    }

    fun startAdding() {
        localState.update {
            it.copy(
                destination = AccountsDestination.AddApplicant,
                selectedParticipantId = null,
                draft = ApplicantDraft(),
            )
        }
    }

    fun closeSetup() {
        localState.update {
            it.copy(
                destination = AccountsDestination.Home,
                dpPickerVisible = false,
                selectedParticipantId = null,
                draft = ApplicantDraft(),
            )
        }
    }

    fun openDpPicker() {
        localState.update { it.copy(dpPickerVisible = true, participantQuery = "") }
        if (uiState.value.participants.isEmpty()) refreshParticipants(force = true)
    }

    fun dismissDpPicker() {
        localState.update { it.copy(dpPickerVisible = false) }
    }

    fun updateParticipantQuery(query: String) {
        localState.update { it.copy(participantQuery = query) }
    }

    fun selectParticipant(id: Int) {
        localState.update {
            it.copy(
                selectedParticipantId = id,
                draft = it.draft.copy(
                    errors = it.draft.errors.copy(participant = null),
                ),
            )
        }
    }

    fun useSelectedParticipant() {
        if (localState.value.selectedParticipantId != null) dismissDpPicker()
    }

    fun updateUsername(value: String) = updateDraft {
        copy(username = value, errors = errors.copy(username = null))
    }

    fun updatePassword(value: String) = updateDraft {
        copy(password = value, errors = errors.copy(password = null))
    }

    fun updateCrn(value: String) = updateDraft {
        copy(crn = value, errors = errors.copy(crn = null))
    }

    fun updateMpin(value: String) = updateDraft {
        copy(
            mpin = value.filter(Char::isDigit).take(4),
            errors = errors.copy(mpin = null),
        )
    }

    fun editApplicant(id: String) {
        localState.update {
            it.copy(
                editingApplicantId = id,
                draft = ApplicantDraft(),
            )
        }
    }

    fun dismissEdit() {
        localState.update { it.copy(editingApplicantId = null, draft = ApplicantDraft()) }
    }

    fun saveNewApplicant() {
        val state = uiState.value
        val participant = state.participants.firstOrNull {
            it.id == state.selectedParticipantId
        }
        val errors = validateCreate(state.draft, participant != null)
        if (errors != ApplicantFieldErrors()) {
            localState.update { it.copy(draft = it.draft.copy(errors = errors)) }
            return
        }
        if (!connectivityMonitor.hasValidatedInternet()) {
            showMessage("Internet connection is required to verify this applicant.")
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isSaving = true) }
            try {
                val draft = localState.value.draft
                val result = applicantRepository.create(
                    ApplicantCredentials(
                        depositoryParticipant = checkNotNull(participant),
                        username = draft.username.trim(),
                        password = draft.password,
                        crn = draft.crn.trim(),
                        mpin = draft.mpin,
                    ),
                )
                handleMutation(result, closeOnSuccess = ::closeSetup)
            } finally {
                localState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun saveEditedApplicant() {
        val state = localState.value
        val id = state.editingApplicantId ?: return
        val errors = validateEdit(state.draft)
        if (errors != ApplicantFieldErrors()) {
            localState.update { it.copy(draft = it.draft.copy(errors = errors)) }
            return
        }
        if (!connectivityMonitor.hasValidatedInternet()) {
            showMessage("Internet connection is required to reverify this applicant.")
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isSaving = true) }
            try {
                val draft = localState.value.draft
                val result = applicantRepository.update(
                    id = id,
                    changes = ApplicantUpdate(
                        password = draft.password.ifBlank { null },
                        crn = draft.crn.ifBlank { null },
                        mpin = draft.mpin.ifBlank { null },
                    ),
                )
                handleMutation(result, closeOnSuccess = ::dismissEdit)
            } finally {
                localState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteEditedApplicant() {
        val id = localState.value.editingApplicantId ?: return
        viewModelScope.launch {
            when (applicantRepository.delete(id)) {
                ApplicantDeleteResult.Deleted -> {
                    dismissEdit()
                    showMessage("Applicant deleted.")
                }
                ApplicantDeleteResult.NotFound -> {
                    dismissEdit()
                    showMessage("Applicant was already removed.")
                }
                ApplicantDeleteResult.Failed -> showMessage("Could not delete applicant.")
            }
        }
    }

    fun retryParticipants() {
        refreshParticipants(force = true)
    }

    private fun refreshParticipants(force: Boolean) {
        if (participantRefreshJob?.isActive == true) return
        if (!connectivityMonitor.hasValidatedInternet()) {
            if (uiState.value.participants.isEmpty()) {
                showMessage("Connect to the internet to load depository participants.")
            }
            return
        }
        participantRefreshJob = viewModelScope.launch {
            localState.update { it.copy(isRefreshingParticipants = true) }
            try {
                val result = if (force) {
                    participantRepository.forceRefresh()
                } else {
                    participantRepository.refreshIfStale(DP_CACHE_MAX_AGE_MILLIS)
                }
                if (
                    result is ParticipantRefreshResult.Failed &&
                    uiState.value.participants.isEmpty()
                ) {
                    showMessage("Could not load depository participants. Try again.")
                }
            } catch (error: CancellationException) {
                throw error
            } finally {
                localState.update { it.copy(isRefreshingParticipants = false) }
                participantRefreshJob = null
            }
        }
    }

    private fun handleMutation(
        result: ApplicantMutationResult,
        closeOnSuccess: () -> Unit,
    ) {
        when (result) {
            is ApplicantMutationResult.Saved -> {
                closeOnSuccess()
                showMessage("Applicant verified and saved.")
            }
            ApplicantMutationResult.Duplicate ->
                showMessage("This DP and MeroShare ID are already saved.")
            ApplicantMutationResult.InvalidCredentials ->
                showMessage("MeroShare could not verify these credentials.")
            ApplicantMutationResult.AccountBlocked ->
                showMessage("Resolve the MeroShare account requirement before saving.")
            ApplicantMutationResult.MissingProfileName ->
                showMessage("MeroShare did not return an account-holder name.")
            ApplicantMutationResult.NetworkFailure ->
                showMessage("Verification failed because of a network problem.")
            ApplicantMutationResult.NotFound -> {
                dismissEdit()
                showMessage("Applicant was not found.")
            }
            ApplicantMutationResult.Failed ->
                showMessage("Applicant could not be saved. Try again.")
        }
    }

    private fun updateDraft(transform: ApplicantDraft.() -> ApplicantDraft) {
        localState.update { it.copy(draft = it.draft.transform()) }
    }

    private fun showMessage(message: String) {
        effectChannel.trySend(AccountsEffect.ShowSnackbar(message))
    }
}

private fun validateCreate(
    draft: ApplicantDraft,
    participantSelected: Boolean,
): ApplicantFieldErrors = ApplicantFieldErrors(
    participant = if (participantSelected) null else "Select a depository participant.",
    username = if (draft.username.isBlank()) "Enter your MeroShare ID." else null,
    password = if (draft.password.isBlank()) "Enter your password." else null,
    crn = if (draft.crn.isBlank()) "Enter your CRN." else null,
    mpin = if (draft.mpin.matches(Regex("^[0-9]{4}$"))) null else "Enter a 4-digit MPIN.",
)

private fun validateEdit(draft: ApplicantDraft): ApplicantFieldErrors = ApplicantFieldErrors(
    mpin = if (draft.mpin.isEmpty() || draft.mpin.matches(Regex("^[0-9]{4}$"))) {
        null
    } else {
        "Enter a 4-digit MPIN or leave it blank."
    },
)
