package com.kumkum.home.data

import kotlin.math.ceil

/**
 * Pure math snapping Android widget minimum sizes and resize gestures to the 4-column home grid.
 */
object WidgetGridMath {
    const val MAX_COLUMNS = 4
    const val MAX_ROWS = 4

    fun spanForMinSize(
        minWidthDp: Int,
        minHeightDp: Int,
        targetCellWidth: Int = 0,
        targetCellHeight: Int = 0,
        maxRows: Int = MAX_ROWS
    ): Pair<Int, Int> {
        val cols = if (targetCellWidth > 0) {
            targetCellWidth
        } else {
            ceil((minWidthDp + 30) / 70.0).toInt()
        }.coerceIn(1, MAX_COLUMNS)

        val rows = if (targetCellHeight > 0) {
            targetCellHeight
        } else {
            ceil((minHeightDp + 30) / 70.0).toInt()
        }.coerceIn(1, maxRows.coerceAtLeast(1))

        return cols to rows
    }

    fun snapResizeSpan(
        startSpan: Int,
        dragDeltaPx: Float,
        cellSizePx: Float,
        minSpan: Int,
        maxSpan: Int
    ): Int {
        if (cellSizePx <= 0f) return startSpan.coerceIn(minSpan, maxSpan)
        val deltaCells = kotlin.math.round(dragDeltaPx / cellSizePx).toInt()
        return (startSpan + deltaCells).coerceIn(minSpan, maxSpan)
    }

    /**
     * How many icon rows a widget section occupies on a page (at most [rowsPerPage]).
     */
    fun clampWidgetSpanToPage(colSpan: Int, rowSpan: Int, rowsPerPage: Int): Pair<Int, Int> {
        return colSpan.coerceIn(1, MAX_COLUMNS) to rowSpan.coerceIn(1, rowsPerPage.coerceAtLeast(1))
    }
}
