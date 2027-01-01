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
    fun concentricRadiusAppliesExactFormula() {
        assertEquals(13.dp, concentricRadius(outer = 32.dp, padding = 18.dp, border = 1.dp))
        assertEquals(23.dp, concentricRadius(outer = 40.dp, padding = 16.dp, border = 1.dp))
        assertEquals(15.dp, concentricRadius(outer = 32.dp, padding = 16.dp, border = 1.dp))
        assertEquals(0.dp, concentricRadius(outer = 8.dp, padding = 10.dp, border = 1.dp))
    }

    @Test
    fun sharedMetricsSatisfyConcentricRuleAndIosIconRatio() {
        assertEquals(13.dp, ConcentricMetrics.DockIconRadius)
        val dockRatio = ConcentricMetrics.DockIconRadius.value / ConcentricMetrics.DockIconSize.value
        assertTrue("Expected ~22% icon ratio, got $dockRatio", dockRatio in 0.20f..0.24f)

        assertEquals(23.dp, ConcentricMetrics.SearchPillRadius)
        assertEquals(16.dp, ConcentricMetrics.SearchClearRadius)
        assertEquals(15.dp, ConcentricMetrics.SetupInnerRadius)
        assertEquals(10.dp, ConcentricMetrics.SetupButtonInnerRadius)

        // Version 2 overlays & menus
        assertEquals(17.dp, ConcentricMetrics.MenuItemRadius)
        assertEquals(19.dp, ConcentricMetrics.EditMenuItemRadius)
        assertEquals(17.dp, ConcentricMetrics.SheetInnerRadius)
        assertEquals(10.dp, ConcentricMetrics.SheetInnerBadgeRadius)

        // Version 3 widgets & reminder banner
        assertEquals(15.dp, ConcentricMetrics.WidgetInnerRadius)
        assertEquals(13.dp, ConcentricMetrics.TodoRowRadius)
        assertEquals(13.dp, ConcentricMetrics.ReminderInnerRadius)

        val tileRadius = iconCornerRadius(60.dp)
        assertEquals(13.2f, tileRadius.value, 0.01f)
    }
}
