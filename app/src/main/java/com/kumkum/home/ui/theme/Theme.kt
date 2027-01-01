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
    primary = KumkumColors.AccentHeartPink,
    onPrimary = KumkumColors.SoftWhite,
    secondary = KumkumColors.BlushPink,
    background = KumkumColors.DeepRose,
    surface = KumkumColors.DeepRose,
    onBackground = KumkumColors.SoftWhite,
    onSurface = KumkumColors.SoftWhite
)

// DESIGN.md: one font family, clock thin & large, body text >= 14sp, big message 34sp.
private val KumkumTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Thin,
        fontSize = 76.sp,
        lineHeight = 80.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum",
        color = KumkumColors.SoftWhite
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = KumkumColors.SoftWhite
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = KumkumColors.SoftWhite
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = KumkumColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = KumkumColors.SoftWhite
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
