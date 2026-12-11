package com.celia.perfumeshop.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Фирменная сиренево-фиолетовая палитра Celia (базовые цвета)
val CeliaLavenderLight = Color(0xFFD5C1F8)
val CeliaLavenderMain = Color(0xFFB799F0)
val CeliaVioletMedium = Color(0xFF8C64E2)
val CeliaVioletDeep = Color(0xFF5E35D8)
val CeliaVioletDarkAccent = Color(0xFF7C56EE)

val CeliaLightBackground = Color(0xFFFFFFFF)
val CeliaLightCard = Color(0xFFF3F3F6)
val CeliaLightBorder = Color(0xFFE4E0EE)
val CeliaLightTextPrimary = Color(0xFF1F1B2E)
val CeliaLightTextSecondary = Color(0xFF7D788D)
val CeliaLightIndigo = Color(0xFF28194E)

val CeliaDarkBackground = Color(0xFF12101B)
val CeliaDarkCard = Color(0xFF1E1A2E)
val CeliaDarkBorder = Color(0xFF342E49)
val CeliaDarkTextPrimary = Color(0xFFF4F1FA)
val CeliaDarkTextSecondary = Color(0xFFA8A0BD)
val CeliaDarkIndigo = Color(0xFFE2D7FA)

val CeliaOldPriceRed = Color(0xFFE53935)
val CeliaStarGold = Color(0xFFFFC107)
val CeliaSuccessGreen = Color(0xFF2E9E5B)

@Immutable
data class CeliaPalette(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val indigoText: Color,
    val headerGradient: Brush,
    val shimmerBase: Color,
    val shimmerHighlight: Color
)

val CeliaLightPalette = CeliaPalette(
    isDark = false,
    background = CeliaLightBackground,
    card = CeliaLightCard,
    border = CeliaLightBorder,
    textPrimary = CeliaLightTextPrimary,
    textSecondary = CeliaLightTextSecondary,
    indigoText = CeliaLightIndigo,
    headerGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFC8AFF5), Color(0xFFAE8CEB))
    ),
    shimmerBase = Color(0xFFEBE8F2),
    shimmerHighlight = Color(0xFFF8F6FC)
)

val CeliaDarkPalette = CeliaPalette(
    isDark = true,
    background = CeliaDarkBackground,
    card = CeliaDarkCard,
    border = CeliaDarkBorder,
    textPrimary = CeliaDarkTextPrimary,
    textSecondary = CeliaDarkTextSecondary,
    indigoText = CeliaDarkIndigo,
    headerGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF472A94), Color(0xFF2D1B63))
    ),
    shimmerBase = Color(0xFF252038),
    shimmerHighlight = Color(0xFF373052)
)

val LocalCeliaPalette = staticCompositionLocalOf { CeliaLightPalette }

// Тема-зависимые токены (автоматически адаптируются к Светлой / Тёмной теме)
val CeliaBackgroundWhite: Color
    @Composable @ReadOnlyComposable get() = LocalCeliaPalette.current.background

val CeliaCardGray: Color
    @Composable @ReadOnlyComposable get() = LocalCeliaPalette.current.card

val CeliaTextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalCeliaPalette.current.textPrimary

val CeliaTextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalCeliaPalette.current.textSecondary

val CeliaIndigoText: Color
    @Composable @ReadOnlyComposable get() = LocalCeliaPalette.current.indigoText

val CeliaHeaderGradient: Brush
    @Composable @ReadOnlyComposable get() = LocalCeliaPalette.current.headerGradient

val CeliaSplashGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFD2BDF7),
        Color(0xFFB392EE),
        Color(0xFF936CE3)
    )
)
