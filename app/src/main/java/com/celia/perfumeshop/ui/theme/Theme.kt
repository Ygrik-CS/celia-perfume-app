package com.celia.perfumeshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CeliaPlumDark = Color(0xFF29152F)
val CeliaPlumSoft = Color(0xFF56334F)
val CeliaRoseDust = Color(0xFFE8C7D3)
val CeliaRoseLight = Color(0xFFF5E9E8)
val CeliaComfortBg = Color(0xFFFAF6F7)
val CeliaSurfaceCard = Color(0xFFFFFFFF)
val CeliaTextSecondary = Color(0xFF6B4C63)
val CeliaSuccessSoft = Color(0xFF3E6B52)

private val CeliaLightColorScheme = lightColorScheme(
    primary = CeliaPlumDark,
    onPrimary = CeliaRoseLight,
    primaryContainer = CeliaRoseDust,
    onPrimaryContainer = CeliaPlumDark,
    secondary = CeliaPlumSoft,
    onSecondary = CeliaRoseLight,
    secondaryContainer = CeliaRoseLight,
    onSecondaryContainer = CeliaPlumDark,
    background = CeliaComfortBg,
    onBackground = CeliaPlumDark,
    surface = CeliaSurfaceCard,
    onSurface = CeliaPlumDark,
    surfaceVariant = CeliaRoseLight,
    onSurfaceVariant = CeliaPlumSoft,
    outline = Color(0xFFD5BCC7)
)

val CeliaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        color = CeliaPlumDark
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = CeliaPlumDark
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = CeliaPlumDark
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = CeliaPlumDark
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = CeliaTextSecondary
    )
)

@Composable
fun CeliaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CeliaLightColorScheme,
        typography = CeliaTypography,
        content = content
    )
}