package com.kumkum.home.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val KumkumColorScheme = darkColorScheme(
    primary = KumkumColors.SkyRose,
    onPrimary = KumkumColors.TextPrimary,
    secondary = KumkumColors.SkyPetalPink,
    background = KumkumColors.SkyDeepRose,
    surface = KumkumColors.SkyRose,
    onBackground = KumkumColors.TextPrimary,
    onSurface = KumkumColors.TextPrimary
)

private val KumkumTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Thin,
        fontSize = 76.sp,
        lineHeight = 82.sp,
        letterSpacing = (-2).sp,
        color = KumkumColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 34.sp,
        color = KumkumColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        color = KumkumColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = KumkumColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = KumkumColors.TextPrimary
    )
)

@Composable
fun KumkumHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KumkumColorScheme,
        typography = KumkumTypography,
        content = content
    )
}
