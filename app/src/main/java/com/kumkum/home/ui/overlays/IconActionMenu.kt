package com.kumkum.home.ui.overlays

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.AppRepository
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.InfoVectorIcon
import com.kumkum.home.ui.components.MinusVectorIcon
import com.kumkum.home.ui.components.PaletteVectorIcon
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.ResetVectorIcon
import com.kumkum.home.ui.components.TrashVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val MenuEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Classic iOS 18 long-press context menu anchored near the pressed icon.
 * - Scales from 0.9 to 1.0 with fade in 220ms ease-out.
 * - Renders the lifted icon above the soft dim scrim when anchorBounds is available.
 * - Flat translucent 28dp rounded container, 52dp rows, 22dp icons, 16sp labels, #FFFFFF33 hairlines.
 */
@Composable
fun IconActionMenuOverlay(
    app: AppEntry,
    anchorBounds: Rect?,
    appRepository: AppRepository,
    activePackPackage: String,
    customOverride: CustomIconSpec?,
    iconVersion: Int,
    isOnHome: Boolean,
    onChangeIcon: () -> Unit,
    onResetIcon: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onToggleHome: () -> Unit,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    val menuScale = remember { Animatable(0.90f) }
    val menuAlpha = remember { Animatable(0f) }

    LaunchedEffect(app.componentKey) {
        launch { menuScale.animateTo(1f, tween(220, easing = MenuEaseOut)) }
        launch { menuAlpha.animateTo(1f, tween(220, easing = MenuEaseOut)) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x521B0510).copy(alpha = 0.34f * menuAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        val screenWPx = with(density) { maxWidth.toPx() }
        val screenHPx = with(density) { maxHeight.toPx() }
        val menuW = 264.dp
        val menuWPx = with(density) { menuW.toPx() }
        val rowCount = if (customOverride != null) 5 else 4
        val approxMenuHPx = with(density) { (64 + rowCount * 53).dp.toPx() }
        val marginPx = with(density) { 16.dp.toPx() }
        val gapPx = with(density) { 12.dp.toPx() }

        val placeBelow = anchorBounds == null || (anchorBounds.bottom + gapPx + approxMenuHPx < screenHPx - marginPx)
        val menuLeftPx = if (anchorBounds != null) {
            (anchorBounds.center.x - menuWPx / 2f).coerceIn(marginPx, (screenWPx - menuWPx - marginPx).coerceAtLeast(marginPx))
        } else {
            (screenWPx - menuWPx) / 2f
        }
        val menuTopPx = if (anchorBounds != null) {
            if (placeBelow) {
                (anchorBounds.bottom + gapPx).coerceIn(marginPx, (screenHPx - approxMenuHPx - marginPx).coerceAtLeast(marginPx))
            } else {
                (anchorBounds.top - gapPx - approxMenuHPx).coerceAtLeast(marginPx)
            }
        } else {
            (screenHPx - approxMenuHPx) / 2f
        }

        // Lifted icon preview hovering crisply above the dimmed backdrop
        if (anchorBounds != null) {
            val iconSizeDp = with(density) { anchorBounds.width.coerceAtLeast(48f).toDp() }
            Box(
                modifier = Modifier.offset {
                    IntOffset(anchorBounds.left.roundToInt(), anchorBounds.top.roundToInt())
                }
            ) {
                AppIconItem(
                    app = app,
                    appRepository = appRepository,
                    activePackPackage = activePackPackage,
                    customOverride = customOverride,
                    iconVersion = iconVersion,
                    iconSize = iconSizeDp,
                    showLabel = false,
                    interactive = false,
                    isLiftedForMenu = true,
                    onClick = {}
                )
            }
        }

        GlassContainer(
            cornerRadius = ConcentricMetrics.MenuOuterRadius,
            borderWidth = 0.75.dp,
            topTint = KumkumColors.DrawerGlassTop,
            bottomTint = KumkumColors.DrawerGlassBottom,
            borderTopColor = KumkumColors.DrawerBorderTop,
            borderBottomColor = KumkumColors.DrawerBorderBottom,
            elevation = 10.dp,
            modifier = Modifier
                .offset { IntOffset(menuLeftPx.roundToInt(), menuTopPx.roundToInt()) }
                .width(menuW)
                .graphicsLayer {
                    scaleX = menuScale.value
                    scaleY = menuScale.value
                    alpha = menuAlpha.value
                    transformOrigin = TransformOrigin(
                        pivotFractionX = if (anchorBounds != null) {
                            ((anchorBounds.center.x - menuLeftPx) / menuWPx).coerceIn(0.15f, 0.85f)
                        } else 0.5f,
                        pivotFractionY = if (placeBelow) 0f else 1f
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConcentricMetrics.MenuPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = KumkumColors.TextMuted
                        )
                    )
                }

                MenuHairline()
                MenuRow(
                    label = stringResource(R.string.menu_change_icon),
                    icon = { PaletteVectorIcon(KumkumColors.SoftWhite, Modifier.size(22.dp)) },
                    onClick = onChangeIcon
                )

                if (customOverride != null) {
                    MenuHairline()
                    MenuRow(
                        label = stringResource(R.string.menu_reset_icon),
                        icon = { ResetVectorIcon(KumkumColors.SoftWhite, Modifier.size(22.dp)) },
                        onClick = onResetIcon
                    )
                }

                MenuHairline()
                MenuRow(
                    label = stringResource(
                        if (isOnHome) R.string.menu_remove_from_home else R.string.menu_add_to_home
                    ),
                    icon = {
                        if (isOnHome) {
                            MinusVectorIcon(KumkumColors.SoftWhite, Modifier.size(22.dp))
                        } else {
                            PlusVectorIcon(KumkumColors.SoftWhite, Modifier.size(22.dp))
                        }
                    },
                    onClick = onToggleHome
                )

                MenuHairline()
                MenuRow(
                    label = stringResource(R.string.menu_app_info),
                    icon = { InfoVectorIcon(KumkumColors.SoftWhite, Modifier.size(22.dp)) },
                    onClick = onAppInfo
                )

                MenuHairline()
                MenuRow(
                    label = stringResource(R.string.menu_uninstall),
                    textColor = Color(0xFFFFD1DF),
                    icon = { TrashVectorIcon(Color(0xFFFFD1DF), Modifier.size(22.dp)) },
                    onClick = onUninstall
                )
            }
        }
    }
}

@Composable
private fun MenuHairline() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(1.dp)
            .background(KumkumColors.MenuHairline)
    )
}

@Composable
private fun MenuRow(
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    textColor: Color = KumkumColors.TextPrimary
) {
    val rowShape = RoundedCornerShape(ConcentricMetrics.MenuItemRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(rowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = textColor
            )
        )
    }
}
