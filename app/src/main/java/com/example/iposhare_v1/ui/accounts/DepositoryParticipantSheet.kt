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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.R

@Composable
internal fun DepositoryParticipantSheet(
    onUseSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("nimb") }
    var selectedId by rememberSaveable { mutableStateOf(PreviewParticipants.first().id) }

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
                    onQueryChange = { query = it },
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PreviewParticipants.forEach { participant ->
                        DpRow(
                            participant = participant,
                            selected = participant.id == selectedId,
                            onClick = { selectedId = participant.id },
                        )
                    }
                }
            }
            PrimarySheetButton(
                text = "Use selected DP",
                onClick = onUseSelected,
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
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = Color.White,
        shadowElevation = 8.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = AccountsButtonStyle)
        }
    }
}

internal data class DepositoryParticipant(
    val id: String,
    val name: String,
)

internal val PreviewParticipants = listOf(
    DepositoryParticipant("13014500", "NIMB Ace Capital Limited"),
    DepositoryParticipant("13013800", "NIMB Securities Limited"),
    DepositoryParticipant("13012200", "Machhapuchchhre Capital"),
)
