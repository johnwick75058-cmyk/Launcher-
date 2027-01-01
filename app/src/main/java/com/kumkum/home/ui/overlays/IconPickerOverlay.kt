package com.kumkum.home.ui.overlays

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.AppRepository
import com.kumkum.home.model.AppEntry
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GalleryVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.ResetVectorIcon
import com.kumkum.home.ui.components.SearchVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.concentricRadius

/**
 * Searchable single-icon picker showing drawables from the active icon pack plus
 * "Choose from gallery" and "Reset icon". Follows concentric corner math throughout.
 */
@Composable
fun IconPickerOverlay(
    app: AppEntry,
    appRepository: AppRepository,
    activePackPackage: String,
    hasCustomOverride: Boolean,
    onPickPackDrawable: (packPackage: String, drawableName: String) -> Unit,
    onChooseFromGallery: () -> Unit,
    onResetIcon: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var searchQuery by remember { mutableStateOf("") }
    var drawableNames by remember(activePackPackage) { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember(activePackPackage) { mutableStateOf(activePackPackage.isNotBlank()) }

    LaunchedEffect(activePackPackage) {
        if (activePackPackage.isNotBlank()) {
            isLoading = true
            drawableNames = appRepository.iconPackManager.getDrawableNames(activePackPackage)
            isLoading = false
        } else {
            drawableNames = emptyList()
            isLoading = false
        }
    }

    val filtered = remember(drawableNames, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) drawableNames else drawableNames.filter { it.lowercase().contains(q) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x662B0B1B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = ConcentricMetrics.SheetBorderWidth,
            blurRadius = 26.dp,
            topTint = Color(0xCC6B2344),
            bottomTint = Color(0xD945132B),
            fallbackTopTint = Color(0xDE63203F),
            fallbackBottomTint = Color(0xE6401228),
            borderTopColor = Color(0x99FFE0EC),
            borderBottomColor = Color(0x38FFFFFF),
            backdropGlowColor = Color(0x36FFD4E7),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.picker_title),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 20.sp,
                                color = KumkumColors.TextPrimary
                            )
                        )
                        Text(
                            text = app.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                            )
                        )
                    }
                    val closeCd = stringResource(R.string.cd_close)
                    val closeShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(closeShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), closeShape)
                            .clickable(onClick = onDismiss)
                            .semantics { contentDescription = closeCd },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseVectorIcon(Color.White, Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action row: Choose from gallery (+ Reset icon if customised)
                val buttonShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(buttonShape)
                            .background(KumkumColors.SoftWhite)
                            .clickable(onClick = onChooseFromGallery)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        GalleryVectorIcon(KumkumColors.ButtonPrimaryText, Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.picker_choose_gallery),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = KumkumColors.ButtonPrimaryText
                            )
                        )
                    }

                    if (hasCustomOverride) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(buttonShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, Color.White.copy(alpha = 0.30f), buttonShape)
                                .clickable(onClick = onResetIcon)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ResetVectorIcon(Color.White, Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.picker_reset_icon),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = KumkumColors.SoftWhite
                                )
                            )
                        }
                    }
                }

                if (activePackPackage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    // Search bar with concentric corners inside sheet
                    GlassContainer(
                        cornerRadius = ConcentricMetrics.SheetInnerRadius,
                        borderWidth = 1.dp,
                        blurRadius = 14.dp,
                        topTint = KumkumColors.SearchGlassTop,
                        bottomTint = KumkumColors.SearchGlassBottom,
                        borderTopColor = KumkumColors.SearchBorderTop,
                        borderBottomColor = KumkumColors.SearchBorderBottom,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 12.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SearchVectorIcon(Color.White.copy(alpha = 0.85f), Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.picker_search_placeholder),
                                        style = TextStyle(
                                            fontFamily = FontFamily.SansSerif,
                                            fontSize = 14.sp,
                                            color = Color.White.copy(alpha = 0.68f)
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    cursorBrush = SolidColor(Color.White),
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                val clearShape = RoundedCornerShape(
                                    concentricRadius(ConcentricMetrics.SheetInnerRadius, 5.dp, 1.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(clearShape)
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .clickable { searchQuery = "" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    CloseVectorIcon(Color.White, Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    activePackPackage.isBlank() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.picker_empty_pack),
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = KumkumColors.TextSecondary
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.picker_loading),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 14.sp,
                                    color = KumkumColors.TextSecondary
                                )
                            )
                        }
                    }

                    filtered.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.picker_no_matches),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 14.sp,
                                    color = KumkumColors.TextSecondary
                                )
                            )
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(items = filtered, key = { it }) { drawableName ->
                                PackIconPreviewTile(
                                    appRepository = appRepository,
                                    packPackage = activePackPackage,
                                    drawableName = drawableName,
                                    onClick = { onPickPackDrawable(activePackPackage, drawableName) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackIconPreviewTile(
    appRepository: AppRepository,
    packPackage: String,
    drawableName: String,
    onClick: () -> Unit
) {
    var bitmap by remember(packPackage, drawableName) {
        mutableStateOf<ImageBitmap?>(appRepository.getCachedIcon("preview||$packPackage|$drawableName"))
    }
    LaunchedEffect(packPackage, drawableName) {
        if (bitmap == null) {
            bitmap = appRepository.loadPackPreviewIcon(packPackage, drawableName)
        }
    }

    val tileShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    val innerRadius = concentricRadius(ConcentricMetrics.SheetInnerRadius, 6.dp, 1.dp)
    Box(
        modifier = Modifier
            .size(66.dp)
            .clip(tileShape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.20f), tileShape)
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = drawableName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(innerRadius))
            )
        }
    }
}
