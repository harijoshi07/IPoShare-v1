package com.example.iposhare_v1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WarmNativeColorScheme = lightColorScheme(
    primary = IpoPrimary,
    onPrimary = IpoOnPrimary,
    primaryContainer = IpoPrimaryContainer,
    onPrimaryContainer = IpoOnPrimaryContainer,
    secondary = IpoMutedText,
    onSecondary = Color.White,
    secondaryContainer = IpoSecondarySurface,
    onSecondaryContainer = IpoText,
    tertiary = IpoWarning,
    onTertiary = Color.White,
    tertiaryContainer = IpoWarningContainer,
    onTertiaryContainer = IpoText,
    background = IpoBackground,
    onBackground = IpoText,
    surface = IpoPrimarySurface,
    onSurface = IpoText,
    surfaceVariant = IpoSecondarySurface,
    onSurfaceVariant = IpoMutedText,
    outline = IpoOutline,
    outlineVariant = IpoSecondarySurface,
    error = IpoWarning,
    onError = Color.White,
    errorContainer = IpoWarningContainer,
    onErrorContainer = IpoText,
    inverseSurface = IpoText,
    inverseOnSurface = IpoPrimarySurface,
    inversePrimary = IpoPrimaryContainer,
    surfaceTint = IpoPrimary,
)

@Composable
fun IpoSharev1Theme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WarmNativeColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
