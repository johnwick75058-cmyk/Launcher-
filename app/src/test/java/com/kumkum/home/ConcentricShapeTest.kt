package com.kumkum.home

import androidx.compose.ui.unit.dp
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.concentricRadius
import com.kumkum.home.ui.theme.iconCornerRadius
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConcentricShapeTest {

    @Test
    fun concentricRadiusAppliesExactFormulaAndHalfOuterFloor() {
        assertEquals(23.dp, concentricRadius(outer = 36.dp, padding = 12.dp, border = 1.dp))
        assertEquals(19.dp, concentricRadius(outer = 32.dp, padding = 12.dp, border = 1.dp))
        assertEquals(19.dp, concentricRadius(outer = 28.dp, padding = 8.dp, border = 1.dp))
        assertEquals(15.dp, concentricRadius(outer = 28.dp, padding = 12.dp, border = 1.dp))
        // Floor rule: never below half the outer radius
        assertEquals(14.dp, concentricRadius(outer = 28.dp, padding = 16.dp, border = 1.dp))
        assertEquals(4.dp, concentricRadius(outer = 8.dp, padding = 10.dp, border = 1.dp))
    }

    @Test
    fun sharedMetricsSatisfyDesignMdV8ConcentricRule() {
        assertEquals(36.dp, ConcentricMetrics.DockOuterRadius)
        assertEquals(23.dp, ConcentricMetrics.DockIconRadius)

        assertEquals(50.dp, ConcentricMetrics.ButtonHeight)
        assertEquals(25.dp, ConcentricMetrics.ButtonRadius)
        assertEquals(25.dp, ConcentricMetrics.SearchPillRadius)
        assertEquals(20.dp, ConcentricMetrics.SearchClearRadius)

        assertEquals(28.dp, ConcentricMetrics.SetupCardRadius)
        assertEquals(15.dp, ConcentricMetrics.SetupInnerRadius)
        assertEquals(10.dp, ConcentricMetrics.SetupButtonInnerRadius)

        assertEquals(28.dp, ConcentricMetrics.MenuOuterRadius)
        assertEquals(19.dp, ConcentricMetrics.MenuItemRadius)
        assertEquals(28.dp, ConcentricMetrics.EditMenuOuterRadius)
        assertEquals(19.dp, ConcentricMetrics.EditMenuItemRadius)
        assertEquals(28.dp, ConcentricMetrics.SheetOuterRadius)
        assertEquals(15.dp, ConcentricMetrics.SheetInnerRadius)
        assertEquals(10.dp, ConcentricMetrics.SheetInnerBadgeRadius)

        // Cards (28 - 16 - 1 = 11 -> floored to 14dp)
        assertEquals(28.dp, ConcentricMetrics.WidgetOuterRadius)
        assertEquals(14.dp, ConcentricMetrics.WidgetInnerRadius)
        assertEquals(14.dp, ConcentricMetrics.TodoRowRadius)
        assertEquals(14.dp, ConcentricMetrics.ReminderInnerRadius)

        // App Library cards & mini cluster
        assertEquals(32.dp, ConcentricMetrics.LibraryCardOuterRadius)
        assertEquals(19.dp, ConcentricMetrics.LibraryCardInnerRadius)
        assertEquals(16.dp, ConcentricMetrics.LibraryClusterRadius)
        assertEquals(11.dp, ConcentricMetrics.LibraryMiniIconRadius)

        val pairs = listOf(
            "Dock" to (ConcentricMetrics.DockOuterRadius to ConcentricMetrics.DockIconRadius),
            "SearchClear" to (ConcentricMetrics.SearchPillRadius to ConcentricMetrics.SearchClearRadius),
            "SetupCard" to (ConcentricMetrics.SetupCardRadius to ConcentricMetrics.SetupInnerRadius),
            "SetupButton" to (ConcentricMetrics.SetupInnerRadius to ConcentricMetrics.SetupButtonInnerRadius),
            "Menu" to (ConcentricMetrics.MenuOuterRadius to ConcentricMetrics.MenuItemRadius),
            "EditMenu" to (ConcentricMetrics.EditMenuOuterRadius to ConcentricMetrics.EditMenuItemRadius),
            "Sheet" to (ConcentricMetrics.SheetOuterRadius to ConcentricMetrics.SheetInnerRadius),
            "SheetBadge" to (ConcentricMetrics.SheetInnerRadius to ConcentricMetrics.SheetInnerBadgeRadius),
            "Widget" to (ConcentricMetrics.WidgetOuterRadius to ConcentricMetrics.WidgetInnerRadius),
            "TodoRow" to (ConcentricMetrics.WidgetOuterRadius to ConcentricMetrics.TodoRowRadius),
            "Reminder" to (ConcentricMetrics.ReminderOuterRadius to ConcentricMetrics.ReminderInnerRadius),
            "LibraryCard" to (ConcentricMetrics.LibraryCardOuterRadius to ConcentricMetrics.LibraryCardInnerRadius),
            "LibraryMini" to (ConcentricMetrics.LibraryClusterRadius to ConcentricMetrics.LibraryMiniIconRadius)
        )
        pairs.forEach { (name, radii) ->
            val (outer, inner) = radii
            assertTrue(
                "$name inner ($inner) must be >= outer/2 (${outer / 2f})",
                inner.value >= outer.value / 2f
            )
        }

        val tileRadius = iconCornerRadius(60.dp)
        assertEquals(13.2f, tileRadius.value, 0.01f)
    }
}
