package com.kumkum.home.ui.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.kumkum.home.R
import com.kumkum.home.data.WidgetGridMath
import com.kumkum.home.model.PlacedWidget
import com.kumkum.home.model.TodoItem
import com.kumkum.home.model.WidgetKind
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.MinusVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors

/**
 * Concentric pink glass wrapper hosting either a real Android AppWidgetHostView
 * or Kumkum Home's built-in To Do widget. Supports edit-mode minus badge and
 * edge-drag snapping resize (width/height snapped to the 4-column icon grid).
 */
@Composable
fun HomeWidgetFrame(
    widget: PlacedWidget,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    widthDp: Dp,
    heightDp: Dp,
    cellWidthPx: Float,
    cellHeightPx: Float,
    maxRows: Int,
    isEditing: Boolean,
    todos: List<TodoItem>,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onReorderTodo: (draggedId: String, targetId: String) -> Unit = { _, _ -> },
    onOpenAddTodo: () -> Unit,
    onRemoveWidget: () -> Unit,
    onResizeWidget: (newColSpan: Int, newRowSpan: Int) -> Unit,
    modifier: Modifier = Modifier,
    dimForStudy: Boolean = false,
    onStudyBlockedTap: () -> Unit = {}
) {
    val studyAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (dimForStudy) 0.35f else 1f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = 400,
            easing = androidx.compose.animation.core.FastOutSlowInEasing
        ),
        label = "widgetStudyAlpha"
    )

    Box(
        modifier = modifier
            .width(widthDp)
            .height(heightDp)
            .graphicsLayer { alpha = studyAlpha }
    ) {
        when (widget.kind) {
            WidgetKind.TODO_SMALL,
            WidgetKind.TODO_WIDE,
            WidgetKind.TODO_LARGE,
            WidgetKind.TODO_XLARGE -> {
                TodoWidgetCard(
                    tasks = todos,
                    isWide = widget.colSpan >= 3 ||
                        widget.kind == WidgetKind.TODO_WIDE ||
                        widget.kind == WidgetKind.TODO_LARGE ||
                        widget.kind == WidgetKind.TODO_XLARGE,
                    isLarge = widget.rowSpan >= 4 ||
                        widget.kind == WidgetKind.TODO_LARGE ||
                        widget.kind == WidgetKind.TODO_XLARGE,
                    onToggleTask = onToggleTodo,
                    onDeleteTask = onDeleteTodo,
                    onReorderTask = onReorderTodo,
                    onAddClick = onOpenAddTodo,
                    interactive = !isEditing && !dimForStudy,
                    modifier = Modifier.fillMaxSize()
                )
            }

            WidgetKind.APP_WIDGET -> {
                GlassContainer(
                    cornerRadius = ConcentricMetrics.WidgetOuterRadius,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val info = remember(widget.appWidgetId, widget.providerComponent) {
                        try {
                            appWidgetManager.getAppWidgetInfo(widget.appWidgetId)
                        } catch (_: Exception) {
                            null
                        }
                    }

                    if (info == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.widget_unavailable),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = KumkumColors.TextSecondary
                                )
                            )
                        }
                    } else {
                        val widthInt = widthDp.value.toInt().coerceAtLeast(60)
                        val heightInt = heightDp.value.toInt().coerceAtLeast(60)
                        AndroidView(
                            factory = { ctx ->
                                try {
                                    appWidgetHost.createView(ctx, widget.appWidgetId, info).apply {
                                        setAppWidget(widget.appWidgetId, info)
                                        updateWidgetSizeCompat(this, widthInt, heightInt)
                                    }
                                } catch (_: Exception) {
                                    android.widget.FrameLayout(ctx)
                                }
                            },
                            update = { view ->
                                if (view is android.appwidget.AppWidgetHostView) {
                                    updateWidgetSizeCompat(view, widthInt, heightInt)
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(ConcentricMetrics.WidgetPadding)
                                .clip(RoundedCornerShape(ConcentricMetrics.WidgetInnerRadius))
                        )
                    }
                }
            }
        }

        // Mute & block widget taps softly during Study Mode
        if (dimForStudy && !isEditing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(ConcentricMetrics.WidgetOuterRadius))
                    .background(KumkumColors.DeepRose.copy(alpha = 0.22f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onStudyBlockedTap
                    )
            )
        }

        // Edit-mode overlay: consumes touches so resizing/removing never fights internal widget views
        if (isEditing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(ConcentricMetrics.WidgetOuterRadius))
                    .border(
                        width = 1.5.dp,
                        color = Color.White.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(ConcentricMetrics.WidgetOuterRadius)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            )

            // Top-left minus badge to remove widget
            val removeCd = stringResource(R.string.cd_remove_widget)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-6).dp, y = (-6).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xF0FFE8F0))
                    .border(1.dp, Color.White, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onRemoveWidget
                    )
                    .semantics { contentDescription = removeCd },
                contentAlignment = Alignment.Center
            ) {
                MinusVectorIcon(
                    color = Color(0xFF9C295B),
                    modifier = Modifier.size(13.dp)
                )
            }

            // Right-edge resize handle (snaps column span 1..4)
            val resizeWidthCd = stringResource(R.string.cd_resize_widget_right)
            var widthAccum by remember(widget.id, widget.colSpan) { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 6.dp)
                    .width(20.dp)
                    .height(52.dp)
                    .semantics { contentDescription = resizeWidthCd }
                    .pointerInput(widget.id, widget.colSpan, cellWidthPx) {
                        var startCol = widget.colSpan
                        detectDragGestures(
                            onDragStart = {
                                startCol = widget.colSpan
                                widthAccum = 0f
                            },
                            onDragEnd = { widthAccum = 0f },
                            onDragCancel = { widthAccum = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                widthAccum += dragAmount.x
                                val snapped = WidgetGridMath.snapResizeSpan(
                                    startSpan = startCol,
                                    dragDeltaPx = widthAccum,
                                    cellSizePx = cellWidthPx,
                                    minSpan = 1,
                                    maxSpan = WidgetGridMath.MAX_COLUMNS
                                )
                                if (snapped != widget.colSpan) {
                                    onResizeWidget(snapped, widget.rowSpan)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(1.dp, Color(0x889C295B), RoundedCornerShape(50))
                )
            }

            // Bottom-edge resize handle (snaps row span 1..maxRows)
            val resizeHeightCd = stringResource(R.string.cd_resize_widget_bottom)
            var heightAccum by remember(widget.id, widget.rowSpan) { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 6.dp)
                    .width(56.dp)
                    .height(20.dp)
                    .semantics { contentDescription = resizeHeightCd }
                    .pointerInput(widget.id, widget.rowSpan, cellHeightPx, maxRows) {
                        var startRow = widget.rowSpan
                        detectDragGestures(
                            onDragStart = {
                                startRow = widget.rowSpan
                                heightAccum = 0f
                            },
                            onDragEnd = { heightAccum = 0f },
                            onDragCancel = { heightAccum = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                heightAccum += dragAmount.y
                                val snapped = WidgetGridMath.snapResizeSpan(
                                    startSpan = startRow,
                                    dragDeltaPx = heightAccum,
                                    cellSizePx = cellHeightPx,
                                    minSpan = 1,
                                    maxSpan = maxRows.coerceAtLeast(1)
                                )
                                if (snapped != widget.rowSpan) {
                                    onResizeWidget(widget.colSpan, snapped)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(1.dp, Color(0x889C295B), RoundedCornerShape(50))
                )
            }
        }
    }
}

private fun updateWidgetSizeCompat(
    view: android.appwidget.AppWidgetHostView,
    widthDp: Int,
    heightDp: Int
) {
    val w = widthDp.coerceAtLeast(40)
    val h = heightDp.coerceAtLeast(40)
    val opts = Bundle().apply {
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, w)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, w)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, h)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, h)
    }
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            view.updateAppWidgetSize(opts, listOf(SizeF(w.toFloat(), h.toFloat())))
        } else {
            @Suppress("DEPRECATION")
            view.updateAppWidgetSize(opts, w, h, w, h)
        }
    } catch (_: Exception) {
        // Ignore broken third-party widget resize callbacks safely
    }
}
