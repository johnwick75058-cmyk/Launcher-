package com.kumkum.home.ui.home

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.ActiveReminder
import com.kumkum.home.data.AppLibrarySection
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.HomeLayoutManager
import com.kumkum.home.data.WidgetGridMath
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.model.LauncherLayoutState
import com.kumkum.home.model.PlacedWidget
import com.kumkum.home.model.TodoItem
import com.kumkum.home.model.VanshMessage
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.GalleryVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.ImportantDayBanner
import com.kumkum.home.ui.components.MusicMinutesPill
import com.kumkum.home.ui.components.PagesVectorIcon
import com.kumkum.home.ui.components.PaletteVectorIcon
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.RollingClockHeader
import com.kumkum.home.ui.components.SlidingPageIndicator
import com.kumkum.home.ui.components.StudyCelebrationCard
import com.kumkum.home.ui.components.StudyCountdownRing
import com.kumkum.home.ui.components.StudyPill
import com.kumkum.home.ui.components.VanshMessageCard
import com.kumkum.home.ui.library.AppLibraryPage
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing
import com.kumkum.home.ui.theme.iconCornerRadius
import com.kumkum.home.ui.widgets.HomeWidgetFrame
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val GRID_COLUMNS = 4
private const val JIGGLE_MAX_DEGREES = 1.2f
private const val JIGGLE_HALF_CYCLE_MS = 380
private const val JIGGLE_SETTLE_MS = 220
private const val EDGE_TURN_DELAY_MS = 420L
private val IosEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private val SlotSlideSpring = spring<IntOffset>(
    dampingRatio = 1.0f,
    stiffness = 400f
)

private val PageSettleSpring = spring<Float>(
    dampingRatio = 1.0f,
    stiffness = 380f
)

private data class DragPayload(
    val app: AppEntry,
    val fromDock: Boolean,
    val sourcePageIndex: Int,
    val pointerInRoot: Offset
)

/**
 * Version 7 classic iOS 18 Home Screen:
 * - Horizontal home pages followed by App Library as the final page (soft bounce past end).
 * - Exact screen-fit 4-column grid calculated from remaining height above the reserved dock.
 * - Uniform flat squircle icon tile sizes across home pages, dock, and App Library.
 * - Flat translucent iOS 18 dock (36dp radius, 12dp padding, concentric inner corners) outside the pager.
 * - Dock slides down and fades out (250ms ease-out) in App Library or when any overlay is open.
 * - Reports pager scroll state and horizontal parallax fraction to the minimal live wallpaper layer.
 */
