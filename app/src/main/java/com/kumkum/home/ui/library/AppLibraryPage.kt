package com.kumkum.home.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.AppLibrarySection
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.DockResolver
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.SearchVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing
import com.kumkum.home.ui.theme.iconCornerRadius

/**
 * iPhone-style App Library placed as the final horizontal home page.
 * Search pill at top ("App Library"); category cards in 2 columns below with
 * 3 large icons (top-left, top-right, bottom-left) and a 2x2 mini cluster (bottom-right).
 */
@Composable
fun AppLibraryPage(
    sections: List<AppLibrarySection>,
    allApps: List<AppEntry>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    tileSize: Dp,
    dimForStudy: Boolean,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onOpenCategory: (AppLibrarySection) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) emptyList() else DockResolver.filterApps(allApps, searchQuery)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.ScreenMargin)
    ) {
        // Full-width glass search pill ("App Library")
        GlassContainer(
            cornerRadius = ConcentricMetrics.SearchPillRadius,
            borderWidth = ConcentricMetrics.SearchPillBorderWidth,
            topTint = KumkumColors.SearchGlassTop,
            bottomTint = KumkumColors.SearchGlassBottom,
            borderTopColor = KumkumColors.SearchBorderTop,
            borderBottomColor = KumkumColors.SearchBorderBottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(ConcentricMetrics.SearchPillHeight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = Spacing.Lg, end = Spacing.Xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchVectorIcon(
                    color = KumkumColors.SoftWhite.copy(alpha = 0.88f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.Sm))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.app_library_search_placeholder),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.sp,
                                color = KumkumColors.SoftWhite.copy(alpha = 0.72f)
                            )
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        cursorBrush = SolidColor(KumkumColors.SoftWhite),
                        textStyle = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 16.sp,
                            color = KumkumColors.SoftWhite
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    val clearCd = stringResource(R.string.cd_clear_search)
                    val clearShape = RoundedCornerShape(ConcentricMetrics.SearchClearRadius)
                    Box(
                        modifier = Modifier
                            .size(Spacing.MinTouchTarget)
                            .clip(clearShape)
                            .clickable { onSearchQueryChange("") }
                            .semantics { contentDescription = clearCd },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(clearShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CloseVectorIcon(KumkumColors.SoftWhite, Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.Lg))

        if (searchQuery.isNotBlank()) {
            if (filteredApps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.drawer_empty_search),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 16.sp,
                            color = KumkumColors.TextSecondary
                        )
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = Spacing.Md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Lg),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Xs),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items = filteredApps, key = { it.componentKey }) { app ->
                        Box(contentAlignment = Alignment.TopCenter) {
                            AppIconItem(
                                app = app,
                                appRepository = appRepository,
                                activePackPackage = activePackPackage,
                                customOverride = customIcons[app.componentKey],
                                iconVersion = iconVersion,
                                iconSize = tileSize,
                                showLabel = true,
                                onClick = onAppClick,
                                onLongClick = onAppLongClick,
                                dimForStudy = dimForStudy
                            )
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = Spacing.Md),
                verticalArrangement = Arrangement.spacedBy(Spacing.Lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Lg),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items = sections, key = { it.category.name }) { section ->
                    AppLibraryCategoryCard(
                        section = section,
                        appRepository = appRepository,
                        activePackPackage = activePackPackage,
                        customIcons = customIcons,
                        iconVersion = iconVersion,
                        dimForStudy = dimForStudy,
                        onAppClick = onAppClick,
                        onAppLongClick = onAppLongClick,
                        onOpenCategory = { onOpenCategory(section) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLibraryCategoryCard(
    section: AppLibrarySection,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    dimForStudy: Boolean,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onOpenCategory: () -> Unit
) {
    val labelShadow = remember {
        Shadow(
            color = KumkumColors.TextShadow,
            offset = Offset(0f, 1.5f),
            blurRadius = 6f
        )
    }
    val openCd = stringResource(R.string.cd_open_category, section.category.displayName)
    val apps = section.apps
    val large0 = apps.getOrNull(0)
    val large1 = apps.getOrNull(1)
    val large2 = apps.getOrNull(2)
    val miniApps = if (apps.size > 3) apps.drop(3).take(4) else emptyList()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.LibraryCardOuterRadius,
            borderWidth = ConcentricMetrics.LibraryCardBorderWidth,
            topTint = KumkumColors.GlassSurface,
            bottomTint = KumkumColors.GlassPinkTintBottom,
            borderTopColor = KumkumColors.GlassBorderTop,
            borderBottomColor = KumkumColors.GlassBorderBottom,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOpenCategory
                )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ConcentricMetrics.LibraryCardPadding)
            ) {
                val gap = Spacing.Sm
                val cellSize = ((minOf(maxWidth, maxHeight) - gap) / 2f).coerceAtLeast(36.dp)
                val miniGap = Spacing.Xs
                val miniClusterPadding = ConcentricMetrics.LibraryClusterPadding
                val miniIconSize = ((cellSize - miniClusterPadding * 2 - miniGap) / 2f).coerceAtLeast(16.dp)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LibraryLargeSlot(
                            app = large0,
                            size = cellSize,
                            appRepository = appRepository,
                            activePackPackage = activePackPackage,
                            customIcons = customIcons,
                            iconVersion = iconVersion,
                            dimForStudy = dimForStudy,
                            onAppClick = onAppClick,
                            onAppLongClick = onAppLongClick
                        )
                        LibraryLargeSlot(
                            app = large1,
                            size = cellSize,
                            appRepository = appRepository,
                            activePackPackage = activePackPackage,
                            customIcons = customIcons,
                            iconVersion = iconVersion,
                            dimForStudy = dimForStudy,
                            onAppClick = onAppClick,
                            onAppLongClick = onAppLongClick
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LibraryLargeSlot(
                            app = large2,
                            size = cellSize,
                            appRepository = appRepository,
                            activePackPackage = activePackPackage,
                            customIcons = customIcons,
                            iconVersion = iconVersion,
                            dimForStudy = dimForStudy,
                            onAppClick = onAppClick,
                            onAppLongClick = onAppLongClick
                        )

                        if (miniApps.isNotEmpty()) {
                            val clusterShape = RoundedCornerShape(ConcentricMetrics.LibraryClusterRadius)
                            Box(
                                modifier = Modifier
                                    .size(cellSize)
                                    .clip(clusterShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), clusterShape)
                                    .clickable(onClick = onOpenCategory)
                                    .padding(miniClusterPadding)
                                    .semantics { contentDescription = openCd }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        LibraryMiniSlot(
                                            app = miniApps.getOrNull(0),
                                            size = miniIconSize,
                                            appRepository = appRepository,
                                            activePackPackage = activePackPackage,
                                            customIcons = customIcons,
                                            iconVersion = iconVersion,
                                            dimForStudy = dimForStudy
                                        )
                                        LibraryMiniSlot(
                                            app = miniApps.getOrNull(1),
                                            size = miniIconSize,
                                            appRepository = appRepository,
                                            activePackPackage = activePackPackage,
                                            customIcons = customIcons,
                                            iconVersion = iconVersion,
                                            dimForStudy = dimForStudy
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        LibraryMiniSlot(
                                            app = miniApps.getOrNull(2),
                                            size = miniIconSize,
                                            appRepository = appRepository,
                                            activePackPackage = activePackPackage,
                                            customIcons = customIcons,
                                            iconVersion = iconVersion,
                                            dimForStudy = dimForStudy
                                        )
                                        LibraryMiniSlot(
                                            app = miniApps.getOrNull(3),
                                            size = miniIconSize,
                                            appRepository = appRepository,
                                            activePackPackage = activePackPackage,
                                            customIcons = customIcons,
                                            iconVersion = iconVersion,
                                            dimForStudy = dimForStudy
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.size(cellSize))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.Sm))

        Text(
            text = section.category.displayName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = KumkumColors.SoftWhite,
                shadow = labelShadow
            )
        )
    }
}

