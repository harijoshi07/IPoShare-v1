package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun PortfolioCacheStateContent(
    state: PortfolioCacheState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    loadingMessage: String = "Loading your MeroShare portfolio…",
    emptyMessage: String = "No holdings are available for this account.",
    offlineMessage: String = "You’re offline and no saved portfolio is available yet.",
    errorMessage: String = "Couldn’t sync this portfolio. Your saved account remains unchanged.",
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state == PortfolioCacheState.Loading) {
                CircularProgressIndicator()
            }
            Text(
                text = when (state) {
                    PortfolioCacheState.Loading -> loadingMessage
                    PortfolioCacheState.Empty -> emptyMessage
                    PortfolioCacheState.Offline -> offlineMessage
                    PortfolioCacheState.Error -> errorMessage
                    PortfolioCacheState.Available -> ""
                },
                style = PortfolioBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (state == PortfolioCacheState.Error) {
                Button(onClick = onRefresh) {
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
internal fun PortfolioCacheWarning(
    isOnline: Boolean,
    refreshError: PortfolioRefreshError?,
    modifier: Modifier = Modifier,
) {
    val message = when {
        !isOnline -> "Offline • showing saved portfolio data."
        refreshError == PortfolioRefreshError.AuthenticationFailed ->
            "MeroShare sign-in failed • showing saved data."
        refreshError != null -> "Refresh incomplete • showing saved data."
        else -> return
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = PortfolioBodyStyle,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
