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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoPrimaryContainer

@Composable
internal fun ResultsFilterSheet(
    selectedStatus: String,
    selectedIssueType: String,
    onStatusSelected: (String) -> Unit,
    onIssueTypeSelected: (String) -> Unit,
    onResetClick: () -> Unit,
    onApplyClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 18.dp,
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 22.dp)) {
            SheetHandle()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Filter results",
                    modifier = Modifier.weight(1f),
                    style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                SheetCloseButton(onClick = onCloseClick)
            }
            FilterGroup(
                label = "Status",
                options = ResultFilters,
                selectedOption = selectedStatus,
                onOptionSelected = onStatusSelected,
            )
            FilterGroup(
                label = "Issue type",
                options = ResultIssueTypeFilters,
                selectedOption = selectedIssueType,
                onOptionSelected = onIssueTypeSelected,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onResetClick,
                    modifier = Modifier.defaultMinSize(minHeight = 46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text("Reset", style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
                }
                TextButton(
                    onClick = onApplyClick,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text("Apply", style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
                }
            }
        }
    }
}

@Composable
private fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(width = 34.dp, height = 4.dp),
            shape = CircleShape,
            color = Color(0xFFC9C2B7),
            content = {},
        )
    }
}

@Composable
private fun SheetCloseButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color(0xFFFFFDF8),
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Close",
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun FilterGroup(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
) {
    Column(
        modifier = Modifier.padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = ResultsPillStyle.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color(0xFF5C554C),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                FilterSheetChip(
                    label = option,
                    selected = option == selectedOption,
                    onClick = { onOptionSelected(option) },
                )
            }
        }
    }
}

@Composable
private fun FilterSheetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) IpoPrimaryContainer else Color(0xFFFFFDF8),
        contentColor = if (selected) Color(0xFF003731) else Color(0xFF4E4942),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = ResultsBodyStyle.copy(
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}
