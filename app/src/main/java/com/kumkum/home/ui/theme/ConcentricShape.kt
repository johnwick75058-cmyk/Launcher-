package com.kumkum.home.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Enforces the concentric corners rule everywhere in the UI:
 * inner corner radius = outer corner radius - padding - border width.
 */
fun concentricRadius(outer: Dp, padding: Dp = 0.dp, border: Dp = 0.dp): Dp {
    return (outer - padding - border).coerceAtLeast(0.dp)
}

fun concentricRoundedShape(outer: Dp, padding: Dp = 0.dp, border: Dp = 0.dp): RoundedCornerShape {
    return RoundedCornerShape(concentricRadius(outer, padding, border))
}

/**
 * iOS-style rounded-square corner radius: ~22% of icon tile size.
 */
fun iconCornerRadius(iconSize: Dp): Dp = iconSize * 0.22f

object ConcentricMetrics {
    // Floating glass dock: 32dp outer - 18dp padding - 1dp border = 13dp inner icon radius
    // (13dp / 58dp icon ≈ 22.4%, matching iOS squircle feel and concentric geometry)
    val DockOuterRadius = 32.dp
    val DockBorderWidth = 1.dp
    val DockPadding = 18.dp
    val DockIconRadius = concentricRadius(DockOuterRadius, DockPadding, DockBorderWidth)
    val DockIconSize = 58.dp

    // App drawer sheet: 40dp top corners - 16dp padding - 1dp border = 23dp search pill radius
    val DrawerTopRadius = 40.dp
    val DrawerBorderWidth = 1.dp
    val DrawerHorizontalPadding = 16.dp
    val SearchPillRadius = concentricRadius(DrawerTopRadius, DrawerHorizontalPadding, DrawerBorderWidth)
    val SearchPillHeight = 48.dp
    val SearchPillBorderWidth = 1.dp
    val SearchPillInnerPadding = 6.dp
    val SearchClearRadius = concentricRadius(
        SearchPillRadius,
        SearchPillInnerPadding,
        SearchPillBorderWidth
    )

    // Setup glass card: 32dp outer - 16dp padding - 1dp border = 15dp inner element radius
    val SetupCardRadius = 32.dp
    val SetupCardBorderWidth = 1.dp
    val SetupCardPadding = 16.dp
    val SetupInnerRadius = concentricRadius(SetupCardRadius, SetupCardPadding, SetupCardBorderWidth)
    val SetupButtonBorderWidth = 1.dp
    val SetupButtonInnerInset = 4.dp
    val SetupButtonInnerRadius = concentricRadius(
        SetupInnerRadius,
        SetupButtonInnerInset,
        SetupButtonBorderWidth
    )
}
