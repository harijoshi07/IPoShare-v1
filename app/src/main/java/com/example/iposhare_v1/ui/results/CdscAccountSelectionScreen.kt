package com.example.iposhare_v1.ui.results

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoPrimaryContainer

@Composable
internal fun CdscAccountSelectionScreen(
    companyName: String,
    state: CdscFlowUiState.Selecting,
    onAccountToggle: (String) -> Unit,
    onManualBoidChange: (String) -> Unit,
    onStart: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x571F1C18))
                .clickable(onClick = onClose),
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 18.dp,
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 18.dp),
            ) {
                ResultSheetHandle()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Choose accounts for CDSC",
                            style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = companyName,
                            modifier = Modifier.padding(top = 3.dp),
                            style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ResultSheetCloseButton(onClick = onClose)
                }
                Text(
                    text = "Each selected account will require its own captcha.",
                    modifier = Modifier.padding(top = 12.dp),
                    style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.notice == CdscSelectionNotice.SelectedAccountDeleted) {
                    Text(
                        text = "A selected saved account was deleted. Review the remaining selection.",
                        modifier = Modifier.padding(top = 10.dp),
                        style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (state.savedAccounts.isEmpty()) {
                    Text(
                        text = "No saved accounts are available. Enter another BOID below.",
                        modifier = Modifier.padding(top = 10.dp),
                        style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.savedAccounts.forEach { account ->
                        CdscSelectionRow(
                            title = account.displayLabel,
                            subtitle = account.maskedBoid,
                            selected = savedCdscSelectionId(account.id) in state.selectedIds,
                            onClick = { onAccountToggle(savedCdscSelectionId(account.id)) },
                        )
                    }
                    ManualBoidSelection(
                        boid = state.manualBoid,
                        selected = MANUAL_CDSC_SELECTION_ID in state.selectedIds,
                        onToggle = { onAccountToggle(MANUAL_CDSC_SELECTION_ID) },
                        onBoidChange = onManualBoidChange,
                    )
                }
                SheetActions(
                    primaryText = "Start CDSC checks",
                    secondaryText = "Cancel",
                    onPrimaryClick = onStart,
                    onSecondaryClick = onClose,
                    primaryEnabled = state.canStart,
                )
            }
        }
    }
}

@Composable
private fun ManualBoidSelection(
    boid: String,
    selected: Boolean,
    onToggle: () -> Unit,
    onBoidChange: (String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) IpoPrimaryContainer.copy(alpha = 0.34f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SelectionIndicator(selected = selected, onClick = onToggle)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enter another BOID",
                    style = ResultsBodyStyle.copy(
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                BasicTextField(
                    value = boid,
                    onValueChange = onBoidChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp)
                        .defaultMinSize(minHeight = 28.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = ResultsBodyStyle.copy(
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (boid.isEmpty()) {
                                Text(
                                    text = "16-digit BOID",
                                    style = ResultsBodyStyle.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun CdscSelectionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) IpoPrimaryContainer.copy(alpha = 0.34f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SelectionIndicator(selected = selected, onClick = onClick)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = ResultsBodyStyle.copy(
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SelectionIndicator(
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(28.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        if (selected) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = "Selected",
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}
