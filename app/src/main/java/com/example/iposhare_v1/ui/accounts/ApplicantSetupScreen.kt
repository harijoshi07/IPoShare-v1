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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.components.AppModalScrim

@Composable
internal fun ApplicantSetupScreen(
    onBack: () -> Unit,
    dpPickerVisible: Boolean = false,
    onOpenDpPicker: () -> Unit = {},
    onDismissDpPicker: () -> Unit = {},
    onSaveApplicant: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            ApplicantSetupTopBar(onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ApplicantFormSection(
                    title = "Login",
                    caption = "MeroShare",
                    fields = listOf(
                        ApplicantField(
                            label = "Depository participant",
                            value = "Select DP",
                            focused = true,
                            onClick = onOpenDpPicker,
                        ),
                        ApplicantField("MeroShare ID", "Enter username"),
                        ApplicantField("Password", "Enter password"),
                    ),
                )
                ApplicantFormSection(
                    title = "Apply",
                    caption = "ASBA",
                    fields = listOf(
                        ApplicantField("CRN", "Enter CRN number"),
                        ApplicantField("4-digit MPIN", "Enter 4-digit MPIN"),
                    ),
                )
            }
            ApplicantSetupBottomAction(onSaveApplicant = onSaveApplicant)
        }
        if (dpPickerVisible) {
            AppModalScrim(
                onDismiss = onDismissDpPicker,
                color = AccountsModalScrimColor,
            )
            DepositoryParticipantSheet(
                onUseSelected = onDismissDpPicker,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 46.dp),
            )
        }
    }
}

@Composable
private fun ApplicantFormSection(
    title: String,
    caption: String,
    fields: List<ApplicantField>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.uppercase(),
                style = AccountsSectionStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = caption,
                style = AccountsSectionStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            fields.forEach { field ->
                ApplicantFormField(field = field)
            }
        }
    }
}

@Composable
private fun ApplicantFormField(
    field: ApplicantField,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .then(
                field.onClick?.let { onClick ->
                    Modifier.clickable(onClick = onClick)
                } ?: Modifier,
            ),
        shape = RoundedCornerShape(14.dp),
        color = if (field.focused) Color(0xFFF7FFFC) else Color(0xFFFFFDF8),
        border = BorderStroke(
            width = 1.dp,
            color = if (field.focused) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
            } else {
                MaterialTheme.colorScheme.outline
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = field.label.uppercase(),
                style = AccountsFieldLabelStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = field.value,
                modifier = Modifier.padding(top = 3.dp),
                style = AccountsFieldValueStyle,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun ApplicantSetupBottomAction(
    onSaveApplicant: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 86.dp)
            .drawWithContent {
                drawContent()
                drawLine(
                    color = Color(0xDBD5CFC5),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            },
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "All 5 fields are required.",
                modifier = Modifier.weight(1f),
                style = AccountsCaptionStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clickable(onClick = onSaveApplicant),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shadowElevation = 8.dp,
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Save applicant", style = AccountsButtonStyle)
                }
            }
        }
    }
}

private data class ApplicantField(
    val label: String,
    val value: String,
    val focused: Boolean = false,
    val onClick: (() -> Unit)? = null,
)
