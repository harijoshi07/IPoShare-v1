package com.example.iposhare_v1.ui.accounts

import com.example.iposhare_v1.domain.model.DepositoryParticipant
import com.example.iposhare_v1.domain.model.SavedApplicant

internal data class AccountsUiState(
    val applicants: List<SavedApplicantUiModel> = emptyList(),
    val participants: List<DepositoryParticipant> = emptyList(),
    val participantQuery: String = "",
    val selectedParticipantId: Int? = null,
    val draft: ApplicantDraft = ApplicantDraft(),
    val destination: AccountsDestination = AccountsDestination.Home,
    val dpPickerVisible: Boolean = false,
    val editingApplicantId: String? = null,
    val isSaving: Boolean = false,
    val isRefreshingParticipants: Boolean = false,
    val isOnline: Boolean = false,
) {
    val filteredParticipants: List<DepositoryParticipant>
        get() {
            val query = participantQuery.trim()
            if (query.isEmpty()) return participants
            return participants.filter { participant ->
                participant.name.contains(query, ignoreCase = true) ||
                    participant.code.contains(query, ignoreCase = true) ||
                    participant.id.toString().contains(query)
            }
        }
}

internal data class ApplicantDraft(
    val username: String = "",
    val password: String = "",
    val crn: String = "",
    val mpin: String = "",
    val errors: ApplicantFieldErrors = ApplicantFieldErrors(),
)

internal data class ApplicantFieldErrors(
    val participant: String? = null,
    val username: String? = null,
    val password: String? = null,
    val crn: String? = null,
    val mpin: String? = null,
)

internal enum class AccountsDestination {
    Home,
    AddApplicant,
}

internal sealed interface AccountsEffect {
    data class ShowSnackbar(val message: String) : AccountsEffect
}

internal fun SavedApplicant.toUiModel(): SavedApplicantUiModel {
    val words = name.split(Regex("\\s+")).filter(String::isNotBlank)
    val initials = words.take(2).joinToString("") { it.take(1).uppercase() }
    return SavedApplicantUiModel(
        id = id,
        initials = initials.ifEmpty { "A" },
        name = name,
        dpName = depositoryParticipant.name,
        maskedMeroShareId = username.maskUsername(),
        badge = "Ready",
        needsUpdate = false,
        mpinValue = "MPIN protected",
    )
}

private fun String.maskUsername(): String = when (length) {
    0 -> ""
    1, 2 -> "*".repeat(length)
    3, 4 -> take(1) + "*".repeat(length - 2) + takeLast(1)
    else -> take(2) + "*".repeat((length - 4).coerceAtLeast(2)) + takeLast(2)
}
