package com.kumkum.home.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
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
import com.kumkum.home.ui.theme.iconCornerRadius

private const val ICON_PRESS_SCALE = 0.92f
private const val ICON_PRESS_DURATION_MS = 90
private const val ICON_CROSSFADE_MS = 200
private const val STUDY_FADE_MS = 400
private val IosEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Classic iOS 18 squircle icon:
 * - Flat icon tile with zero glass frame or border behind it.
 * - Subtle drop shadow + 12sp white single-line label with soft shadow.
 * - Captures non-reactive root bounds for app-open zoom and anchored long-press menu.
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
    onClickWithBounds: ((AppEntry, Rect) -> Unit)? = null,
    onLongClick: ((AppEntry) -> Unit)? = null,
    onLongClickWithBounds: ((AppEntry, Rect) -> Unit)? = null,
    isEditing: Boolean = false,
    jiggleDegrees: () -> Float = { 0f },
    showRemoveBadge: Boolean = false,
    onRemoveClick: (() -> Unit)? = null,
    isDraggedSource: Boolean = false,
    isLiftedForMenu: Boolean = false,
    interactive: Boolean = true,
    dimForStudy: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }
    val tileBoundsRef = remember { arrayOf(Rect.Zero) }

    val studyAlpha by animateFloatAsState(
        targetValue = if (dimForStudy) 0.35f else 1f,
        animationSpec = tween(durationMillis = STUDY_FADE_MS, easing = IosEaseOut),
        label = "studyIconAlpha"
    )
    val liftScale by animateFloatAsState(
        targetValue = if (isLiftedForMenu) 1.08f else 1f,
        animationSpec = tween(durationMillis = 220, easing = IosEaseOut),
        label = "iconLiftScale"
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
                animationSpec = tween(durationMillis = ICON_PRESS_DURATION_MS, easing = IosEaseOut)
            )
        } else {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 1.0f, stiffness = 460f)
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

    val tileShape = RoundedCornerShape(cornerRadius)
    val labelShadow = remember {
        Shadow(color = KumkumColors.TextShadow, offset = Offset(0f, 1.5f), blurRadius = 6f)
    }

    val clickModifier = if (interactive && !isEditing) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                val cb = onClickWithBounds
                if (cb != null && tileBoundsRef[0] != Rect.Zero) {
                    cb(app, tileBoundsRef[0])
                } else {
                    onClick(app)
                }
            },
            onLongClick = if (onLongClickWithBounds != null || onLongClick != null) {
                {
                    if (!dimForStudy) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val bcb = onLongClickWithBounds
                        if (bcb != null && tileBoundsRef[0] != Rect.Zero) {
                            bcb(app, tileBoundsRef[0])
                        } else {
                            onLongClick?.invoke(app)
                        }
                    }
                }
            } else null
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value * liftScale
                scaleY = scale.value * liftScale
                rotationZ = jiggleDegrees()
                alpha = if (isDraggedSource) 0.22f else studyAlpha
            }
            .then(clickModifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    tileBoundsRef[0] = Rect(
                        offset = pos,
                        size = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                    )
                }
                .shadow(
                    elevation = if (isLiftedForMenu) 12.dp else 2.dp,
                    shape = tileShape,
                    ambientColor = Color(0x28000000),
                    spotColor = Color(0x36000000)
                )
                .clip(tileShape),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                targetState = iconBitmap,
                animationSpec = tween(durationMillis = ICON_CROSSFADE_MS, easing = IosEaseOut),
                label = "iconCrossfade"
            ) { targetBitmap ->
                if (targetBitmap != null) {
                    Image(
                        bitmap = targetBitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        colorFilter = desaturateFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(KumkumColors.SkeletonTint)
                    )
                }
            }

            // Edit-mode minus badge on top-left corner of home icon
            if (showRemoveBadge && onRemoveClick != null && !isDraggedSource) {
                val removeCd = stringResource(R.string.cd_remove_icon, app.label)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xE8F2F2F7))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onRemoveClick
                        )
                        .semantics { contentDescription = removeCd },
                    contentAlignment = Alignment.Center
                ) {
                    MinusVectorIcon(color = KumkumColors.TextOnLightGlass, modifier = Modifier.size(12.dp))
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
