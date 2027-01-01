package com.kumkum.home.ui.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.TodoLogic
import com.kumkum.home.model.TodoItem
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.TrashVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Built-in pink glass To Do widget in Small (2x2) and Wide (4x2) sizes.
 * Features liquid heart fill from the bottom, single soft bounce, soft strikethrough,
 * fade to 50% for done tasks sorted to the bottom, and swipe-to-delete.
 */
@Composable
fun TodoWidgetCard(
    tasks: List<TodoItem>,
    isWide: Boolean,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true
) {
    val remaining = remember(tasks) { TodoLogic.remainingCount(tasks) }

    GlassContainer(
        cornerRadius = ConcentricMetrics.WidgetOuterRadius,
        borderWidth = ConcentricMetrics.WidgetBorderWidth,
        blurRadius = 22.dp,
        topTint = Color(0x66FFEAF3),
        bottomTint = Color(0x40F8BDD4),
        fallbackTopTint = Color(0x78FFEFF6),
        fallbackBottomTint = Color(0x52F6BDD4),
        borderTopColor = Color(0xB8FFFFFF),
        borderBottomColor = Color(0x48FFDCEB),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(ConcentricMetrics.TodoPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeartGlyph(
                    filledFraction = 1f,
                    fillColor = KumkumColors.AccentHeartPink,
                    strokeColor = KumkumColors.SoftWhite,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.todo_title),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (isWide) 16.sp else 14.sp,
                        color = KumkumColors.SoftWhite
                    )
                )
                if (isWide && remaining > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.todo_remaining_count, remaining),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum",
                                color = KumkumColors.SoftWhite
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                val addCd = stringResource(R.string.cd_add_todo)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .then(if (interactive) Modifier.clickable(onClick = onAddClick) else Modifier)
                        .semantics { contentDescription = addCd },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.26f))
                            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        PlusVectorIcon(KumkumColors.SoftWhite, Modifier.size(14.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.todo_empty),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            color = KumkumColors.SoftWhite.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(items = tasks, key = { it.id }) { task ->
                        TodoTaskRow(
                            task = task,
                            compact = !isWide,
                            interactive = interactive,
                            onToggle = { onToggleTask(task.id) },
                            onDelete = { onDeleteTask(task.id) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable interactive To Do task row with liquid heart checkbox, single soft bounce,
 * soft animated strikethrough, 50% done fade, and swipe-to-delete.
 */
@Composable
fun TodoTaskRow(
    task: TodoItem,
    compact: Boolean,
    interactive: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 84.dp.toPx() }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }

    val rowShape = RoundedCornerShape(ConcentricMetrics.TodoRowRadius)
    val textAlpha by animateFloatAsState(
        targetValue = if (task.isDone) 0.50f else 1f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "todoTextAlpha"
    )
    val strikeProgress by animateFloatAsState(
        targetValue = if (task.isDone) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "todoStrikeProgress"
    )

    val fillAnim = remember { Animatable(if (task.isDone) 1f else 0f) }
    val bounceScale = remember { Animatable(1f) }
    LaunchedEffect(task.isDone) {
        if (task.isDone) {
            fillAnim.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
            // Single soft celebratory bounce
            bounceScale.animateTo(1.24f, tween(durationMillis = 110, easing = FastOutSlowInEasing))
            bounceScale.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 460f))
        } else {
            fillAnim.animateTo(0f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
            bounceScale.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(rowShape)
    ) {
        // Subtle rose reveal background while swiping to delete
        if (kotlin.math.abs(dragOffsetX) > 4f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0x80C93B6B))
                    .padding(horizontal = 12.dp),
                contentAlignment = if (dragOffsetX < 0f) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                TrashVectorIcon(Color.White, Modifier.size(16.dp))
            }
        }

        val toggleCd = stringResource(R.string.cd_toggle_todo, task.text)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                .clip(rowShape)
                .background(Color.White.copy(alpha = if (task.isDone) 0.08f else 0.17f))
                .border(
                    width = 0.75.dp,
                    color = Color.White.copy(alpha = if (task.isDone) 0.14f else 0.28f),
                    shape = rowShape
                )
                .then(
                    if (interactive) {
                        Modifier
                            .pointerInput(task.id) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (kotlin.math.abs(dragOffsetX) >= dismissThresholdPx) {
                                            onDelete()
                                        } else {
                                            scope.launch { dragOffsetX = 0f }
                                        }
                                    },
                                    onDragCancel = { dragOffsetX = 0f },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetX += dragAmount
                                    }
                                )
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onToggle
                            )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = if (compact) 8.dp else 11.dp, vertical = if (compact) 7.dp else 9.dp)
                .semantics { contentDescription = toggleCd },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 18.dp else 20.dp)
                    .graphicsLayer {
                        scaleX = bounceScale.value
                        scaleY = bounceScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                HeartGlyph(
                    filledFraction = fillAnim.value,
                    fillColor = Color(0xFFFF5C93),
                    strokeColor = Color.White.copy(alpha = if (task.isDone) 0.85f else 0.92f),
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(if (compact) 7.dp else 9.dp))
            Text(
                text = task.text,
                maxLines = if (compact) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 12.sp else 14.sp,
                    color = Color.White.copy(alpha = textAlpha)
                ),
                modifier = Modifier
                    .weight(1f)
                    .drawWithContent {
                        drawContent()
                        if (strikeProgress > 0.01f) {
                            val y = size.height * 0.52f
                            drawLine(
                                color = Color.White.copy(alpha = 0.65f * textAlpha),
                                start = Offset(0f, y),
                                end = Offset(size.width * strikeProgress, y),
                                strokeWidth = 1.4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
            )
        }
    }
}

