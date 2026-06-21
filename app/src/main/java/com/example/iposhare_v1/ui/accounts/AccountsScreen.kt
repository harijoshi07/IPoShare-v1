package com.example.iposhare_v1.ui.accounts

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun AccountsScreen(
    modifier: Modifier = Modifier,
    onApplicantSetupActiveChange: (Boolean) -> Unit = {},
    onApplicantModalActiveChange: (Boolean) -> Unit = {},
) {
    var destination by rememberSaveable { mutableStateOf(AccountsDestination.Home) }
    var dpPickerVisible by rememberSaveable { mutableStateOf(false) }
    var prototypeApplicantCount by rememberSaveable { mutableStateOf(0) }
    var editingApplicantId by rememberSaveable { mutableStateOf<String?>(null) }
    val setupActive = destination == AccountsDestination.AddApplicant
    val editSheetVisible = editingApplicantId != null
    val modalActive = dpPickerVisible || editSheetVisible
    val currentSetupActiveChange by rememberUpdatedState(onApplicantSetupActiveChange)
    val currentModalActiveChange by rememberUpdatedState(onApplicantModalActiveChange)

    LaunchedEffect(setupActive) {
        currentSetupActiveChange(setupActive)
    }
    LaunchedEffect(modalActive) {
        currentModalActiveChange(modalActive)
    }
    DisposableEffect(Unit) {
        onDispose {
            currentSetupActiveChange(false)
            currentModalActiveChange(false)
        }
    }
    BackHandler(enabled = editSheetVisible) {
        editingApplicantId = null
    }
    BackHandler(enabled = dpPickerVisible && !editSheetVisible) {
        dpPickerVisible = false
    }
    BackHandler(enabled = setupActive && !modalActive) {
        destination = AccountsDestination.Home
    }

    when (destination) {
        AccountsDestination.Home -> if (prototypeApplicantCount == 0) {
            EmptyAccountsScreen(
                onAddApplicant = {
                    destination = AccountsDestination.AddApplicant
                },
                modifier = modifier,
            )
        } else {
            SavedApplicantsScreen(
                applicants = if (prototypeApplicantCount == 1) {
                    PreviewApplicants.take(1)
                } else {
                    PreviewApplicants
                },
                editingApplicantId = editingApplicantId,
                onAddApplicant = {
                    destination = AccountsDestination.AddApplicant
                },
                onEditApplicant = { applicantId ->
                    editingApplicantId = applicantId
                },
                onDismissEdit = {
                    editingApplicantId = null
                },
                modifier = modifier,
            )
        }
        AccountsDestination.AddApplicant -> ApplicantSetupScreen(
            onBack = {
                destination = AccountsDestination.Home
            },
            dpPickerVisible = dpPickerVisible,
            onOpenDpPicker = {
                dpPickerVisible = true
            },
            onDismissDpPicker = {
                dpPickerVisible = false
            },
            onSaveApplicant = {
                prototypeApplicantCount = if (prototypeApplicantCount == 0) 1 else 3
                destination = AccountsDestination.Home
            },
            modifier = modifier,
        )
    }
}

private enum class AccountsDestination {
    Home,
    AddApplicant,
}

@Preview(showBackground = true)
@Composable
private fun AccountsScreenPreview() {
    IpoSharev1Theme {
        AccountsScreen()
    }
}

@Preview(showBackground = true)
@Composable
private fun ApplicantSetupScreenPreview() {
    IpoSharev1Theme {
        ApplicantSetupScreen(onBack = {})
    }
}
