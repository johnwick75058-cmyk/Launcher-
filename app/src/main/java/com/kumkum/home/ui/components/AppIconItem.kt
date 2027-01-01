package com.kumkum.home.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.data.AppRepository
import com.kumkum.home.model.AppEntry
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.concentricRadius
import com.kumkum.home.ui.theme.iconCornerRadius

private const val ICON_PRESS_SCALE = 0.92f
private const val ICON_PRESS_DURATION_MS = 90

/**
 * iOS-style rounded-square app icon (~22% corner radius) with cached async icon loading
 * and exact micro-interaction: scale to 0.92 in 90ms on press, spring back on release.
 */
@Composable
fun AppIconItem(
    app: AppEntry,
    appRepository: AppRepository,
    iconVersion: Int,
    iconSize: Dp,
    showLabel: Boolean,
    onClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = iconCornerRadius(iconSize)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            scale.animateTo(
                targetValue = ICON_PRESS_SCALE,
                animationSpec = tween(
                    durationMillis = ICON_PRESS_DURATION_MS,
                    easing = FastOutSlowInEasing
                )
            )
        } else {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = 500f
                )
            )
        }
    }

    var iconBitmap by remember(app.componentKey, iconVersion) {
        mutableStateOf<ImageBitmap?>(appRepository.getCachedIcon(app.componentKey))
    }

    LaunchedEffect(app.componentKey, iconVersion) {
        if (iconBitmap == null) {
            iconBitmap = appRepository.loadIcon(app)
        }
    }

    val tileBorderWidth = 0.75.dp
    val tileShape = RoundedCornerShape(cornerRadius)
    val innerIconRadius = concentricRadius(outer = cornerRadius, padding = 0.dp, border = tileBorderWidth)
    val innerIconShape = RoundedCornerShape(innerIconRadius)

    val labelShadow = remember {
        Shadow(
            color = KumkumColors.TextShadow,
            offset = Offset(0f, 1.5f),
            blurRadius = 6f
        )
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onClick(app) }
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(tileShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color(0xFFFFD6E6).copy(alpha = 0.16f)
                        )
                    )
                )
                .border(
                    width = tileBorderWidth,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.12f)
                        )
                    ),
                    shape = tileShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val bitmap = iconBitmap
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(innerIconShape)
                )
            } else {
                Text(
                    text = app.label.firstOrNull()?.uppercase().orEmpty(),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 22.sp,
                        color = KumkumColors.TextPrimary
                    )
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(iconSize + 18.dp),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    color = KumkumColors.TextPrimary,
                    shadow = labelShadow
                )
            )
        }
    }
}
