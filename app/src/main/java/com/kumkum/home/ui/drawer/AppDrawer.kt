package com.kumkum.home.ui.drawer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.DockResolver
import com.kumkum.home.model.AppEntry
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors

private const val DRAWER_COLUMNS = 4

/**
 * Full frosted pink-rose App Drawer with concentric glass search pill,
 * instant filtering, alphabetical 4-column grid, and swipe-down-to-close gesture.
 */
@Composable
fun AppDrawer(
    allApps: List<AppEntry>,
    isLoadingApps: Boolean,
    searchQuery: String,
    appRepository: AppRepository,
    iconVersion: Int,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val gridState = rememberLazyGridState()
    val filteredApps = remember(allApps, searchQuery) {
        DockResolver.filterApps(allApps, searchQuery)
    }

    val drawerShape = RoundedCornerShape(
        topStart = ConcentricMetrics.DrawerTopRadius,
        topEnd = ConcentricMetrics.DrawerTopRadius,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )

    // Allow pulling down smoothly to close when grid is scrolled to the very top
    val nestedScrollConnection = remember(gridState) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val atTop = gridState.firstVisibleItemIndex == 0 &&
                    gridState.firstVisibleItemScrollOffset == 0
                if (atTop && available.y > 0f && source == NestedScrollSource.UserInput) {
                    onDragDelta(available.y)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val atTop = gridState.firstVisibleItemIndex == 0 &&
                    gridState.firstVisibleItemScrollOffset == 0
                if (atTop && available.y > 350f) {
                    onDragEnd(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp)
    ) {
        GlassContainer(
            shape = drawerShape,
            borderWidth = ConcentricMetrics.DrawerBorderWidth,
            blurRadius = 26.dp,
            topTint = KumkumColors.DrawerGlassTop,
            bottomTint = KumkumColors.DrawerGlassBottom,
            fallbackTopTint = KumkumColors.DrawerGlassTop.copy(alpha = 0.90f),
            fallbackBottomTint = KumkumColors.DrawerGlassBottom.copy(alpha = 0.95f),
            borderTopColor = KumkumColors.DrawerBorderTop,
            borderBottomColor = KumkumColors.DrawerBorderBottom,
            backdropGlowColor = Color(0x36FFD4E7),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Header drag zone: handle + glass search pill
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = { onDragEnd(0f) },
                                onDragCancel = { onDragEnd(0f) },
                                onVerticalDrag = { _, dragAmount ->
                                    onDragDelta(dragAmount)
                                }
                            )
                        }
                        .padding(horizontal = ConcentricMetrics.DrawerHorizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val closeCd = stringResource(R.string.cd_close_drawer)
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp, bottom = 10.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.45f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    focusManager.clearFocus()
                                    onDismiss()
                                }
                            )
                            .semantics { contentDescription = closeCd }
                    )

                    // Concentric glass search pill: 40dp drawer radius - 16dp padding - 1dp border = 23dp
                    GlassContainer(
                        cornerRadius = ConcentricMetrics.SearchPillRadius,
                        borderWidth = ConcentricMetrics.SearchPillBorderWidth,
                        blurRadius = 18.dp,
                        topTint = KumkumColors.SearchGlassTop,
                        bottomTint = KumkumColors.SearchGlassBottom,
                        fallbackTopTint = Color(0x4AFFF2F7),
                        fallbackBottomTint = Color(0x33FFD4E5),
                        borderTopColor = KumkumColors.SearchBorderTop,
                        borderBottomColor = KumkumColors.SearchBorderBottom,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ConcentricMetrics.SearchPillHeight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = 14.dp,
                                    end = ConcentricMetrics.SearchPillInnerPadding
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SearchIcon(
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.drawer_search_placeholder),
                                        style = TextStyle(
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 15.sp,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    cursorBrush = SolidColor(Color.White),
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 15.sp,
                                        color = KumkumColors.TextPrimary
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = { focusManager.clearFocus() }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (searchQuery.isNotEmpty()) {
                                val clearCd = stringResource(R.string.cd_clear_search)
                                val clearShape = RoundedCornerShape(ConcentricMetrics.SearchClearRadius)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(clearShape)
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .clickable { onSearchQueryChange("") }
                                        .semantics { contentDescription = clearCd },
                                    contentAlignment = Alignment.Center
                                ) {
                                    CloseIcon(
                                        color = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Alphabetical 4-column app grid
                when {
                    isLoadingApps && allApps.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.drawer_apps_loading),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 15.sp,
                                    color = KumkumColors.TextSecondary
                                )
                            )
                        }
                    }

                    filteredApps.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.drawer_empty_search),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 15.sp,
                                    color = KumkumColors.TextSecondary
                                )
                            )
                        }
                    }

                    else -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val gridSidePadding = 16.dp
                            val availableWidth = (maxWidth - gridSidePadding * 2).coerceAtLeast(240.dp)
                            val iconSize = (availableWidth / DRAWER_COLUMNS * 0.72f).coerceIn(50.dp, 62.dp)

                            LazyVerticalGrid(
                                state = gridState,
                                columns = GridCells.Fixed(DRAWER_COLUMNS),
                                contentPadding = PaddingValues(
                                    start = gridSidePadding,
                                    end = gridSidePadding,
                                    top = 4.dp,
                                    bottom = 28.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .nestedScroll(nestedScrollConnection)
                            ) {
                                items(
                                    items = filteredApps,
                                    key = { it.componentKey }
                                ) { app ->
                                    AppIconItem(
                                        app = app,
                                        appRepository = appRepository,
                                        iconVersion = iconVersion,
                                        iconSize = iconSize,
                                        showLabel = true,
                                        onClick = { tapped ->
                                            focusManager.clearFocus()
                                            onAppClick(tapped)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val radius = size.minDimension * 0.34f
        val cx = size.width * 0.42f
        val cy = size.height * 0.42f
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = color,
            start = Offset(cx + radius * 0.72f, cy + radius * 0.72f),
            end = Offset(size.width * 0.88f, size.height * 0.88f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun CloseIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val inset = size.minDimension * 0.16f
        drawLine(
            color = color,
            start = Offset(inset, inset),
            end = Offset(size.width - inset, size.height - inset),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width - inset, inset),
            end = Offset(inset, size.height - inset),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}
