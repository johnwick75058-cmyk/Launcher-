package com.kumkum.home.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kumkum.home.ui.theme.KumkumColors

/**
 * Reusable frosted pink glass container.
 * Uses Android 12+ RenderEffect blur on the internal frosted backdrop layer and degrades
 * gracefully to a layered translucent pink-white sheen below Android 12 (API 26-30).
 */
@Composable
fun GlassContainer(
    shape: Shape,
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
    backdropGlowColor: Color = Color(0x55FFFFFF),
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }
    val supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val fillBrush = if (supportsRenderEffect) {
        Brush.verticalGradient(listOf(topTint, bottomTint))
    } else {
        Brush.verticalGradient(listOf(fallbackTopTint, fallbackBottomTint))
    }
    val borderBrush = Brush.verticalGradient(listOf(borderTopColor, borderBottomColor))

    Box(
        modifier = modifier
            .clip(shape)
            .border(borderWidth, borderBrush, shape)
    ) {
        val backdropModifier = if (supportsRenderEffect && blurPx > 0f) {
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    renderEffect = createBlurRenderEffect(blurPx)
                }
                .drawWithContent {
                    drawContent()
                    // Soft ambient light blooms behind the blur for frosted glass depth
                    drawCircle(
                        color = backdropGlowColor,
                        radius = size.maxDimension * 0.42f,
                        center = Offset(size.width * 0.22f, size.height * 0.08f)
                    )
                    drawCircle(
                        color = KumkumColors.SkySoftBlush.copy(alpha = 0.28f),
                        radius = size.maxDimension * 0.48f,
                        center = Offset(size.width * 0.80f, size.height * 0.92f)
                    )
                }
        } else {
            Modifier.matchParentSize()
        }

        Box(modifier = backdropModifier.background(fillBrush))

        if (showRimLight) {
            val topEdgeStrokePx = with(density) { 1.dp.toPx() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                rimHighlightColor.copy(alpha = 0.30f),
                                rimHighlightColor.copy(alpha = 0.06f),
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
                                    rimHighlightColor.copy(alpha = 0.82f),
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
    backdropGlowColor: Color = Color(0x55FFFFFF),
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

@RequiresApi(Build.VERSION_CODES.S)
private fun createBlurRenderEffect(blurRadiusPx: Float) =
    RenderEffect.createBlurEffect(
        blurRadiusPx,
        blurRadiusPx,
        Shader.TileMode.CLAMP
    ).asComposeRenderEffect()
