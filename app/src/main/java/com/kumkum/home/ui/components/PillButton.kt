package com.kumkum.home.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing

private val IosEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * iOS 18 pill button: height 50dp, radius 25dp, flat fill, hairline border,
 * primary solid #E91E63 with white text, press scale 0.96 in 90ms ease-out +
 * critically-damped spring back, disabled at 40%.
 */
@Composable
fun KumkumPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    leadingContent: (@Composable RowScope.() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPressed, enabled) {
        if (isPressed && enabled) {
            scale.animateTo(0.96f, tween(durationMillis = 90, easing = IosEaseOut))
        } else {
            scale.animateTo(1f, spring(dampingRatio = 1.0f, stiffness = 420f))
        }
    }

    val shape = RoundedCornerShape(ConcentricMetrics.ButtonRadius)
    val bgColor = if (primary) KumkumColors.AccentHeartPink else KumkumColors.GlassSurface

    Row(
        modifier = modifier
            .height(ConcentricMetrics.ButtonHeight)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                alpha = if (enabled) 1f else 0.40f
            }
            .clip(shape)
            .background(bgColor)
            .then(
                if (primary) Modifier else Modifier.border(0.75.dp, KumkumColors.GlassBorder, shape)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = Spacing.Xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        leadingContent?.invoke(this)
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = KumkumColors.SoftWhite
            )
        )
        trailingContent?.invoke(this)
    }
}

@Composable
fun ChevronRightVectorIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.22f)
            lineTo(size.width * 0.66f, size.height * 0.50f)
            lineTo(size.width * 0.34f, size.height * 0.78f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
