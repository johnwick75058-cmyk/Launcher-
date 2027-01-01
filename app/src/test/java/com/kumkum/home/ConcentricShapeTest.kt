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
        assertEquals(15.dp, concentricRadius(outer = 28.dp, padding = 12.dp, border = 1.dp))
        assertEquals(23.dp, concentricRadius(outer = 40.dp, padding = 16.dp, border = 1.dp))
        assertEquals(19.dp, concentricRadius(outer = 32.dp, padding = 12.dp, border = 1.dp))
        // Floor rule: never below half the outer radius
        assertEquals(16.dp, concentricRadius(outer = 32.dp, padding = 18.dp, border = 1.dp))
        assertEquals(4.dp, concentricRadius(outer = 8.dp, padding = 10.dp, border = 1.dp))
    }

    @Test
    fun sharedMetricsSatisfyConcentricRuleAndIosIconRatio() {
        assertEquals(15.dp, ConcentricMetrics.DockIconRadius)
        val dockRatio = ConcentricMetrics.DockIconRadius.value / ConcentricMetrics.DockIconSize.value
        assertTrue("Expected 22-25% icon ratio, got $dockRatio", dockRatio in 0.22f..0.26f)

        assertEquals(23.dp, ConcentricMetrics.SearchPillRadius)
        assertEquals(18.dp, ConcentricMetrics.SearchClearRadius)
        assertEquals(19.dp, ConcentricMetrics.SetupInnerRadius)
        assertEquals(14.dp, ConcentricMetrics.SetupButtonInnerRadius)

        // Overlays & menus
        assertEquals(15.dp, ConcentricMetrics.MenuItemRadius)
        assertEquals(19.dp, ConcentricMetrics.EditMenuItemRadius)
        assertEquals(19.dp, ConcentricMetrics.SheetInnerRadius)
        assertEquals(14.dp, ConcentricMetrics.SheetInnerBadgeRadius)

        // Widgets & reminder / celebration / Vansh cards
        assertEquals(15.dp, ConcentricMetrics.WidgetInnerRadius)
        assertEquals(15.dp, ConcentricMetrics.TodoRowRadius)
        assertEquals(15.dp, ConcentricMetrics.ReminderInnerRadius)

        // Assert DESIGN.md invariant: every inner radius >= outer / 2
        val pairs = listOf(
            "Dock" to (ConcentricMetrics.DockOuterRadius to ConcentricMetrics.DockIconRadius),
            "DrawerSearch" to (ConcentricMetrics.DrawerTopRadius to ConcentricMetrics.SearchPillRadius),
            "SearchClear" to (ConcentricMetrics.SearchPillRadius to ConcentricMetrics.SearchClearRadius),
            "SetupCard" to (ConcentricMetrics.SetupCardRadius to ConcentricMetrics.SetupInnerRadius),
            "SetupButton" to (ConcentricMetrics.SetupInnerRadius to ConcentricMetrics.SetupButtonInnerRadius),
            "Menu" to (ConcentricMetrics.MenuOuterRadius to ConcentricMetrics.MenuItemRadius),
            "EditMenu" to (ConcentricMetrics.EditMenuOuterRadius to ConcentricMetrics.EditMenuItemRadius),
            "Sheet" to (ConcentricMetrics.SheetOuterRadius to ConcentricMetrics.SheetInnerRadius),
            "SheetBadge" to (ConcentricMetrics.SheetInnerRadius to ConcentricMetrics.SheetInnerBadgeRadius),
            "Widget" to (ConcentricMetrics.WidgetOuterRadius to ConcentricMetrics.WidgetInnerRadius),
            "TodoRow" to (ConcentricMetrics.WidgetOuterRadius to ConcentricMetrics.TodoRowRadius),
            "Reminder" to (ConcentricMetrics.ReminderOuterRadius to ConcentricMetrics.ReminderInnerRadius)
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
