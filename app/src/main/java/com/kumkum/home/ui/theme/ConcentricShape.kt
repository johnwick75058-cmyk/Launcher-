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
    val ScreenMargin = 20.dp
    val Xl = 20.dp
    val Xxl = 24.dp
    val Xxxl = 32.dp
    val MinTouchTarget = 48.dp
    val ButtonHeight = 50.dp
    val MenuRowHeight = 52.dp
}

/**
 * Enforces both DESIGN.md concentric corner invariants everywhere:
 * inner radius = outer radius - padding - border width
 * and inner radius >= outer radius / 2.
 */
fun concentricRadius(outer: Dp, padding: Dp = 0.dp, border: Dp = 0.dp): Dp {
    val computed = (outer - padding - border).coerceAtLeast(0.dp)
    return computed.coerceAtLeast(outer / 2f)
}

fun concentricRoundedShape(outer: Dp, padding: Dp = 0.dp, border: Dp = 0.dp): RoundedCornerShape {
    return RoundedCornerShape(concentricRadius(outer, padding, border))
}

/**
 * Uniform iOS-style squircle corner radius (~22% of tile size).
 */
fun iconCornerRadius(iconSize: Dp): Dp = iconSize * 0.22f

object ConcentricMetrics {
    // Floating glass dock: 36dp outer - 12dp padding - 1dp border = 23dp (>= 18dp)
    val DockOuterRadius = 36.dp
    val DockBorderWidth = 1.dp
    val DockPadding = Spacing.Md
    val DockIconRadius = concentricRadius(DockOuterRadius, DockPadding, DockBorderWidth)
    val DockIconSize = 60.dp

    // iOS pill buttons & App Library search pill: 50dp height, 25dp radius - 4dp - 1dp = 20dp (>= 12.5dp)
    val ButtonHeight = Spacing.ButtonHeight
    val ButtonRadius = 25.dp
    val SearchPillHeight = Spacing.ButtonHeight
    val SearchPillRadius = 25.dp
    val SearchPillBorderWidth = 1.dp
    val SearchPillInnerPadding = Spacing.Xs
    val SearchClearRadius = concentricRadius(
        SearchPillRadius,
        SearchPillInnerPadding,
        SearchPillBorderWidth
    )

    // Sheet top corners: 28dp outer - 12dp padding - 1dp border = 15dp (>= 14dp)
    val DrawerTopRadius = 28.dp
    val DrawerBorderWidth = 1.dp
    val DrawerHorizontalPadding = Spacing.ScreenMargin

    // Setup card: 28dp outer - 12dp padding - 1dp border = 15dp (>= 14dp)
    val SetupCardRadius = 28.dp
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

    // Icon context menu: 28dp outer - 8dp padding - 1dp border = 19dp (>= 14dp)
    val MenuOuterRadius = 28.dp
    val MenuBorderWidth = 1.dp
    val MenuPadding = Spacing.Sm
    val MenuItemRadius = concentricRadius(MenuOuterRadius, MenuPadding, MenuBorderWidth)

    // Edit mode menu: 28dp outer - 8dp padding - 1dp border = 19dp (>= 14dp)
    val EditMenuOuterRadius = 28.dp
    val EditMenuBorderWidth = 1.dp
    val EditMenuPadding = Spacing.Sm
    val EditMenuItemRadius = concentricRadius(EditMenuOuterRadius, EditMenuPadding, EditMenuBorderWidth)

    // Modal sheets (Settings, Pickers, Music, Pages, Category Sheet): 28dp - 12dp - 1dp = 15dp (>= 14dp)
    val SheetOuterRadius = 28.dp
    val SheetBorderWidth = 1.dp
    val SheetPadding = Spacing.Md
    val SheetInnerRadius = concentricRadius(SheetOuterRadius, SheetPadding, SheetBorderWidth)
    val SheetInnerCardPadding = Spacing.Xs
    val SheetInnerBadgeRadius = concentricRadius(SheetInnerRadius, SheetInnerCardPadding, 1.dp)

    // Cards (To Do, widgets, Reminders, Vansh, Celebration): 28dp outer - 16dp padding - 1dp border = 11dp -> floor 14dp
    val WidgetOuterRadius = 28.dp
    val WidgetBorderWidth = 1.dp
    val WidgetPadding = Spacing.Lg
    val WidgetInnerRadius = concentricRadius(WidgetOuterRadius, WidgetPadding, WidgetBorderWidth)
    val TodoPadding = Spacing.Lg
    val TodoRowRadius = concentricRadius(WidgetOuterRadius, TodoPadding, WidgetBorderWidth)

    val ReminderOuterRadius = 28.dp
    val ReminderBorderWidth = 1.dp
    val ReminderPadding = Spacing.Lg
    val ReminderInnerRadius = concentricRadius(ReminderOuterRadius, ReminderPadding, ReminderBorderWidth)

    // App Library category card: 32dp outer - 12dp padding - 1dp border = 19dp (>= 16dp)
    val LibraryCardOuterRadius = 32.dp
    val LibraryCardBorderWidth = 1.dp
    val LibraryCardPadding = Spacing.Md
    val LibraryCardInnerRadius = concentricRadius(
        LibraryCardOuterRadius,
        LibraryCardPadding,
        LibraryCardBorderWidth
    )
    val LibraryClusterRadius = 16.dp
    val LibraryClusterPadding = Spacing.Xs
    val LibraryMiniIconRadius = concentricRadius(LibraryClusterRadius, LibraryClusterPadding, 1.dp)
}