@Composable
fun HomeScreen(
    nowMillis: Long,
    activeReminders: List<ActiveReminder>,
    activeVanshMessage: VanshMessage?,
    hasMusicAccess: Boolean,
    todayMusicMinutes: Int,
    isStudying: Boolean,
    studyRemainingMinutes: Int,
    studyProgressFraction: Float,
    showStudyCelebration: Boolean,
    todayStudyMinutes: Int,
    layout: LauncherLayoutState,
    allApps: List<AppEntry>,
    appsByKey: Map<String, AppEntry>,
    librarySections: List<AppLibrarySection>,
    librarySearchQuery: String,
    onLibrarySearchQueryChange: (String) -> Unit,
    onOpenLibraryCategory: (AppLibrarySection) -> Unit,
    appRepository: AppRepository,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    todos: List<TodoItem>,
    iconVersion: Int,
    isEditing: Boolean,
    hideDockForOverlay: Boolean = false,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onOpenAddApps: () -> Unit,
    onOpenAddWidget: () -> Unit,
    onOpenCustomise: () -> Unit,
    onOpenImportantDays: () -> Unit,
    onOpenWallpaperPicker: () -> Unit,
    onOpenEditPages: () -> Unit,
    onMusicPillClick: () -> Unit,
    onStartStudy: () -> Unit,
    onEndStudyEarly: () -> Unit,
    onDismissStudyCelebration: () -> Unit,
    onStudyBlockedTap: () -> Unit,
    onVanshMessageTap: () -> Unit,
    onVanshMessageDismiss: (String) -> Unit,
    onAppClick: (AppEntry, Rect?) -> Unit,
    onAppLongClick: (AppEntry, Rect?) -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onMoveIconToGridSlot: (draggedKey: String, targetPageIndex: Int, targetSlotIndex: Int, pageSize: Int) -> Unit,
    onDropIconOntoDockSlot: (draggedKey: String, targetDockSlot: Int) -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onReorderTodo: (draggedId: String, targetId: String) -> Unit,
    onOpenAddTodo: () -> Unit,
    onRemoveWidget: (PlacedWidget) -> Unit,
    onResizeWidget: (widgetId: String, newColSpan: Int, newRowSpan: Int) -> Unit,
    onPageSizeChanged: (Int) -> Unit,
    onCurrentPageChanged: (Int) -> Unit,
    onPagingStateChanged: (Boolean) -> Unit,
    onParallaxChanged: (Float) -> Unit,
    onTileSizeChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val jiggle = remember { Animatable(0f) }
    LaunchedEffect(isEditing) {
        if (isEditing) {
            while (true) {
                jiggle.animateTo(1f, tween(durationMillis = JIGGLE_HALF_CYCLE_MS, easing = FastOutSlowInEasing))
                jiggle.animateTo(-1f, tween(durationMillis = JIGGLE_HALF_CYCLE_MS, easing = FastOutSlowInEasing))
            }
        } else {
            jiggle.animateTo(0f, tween(durationMillis = JIGGLE_SETTLE_MS, easing = IosEaseOut))
        }
    }

    val visiblePageIndices = remember(layout.pages.size, layout.hiddenPageIndices) {
        HomeLayoutManager.visiblePageIndices(layout)
    }
    val totalPagerPages = visiblePageIndices.size + 1 // +1 for App Library as the final page
    val libraryPageIdx = visiblePageIndices.size

    var activeDrag by remember { mutableStateOf<DragPayload?>(null) }
    var gridBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var dockBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var rootWidthPx by remember { mutableStateOf(1f) }
    var currentPageSize by remember { mutableIntStateOf(12) }
    var hoveredDockSlot by remember { mutableStateOf<Int?>(null) }
    var lastReorderKey by remember { mutableStateOf<String?>(null) }
    val pageWidgetHeightPx = remember { mutableStateMapOf<Int, Float>() }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { totalPagerPages }
    )

    // Continuous wallpaper parallax without recomposing the home grid
    LaunchedEffect(pagerState, totalPagerPages) {
        val denom = (totalPagerPages - 1).coerceAtLeast(1).toFloat()
        snapshotFlow {
            ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / denom)
                .coerceIn(0f, 1f)
        }.collect { frac ->
            onParallaxChanged(frac)
        }
    }

    // Report scrolling state so ShootingStarsSky pauses during page swipes
    LaunchedEffect(pagerState.isScrollInProgress) {
        onPagingStateChanged(pagerState.isScrollInProgress)
    }

    val isOnLibraryPage = pagerState.currentPage == libraryPageIdx
    val scope = rememberCoroutineScope()
    val swipeUpBounceY = remember { Animatable(0f) }
    val maxBouncePx = with(density) { 28.dp.toPx() }

    // Back exits App Library smoothly to the last home page (reverse paging animation)
    BackHandler(enabled = isOnLibraryPage && !hideDockForOverlay && !isEditing) {
        scope.launch {
            if (librarySearchQuery.isNotEmpty()) {
                onLibrarySearchQueryChange("")
            } else {
                val target = (libraryPageIdx - 1).coerceAtLeast(0)
                pagerState.animateScrollToPage(target, animationSpec = PageSettleSpring)
            }
        }
    }

    LaunchedEffect(pagerState.currentPage, visiblePageIndices) {
        if (pagerState.currentPage < visiblePageIndices.size) {
            val realIdx = visiblePageIndices[pagerState.currentPage]
            onCurrentPageChanged(realIdx)
        }
    }

    LaunchedEffect(totalPagerPages) {
        val maxPage = (totalPagerPages - 1).coerceAtLeast(0)
        if (pagerState.currentPage > maxPage) {
            pagerState.scrollToPage(maxPage)
        }
    }

    // Auto-flip home page when dragging an icon near left/right edge
    val edgeTurnDirection = remember(activeDrag?.pointerInRoot, rootWidthPx) {
        val drag = activeDrag ?: return@remember 0
        val edgeZonePx = with(density) { 42.dp.toPx() }
        val localX = drag.pointerInRoot.x - rootOriginInWindow.x
        when {
            localX < edgeZonePx && pagerState.currentPage > 0 -> -1
            localX > rootWidthPx - edgeZonePx && pagerState.currentPage < visiblePageIndices.lastIndex -> 1
            else -> 0
        }
    }

    LaunchedEffect(edgeTurnDirection, activeDrag != null) {
        if (activeDrag != null && edgeTurnDirection != 0) {
            delay(EDGE_TURN_DELAY_MS)
            val nextPage = (pagerState.currentPage + edgeTurnDirection)
                .coerceIn(0, visiblePageIndices.lastIndex)
            if (nextPage != pagerState.currentPage) {
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    val dockApps = remember(layout.dockKeys, appsByKey) {
        layout.dockKeys.mapNotNull { appsByKey[it] }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInWindow = coords.positionInRoot()
                rootWidthPx = coords.size.width.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(isEditing, isStudying, isOnLibraryPage) {
                detectTapGestures(
                    onTap = {
                        if (isEditing) onExitEditMode()
                    },
                    onLongPress = {
                        if (!isEditing && !isStudying && !isOnLibraryPage) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEnterEditMode()
                        }
                    }
                )
            }
            .pointerInput(isEditing, isOnLibraryPage, activeDrag != null) {
                if (!isOnLibraryPage && !isEditing && activeDrag == null) {
                    var totalPull = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalPull = 0f },
                        onDragEnd = {
                            totalPull = 0f
                            scope.launch {
                                swipeUpBounceY.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 420f))
                            }
                        },
                        onDragCancel = {
                            totalPull = 0f
                            scope.launch {
                                swipeUpBounceY.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 420f))
                            }
                        },
                        onVerticalDrag = { _, dragAmount ->
                            // Soft rubber-band bounce on upward drag only (no swipe-up search)
                            if (dragAmount < 0f || totalPull < 0f) {
                                totalPull = (totalPull + dragAmount).coerceIn(-maxBouncePx * 4f, 0f)
                                val damped = (totalPull * 0.25f).coerceIn(-maxBouncePx, 0f)
                                scope.launch { swipeUpBounceY.snapTo(damped) }
                            }
                        }
                    )
                }
            }
    ) {
        val availableWidth = (maxWidth - Spacing.ScreenMargin * 2).coerceAtLeast(240.dp)
        // Single uniform tile size shared across home grid, dock, and App Library
        val uniformIconSize = minOf(
            (availableWidth / GRID_COLUMNS * 0.72f).coerceIn(52.dp, 62.dp),
            ((availableWidth - Spacing.Md * 2 - 24.dp) / GRID_COLUMNS).coerceAtLeast(48.dp)
        )
        LaunchedEffect(uniformIconSize) {
            onTileSizeChanged(uniformIconSize)
        }

        val cellWidthDp = availableWidth / GRID_COLUMNS
        val cellHeightDp = uniformIconSize + 30.dp // tile + 6dp gap + 14dp 1-line label + 10dp breathing room
        val cellWidthPx = with(density) { cellWidthDp.toPx() }
        val cellHeightPx = with(density) { cellHeightDp.toPx() }
        val sideMarginPx = with(density) { Spacing.ScreenMargin.toPx() }

        val flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            snapAnimationSpec = PageSettleSpring
        )

        val dockReservedBottom = uniformIconSize + ConcentricMetrics.DockPadding * 2 + 40.dp

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen pager so App Library scrolls right to the bottom edge with dock completely hidden
            HorizontalPager(
                state = pagerState,
                flingBehavior = flingBehavior,
                userScrollEnabled = activeDrag == null,
                beyondViewportPageCount = 1,
                key = { idx ->
                    if (idx < visiblePageIndices.size) "home_${visiblePageIndices[idx]}" else "app_library"
                },
                modifier = Modifier.fillMaxSize()
            ) { visibleIdx ->
                if (visibleIdx == libraryPageIdx) {
                    AppLibraryPage(
                        sections = librarySections,
                        allApps = allApps,
                        searchQuery = librarySearchQuery,
                        onSearchQueryChange = onLibrarySearchQueryChange,
                        appRepository = appRepository,
                        activePackPackage = activePackPackage,
                        customIcons = customIcons,
                        iconVersion = iconVersion,
                        tileSize = uniformIconSize,
                        dimForStudy = isStudying,
                        onAppClick = onAppClick,
                        onAppLongClick = onAppLongClick,
                        onOpenCategory = onOpenLibraryCategory,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = Spacing.Md)
                    )
                } else {
                    val realPageIdx = visiblePageIndices.getOrNull(visibleIdx) ?: return@HorizontalPager
                    val pageKeys = layout.pages.getOrNull(realPageIdx).orEmpty()
                    val pageWidgets = remember(layout.widgets, realPageIdx) {
                        layout.widgets.filter { it.pageIndex == realPageIdx }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = Spacing.ScreenMargin)
                            .padding(bottom = dockReservedBottom)
                            .graphicsLayer { translationY = swipeUpBounceY.value },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top header rides cleanly with home pages (never steals space from App Library)
                        HomeHeaderSlot(
                            nowMillis = nowMillis,
                            activeReminders = activeReminders,
                            activeVanshMessage = activeVanshMessage,
                            hasMusicAccess = hasMusicAccess,
                            todayMusicMinutes = todayMusicMinutes,
                            isStudying = isStudying,
                            studyRemainingMinutes = studyRemainingMinutes,
                            studyProgressFraction = studyProgressFraction,
                            showStudyCelebration = showStudyCelebration,
                            todayStudyMinutes = todayStudyMinutes,
                            isEditing = isEditing,
                            onOpenAddApps = onOpenAddApps,
                            onOpenAddWidget = onOpenAddWidget,
                            onOpenCustomise = onOpenCustomise,
                            onOpenImportantDays = onOpenImportantDays,
                            onOpenWallpaperPicker = onOpenWallpaperPicker,
                            onOpenEditPages = onOpenEditPages,
                            onExitEditMode = onExitEditMode,
                            onMusicPillClick = onMusicPillClick,
                            onStartStudy = onStartStudy,
                            onEndStudyEarly = onEndStudyEarly,
                            onDismissStudyCelebration = onDismissStudyCelebration,
                            onVanshMessageTap = onVanshMessageTap,
                            onVanshMessageDismiss = onVanshMessageDismiss
                        )

                        Spacer(modifier = Modifier.height(Spacing.Sm))

                        // Exact screen-fit remaining area for widgets + 4-column icon grid
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    if (visibleIdx == pagerState.currentPage) {
                                        val pos = coords.positionInRoot()
                                        gridBoundsInRoot = Rect(
                                            offset = pos,
                                            size = Size(
                                                coords.size.width.toFloat(),
                                                coords.size.height.toFloat()
                                            )
                                        )
                                    }
                                }
                        ) {
                            val totalRows = (maxHeight / cellHeightDp).toInt().coerceIn(1, 5)
                            val widgetHeightDp = with(density) {
                                (pageWidgetHeightPx[realPageIdx] ?: 0f).toDp()
                            }
                            val remainingGridDp = (maxHeight - widgetHeightDp).coerceAtLeast(0.dp)
                            val fitRows = (remainingGridDp / cellHeightDp).toInt().coerceAtLeast(0)
                            val pageSize = (totalRows * GRID_COLUMNS).coerceAtLeast(GRID_COLUMNS)

                            LaunchedEffect(pageSize, visibleIdx, pagerState.currentPage) {
                                if (visibleIdx == pagerState.currentPage && currentPageSize != pageSize) {
                                    currentPageSize = pageSize
                                    onPageSizeChanged(pageSize)
                                }
                            }

                            fun resolveSlotFromPointer(pointerInRoot: Offset): Int {
                                val widgetOffsetY = pageWidgetHeightPx[realPageIdx] ?: 0f
                                val relX = (pointerInRoot.x - gridBoundsInRoot.left).coerceAtLeast(0f)
                                val relY = (pointerInRoot.y - gridBoundsInRoot.top - widgetOffsetY).coerceAtLeast(0f)
                                val col = (relX / cellWidthPx).toInt().coerceIn(0, GRID_COLUMNS - 1)
                                val row = (relY / cellHeightPx).toInt().coerceIn(0, (fitRows - 1).coerceAtLeast(0))
                                return (row * GRID_COLUMNS + col).coerceIn(0, (pageSize - 1).coerceAtLeast(0))
                            }

                            fun resolveDockSlotFromPointer(pointerInRoot: Offset): Int? {
                                if (dockBoundsInRoot == Rect.Zero || !dockBoundsInRoot.contains(pointerInRoot)) {
                                    return null
                                }
                                val slotCount = dockApps.size.coerceAtLeast(1)
                                val maxSlots = if (slotCount < HomeLayoutManager.MAX_DOCK_SLOTS) slotCount + 1 else slotCount
                                val relX = ((pointerInRoot.x - dockBoundsInRoot.left) / dockBoundsInRoot.width)
                                    .coerceIn(0f, 0.999f)
                                return (relX * maxSlots).toInt().coerceIn(0, HomeLayoutManager.MAX_DOCK_SLOTS - 1)
                            }

                            fun handleDragMove(draggedKey: String, pointerInRoot: Offset) {
                                val drag = activeDrag ?: return
                                activeDrag = drag.copy(pointerInRoot = pointerInRoot)
                                val dockTarget = resolveDockSlotFromPointer(pointerInRoot)
                                hoveredDockSlot = dockTarget
                                if (dockTarget != null) {
                                    lastReorderKey = null
                                    return
                                }
                                if (!drag.fromDock && gridBoundsInRoot.contains(pointerInRoot)) {
                                    val curVis = pagerState.currentPage.coerceIn(0, visiblePageIndices.lastIndex)
                                    val curReal = visiblePageIndices[curVis]
                                    val slot = resolveSlotFromPointer(pointerInRoot)
                                    if (curReal == drag.sourcePageIndex) {
                                        val marker = "$curReal:$slot"
                                        if (lastReorderKey != marker) {
                                            lastReorderKey = marker
                                            onMoveIconToGridSlot(draggedKey, curReal, slot, pageSize)
                                        }
                                    } else {
                                        lastReorderKey = null
                                    }
                                }
                            }

                            fun handleDragEnd() {
                                val drag = activeDrag
                                if (drag != null) {
                                    val dockSlot = hoveredDockSlot
                                    if (dockSlot != null) {
                                        onDropIconOntoDockSlot(drag.app.componentKey, dockSlot)
                                    } else if (gridBoundsInRoot.contains(drag.pointerInRoot)) {
                                        val curVis = pagerState.currentPage.coerceIn(0, visiblePageIndices.lastIndex)
                                        val curReal = visiblePageIndices[curVis]
                                        val slot = resolveSlotFromPointer(drag.pointerInRoot)
                                        if (drag.fromDock || curReal != drag.sourcePageIndex) {
                                            onMoveIconToGridSlot(drag.app.componentKey, curReal, slot, pageSize)
                                        }
                                    }
                                }
                                hoveredDockSlot = null
                                lastReorderKey = null
                                activeDrag = null
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                if (pageWidgets.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { coords ->
                                                pageWidgetHeightPx[realPageIdx] = coords.size.height.toFloat()
                                            },
                                        verticalArrangement = Arrangement.spacedBy(Spacing.Md)
                                    ) {
                                        val widgetRows = remember(pageWidgets) {
                                            packWidgetsIntoRows(pageWidgets)
                                        }
                                        widgetRows.forEach { rowWidgets ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.Sm),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                rowWidgets.forEach { widget ->
                                                    key(widget.id) {
                                                        val (clampedCol, clampedRow) = WidgetGridMath.clampWidgetSpanToPage(
                                                            colSpan = widget.colSpan,
                                                            rowSpan = widget.rowSpan,
                                                            rowsPerPage = totalRows
                                                        )
                                                        val widgetGapTotal = Spacing.Sm * (GRID_COLUMNS - 1)
                                                        val singleColW = (availableWidth - widgetGapTotal) / GRID_COLUMNS
                                                        val widgetWidth = singleColW * clampedCol + Spacing.Sm * (clampedCol - 1)
                                                        val widgetHeight = (cellHeightDp * clampedRow - Spacing.Md).coerceAtLeast(88.dp)

                                                        HomeWidgetFrame(
                                                            widget = widget,
                                                            appWidgetHost = appWidgetHost,
                                                            appWidgetManager = appWidgetManager,
                                                            widthDp = widgetWidth,
                                                            heightDp = widgetHeight,
                                                            cellWidthPx = cellWidthPx,
                                                            cellHeightPx = cellHeightPx,
                                                            maxRows = totalRows,
                                                            isEditing = isEditing,
                                                            todos = todos,
                                                            onToggleTodo = onToggleTodo,
                                                            onDeleteTodo = onDeleteTodo,
                                                            onReorderTodo = onReorderTodo,
                                                            onOpenAddTodo = onOpenAddTodo,
                                                            onRemoveWidget = { onRemoveWidget(widget) },
                                                            onResizeWidget = { newCol, newRow ->
                                                                onResizeWidget(widget.id, newCol, newRow)
                                                            },
                                                            dimForStudy = isStudying,
                                                            onStudyBlockedTap = onStudyBlockedTap
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(Spacing.Sm))
                                    }
                                } else {
                                    LaunchedEffect(realPageIdx) {
                                        pageWidgetHeightPx[realPageIdx] = 0f
                                    }
                                }

                                // Only render rows that fit cleanly without clipping behind the dock
                                val maxVisibleIcons = (fitRows * GRID_COLUMNS).coerceAtLeast(0)
                                val visibleKeys = remember(pageKeys, maxVisibleIcons) {
                                    if (maxVisibleIcons == 0) emptyList() else pageKeys.take(maxVisibleIcons)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    visibleKeys.forEachIndexed { itemIdx, appKey ->
                                        val app = appsByKey[appKey] ?: return@forEachIndexed
                                        key(app.componentKey) {
                                            val row = itemIdx / GRID_COLUMNS
                                            val col = itemIdx % GRID_COLUMNS
                                            val targetOffset = IntOffset(
                                                x = (col * cellWidthPx).roundToInt(),
                                                y = (row * cellHeightPx).roundToInt()
                                            )
                                            val animatedOffset by animateIntOffsetAsState(
                                                targetValue = targetOffset,
                                                animationSpec = SlotSlideSpring,
                                                label = "iconSlot_${app.componentKey}"
                                            )

                                            val direction = if ((realPageIdx + itemIdx) % 2 == 0) 1f else -1f
                                            var tilePosInRoot by remember { mutableStateOf(Offset.Zero) }
                                            val isDragged = activeDrag?.app?.componentKey == app.componentKey

                                            Box(
                                                modifier = Modifier
                                                    .offset { animatedOffset }
                                                    .width(cellWidthDp)
                                                    .height(cellHeightDp)
                                                    .onGloballyPositioned { coords ->
                                                        tilePosInRoot = coords.positionInRoot()
                                                    }
                                                    .then(
                                                        if (isEditing) {
                                                            Modifier.pointerInput(app.componentKey, isEditing, realPageIdx) {
                                                                var dragOrigin = Offset.Zero
                                                                var accumulatedDelta = Offset.Zero
                                                                detectDragGestures(
                                                                    onDragStart = { startOffset ->
                                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                        dragOrigin = tilePosInRoot + startOffset
                                                                        accumulatedDelta = Offset.Zero
                                                                        activeDrag = DragPayload(
                                                                            app = app,
                                                                            fromDock = false,
                                                                            sourcePageIndex = realPageIdx,
                                                                            pointerInRoot = dragOrigin
                                                                        )
                                                                        lastReorderKey = null
                                                                    },
                                                                    onDragEnd = { handleDragEnd() },
                                                                    onDragCancel = { handleDragEnd() },
                                                                    onDrag = { change, dragAmount ->
                                                                        change.consume()
                                                                        accumulatedDelta += dragAmount
                                                                        handleDragMove(app.componentKey, dragOrigin + accumulatedDelta)
                                                                    }
                                                                )
                                                            }
                                                        } else {
                                                            Modifier
                                                        }
                                                    ),
                                                contentAlignment = Alignment.TopCenter
                                            ) {
                                                AppIconItem(
                                                    app = app,
                                                    appRepository = appRepository,
                                                    activePackPackage = activePackPackage,
                                                    customOverride = customIcons[app.componentKey],
                                                    iconVersion = iconVersion,
                                                    iconSize = uniformIconSize,
                                                    cornerRadius = iconCornerRadius(uniformIconSize),
                                                    showLabel = true,
                                                    onClick = { onAppClick(it, null) },
                                                    onClickWithBounds = { a, b -> onAppClick(a, b) },
                                                    onLongClick = { onAppLongClick(it, null) },
                                                    onLongClickWithBounds = { a, b -> onAppLongClick(a, b) },
                                                    isEditing = isEditing,
                                                    jiggleDegrees = {
                                                        if (isDragged) 0f else jiggle.value * JIGGLE_MAX_DEGREES * direction
                                                    },
                                                    showRemoveBadge = isEditing,
                                                    onRemoveClick = { onRemoveFromHome(app.componentKey) },
                                                    isDraggedSource = isDragged,
                                                    dimForStudy = isStudying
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

            // Floating page dots + dock overlaid at bottom (slide down + fade 250ms in App Library or any menu/sheet)
            val shouldHideDock = isOnLibraryPage || hideDockForOverlay
            val dockHideProgress by animateFloatAsState(
                targetValue = if (shouldHideDock) 1f else 0f,
                animationSpec = tween(durationMillis = 250, easing = IosEaseOut),
                label = "dockHideProgress"
            )
            val dockStudyAlpha by animateFloatAsState(
                targetValue = if (isStudying) 0.35f else 1f,
                animationSpec = tween(durationMillis = 400, easing = IosEaseOut),
                label = "dockStudyAlpha"
            )
            val dockSlidePx = with(density) { 140.dp.toPx() }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .graphicsLayer {
                        translationY = dockHideProgress * dockSlidePx
                        alpha = (1f - dockHideProgress) * dockStudyAlpha
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SlidingPageIndicator(
                    pageCount = totalPagerPages,
                    currentPage = pagerState.currentPage,
                    currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
                    modifier = Modifier.padding(top = Spacing.Xs, bottom = Spacing.Sm)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.ScreenMargin)
                        .padding(bottom = Spacing.Md)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            dockBoundsInRoot = Rect(
                                offset = pos,
                                size = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                            )
                        }
                ) {
                val dockPadding = ConcentricMetrics.DockPadding
                val dockBorder = 0.75.dp
                val highlightDock = hoveredDockSlot != null && activeDrag != null

                GlassContainer(
                    cornerRadius = ConcentricMetrics.DockOuterRadius,
                    borderWidth = if (highlightDock) 1.5.dp else dockBorder,
                    topTint = KumkumColors.GlassSurface,
                    bottomTint = KumkumColors.GlassSurface,
                    borderTopColor = if (highlightDock) Color.White else KumkumColors.GlassBorder,
                    borderBottomColor = if (highlightDock) Color.White else KumkumColors.GlassBorder,
                    elevation = 3.dp,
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
                        dockApps.forEachIndexed { slotIdx, dockApp ->
                            val direction = if (slotIdx % 2 == 0) -1f else 1f
                            var dockItemPos by remember { mutableStateOf(Offset.Zero) }
                            val isDragged = activeDrag?.app?.componentKey == dockApp.componentKey
                            val isDropTarget = hoveredDockSlot == slotIdx && activeDrag != null && !isDragged

                            Box(
                                modifier = Modifier
                                    .onGloballyPositioned { coords ->
                                        dockItemPos = coords.positionInRoot()
                                    }
                                    .then(
                                        if (isDropTarget) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = Color.White.copy(alpha = 0.9f),
                                                shape = RoundedCornerShape(ConcentricMetrics.DockIconRadius)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .then(
                                        if (isEditing && !isOnLibraryPage && !shouldHideDock) {
                                            Modifier.pointerInput(dockApp.componentKey, isEditing) {
                                                var dockDragOrigin = Offset.Zero
                                                var dockAccumulatedDelta = Offset.Zero
                                                detectDragGestures(
                                                    onDragStart = { startOffset ->
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        dockDragOrigin = dockItemPos + startOffset
                                                        dockAccumulatedDelta = Offset.Zero
                                                        activeDrag = DragPayload(
                                                            app = dockApp,
                                                            fromDock = true,
                                                            sourcePageIndex = -1,
                                                            pointerInRoot = dockDragOrigin
                                                        )
                                                        lastReorderKey = null
                                                    },
                                                    onDragEnd = {
                                                        val drag = activeDrag
                                                        val targetSlot = hoveredDockSlot
                                                        if (drag != null) {
                                                            if (targetSlot != null) {
                                                                onDropIconOntoDockSlot(drag.app.componentKey, targetSlot)
                                                            } else if (gridBoundsInRoot.contains(drag.pointerInRoot)) {
                                                                val visIdx = pagerState.currentPage.coerceIn(0, visiblePageIndices.lastIndex)
                                                                val realPage = visiblePageIndices[visIdx]
                                                                val relX = (drag.pointerInRoot.x - gridBoundsInRoot.left).coerceAtLeast(0f)
                                                                val widgetOffY = pageWidgetHeightPx[realPage] ?: 0f
                                                                val relY = (drag.pointerInRoot.y - gridBoundsInRoot.top - widgetOffY).coerceAtLeast(0f)
                                                                val colW = (gridBoundsInRoot.width / GRID_COLUMNS).coerceAtLeast(1f)
                                                                val rowCount = (currentPageSize / GRID_COLUMNS).coerceAtLeast(1)
                                                                val rowH = (gridBoundsInRoot.height / rowCount).coerceAtLeast(1f)
                                                                val col = (relX / colW).toInt().coerceIn(0, GRID_COLUMNS - 1)
                                                                val row = (relY / rowH).toInt().coerceIn(0, rowCount - 1)
                                                                val targetGridSlot = (row * GRID_COLUMNS + col).coerceIn(0, currentPageSize - 1)
                                                                onMoveIconToGridSlot(
                                                                    drag.app.componentKey,
                                                                    realPage,
                                                                    targetGridSlot,
                                                                    currentPageSize
                                                                )
                                                            }
                                                        }
                                                        hoveredDockSlot = null
                                                        lastReorderKey = null
                                                        activeDrag = null
                                                    },
                                                    onDragCancel = {
                                                        hoveredDockSlot = null
                                                        lastReorderKey = null
                                                        activeDrag = null
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        dockAccumulatedDelta += dragAmount
                                                        val rootPt = dockDragOrigin + dockAccumulatedDelta
                                                        activeDrag = activeDrag?.copy(pointerInRoot = rootPt)
                                                        val dockTarget = if (dockBoundsInRoot.contains(rootPt)) {
                                                            val count = dockApps.size.coerceAtLeast(1)
                                                            val rel = ((rootPt.x - dockBoundsInRoot.left) / dockBoundsInRoot.width)
                                                                .coerceIn(0f, 0.999f)
                                                            (rel * count).toInt().coerceIn(0, count - 1)
                                                        } else null
                                                        hoveredDockSlot = dockTarget
                                                    }
                                                )
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                // Uniform squircle tile size matching home grid icons exactly
                                AppIconItem(
                                    app = dockApp,
                                    appRepository = appRepository,
                                    activePackPackage = activePackPackage,
                                    customOverride = customIcons[dockApp.componentKey],
                                    iconVersion = iconVersion,
                                    iconSize = uniformIconSize,
                                    cornerRadius = iconCornerRadius(uniformIconSize),
                                    showLabel = false,
                                    interactive = !shouldHideDock,
                                    onClick = { onAppClick(it, null) },
                                    onClickWithBounds = { a, b -> onAppClick(a, b) },
                                    onLongClick = { onAppLongClick(it, null) },
                                    onLongClickWithBounds = { a, b -> onAppLongClick(a, b) },
                                    isEditing = isEditing,
                                    jiggleDegrees = {
                                        if (isDragged) 0f else jiggle.value * JIGGLE_MAX_DEGREES * direction
                                    },
                                    isDraggedSource = isDragged,
                                    dimForStudy = false
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        // Dragged icon ghost following the finger across pages and dock
        val drag = activeDrag
        if (drag != null) {
            val iconPx = with(density) { uniformIconSize.toPx() }
            val localX = (drag.pointerInRoot.x - rootOriginInWindow.x - iconPx / 2f).roundToInt()
            val localY = (drag.pointerInRoot.y - rootOriginInWindow.y - iconPx / 2f).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(localX, localY) }
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        alpha = 0.94f
                    }
            ) {
                AppIconItem(
                    app = drag.app,
                    appRepository = appRepository,
                    activePackPackage = activePackPackage,
                    customOverride = customIcons[drag.app.componentKey],
                    iconVersion = iconVersion,
                    iconSize = uniformIconSize,
                    cornerRadius = iconCornerRadius(uniformIconSize),
                    showLabel = false,
                    interactive = false,
                    onClick = {}
                )
            }
        }
        // sideMarginPx is intentionally referenced above for grid coordinate math
        @Suppress("UNUSED_EXPRESSION")
        sideMarginPx
    }
}

@Composable
private fun HomeHeaderSlot(
    nowMillis: Long,
    activeReminders: List<ActiveReminder>,
    activeVanshMessage: VanshMessage?,
    hasMusicAccess: Boolean,
    todayMusicMinutes: Int,
    isStudying: Boolean,
    studyRemainingMinutes: Int,
    studyProgressFraction: Float,
    showStudyCelebration: Boolean,
    todayStudyMinutes: Int,
    isEditing: Boolean,
    onOpenAddApps: () -> Unit,
    onOpenAddWidget: () -> Unit,
    onOpenCustomise: () -> Unit,
    onOpenImportantDays: () -> Unit,
    onOpenWallpaperPicker: () -> Unit,
    onOpenEditPages: () -> Unit,
    onExitEditMode: () -> Unit,
    onMusicPillClick: () -> Unit,
    onStartStudy: () -> Unit,
    onEndStudyEarly: () -> Unit,
    onDismissStudyCelebration: () -> Unit,
    onVanshMessageTap: () -> Unit,
    onVanshMessageDismiss: (String) -> Unit
) {
    val headerState = when {
        isEditing -> 5
        isStudying -> 4
        showStudyCelebration -> 3
        activeVanshMessage != null -> 2
        activeReminders.isNotEmpty() -> 1
        else -> 0
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.Sm, bottom = Spacing.Xs),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = headerState,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "homeTopHeader"
        ) { mode ->
            when (mode) {
                5 -> EditModeGlassMenu(
                    onAddApps = onOpenAddApps,
                    onAddWidget = onOpenAddWidget,
                    onCustomise = onOpenCustomise,
                    onEditWallpaper = onOpenWallpaperPicker,
                    onEditPages = onOpenEditPages,
                    onDone = onExitEditMode
                )

                4 -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.Xs),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StudyCountdownRing(
                        remainingMinutes = studyRemainingMinutes,
                        progressElapsedFraction = studyProgressFraction
                    )
                    Spacer(modifier = Modifier.height(Spacing.Md))
                    StudyPill(
                        isStudying = true,
                        onStartStudy = onStartStudy,
                        onEndEarly = onEndStudyEarly
                    )
                }

                3 -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StudyCelebrationCard(
                        totalMinutesToday = todayStudyMinutes,
                        onDismiss = onDismissStudyCelebration
                    )
                    Spacer(modifier = Modifier.height(Spacing.Sm))
                    RollingClockHeader(
                        nowMillis = nowMillis,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                2 -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    activeVanshMessage?.let { msg ->
                        VanshMessageCard(
                            message = msg,
                            onTap = onVanshMessageTap,
                            onDismiss = onVanshMessageDismiss
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.Sm))
                    RollingClockHeader(
                        nowMillis = nowMillis,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(Spacing.Sm))
                    HomeStatusPillsRow(
                        hasMusicAccess = hasMusicAccess,
                        todayMusicMinutes = todayMusicMinutes,
                        onMusicPillClick = onMusicPillClick,
                        onStartStudy = onStartStudy,
                        onEndStudyEarly = onEndStudyEarly
                    )
                }

                1 -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ImportantDayBanner(
                        activeReminders = activeReminders,
                        onClick = onOpenImportantDays
                    )
                    Spacer(modifier = Modifier.height(Spacing.Sm))
                    RollingClockHeader(
                        nowMillis = nowMillis,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(Spacing.Sm))
                    HomeStatusPillsRow(
                        hasMusicAccess = hasMusicAccess,
                        todayMusicMinutes = todayMusicMinutes,
                        onMusicPillClick = onMusicPillClick,
                        onStartStudy = onStartStudy,
                        onEndStudyEarly = onEndStudyEarly
                    )
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.Md, bottom = Spacing.Xs),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RollingClockHeader(
                        nowMillis = nowMillis,
                        compact = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(Spacing.Md))
                    HomeStatusPillsRow(
                        hasMusicAccess = hasMusicAccess,
                        todayMusicMinutes = todayMusicMinutes,
                        onMusicPillClick = onMusicPillClick,
                        onStartStudy = onStartStudy,
                        onEndStudyEarly = onEndStudyEarly
                    )
                }
            }
        }
    }
}

private fun packWidgetsIntoRows(widgets: List<PlacedWidget>): List<List<PlacedWidget>> {
    val rows = ArrayList<MutableList<PlacedWidget>>()
    var currentRow = ArrayList<PlacedWidget>()
    var usedCols = 0
    for (w in widgets) {
        val span = w.colSpan.coerceIn(1, GRID_COLUMNS)
        if (currentRow.isNotEmpty() && usedCols + span > GRID_COLUMNS) {
            rows.add(currentRow)
            currentRow = ArrayList()
            usedCols = 0
        }
        currentRow.add(w)
        usedCols += span
    }
    if (currentRow.isNotEmpty()) {
        rows.add(currentRow)
    }
    return rows
}

@Composable
private fun EditModeGlassMenu(
    onAddApps: () -> Unit,
    onAddWidget: () -> Unit,
    onCustomise: () -> Unit,
    onEditWallpaper: () -> Unit,
    onEditPages: () -> Unit,
    onDone: () -> Unit
) {
    GlassContainer(
        cornerRadius = ConcentricMetrics.EditMenuOuterRadius,
        borderWidth = ConcentricMetrics.EditMenuBorderWidth,
        topTint = KumkumColors.DrawerGlassTop,
        bottomTint = KumkumColors.DrawerGlassBottom,
        borderTopColor = KumkumColors.GlassBorder,
        borderBottomColor = KumkumColors.DrawerBorderBottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ConcentricMetrics.EditMenuPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.Sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Sm)
            ) {
                EditMenuTile(
                    title = stringResource(R.string.edit_add_apps),
                    icon = { PlusVectorIcon(KumkumColors.SoftWhite, Modifier.size(20.dp)) },
                    onClick = onAddApps,
                    modifier = Modifier.weight(1f)
                )
                EditMenuTile(
                    title = stringResource(R.string.edit_add_widget),
                    icon = { PlusVectorIcon(KumkumColors.SoftWhite, Modifier.size(20.dp)) },
                    onClick = onAddWidget,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Sm)
            ) {
                EditMenuTile(
                    title = stringResource(R.string.edit_customise),
                    icon = { PaletteVectorIcon(KumkumColors.SoftWhite, Modifier.size(20.dp)) },
                    onClick = onCustomise,
                    modifier = Modifier.weight(1f)
                )
                EditMenuTile(
                    title = stringResource(R.string.edit_wallpaper),
                    icon = { GalleryVectorIcon(KumkumColors.SoftWhite, Modifier.size(20.dp)) },
                    onClick = onEditWallpaper,
                    modifier = Modifier.weight(1f)
                )
            }
            EditMenuTile(
                title = stringResource(R.string.edit_pages),
                icon = { PagesVectorIcon(KumkumColors.SoftWhite, Modifier.size(20.dp)) },
                onClick = onEditPages,
                modifier = Modifier.fillMaxWidth()
            )

            com.kumkum.home.ui.components.KumkumPillButton(
                text = stringResource(R.string.edit_done),
                onClick = onDone,
                primary = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EditMenuTile(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(ConcentricMetrics.EditMenuItemRadius)
    Row(
        modifier = modifier
            .height(Spacing.MenuRowHeight)
            .clip(tileShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, KumkumColors.GlassBorder, tileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.Md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(Spacing.Sm))
        Text(
            text = title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = KumkumColors.SoftWhite
            )
        )
    }
}

@Composable
private fun HomeStatusPillsRow(
    hasMusicAccess: Boolean,
    todayMusicMinutes: Int,
    onMusicPillClick: () -> Unit,
    onStartStudy: () -> Unit,
    onEndStudyEarly: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MusicMinutesPill(
            hasAccess = hasMusicAccess,
            todayMinutes = todayMusicMinutes,
            onClick = onMusicPillClick,
            modifier = Modifier.weight(1f, fill = false)
        )
        StudyPill(
            isStudying = false,
            onStartStudy = onStartStudy,
            onEndEarly = onEndStudyEarly
        )
    }
}
