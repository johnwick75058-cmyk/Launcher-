package com.kumkum.home.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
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

/**
 * iOS Spotlight-style search overlay (replaces vertical scrolling App Drawer).
 * Opens on swipe up: pink glass search pill at top, results grid below only.
 * When query is blank, shows up to 4 top suggested apps cleanly with no full vertical list.
 * Swipe down, tap outside, or press Back to close.
 */
@Composable
fun AppDrawer(
    allApps: List<AppEntry>,
    suggestedApps: List<AppEntry>,
    searchQuery: String,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    tileSize: Dp,
    dimForStudy: Boolean = false,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) emptyList() else DockResolver.filterApps(allApps, searchQuery)
    }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
            // Safe if keyboard isn't ready
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    focusManager.clearFocus()
                    onDismiss()
                }
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = { onDragEnd(0f) },
                    onDragCancel = { onDragEnd(0f) },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount > 0f) onDragDelta(dragAmount)
                    }
                )
            }
            .padding(horizontal = Spacing.ScreenMargin, vertical = Spacing.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Spotlight drag handle
        val closeCd = stringResource(R.string.cd_close_drawer)
        Box(
            modifier = Modifier
                .padding(bottom = Spacing.Md)
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.55f))
                .semantics { contentDescription = closeCd }
        )

        // Pink glass search pill at top (50dp height, 25dp radius)
        GlassContainer(
            cornerRadius = ConcentricMetrics.SearchPillRadius,
            borderWidth = ConcentricMetrics.SearchPillBorderWidth,
            topTint = KumkumColors.SearchGlassTop,
            bottomTint = KumkumColors.SearchGlassBottom,
            borderTopColor = KumkumColors.GlassBorder,
            borderBottomColor = KumkumColors.SearchBorderBottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(ConcentricMetrics.SearchPillHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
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
                            text = stringResource(R.string.drawer_search_placeholder),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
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

        if (searchQuery.isBlank()) {
            // Compact Suggestions glass card (max 4 apps, no full vertical list)
            val shown = suggestedApps.take(4)
            if (shown.isNotEmpty()) {
                GlassContainer(
                    cornerRadius = ConcentricMetrics.SheetOuterRadius,
                    borderWidth = ConcentricMetrics.SheetBorderWidth,
                    topTint = KumkumColors.DrawerGlassTop,
                    bottomTint = KumkumColors.DrawerGlassBottom,
                    borderTopColor = KumkumColors.GlassBorder,
                    borderBottomColor = KumkumColors.DrawerBorderBottom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.Lg)
                    ) {
                        Text(
                            text = stringResource(R.string.spotlight_suggestions),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = KumkumColors.TextMuted
                            )
                        )
                        Spacer(modifier = Modifier.height(Spacing.Md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            shown.forEach { app ->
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
                                    dimForStudy = dimForStudy,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat((4 - shown.size).coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.Md))
            Text(
                text = stringResource(R.string.spotlight_hint),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    color = KumkumColors.SoftWhite.copy(alpha = 0.72f)
                )
            )
        } else {
            // Instant results grid only
            GlassContainer(
                cornerRadius = ConcentricMetrics.SheetOuterRadius,
                borderWidth = ConcentricMetrics.SheetBorderWidth,
                topTint = KumkumColors.DrawerGlassTop,
                bottomTint = KumkumColors.DrawerGlassBottom,
                borderTopColor = KumkumColors.GlassBorder,
                borderBottomColor = KumkumColors.DrawerBorderBottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.Xxl),
                        contentAlignment = Alignment.Center
                    ) {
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
                        contentPadding = PaddingValues(Spacing.Lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.Lg),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Xs),
                        modifier = Modifier.fillMaxWidth()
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
            }
        }
    }
}
