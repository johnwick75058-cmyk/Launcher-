package com.kumkum.home.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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

/**
 * DESIGN.md iOS pill button: height 50dp, radius 25dp, soft shadow, 16sp Medium label,
 * press scale 0.96 in 90ms + spring back, disabled at 40% opacity.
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
            scale.animateTo(0.96f, tween(durationMillis = 90, easing = FastOutSlowInEasing))
        } else {
            scale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 480f))
        }
    }

    val shape = RoundedCornerShape(ConcentricMetrics.ButtonRadius)
    val contentColor = if (primary) KumkumColors.SoftWhite else KumkumColors.SoftWhite

    val baseModifier = modifier
        .height(ConcentricMetrics.ButtonHeight)
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            alpha = if (enabled) 1f else 0.40f
        }
        .shadow(
            elevation = if (primary) 6.dp else 4.dp,
            shape = shape,
            ambientColor = Color(0x333A0A1E),
            spotColor = Color(0x3D3A0A1E)
        )

    if (primary) {
        Row(
            modifier = baseModifier
                .clip(shape)
                .background(KumkumColors.AccentHeartPink)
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
                    color = contentColor
                )
            )
            trailingContent?.invoke(this)
        }
    } else {
        GlassContainer(
            shape = shape,
            borderWidth = 1.dp,
            topTint = KumkumColors.GlassSurface,
            bottomTint = KumkumColors.GlassPinkTintBottom,
            borderTopColor = KumkumColors.GlassBorder,
            borderBottomColor = KumkumColors.GlassBorderBottom,
            modifier = baseModifier
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
        ) {
            Row(
                modifier = Modifier
                    .height(ConcentricMetrics.ButtonHeight)
                    .padding(horizontal = Spacing.Xl)
                    .align(Alignment.Center),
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
                        color = contentColor
                    )
                )
                trailingContent?.invoke(this)
            }
        }
    }
}

@Composable
fun ChevronRightVectorIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.22f)
            lineTo(size.width * 0.66f, size.height * 0.50f)
            lineTo(size.width * 0.34f, size.height * 0.78f)
        }
        drawPath(
            path = path,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )
    }
}
