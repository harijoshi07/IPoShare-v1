package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.ui.theme.IpoPrimaryContainer

private val PrimaryOn = Color(0xFF003731)

@Composable
internal fun ResultsFilters(
    selectedStatus: String,
    onStatusSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 6.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ResultFilters.forEach { label ->
            ResultFilterChip(
                label = label,
                selected = label == selectedStatus,
                onClick = { onStatusSelected(label) },
            )
        }
    }
}

@Composable
private fun ResultFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 34.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) IpoPrimaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        contentColor = if (selected) PrimaryOn else Color(0xFF4E4942),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = ResultsBodyStyle.copy(fontWeight = FontWeight.Bold, lineHeight = 16.sp))
        }
    }
}

@Composable
internal fun EmptySearchResult(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 78.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.82f)),
        shadowElevation = 7.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "No matching closed issues",
                style = ResultsCompanyStyle,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Try another company or issue manager.",
                modifier = Modifier.padding(top = 3.dp),
                style = ResultsBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ResultsCatalogMessage(
    message: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 78.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.82f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp),
                    strokeWidth = 2.dp,
                )
            }
            Text(
                text = message,
                style = ResultsBodyStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
