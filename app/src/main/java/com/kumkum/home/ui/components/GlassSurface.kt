package com.kumkum.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kumkum.home.ui.theme.KumkumColors

/**
 * Classic iOS 18 flat translucent surface:
 * - Soft translucent fill (~25% white over wallpaper for dock/folders/cards; deeper rose for menus/sheets).
 * - Thin hairline border and subtle elevation shadow.
 * - Zero blur passes, zero rim light, zero refraction, zero glowing edges.
 */
@Composable
fun GlassContainer(
    shape: Shape,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 0.75.dp,
    @Suppress("UNUSED_PARAMETER") blurRadius: Dp = 0.dp,
    topTint: Color = KumkumColors.GlassPinkTintTop,
    bottomTint: Color = KumkumColors.GlassPinkTintBottom,
    @Suppress("UNUSED_PARAMETER") fallbackTopTint: Color = KumkumColors.GlassFallbackTop,
    @Suppress("UNUSED_PARAMETER") fallbackBottomTint: Color = KumkumColors.GlassFallbackBottom,
    borderTopColor: Color = KumkumColors.GlassBorder,
    borderBottomColor: Color = KumkumColors.GlassBorderBottom,
    @Suppress("UNUSED_PARAMETER") rimHighlightColor: Color = Color.Transparent,
    @Suppress("UNUSED_PARAMETER") showRimLight: Boolean = false,
    @Suppress("UNUSED_PARAMETER") backdropGlowColor: Color = Color.Transparent,
    elevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val bgModifier = if (topTint == bottomTint) {
        Modifier.background(topTint, shape)
    } else {
        Modifier.background(Brush.verticalGradient(listOf(topTint, bottomTint)), shape)
    }
    val borderModifier = if (borderWidth > 0.dp) {
        if (borderTopColor == borderBottomColor) {
            Modifier.border(borderWidth, borderTopColor, shape)
        } else {
            Modifier.border(borderWidth, Brush.verticalGradient(listOf(borderTopColor, borderBottomColor)), shape)
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color(0x28000000),
                        spotColor = Color(0x33000000)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .then(bgModifier)
            .then(borderModifier)
    ) {
        content()
    }
}

@Composable
fun GlassContainer(
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 0.75.dp,
    blurRadius: Dp = 0.dp,
    topTint: Color = KumkumColors.GlassPinkTintTop,
    bottomTint: Color = KumkumColors.GlassPinkTintBottom,
    fallbackTopTint: Color = KumkumColors.GlassFallbackTop,
    fallbackBottomTint: Color = KumkumColors.GlassFallbackBottom,
    borderTopColor: Color = KumkumColors.GlassBorder,
    borderBottomColor: Color = KumkumColors.GlassBorderBottom,
    rimHighlightColor: Color = Color.Transparent,
    showRimLight: Boolean = false,
    backdropGlowColor: Color = Color.Transparent,
    elevation: Dp = 0.dp,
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
        elevation = elevation,
        content = content
    )
}
