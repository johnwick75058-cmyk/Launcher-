package com.kumkum.home.ui.home

import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kumkum.home.R
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.DockResolver
import com.kumkum.home.model.AppEntry
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.RollingClockHeader
import com.kumkum.home.ui.components.SlidingPageIndicator
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.concentricRadius

private const val GRID_COLUMNS = 4

/**
 * iOS-style home screen: thin rolling clock + Hindi date/greeting at top,
 * paged 4-column icon grid in middle, sliding page dots, and floating glass dock at bottom.
 */
@Composable
fun HomeScreen(
    gridApps: List<AppEntry>,
    dockApps: List<AppEntry>,
    appRepository: AppRepository,
    iconVersion: Int,
    onAppClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerHint = stringResource(R.string.drawer_open_hint)

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .semantics { contentDescription = drawerHint },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(22.dp))

        RollingClockHeader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Dynamic 4-column paged grid adapting row count to phone height without clipping
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val horizontalGridPadding = 16.dp
            val availableWidth = (maxWidth - horizontalGridPadding * 2).coerceAtLeast(240.dp)
            val iconSize = (availableWidth / GRID_COLUMNS * 0.72f).coerceIn(50.dp, 62.dp)
            val cellHeight = iconSize + 36.dp
            val rowsPerPage = (maxHeight / cellHeight).toInt().coerceIn(2, 5)
            val pageSize = rowsPerPage * GRID_COLUMNS

            val pages = remember(gridApps, pageSize) {
                DockResolver.paginateApps(gridApps, pageSize)
            }
            val pagerState = rememberPagerState(
                initialPage = 0,
                pageCount = { pages.size }
            )
            val flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                snapAnimationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = 420f
                )
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    flingBehavior = flingBehavior,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val pageItems = pages.getOrNull(pageIndex).orEmpty()
                    val rowChunks = remember(pageItems) { pageItems.chunked(GRID_COLUMNS) }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = horizontalGridPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
                    ) {
                        rowChunks.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Top
                            ) {
                                for (col in 0 until GRID_COLUMNS) {
                                    val app = rowItems.getOrNull(col)
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        if (app != null) {
                                            AppIconItem(
                                                app = app,
                                                appRepository = appRepository,
                                                iconVersion = iconVersion,
                                                iconSize = iconSize,
                                                showLabel = true,
                                                onClick = onAppClick
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Sliding page indicator dots above the floating glass dock
                Spacer(modifier = Modifier.height(6.dp))
                SlidingPageIndicator(
                    pageCount = pages.size,
                    currentPage = pagerState.currentPage,
                    currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Floating pink frosted glass dock (4 slots: Phone, Messages, Camera, WhatsApp if installed)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 12.dp)
        ) {
            val dockPadding = ConcentricMetrics.DockPadding
            val dockBorder = ConcentricMetrics.DockBorderWidth
            val innerWidth = (maxWidth - dockPadding * 2).coerceAtLeast(220.dp)
            val dockIconSize = minOf(
                ConcentricMetrics.DockIconSize,
                (innerWidth - 24.dp) / 4f
            ).coerceAtLeast(48.dp)
            val dockIconRadius = concentricRadius(
                outer = ConcentricMetrics.DockOuterRadius,
                padding = dockPadding,
                border = dockBorder
            )

            GlassContainer(
                cornerRadius = ConcentricMetrics.DockOuterRadius,
                borderWidth = dockBorder,
                blurRadius = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dockPadding),
                    horizontalArrangement = if (dockApps.size >= 4) {
                        Arrangement.SpaceBetween
                    } else {
                        Arrangement.SpaceEvenly
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { dockApp ->
                        AppIconItem(
                            app = dockApp,
                            appRepository = appRepository,
                            iconVersion = iconVersion,
                            iconSize = dockIconSize,
                            cornerRadius = dockIconRadius,
                            showLabel = false,
                            onClick = onAppClick
                        )
                    }
                }
            }
        }
    }
}