/**
 * Heart glyph supporting smooth liquid rising fill from bottom to top with a gentle wave crest.
 */
@Composable
fun HeartGlyph(
    filledFraction: Float,
    fillColor: Color,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val heartPath = Path().apply {
            moveTo(w * 0.50f, h * 0.88f)
            cubicTo(w * 0.14f, h * 0.64f, w * 0.04f, h * 0.36f, w * 0.24f, h * 0.20f)
            cubicTo(w * 0.36f, h * 0.10f, w * 0.48f, h * 0.18f, w * 0.50f, h * 0.30f)
            cubicTo(w * 0.52f, h * 0.18f, w * 0.64f, h * 0.10f, w * 0.76f, h * 0.20f)
            cubicTo(w * 0.96f, h * 0.36f, w * 0.86f, h * 0.64f, w * 0.50f, h * 0.88f)
            close()
        }

        val clamped = filledFraction.coerceIn(0f, 1f)
        if (clamped > 0.01f) {
            clipPath(heartPath) {
                val baseLevelY = h * (1f - clamped)
                val waveAmp = if (clamped < 0.98f && clamped > 0.02f) h * 0.06f else 0f
                val liquidPath = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, baseLevelY)
                    if (waveAmp > 0f) {
                        val steps = 10
                        for (i in 0..steps) {
                            val fx = i.toFloat() / steps
                            val waveY = baseLevelY + sin((fx * 2f + clamped * 2f) * PI).toFloat() * waveAmp
                            lineTo(w * fx, waveY)
                        }
                    } else {
                        lineTo(w, baseLevelY)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = liquidPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(fillColor.copy(alpha = 0.95f), fillColor)
                    )
                )
            }
        }

        drawPath(
            path = heartPath,
            color = strokeColor,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Simple concentric pink glass modal editor for adding a To Do task from the widget or Settings.
 */
@Composable
fun AddTodoDialogOverlay(
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x662B0B1B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = ConcentricMetrics.SheetBorderWidth,
            blurRadius = 24.dp,
            topTint = Color(0xCC6B2344),
            bottomTint = Color(0xD945132B),
            fallbackTopTint = Color(0xDE63203F),
            fallbackBottomTint = Color(0xE6401228),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConcentricMetrics.SheetPadding)
            ) {
                Text(
                    text = stringResource(R.string.todo_add_title),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                val fieldShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(fieldShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.34f), fieldShape)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.todo_input_placeholder),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        cursorBrush = SolidColor(Color.White),
                        textStyle = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 15.sp,
                            color = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (text.isNotBlank()) onAdd(text.trim())
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val btnShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(btnShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), btnShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.todo_cancel_button),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(btnShape)
                            .background(if (text.isNotBlank()) Color.White else Color.White.copy(alpha = 0.45f))
                            .clickable(enabled = text.isNotBlank()) { onAdd(text.trim()) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.todo_add_button),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = KumkumColors.ButtonPrimaryText
                            )
                        )
                    }
                }
            }
        }
    }
}
