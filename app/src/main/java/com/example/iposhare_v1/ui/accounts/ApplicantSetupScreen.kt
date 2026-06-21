package com.example.iposhare_v1.ui.accounts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.components.AppModalScrim

@Composable
internal fun ApplicantSetupScreen(
    state: AccountsUiState,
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
    modifier: Modifier = Modifier,
) {
    val selectedParticipant = state.participants.firstOrNull {
        it.id == state.selectedParticipantId
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ApplicantSetupTopBar(onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionLabel("Login", "MeroShare")
                DpSelectionField(
                    value = selectedParticipant?.name ?: "Select DP",
                    error = state.draft.errors.participant,
                    onClick = onOpenDpPicker,
                )
                ApplicantTextField(
                    label = "MeroShare ID",
                    value = state.draft.username,
                    error = state.draft.errors.username,
                    onValueChange = onUsernameChange,
                )
                ApplicantTextField(
                    label = "Password",
                    value = state.draft.password,
                    error = state.draft.errors.password,
                    onValueChange = onPasswordChange,
                    password = true,
                )
                SectionLabel("Apply", "ASBA")
                ApplicantTextField(
                    label = "CRN",
                    value = state.draft.crn,
                    error = state.draft.errors.crn,
                    onValueChange = onCrnChange,
                )
                ApplicantTextField(
                    label = "4-digit MPIN",
                    value = state.draft.mpin,
                    error = state.draft.errors.mpin,
                    onValueChange = onMpinChange,
                    keyboardType = KeyboardType.NumberPassword,
                    password = true,
                )
            }
            BottomSaveAction(
                isSaving = state.isSaving,
                onSaveApplicant = onSaveApplicant,
            )
        }
        if (state.dpPickerVisible) {
            AppModalScrim(onDismiss = onDismissDpPicker, color = AccountsModalScrimColor)
            DepositoryParticipantSheet(
                participants = state.filteredParticipants,
                query = state.participantQuery,
                selectedId = state.selectedParticipantId,
                isLoading = state.isRefreshingParticipants,
                onQueryChange = onParticipantQueryChange,
                onParticipantSelected = onParticipantSelected,
                onRetry = onRetryParticipants,
                onUseSelected = onUseSelectedParticipant,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 46.dp),
            )
        }
    }
}

@Composable
private fun SectionLabel(title: String, caption: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title.uppercase(), style = AccountsSectionStyle)
        Text(caption, style = AccountsSectionStyle)
    }
}

@Composable
private fun ApplicantTextField(
    label: String,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        supportingText = error?.let { message -> ({ Text(message) }) },
        isError = error != null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
    )
}

@Composable
private fun DpSelectionField(value: String, error: String?, onClick: () -> Unit) {
    Column {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFF7FFFC),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text("DEPOSITORY PARTICIPANT", style = AccountsFieldLabelStyle)
                Text(value, modifier = Modifier.padding(top = 3.dp), style = AccountsFieldValueStyle)
            }
        }
        error?.let {
            Text(
                text = it,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                style = AccountsCaptionStyle,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun BottomSaveAction(isSaving: Boolean, onSaveApplicant: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isSaving) "Verifying with MeroShare..." else "All 5 fields are required.",
                modifier = Modifier.weight(1f),
                style = AccountsCaptionStyle,
            )
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clickable(enabled = !isSaving, onClick = onSaveApplicant),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            ) {
                Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                    Text(if (isSaving) "Saving..." else "Save applicant", style = AccountsButtonStyle)
                }
            }
        }
    }
}
