package com.example.iposhare_v1.ui.issues

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoPrimaryContainer
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

private val PrimaryOn = Color(0xFF003731)

@Composable
fun IssuesScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        IssuesTopBar()
        IssuesFilters()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(StateOneIssues) { issue ->
                IssueCard(issue = issue)
            }
        }
    }
}

@Composable
private fun IssuesTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 18.dp, top = 4.dp, end = 18.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Issues", style = IssuesTitleStyle, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = "2 open • 4 upcoming",
                modifier = Modifier.padding(top = 1.dp),
                style = IssuesBodyStyle.copy(lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TopIcon(R.drawable.ic_search, "Search company or symbol")
            TopIcon(R.drawable.ic_filter, "Filter issues")
        }
    }
}

@Composable
private fun TopIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String,
) {
    Surface(
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = {}),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun IssuesFilters() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 6.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IssueFilters.forEachIndexed { index, label ->
            FilterChip(label = label, selected = index == 0)
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
) {
    Surface(
        modifier = Modifier.defaultMinSize(minHeight = 34.dp),
        shape = CircleShape,
        color = if (selected) IpoPrimaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        contentColor = if (selected) PrimaryOn else Color(0xFF4E4942),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = IssuesBodyStyle.copy(fontWeight = FontWeight.Bold, lineHeight = 16.sp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IssuesScreenPreview() {
    IpoSharev1Theme {
        IssuesScreen()
    }
}
