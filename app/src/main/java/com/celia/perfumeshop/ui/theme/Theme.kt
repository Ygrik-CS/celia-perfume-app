package com.celia.perfumeshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CeliaLightColorScheme = lightColorScheme(
    primary = CeliaVioletDeep,
    onPrimary = CeliaBackgroundWhite,
    primaryContainer = CeliaLavenderMain,
    onPrimaryContainer = CeliaIndigoText,
    secondary = CeliaVioletMedium,
    onSecondary = CeliaBackgroundWhite,
    background = CeliaBackgroundWhite,
    onBackground = CeliaTextPrimary,
    surface = CeliaBackgroundWhite,
    onSurface = CeliaTextPrimary,
    surfaceVariant = CeliaCardGray,
    onSurfaceVariant = CeliaTextSecondary,
    outline = CeliaBorderLight,
    error = CeliaOldPriceRed
)

@Composable
fun CeliaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CeliaLightColorScheme,
        typography = Typography,
        content = content
    )
}