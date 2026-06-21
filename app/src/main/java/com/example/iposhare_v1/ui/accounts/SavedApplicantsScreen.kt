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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.components.AppModalScrim
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
internal fun SavedApplicantsScreen(
    applicants: List<SavedApplicantUiModel>,
    editingApplicantId: String?,
    editDraft: ApplicantDraft,
    isSaving: Boolean,
    onAddApplicant: () -> Unit,
    onEditApplicant: (String) -> Unit,
    onDismissEdit: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onCrnChange: (String) -> Unit,
    onMpinChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    onDeleteEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val editingApplicant = applicants.firstOrNull { it.id == editingApplicantId }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AccountsListTopBar(
                subtitle = "${applicants.size} saved ${if (applicants.size == 1) "applicant" else "applicants"}",
                onAddApplicant = onAddApplicant,
            )
            ApplicantList(
                applicants = applicants,
                onEditApplicant = onEditApplicant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        if (editingApplicant != null) {
            AppModalScrim(
                onDismiss = onDismissEdit,
                color = AccountsModalScrimColor,
            )
            EditApplicantSheet(
                applicant = editingApplicant,
                draft = editDraft,
                isSaving = isSaving,
                onPasswordChange = onPasswordChange,
                onCrnChange = onCrnChange,
                onMpinChange = onMpinChange,
                onSave = onSaveEdit,
                onDelete = onDeleteEdit,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun ApplicantList(
    applicants: List<SavedApplicantUiModel>,
    onEditApplicant: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.86f)),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            applicants.forEach { applicant ->
                ApplicantRow(
                    applicant = applicant,
                    onEdit = { onEditApplicant(applicant.id) },
                )
            }
        }
    }
}

@Composable
private fun ApplicantRow(
    applicant: SavedApplicantUiModel,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp)
            .background(Color(0xFFFFFDF8))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = Color(0xFF5F5B53),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(applicant.initials, style = AccountsBodyStyle)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = applicant.name,
                style = AccountsButtonStyle,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "${applicant.dpName} - ${applicant.maskedMeroShareId}",
                modifier = Modifier.padding(top = 1.dp),
                style = AccountsBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 44.dp)
                .clickable(onClick = onEdit)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Edit",
                style = AccountsButtonStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OneApplicantPreview() {
    IpoSharev1Theme {
        SavedApplicantsScreen(
            applicants = PreviewApplicants.take(1),
            editingApplicantId = null,
            editDraft = ApplicantDraft(),
            isSaving = false,
            onAddApplicant = {},
            onEditApplicant = {},
            onDismissEdit = {},
            onPasswordChange = {},
            onCrnChange = {},
            onMpinChange = {},
            onSaveEdit = {},
            onDeleteEdit = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MultipleApplicantEditPreview() {
    IpoSharev1Theme {
        SavedApplicantsScreen(
            applicants = PreviewApplicants,
            editingApplicantId = "rabin",
            editDraft = ApplicantDraft(),
            isSaving = false,
            onAddApplicant = {},
            onEditApplicant = {},
            onDismissEdit = {},
            onPasswordChange = {},
            onCrnChange = {},
            onMpinChange = {},
            onSaveEdit = {},
            onDeleteEdit = {},
        )
    }
}
