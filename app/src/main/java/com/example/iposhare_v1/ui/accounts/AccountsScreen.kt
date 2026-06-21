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
    val setupActive = destination == AccountsDestination.AddApplicant
    val currentSetupActiveChange by rememberUpdatedState(onApplicantSetupActiveChange)
    val currentModalActiveChange by rememberUpdatedState(onApplicantModalActiveChange)

    LaunchedEffect(setupActive) {
        currentSetupActiveChange(setupActive)
    }
    LaunchedEffect(dpPickerVisible) {
        currentModalActiveChange(dpPickerVisible)
    }
    DisposableEffect(Unit) {
        onDispose {
            currentSetupActiveChange(false)
            currentModalActiveChange(false)
        }
    }
    BackHandler(enabled = dpPickerVisible) {
        dpPickerVisible = false
    }
    BackHandler(enabled = setupActive && !dpPickerVisible) {
        destination = AccountsDestination.Home
    }

    when (destination) {
        AccountsDestination.Home -> EmptyAccountsScreen(
            onAddApplicant = {
                destination = AccountsDestination.AddApplicant
            },
            modifier = modifier,
        )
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