@Composable
private fun LibraryLargeSlot(
    app: AppEntry?,
    size: Dp,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    dimForStudy: Boolean,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit
) {
    if (app == null) {
        Spacer(modifier = Modifier.size(size))
        return
    }
    AppIconItem(
        app = app,
        appRepository = appRepository,
        activePackPackage = activePackPackage,
        customOverride = customIcons[app.componentKey],
        iconVersion = iconVersion,
        iconSize = size,
        cornerRadius = iconCornerRadius(size),
        showLabel = false,
        onClick = onAppClick,
        onLongClick = onAppLongClick,
        dimForStudy = dimForStudy
    )
}

@Composable
private fun LibraryMiniSlot(
    app: AppEntry?,
    size: Dp,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    dimForStudy: Boolean
) {
    if (app == null) {
        Spacer(modifier = Modifier.size(size))
        return
    }
    AppIconItem(
        app = app,
        appRepository = appRepository,
        activePackPackage = activePackPackage,
        customOverride = customIcons[app.componentKey],
        iconVersion = iconVersion,
        iconSize = size,
        cornerRadius = iconCornerRadius(size),
        showLabel = false,
        interactive = false,
        dimForStudy = dimForStudy,
        onClick = {}
    )
}

/**
 * Full category modal sheet opened when tapping a mini 2x2 cluster in App Library.
 * 28dp outer radius, concentric corners, hairline separator #FFFFFF33, 4-column grid.
 */
@Composable
fun AppLibraryCategorySheet(
    section: AppLibrarySection,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    tileSize: Dp,
    dimForStudy: Boolean,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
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
            .imePadding()
            .padding(horizontal = Spacing.ScreenMargin, vertical = Spacing.Xl),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = ConcentricMetrics.SheetBorderWidth,
            topTint = KumkumColors.DrawerGlassTop,
            bottomTint = KumkumColors.DrawerGlassBottom,
            borderTopColor = KumkumColors.GlassBorder,
            borderBottomColor = KumkumColors.DrawerBorderBottom,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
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
                        text = section.category.displayName,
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
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, KumkumColors.GlassBorder, closeShape)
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
                Spacer(modifier = Modifier.height(Spacing.Lg))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = Spacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Lg),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Xs),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items = section.apps, key = { it.componentKey }) { app ->
                        Box(contentAlignment = Alignment.TopCenter) {
                            AppIconItem(
                                app = app,
                                appRepository = appRepository,
                                activePackPackage = activePackPackage,
                                customOverride = customIcons[app.componentKey],
                                iconVersion = iconVersion,
                                iconSize = tileSize,
                                showLabel = true,
                                onClick = {
                                    onDismiss()
                                    onAppClick(it)
                                },
                                onLongClick = onAppLongClick,
                                dimForStudy = dimForStudy
                            )
                        }
                    }
                }
            }
        }
    }
}
