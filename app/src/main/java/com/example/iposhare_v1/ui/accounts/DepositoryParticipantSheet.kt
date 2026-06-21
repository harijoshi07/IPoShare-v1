package com.example.iposhare_v1.ui.accounts

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.R

@Composable
internal fun DepositoryParticipantSheet(
    participants: List<com.example.iposhare_v1.domain.model.DepositoryParticipant>,
    query: String,
    selectedId: Int?,
    isLoading: Boolean,
    onQueryChange: (String) -> Unit,
    onParticipantSelected: (Int) -> Unit,
    onRetry: () -> Unit,
    onUseSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)),
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 16.dp),
        ) {
            SheetHeader()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                DpSearchField(
                    query = query,
                    onQueryChange = onQueryChange,
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(participants, key = { it.id }) { participant ->
                        DpRow(
                            participant = participant,
                            selected = participant.id == selectedId,
                            onClick = { onParticipantSelected(participant.id) },
                        )
                    }
                    if (participants.isEmpty()) {
                        item {
                            Text(
                                text = if (isLoading) {
                                    "Loading depository participants..."
                                } else {
                                    "No cached participants available."
                                },
                                style = AccountsBodyStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (!isLoading) {
                            item {
                                PrimarySheetButton(text = "Retry", onClick = onRetry)
                            }
                        }
                    }
                }
            }
            PrimarySheetButton(
                text = "Use selected DP",
                onClick = onUseSelected,
                enabled = selectedId != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
            )
        }
    }
}

@Composable
private fun SheetHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 42.dp, height = 4.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                color = Color(0xFFC8C1B6),
            ) {}
        }
        Text(
            text = "Choose DP",
            modifier = Modifier.padding(top = 14.dp),
            style = AccountsHeadlineStyle,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Search hundreds of depository participants.",
            modifier = Modifier.padding(top = 5.dp),
            style = AccountsBodyStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DpSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF7FFFC),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                textStyle = AccountsFieldValueStyle.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                singleLine = true,
            )
        }
    }
}

@Composable
private fun PrimarySheetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = if (enabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = Color.White,
        shadowElevation = 8.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = AccountsButtonStyle)
        }
    }
}
