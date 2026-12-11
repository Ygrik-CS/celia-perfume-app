package com.celia.perfumeshop.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private const val THEME_PREFS_NAME = "celia_prefs"
private const val KEY_DARK_THEME = "dark_theme"

fun loadSavedDarkTheme(context: Context): Boolean {
    return context.getSharedPreferences(THEME_PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_DARK_THEME, false)
}

fun saveDarkTheme(context: Context, isDark: Boolean) {
    context.getSharedPreferences(THEME_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_DARK_THEME, isDark)
        .apply()
}

private val CeliaLightColorScheme = lightColorScheme(
    primary = CeliaVioletDeep,
    onPrimary = Color.White,
    primaryContainer = CeliaLavenderMain,
    onPrimaryContainer = CeliaLightIndigo,
    secondary = CeliaVioletMedium,
    onSecondary = Color.White,
    background = CeliaLightBackground,
    onBackground = CeliaLightTextPrimary,
    surface = CeliaLightBackground,
    onSurface = CeliaLightTextPrimary,
    surfaceVariant = CeliaLightCard,
    onSurfaceVariant = CeliaLightTextSecondary,
    outline = CeliaLightBorder,
    error = CeliaOldPriceRed
)

private val CeliaDarkColorScheme = darkColorScheme(
    primary = CeliaVioletDarkAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A2475),
    onPrimaryContainer = CeliaDarkIndigo,
    secondary = CeliaLavenderMain,
    onSecondary = CeliaDarkBackground,
    background = CeliaDarkBackground,
    onBackground = CeliaDarkTextPrimary,
    surface = CeliaDarkBackground,
    onSurface = CeliaDarkTextPrimary,
    surfaceVariant = CeliaDarkCard,
    onSurfaceVariant = CeliaDarkTextSecondary,
    outline = CeliaDarkBorder,
    error = CeliaOldPriceRed
)

@Composable
fun CeliaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) CeliaDarkPalette else CeliaLightPalette
    val colorScheme = if (darkTheme) CeliaDarkColorScheme else CeliaLightColorScheme

    CompositionLocalProvider(LocalCeliaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
