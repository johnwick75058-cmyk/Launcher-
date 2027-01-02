package com.kumkum.home.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.model.LiveWallpaperType
import com.kumkum.home.ui.components.CheckVectorIcon
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.KumkumPillButton
import com.kumkum.home.ui.components.ShootingStarsSky
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing

/**
 * Reusable built-in minimal pink live wallpaper picker content (used in Settings > Wallpapers
 * and in the standalone Edit Wallpaper sheet).
 */
@Composable
fun WallpaperPickerContent(
    selectedWallpaper: LiveWallpaperType,
    customWallpaperBitmap: ImageBitmap?,
    onSelectWallpaper: (LiveWallpaperType) -> Unit,
    onPickGalleryPhoto: () -> Unit,
    onOpenSystemWallpapers: () -> Unit
) {
    val builtIns = remember {
        LiveWallpaperType.entries.filter { it != LiveWallpaperType.CUSTOM_PHOTO }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.wallpaper_subtitle),
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                color = KumkumColors.TextMuted
            )
        )
        Spacer(modifier = Modifier.height(Spacing.Md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Sm)
        ) {
            KumkumPillButton(
                text = stringResource(R.string.wallpaper_pick_gallery),
                onClick = onPickGalleryPhoto,
                primary = true,
                modifier = Modifier.weight(1f)
            )
            KumkumPillButton(
                text = stringResource(R.string.wallpaper_system),
                onClick = onOpenSystemWallpapers,
                primary = false,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(Spacing.Lg))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = Spacing.Md),
            verticalArrangement = Arrangement.spacedBy(Spacing.Md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Md),
            modifier = Modifier.weight(1f)
        ) {
            items(items = builtIns, key = { it.id }) { wp ->
                WallpaperPreviewCard(
                    wallpaper = wp,
                    customBitmap = null,
                    selected = selectedWallpaper == wp,
                    onClick = { onSelectWallpaper(wp) }
                )
            }
            if (customWallpaperBitmap != null) {
                item(key = LiveWallpaperType.CUSTOM_PHOTO.id) {
                    WallpaperPreviewCard(
                        wallpaper = LiveWallpaperType.CUSTOM_PHOTO,
                        customBitmap = customWallpaperBitmap,
                        selected = selectedWallpaper == LiveWallpaperType.CUSTOM_PHOTO,
                        onClick = { onSelectWallpaper(LiveWallpaperType.CUSTOM_PHOTO) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WallpaperPreviewCard(
    wallpaper: LiveWallpaperType,
    customBitmap: ImageBitmap?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f)
                .clip(cardShape)
                .border(
                    width = if (selected) 2.dp else 0.75.dp,
                    color = if (selected) KumkumColors.AccentHeartPink else KumkumColors.GlassBorder,
                    shape = cardShape
                )
        ) {
            ShootingStarsSky(
                wallpaperType = wallpaper,
                customWallpaperBitmap = customBitmap,
                isPreview = true,
                modifier = Modifier.fillMaxSize()
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Spacing.Sm)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(KumkumColors.AccentHeartPink),
                    contentAlignment = Alignment.Center
                ) {
                    CheckVectorIcon(KumkumColors.SoftWhite, Modifier.size(14.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = wallpaper.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = KumkumColors.SoftWhite
            )
        )
        Text(
            text = wallpaper.subtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                color = KumkumColors.TextMuted
            )
        )
    }
}

/**
 * Standalone iOS 18 sheet opened from Edit Mode > Edit Wallpaper.
 */
@Composable
fun WallpaperPickerOverlay(
    selectedWallpaper: LiveWallpaperType,
    customWallpaperBitmap: ImageBitmap?,
    onSelectWallpaper: (LiveWallpaperType) -> Unit,
    onPickGalleryPhoto: () -> Unit,
    onOpenSystemWallpapers: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.ScreenMargin, vertical = Spacing.Xl),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = 0.75.dp,
            topTint = KumkumColors.DrawerGlassTop,
            bottomTint = KumkumColors.DrawerGlassBottom,
            borderTopColor = KumkumColors.DrawerBorderTop,
            borderBottomColor = KumkumColors.DrawerBorderBottom,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ConcentricMetrics.SheetPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.wallpaper_picker_title),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = KumkumColors.SoftWhite
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    val closeCd = stringResource(R.string.cd_close)
                    val closeShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    Box(
                        modifier = Modifier
                            .size(Spacing.MinTouchTarget)
                            .clip(closeShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.75.dp, KumkumColors.GlassBorder, closeShape)
                            .clickable(onClick = onDismiss)
                            .semantics { contentDescription = closeCd },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseVectorIcon(KumkumColors.SoftWhite, Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.Sm))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(KumkumColors.MenuHairline)
                )
                Spacer(modifier = Modifier.height(Spacing.Md))

                WallpaperPickerContent(
                    selectedWallpaper = selectedWallpaper,
                    customWallpaperBitmap = customWallpaperBitmap,
                    onSelectWallpaper = onSelectWallpaper,
                    onPickGalleryPhoto = onPickGalleryPhoto,
                    onOpenSystemWallpapers = onOpenSystemWallpapers
                )
            }
        }
    }
}
