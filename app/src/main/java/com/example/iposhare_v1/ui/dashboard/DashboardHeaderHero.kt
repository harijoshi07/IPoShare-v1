package com.example.iposhare_v1.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R

@Composable
internal fun DashboardTopBar(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 18.dp, top = 4.dp, end = 18.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Dash", style = DashTitleStyle, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = "Start with an issue or result",
                modifier = Modifier.padding(top = 1.dp),
                style = DashBodyStyle.copy(lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
                    .clickable(onClick = onRefresh),
                contentAlignment = Alignment.Center,
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .semantics {
                                contentDescription = "Refreshing dashboard"
                            },
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = "Refresh dashboard",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun LatestEventCard(
    hero: DashboardHero,
    onIssuesClick: () -> Unit,
    onResultsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 172.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = Color.White,
        shadowElevation = 14.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = hero.eyebrow.uppercase(),
                    style = DashEyebrowStyle,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Text(
                    text = hero.title,
                    modifier = Modifier.padding(top = 4.dp),
                    style = DashHeroTitleStyle,
                    color = Color.White,
                )
                Text(
                    text = hero.description,
                    modifier = Modifier.padding(top = 4.dp),
                    style = DashBodyStyle,
                    color = Color.White.copy(alpha = 0.80f),
                )
            }
            Row(
                modifier = Modifier.padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroButton(
                    action = hero.primaryAction,
                    onIssuesClick = onIssuesClick,
                    onResultsClick = onResultsClick,
                )
                HeroButton(
                    action = hero.secondaryAction,
                    onIssuesClick = onIssuesClick,
                    onResultsClick = onResultsClick,
                    secondary = true,
                )
            }
        }
    }
}

@Composable
private fun HeroButton(
    action: DashboardHeroAction,
    onIssuesClick: () -> Unit,
    onResultsClick: () -> Unit,
    secondary: Boolean = false,
) {
    val onClick = when (action) {
        DashboardHeroAction.Issues -> onIssuesClick
        DashboardHeroAction.Results -> onResultsClick
    }
    val shape = CircleShape
    val minHeight = Modifier.defaultMinSize(minHeight = 42.dp)
    if (secondary) {
        OutlinedButton(
            onClick = onClick,
            modifier = minHeight,
            shape = shape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.44f)),
        ) {
            Text(action.label, style = DashPillStyle.copy(fontSize = 13.sp, lineHeight = 18.sp))
        }
    } else {
        Button(
            onClick = onClick,
            modifier = minHeight,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            Text(action.label, style = DashPillStyle.copy(fontSize = 13.sp, lineHeight = 18.sp))
        }
    }
}
