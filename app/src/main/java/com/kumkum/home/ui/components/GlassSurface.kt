package com.kumkum.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kumkum.home.ui.theme.KumkumColors
import kotlin.math.roundToInt

/**
 * Reusable frosted pink glass container aligned to DESIGN.md:
 * - Samples the static pre-blurred sky snapshot from BackdropBlurCache (zero GPU blur per frame!).
 * - Layers #FFF0F5 at ~22% opacity with a 1dp #FFFFFF55 border and soft top rim light.
 * - Blur is applied strictly behind the surface, never over text.
 * - Uses a non-observable FloatArray for coordinates so paging never triggers recomposition.
 */
@Composable
fun GlassContainer(
    shape: Shape,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.dp,
    @Suppress("UNUSED_PARAMETER") blurRadius: Dp = 20.dp,
    topTint: Color = KumkumColors.GlassPinkTintTop,
    bottomTint: Color = KumkumColors.GlassPinkTintBottom,
    @Suppress("UNUSED_PARAMETER") fallbackTopTint: Color = KumkumColors.GlassFallbackTop,
    @Suppress("UNUSED_PARAMETER") fallbackBottomTint: Color = KumkumColors.GlassFallbackBottom,
    borderTopColor: Color = KumkumColors.GlassBorderTop,
    borderBottomColor: Color = KumkumColors.GlassBorderBottom,
    rimHighlightColor: Color = KumkumColors.GlassRimHighlight,
    showRimLight: Boolean = true,
    @Suppress("UNUSED_PARAMETER") backdropGlowColor: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val coordsInRoot = remember { FloatArray(4) } // x, y, width, height (non-reactive!)
    val fillBrush = remember(topTint, bottomTint) {
        Brush.verticalGradient(listOf(topTint, bottomTint))
    }
    val borderBrush = remember(borderTopColor, borderBottomColor) {
        Brush.verticalGradient(listOf(borderTopColor, borderBottomColor))
    }
    val cacheVersion = BackdropBlurCache.version
    val topEdgeStrokePx = with(density) { 1.dp.toPx() }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val p = coords.positionInRoot()
                coordsInRoot[0] = p.x
                coordsInRoot[1] = p.y
                coordsInRoot[2] = coords.size.width.toFloat()
                coordsInRoot[3] = coords.size.height.toFloat()
            }
            .clip(shape)
            .drawBehind {
                val blurred = if (cacheVersion >= 0) BackdropBlurCache.blurredSky else null
                if (blurred != null && size.width > 1f && size.height > 1f) {
                    val sw = BackdropBlurCache.screenWidthPx
                    val sh = BackdropBlurCache.screenHeightPx
                    val bw = blurred.width.toFloat()
                    val bh = blurred.height.toFloat()

                    val sx = ((coordsInRoot[0] / sw) * bw).roundToInt().coerceIn(0, blurred.width - 1)
                    val sy = ((coordsInRoot[1] / sh) * bh).roundToInt().coerceIn(0, blurred.height - 1)
                    val cw = ((size.width / sw) * bw).roundToInt().coerceIn(1, blurred.width - sx)
                    val ch = ((size.height / sh) * bh).roundToInt().coerceIn(1, blurred.height - sy)

                    drawImage(
                        image = blurred,
                        srcOffset = IntOffset(sx, sy),
                        srcSize = IntSize(cw, ch),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    )
                }
                drawRect(brush = fillBrush)
            }
            .border(borderWidth, borderBrush, shape)
    ) {
        if (showRimLight) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                rimHighlightColor.copy(alpha = 0.24f),
                                rimHighlightColor.copy(alpha = 0.04f),
                                Color.Transparent
                            )
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    rimHighlightColor.copy(alpha = 0.72f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(0f, topEdgeStrokePx / 2f),
                            end = Offset(size.width, topEdgeStrokePx / 2f),
                            strokeWidth = topEdgeStrokePx,
                            cap = StrokeCap.Round
                        )
                    }
            )
        }

        content()
    }
}

@Composable
fun GlassContainer(
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.dp,
    blurRadius: Dp = 20.dp,
    topTint: Color = KumkumColors.GlassPinkTintTop,
    bottomTint: Color = KumkumColors.GlassPinkTintBottom,
    fallbackTopTint: Color = KumkumColors.GlassFallbackTop,
    fallbackBottomTint: Color = KumkumColors.GlassFallbackBottom,
    borderTopColor: Color = KumkumColors.GlassBorderTop,
    borderBottomColor: Color = KumkumColors.GlassBorderBottom,
    rimHighlightColor: Color = KumkumColors.GlassRimHighlight,
    showRimLight: Boolean = true,
    backdropGlowColor: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit
) {
    GlassContainer(
        shape = RoundedCornerShape(cornerRadius),
        modifier = modifier,
        borderWidth = borderWidth,
        blurRadius = blurRadius,
        topTint = topTint,
        bottomTint = bottomTint,
        fallbackTopTint = fallbackTopTint,
        fallbackBottomTint = fallbackBottomTint,
        borderTopColor = borderTopColor,
        borderBottomColor = borderBottomColor,
        rimHighlightColor = rimHighlightColor,
        showRimLight = showRimLight,
        backdropGlowColor = backdropGlowColor,
        content = content
    )
}
