package com.example.iposhare_v1.ui.accounts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp

@Composable
internal fun EditApplicantSheet(
    applicant: SavedApplicantUiModel,
    draft: ApplicantDraft,
    isSaving: Boolean,
    onPasswordChange: (String) -> Unit,
    onCrnChange: (String) -> Unit,
    onMpinChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)),
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 16.dp),
        ) {
            SheetHandle()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Edit applicant",
                        style = AccountsHeadlineStyle,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${applicant.name} - ${applicant.dpName}",
                        modifier = Modifier.padding(top = 5.dp),
                        style = AccountsBodyStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ApplicantBadge(applicant = applicant)
            }
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                EditField("MeroShare ID", applicant.maskedMeroShareId)
                EditableSecretField(
                    label = "Password",
                    value = draft.password,
                    placeholder = "Leave blank to keep saved password",
                    onValueChange = onPasswordChange,
                )
                EditableSecretField(
                    label = "CRN",
                    value = draft.crn,
                    placeholder = "Leave blank to keep saved CRN",
                    onValueChange = onCrnChange,
                )
                EditableSecretField(
                    label = "4-digit MPIN",
                    value = draft.mpin,
                    placeholder = "Leave blank to keep saved MPIN",
                    error = draft.errors.mpin,
                    onValueChange = onMpinChange,
                    keyboardType = KeyboardType.NumberPassword,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SheetAction(
                    text = "Delete",
                    onClick = onDelete,
                    danger = true,
                    enabled = !isSaving,
                )
                SheetAction(
                    text = if (isSaving) "Verifying..." else "Save changes",
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    enabled = !isSaving,
                )
            }
        }
    }
}

@Composable
private fun EditableSecretField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        supportingText = error?.let { message -> ({ Text(message) }) },
        isError = error != null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = PasswordVisualTransformation(),
    )
}

@Composable
private fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(width = 42.dp, height = 4.dp),
            shape = CircleShape,
            color = Color(0xFFC8C1B6),
        ) {}
    }
}

@Composable
private fun ApplicantBadge(
    applicant: SavedApplicantUiModel,
    modifier: Modifier = Modifier,
) {
    val color = if (applicant.needsUpdate) Color(0xFF8A5F00) else Color(0xFF0B6B3A)
    val background = if (applicant.needsUpdate) Color(0xFFFFF0C8) else Color(0xFFDFF4E5)
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 26.dp),
        shape = CircleShape,
        color = background,
        contentColor = color,
    ) {
        Text(
            text = applicant.badge,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = AccountsSectionStyle,
        )
    }
}

@Composable
private fun EditField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFFDF8),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label.uppercase(),
                style = AccountsFieldLabelStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                modifier = Modifier.padding(top = 3.dp),
                style = AccountsFieldValueStyle,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun SheetAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = if (danger) Color(0xFFF9DEDC) else MaterialTheme.colorScheme.primary,
        contentColor = if (danger) Color(0xFFB3261E) else Color.White,
        border = if (danger) BorderStroke(1.dp, Color(0x6BB3261E)) else null,
        shadowElevation = if (danger) 0.dp else 8.dp,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, style = AccountsButtonStyle)
        }
    }
}
