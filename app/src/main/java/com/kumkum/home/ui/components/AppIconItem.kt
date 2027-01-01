package com.kumkum.home.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.AppRepository
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.concentricRadius
import com.kumkum.home.ui.theme.iconCornerRadius

private const val ICON_PRESS_SCALE = 0.92f
private const val ICON_PRESS_DURATION_MS = 90
private const val ICON_CROSSFADE_MS = 200
private const val STUDY_FADE_MS = 400

/**
 * iOS-style rounded-square app icon with exact-shape skeleton crossfade (200ms),
 * 90ms scale-to-0.92 press feedback, long-press menu hook, edit-mode jiggle & minus badge,
 * and Study Mode fade (0.35 alpha + muted saturation in 400ms).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconItem(
    app: AppEntry,
    appRepository: AppRepository,
    activePackPackage: String,
    customOverride: CustomIconSpec?,
    iconVersion: Int,
    iconSize: Dp,
    showLabel: Boolean,
    onClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = iconCornerRadius(iconSize),
    onLongClick: ((AppEntry) -> Unit)? = null,
    isEditing: Boolean = false,
    jiggleDegrees: () -> Float = { 0f },
    showRemoveBadge: Boolean = false,
    onRemoveClick: (() -> Unit)? = null,
    isDraggedSource: Boolean = false,
    interactive: Boolean = true,
    dimForStudy: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }

    val studyAlpha by animateFloatAsState(
        targetValue = if (dimForStudy) 0.35f else 1f,
        animationSpec = tween(durationMillis = STUDY_FADE_MS, easing = FastOutSlowInEasing),
        label = "studyIconAlpha"
    )

    val desaturateFilter = remember(dimForStudy) {
        if (dimForStudy) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.28f) })
        } else {
            null
        }
    }

    LaunchedEffect(isPressed, interactive, isEditing) {
        if (isPressed && interactive && !isEditing) {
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

    val cacheKey = remember(app.componentKey, activePackPackage, customOverride, iconVersion) {
        appRepository.cacheKeyFor(app, activePackPackage, customOverride)
    }

    var iconBitmap by remember(app.componentKey) {
        mutableStateOf<ImageBitmap?>(appRepository.getCachedIcon(cacheKey))
    }

    LaunchedEffect(cacheKey, iconVersion) {
        val cached = appRepository.getCachedIcon(cacheKey)
        if (cached != null) {
            iconBitmap = cached
        } else {
            val loaded = appRepository.loadIcon(app, activePackPackage, customOverride)
            if (loaded != null) {
                iconBitmap = loaded
            }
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

    val clickModifier = if (interactive && !isEditing) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { onClick(app) },
            onLongClick = onLongClick?.let { callback ->
                {
                    if (!dimForStudy) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        callback(app)
                    }
                }
            }
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = jiggleDegrees()
                alpha = if (isDraggedSource) 0.22f else studyAlpha
            }
            .then(clickModifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(iconSize),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(tileShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                KumkumColors.SoftWhite.copy(alpha = 0.24f),
                                KumkumColors.BlushPink.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .border(
                        width = tileBorderWidth,
                        brush = Brush.verticalGradient(
                            listOf(
                                KumkumColors.SoftWhite.copy(alpha = 0.42f),
                                KumkumColors.SoftWhite.copy(alpha = 0.12f)
                            )
                        ),
                        shape = tileShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = iconBitmap,
                    animationSpec = tween(durationMillis = ICON_CROSSFADE_MS),
                    label = "iconCrossfade"
                ) { targetBitmap ->
                    if (targetBitmap != null) {
                        Image(
                            bitmap = targetBitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            colorFilter = desaturateFilter,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(innerIconShape)
                        )
                    } else {
                        // Exact-shape skeleton placeholder while icon loads
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(innerIconShape)
                                .background(KumkumColors.SkeletonTint)
                        )
                    }
                }
            }

            // Edit-mode minus badge on top-left corner of home icon
            if (showRemoveBadge && onRemoveClick != null && !isDraggedSource) {
                val removeCd = stringResource(R.string.cd_remove_icon, app.label)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xE8FFE8F0))
                        .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onRemoveClick
                        )
                        .semantics { contentDescription = removeCd },
                    contentAlignment = Alignment.Center
                ) {
                    MinusVectorIcon(
                        color = Color(0xFF9C295B),
                        modifier = Modifier.size(12.dp)
                    )
                }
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
