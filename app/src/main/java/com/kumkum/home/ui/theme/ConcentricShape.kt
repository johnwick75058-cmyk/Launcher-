package com.kumkum.home.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 4dp spacing grid tokens defined in DESIGN.md.
 */
object Spacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
    val Xxxl = 32.dp
    val MinTouchTarget = 48.dp
}

/**
 * Enforces both DESIGN.md concentric corner rules everywhere:
 * inner radius = outer radius - padding - border width
 * and inner radius >= outer radius / 2 (clamped cleanly so corners never look mismatched).
 */
fun concentricRadius(outer: Dp, padding: Dp = 0.dp, border: Dp = 0.dp): Dp {
    val computed = (outer - padding - border).coerceAtLeast(0.dp)
    return computed.coerceAtLeast(outer / 2f)
}

fun concentricRoundedShape(outer: Dp, padding: Dp = 0.dp, border: Dp = 0.dp): RoundedCornerShape {
    return RoundedCornerShape(concentricRadius(outer, padding, border))
}

/**
 * iOS-style rounded-square corner radius: ~22-25% of icon tile size.
 */
fun iconCornerRadius(iconSize: Dp): Dp = iconSize * 0.22f

object ConcentricMetrics {
    // Floating glass dock: 28dp outer - 12dp padding - 1dp border = 15dp (>= 14dp half-outer)
    val DockOuterRadius = 28.dp
    val DockBorderWidth = 1.dp
    val DockPadding = Spacing.Md
    val DockIconRadius = concentricRadius(DockOuterRadius, DockPadding, DockBorderWidth)
    val DockIconSize = 60.dp

    // App drawer sheet: 40dp top corners - 16dp padding - 1dp border = 23dp (>= 20dp)
    val DrawerTopRadius = 40.dp
    val DrawerBorderWidth = 1.dp
    val DrawerHorizontalPadding = Spacing.Lg
    val SearchPillRadius = concentricRadius(DrawerTopRadius, DrawerHorizontalPadding, DrawerBorderWidth)
    val SearchPillHeight = Spacing.MinTouchTarget
    val SearchPillBorderWidth = 1.dp
    val SearchPillInnerPadding = Spacing.Xs
    val SearchClearRadius = concentricRadius(
        SearchPillRadius,
        SearchPillInnerPadding,
        SearchPillBorderWidth
    )

    // Setup glass card: 32dp outer - 12dp padding - 1dp border = 19dp (>= 16dp)
    val SetupCardRadius = 32.dp
    val SetupCardBorderWidth = 1.dp
    val SetupCardPadding = Spacing.Md
    val SetupInnerRadius = concentricRadius(SetupCardRadius, SetupCardPadding, SetupCardBorderWidth)
    val SetupButtonBorderWidth = 1.dp
    val SetupButtonInnerInset = Spacing.Xs
    val SetupButtonInnerRadius = concentricRadius(
        SetupInnerRadius,
        SetupButtonInnerInset,
        SetupButtonBorderWidth
    )

    // Icon context menu: 24dp outer - 8dp padding - 1dp border = 15dp (>= 12dp)
    val MenuOuterRadius = 24.dp
    val MenuBorderWidth = 1.dp
    val MenuPadding = Spacing.Sm
    val MenuItemRadius = concentricRadius(MenuOuterRadius, MenuPadding, MenuBorderWidth)

    // Edit mode menu: 28dp outer - 8dp padding - 1dp border = 19dp (>= 14dp)
    val EditMenuOuterRadius = 28.dp
    val EditMenuBorderWidth = 1.dp
    val EditMenuPadding = Spacing.Sm
    val EditMenuItemRadius = concentricRadius(EditMenuOuterRadius, EditMenuPadding, EditMenuBorderWidth)

    // Modal sheets (Settings, Pickers, Edit Pages, Music Detail): 32dp - 12dp - 1dp = 19dp (>= 16dp)
    val SheetOuterRadius = 32.dp
    val SheetBorderWidth = 1.dp
    val SheetPadding = Spacing.Md
    val SheetInnerRadius = concentricRadius(SheetOuterRadius, SheetPadding, SheetBorderWidth)
    val SheetInnerCardPadding = Spacing.Xs
    val SheetInnerBadgeRadius = concentricRadius(SheetInnerRadius, SheetInnerCardPadding, 1.dp)

    // Widget cards & To Do rows: 24dp outer - 8dp padding - 1dp border = 15dp (>= 12dp)
    val WidgetOuterRadius = 24.dp
    val WidgetBorderWidth = 1.dp
    val WidgetPadding = Spacing.Sm
    val WidgetInnerRadius = concentricRadius(WidgetOuterRadius, WidgetPadding, WidgetBorderWidth)
    val TodoPadding = Spacing.Sm
    val TodoRowRadius = concentricRadius(WidgetOuterRadius, TodoPadding, WidgetBorderWidth)

    // Reminder / Vansh / Study Celebration card: 28dp outer - 12dp padding - 1dp border = 15dp (>= 14dp)
    val ReminderOuterRadius = 28.dp
    val ReminderBorderWidth = 1.dp
    val ReminderPadding = Spacing.Md
    val ReminderInnerRadius = concentricRadius(ReminderOuterRadius, ReminderPadding, ReminderBorderWidth)
}
