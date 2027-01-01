package com.kumkum.home.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SearchVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val r = size.minDimension * 0.34f
        val cx = size.width * 0.42f
        val cy = size.height * 0.42f
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = Stroke(stroke))
        drawLine(
            color = color,
            start = Offset(cx + r * 0.72f, cy + r * 0.72f),
            end = Offset(size.width * 0.88f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun CloseVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val inset = size.minDimension * 0.16f
        drawLine(color, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
    }
}

@Composable
fun CheckVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.2.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.76f)
            lineTo(size.width * 0.84f, size.height * 0.28f)
        }
        drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun MinusVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.24f, size.height * 0.5f),
            end = Offset(size.width * 0.76f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun PlusVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.9.dp.toPx()
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val half = size.minDimension * 0.28f
        drawLine(color, Offset(cx - half, cy), Offset(cx + half, cy), stroke, StrokeCap.Round)
        drawLine(color, Offset(cx, cy - half), Offset(cx, cy + half), stroke, StrokeCap.Round)
    }
}

@Composable
fun PaletteVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val r = size.minDimension * 0.38f
        drawCircle(color = color, radius = r, style = Stroke(stroke))
        drawCircle(color = color, radius = 1.5.dp.toPx(), center = Offset(size.width * 0.36f, size.height * 0.38f))
        drawCircle(color = color, radius = 1.5.dp.toPx(), center = Offset(size.width * 0.62f, size.height * 0.36f))
        drawCircle(color = color, radius = 1.5.dp.toPx(), center = Offset(size.width * 0.36f, size.height * 0.62f))
        drawCircle(color = color, radius = 2.1.dp.toPx(), center = Offset(size.width * 0.62f, size.height * 0.62f))
    }
}

@Composable
fun GalleryVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.7.dp.toPx()
        val inset = size.minDimension * 0.14f
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(stroke)
        )
        drawCircle(color, radius = 1.8.dp.toPx(), center = Offset(size.width * 0.36f, size.height * 0.38f))
        val ridge = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.74f)
            lineTo(size.width * 0.48f, size.height * 0.50f)
            lineTo(size.width * 0.64f, size.height * 0.64f)
            lineTo(size.width * 0.78f, size.height * 0.48f)
        }
        drawPath(ridge, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun PagesVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.7.dp.toPx()
        val cardW = size.width * 0.48f
        val cardH = size.height * 0.58f
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.16f, size.height * 0.24f),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = Stroke(stroke)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.36f, size.height * 0.16f),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = Stroke(stroke)
        )
    }
}

@Composable
fun InfoVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.7.dp.toPx()
        drawCircle(color = color, radius = size.minDimension * 0.38f, style = Stroke(stroke))
        drawCircle(color = color, radius = 1.2.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.33f))
        drawLine(
            color = color,
            start = Offset(size.width * 0.5f, size.height * 0.46f),
            end = Offset(size.width * 0.5f, size.height * 0.70f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun TrashVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.7.dp.toPx()
        drawLine(color, Offset(size.width * 0.22f, size.height * 0.28f), Offset(size.width * 0.78f, size.height * 0.28f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.38f, size.height * 0.18f), Offset(size.width * 0.62f, size.height * 0.18f), stroke, StrokeCap.Round)
        val body = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.28f)
            lineTo(size.width * 0.33f, size.height * 0.80f)
            lineTo(size.width * 0.67f, size.height * 0.80f)
            lineTo(size.width * 0.72f, size.height * 0.28f)
        }
        drawPath(body, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ResetVectorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.7.dp.toPx()
        val inset = size.minDimension * 0.18f
        drawArc(
            color = color,
            startAngle = -55f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        val arrow = Path().apply {
            moveTo(size.width * 0.60f, size.height * 0.12f)
            lineTo(size.width * 0.74f, size.height * 0.26f)
            lineTo(size.width * 0.56f, size.height * 0.34f)
        }
        drawPath(arrow, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
