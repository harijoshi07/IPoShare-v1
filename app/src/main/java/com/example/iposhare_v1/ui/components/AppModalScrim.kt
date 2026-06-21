package com.example.iposhare_v1.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

internal val AppModalScrimColor = Color(0x571F1C18)

@Composable
fun AppModalScrim(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = AppModalScrimColor,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color)
            .clickable(onClick = onDismiss),
    )
}

@Composable
fun AppModalSystemBarScrim(
    visible: Boolean,
    modifier: Modifier = Modifier,
    color: Color = AppModalScrimColor,
) {
    if (!visible) return

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(color),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(color),
        )
    }
}
