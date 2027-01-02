package com.kumkum.home

import com.kumkum.home.data.HomeLayoutManager
import com.kumkum.home.data.WidgetGridMath
import com.kumkum.home.model.LauncherLayoutState
import com.kumkum.home.model.PlacedWidget
import com.kumkum.home.model.WidgetKind
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetGridMathTest {

    @Test
    fun snapsWidgetMinSizeAndTargetCellsToGrid() {
        // Android 12+ targetCellWidth/Height takes precedence
        assertEquals(4 to 2, WidgetGridMath.spanForMinSize(100, 100, targetCellWidth = 4, targetCellHeight = 2))

        // Legacy dp fallback: ceil((dp + 30) / 70)
        assertEquals(2 to 1, WidgetGridMath.spanForMinSize(110, 40))
        assertEquals(4 to 3, WidgetGridMath.spanForMinSize(320, 180))
    }

    @Test
    fun snapResizeClampsToMinAndMaxGridBounds() {
        assertEquals(3, WidgetGridMath.snapResizeSpan(startSpan = 2, dragDeltaPx = 95f, cellSizePx = 100f, minSpan = 1, maxSpan = 4))
        assertEquals(4, WidgetGridMath.snapResizeSpan(startSpan = 3, dragDeltaPx = 400f, cellSizePx = 100f, minSpan = 1, maxSpan = 4))
        assertEquals(1, WidgetGridMath.snapResizeSpan(startSpan = 2, dragDeltaPx = -300f, cellSizePx = 100f, minSpan = 1, maxSpan = 4))
    }

    @Test
    fun resizingTodoWidgetUpdatesSmallOrWideKindAutomatically() {
        val state = LauncherLayoutState(
            pages = listOf(emptyList()),
            widgets = listOf(PlacedWidget("w1", WidgetKind.TODO_SMALL, colSpan = 2, rowSpan = 2))
        )

        val widened = HomeLayoutManager.resizeWidget(state, "w1", colSpan = 4, rowSpan = 2)
        assertEquals(WidgetKind.TODO_WIDE, widened.widgets.first().kind)
        assertEquals(4, widened.widgets.first().colSpan)

        val large = HomeLayoutManager.resizeWidget(widened, "w1", colSpan = 4, rowSpan = 4)
        assertEquals(WidgetKind.TODO_LARGE, large.widgets.first().kind)
        assertEquals(4, large.widgets.first().rowSpan)

        val xlarge = HomeLayoutManager.resizeWidget(large, "w1", colSpan = 4, rowSpan = 5)
        assertEquals(WidgetKind.TODO_XLARGE, xlarge.widgets.first().kind)
        assertEquals(5, xlarge.widgets.first().rowSpan)

        val narrowed = HomeLayoutManager.resizeWidget(xlarge, "w1", colSpan = 2, rowSpan = 3)
        assertEquals(WidgetKind.TODO_SMALL, narrowed.widgets.first().kind)
        assertEquals(2, narrowed.widgets.first().colSpan)
        assertEquals(3, narrowed.widgets.first().rowSpan)

        val removed = HomeLayoutManager.removeWidget(narrowed, "w1")
        assertEquals(0, removed.widgets.size)
    }
}
