package com.example.iposhare_v1.ui.portfolio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
internal fun PortfolioFilterSheetEffect(
    visible: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
) {
    val currentVisibilityChange by rememberUpdatedState(onVisibilityChange)

    SideEffect {
        currentVisibilityChange(visible)
    }
    DisposableEffect(Unit) {
        onDispose {
            currentVisibilityChange(false)
        }
    }
}
