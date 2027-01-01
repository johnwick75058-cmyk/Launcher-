package com.kumkum.home.ui.home

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.ActiveReminder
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
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing
import com.kumkum.home.ui.theme.concentricRadius
import com.kumkum.home.ui.theme.iconCornerRadius
import com.kumkum.home.ui.widgets.HomeWidgetFrame
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val GRID_COLUMNS = 4
private const val JIGGLE_MAX_DEGREES = 2.0f
private const val JIGGLE_SETTLE_MS = 200
private const val EDGE_TURN_DELAY_MS = 420L

private val SlotSlideSpring = spring<IntOffset>(
    dampingRatio = 0.78f,
    stiffness = 420f
)

private data class DragPayload(
    val app: AppEntry,
    val fromDock: Boolean,
    val sourcePageIndex: Int,
    val pointerInRoot: Offset
)

/**
 * iOS-style home screen keeping Versions 1-4 intact and adding Version 5 Study Timer
 * (countdown ring, 1-second hold pill, icon/widget/dock fade & desaturation, celebration card)
 * aligned strictly to DESIGN.md.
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
    appsByKey: Map<String, AppEntry>,
    appRepository: AppRepository,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    todos: List<TodoItem>,
    iconVersion: Int,
    isEditing: Boolean,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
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
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onMoveIconToGridSlot: (draggedKey: String, targetPageIndex: Int, targetSlotIndex: Int, pageSize: Int) -> Unit,
    onDropIconOntoDockSlot: (draggedKey: String, targetDockSlot: Int) -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onOpenAddTodo: () -> Unit,
    onRemoveWidget: (PlacedWidget) -> Unit,
    onResizeWidget: (widgetId: String, newColSpan: Int, newRowSpan: Int) -> Unit,
    onPageSizeChanged: (Int) -> Unit,
    onCurrentPageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val drawerHint = stringResource(R.string.drawer_open_hint)

    // Single lightweight shared oscillator for jiggling icons; settles softly over 200ms
    val jiggle = remember { Animatable(0f) }
    LaunchedEffect(isEditing) {
        if (isEditing) {
            while (true) {
                jiggle.animateTo(1f, tween(durationMillis = 125, easing = LinearEasing))
                jiggle.animateTo(-1f, tween(durationMillis = 125, easing = LinearEasing))
            }
        } else {
            jiggle.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = JIGGLE_SETTLE_MS, easing = FastOutSlowInEasing)
            )
        }
    }

    val visiblePageIndices = remember(layout.pages.size, layout.hiddenPageIndices) {
        HomeLayoutManager.visiblePageIndices(layout)
    }

    var activeDrag by remember { mutableStateOf<DragPayload?>(null) }
    var gridBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var dockBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var rootWidthPx by remember { mutableStateOf(1f) }
    var currentPageSize by remember { mutableIntStateOf(12) }
    var hoveredDockSlot by remember { mutableStateOf<Int?>(null) }
    var lastReorderKey by remember { mutableStateOf<String?>(null) }
    var draggedIconSizeDp by remember { mutableStateOf(58.dp) }
    val pageWidgetHeightPx = remember { mutableStateMapOf<Int, Float>() }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { visiblePageIndices.size }
    )

    LaunchedEffect(pagerState.currentPage, visiblePageIndices) {
        val realIdx = visiblePageIndices.getOrNull(pagerState.currentPage) ?: 0
        onCurrentPageChanged(realIdx)
    }

    LaunchedEffect(visiblePageIndices.size) {
        val maxPage = (visiblePageIndices.size - 1).coerceAtLeast(0)
        if (pagerState.currentPage > maxPage) {
            pagerState.scrollToPage(maxPage)
        }
    }

    // Auto-flip page when dragging an icon near left/right edge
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInWindow = coords.positionInRoot()
                rootWidthPx = coords.size.width.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(isEditing, isStudying) {
                detectTapGestures(
                    onTap = {
                        if (isEditing) onExitEditMode()
                    },
                    onLongPress = {
                        if (!isEditing && !isStudying) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEnterEditMode()
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .semantics { contentDescription = drawerHint },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top area: Edit Mode menu OR Study ring OR Celebration OR Vansh message OR Reminder OR Clock + pills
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
                    .padding(horizontal = Spacing.Lg)
                    .padding(top = Spacing.Sm, bottom = Spacing.Sm),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = headerState,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                    },
                    label = "homeTopHeader"
                ) { mode ->
                    when (mode) {
                        5 -> {
                            EditModeGlassMenu(
                                onAddWidget = onOpenAddWidget,
                                onCustomise = onOpenCustomise,
                                onEditWallpaper = onOpenWallpaperPicker,
                                onEditPages = onOpenEditPages,
                                onDone = onExitEditMode
                            )
                        }

                        4 -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Spacing.Sm),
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
                        }

                        3 -> {
                            Column(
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
                        }

                        2 -> {
                            Column(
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
                        }

                        1 -> {
                            Column(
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
                        }

                        else -> {
                            Column(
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

            // Middle dynamic 4-column paged widget + icon area
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        gridBoundsInRoot = Rect(
                            offset = pos,
                            size = androidx.compose.ui.geometry.Size(
                                coords.size.width.toFloat(),
                                coords.size.height.toFloat()
                            )
                        )
                    }
            ) {
                val horizontalGridPadding = 16.dp
                val availableWidth = (maxWidth - horizontalGridPadding * 2).coerceAtLeast(240.dp)
                val iconSize = (availableWidth / GRID_COLUMNS * 0.72f).coerceIn(50.dp, 62.dp)
                val cellWidthDp = availableWidth / GRID_COLUMNS
                val cellHeightDp = iconSize + 38.dp
                val rowsPerPage = (maxHeight / cellHeightDp).toInt().coerceIn(2, 5)
                val pageSize = rowsPerPage * GRID_COLUMNS
                val cellWidthPx = with(density) { cellWidthDp.toPx() }
                val cellHeightPx = with(density) { cellHeightDp.toPx() }
                val gridPaddingPx = with(density) { horizontalGridPadding.toPx() }

                LaunchedEffect(iconSize) { draggedIconSizeDp = iconSize }
                LaunchedEffect(pageSize) {
                    if (currentPageSize != pageSize) {
                        currentPageSize = pageSize
                        onPageSizeChanged(pageSize)
                    }
                }

                val flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = 420f
                    )
                )

                fun resolveSlotFromPointer(pointerInRoot: Offset, realPageIdx: Int): Int {
                    val widgetOffsetY = pageWidgetHeightPx[realPageIdx] ?: 0f
                    val relX = (pointerInRoot.x - gridBoundsInRoot.left - gridPaddingPx)
                        .coerceAtLeast(0f)
                    val relY = (pointerInRoot.y - gridBoundsInRoot.top - widgetOffsetY)
                        .coerceAtLeast(0f)
                    val col = (relX / cellWidthPx).toInt().coerceIn(0, GRID_COLUMNS - 1)
                    val row = (relY / cellHeightPx).toInt().coerceIn(0, rowsPerPage - 1)
                    return (row * GRID_COLUMNS + col).coerceIn(0, pageSize - 1)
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
                        val currentVisibleIdx = pagerState.currentPage.coerceIn(0, visiblePageIndices.lastIndex)
                        val realPageIdx = visiblePageIndices[currentVisibleIdx]
                        val slot = resolveSlotFromPointer(pointerInRoot, realPageIdx)
                        if (realPageIdx == drag.sourcePageIndex) {
                            val marker = "$realPageIdx:$slot"
                            if (lastReorderKey != marker) {
                                lastReorderKey = marker
                                onMoveIconToGridSlot(draggedKey, realPageIdx, slot, pageSize)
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
                            val currentVisibleIdx = pagerState.currentPage.coerceIn(0, visiblePageIndices.lastIndex)
                            val realPageIdx = visiblePageIndices[currentVisibleIdx]
                            val slot = resolveSlotFromPointer(drag.pointerInRoot, realPageIdx)
                            if (drag.fromDock || realPageIdx != drag.sourcePageIndex) {
                                onMoveIconToGridSlot(drag.app.componentKey, realPageIdx, slot, pageSize)
                            }
                        }
                    }
                    hoveredDockSlot = null
                    lastReorderKey = null
                    activeDrag = null
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalPager(
                        state = pagerState,
                        flingBehavior = flingBehavior,
                        userScrollEnabled = activeDrag == null,
                        beyondViewportPageCount = 1,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { visibleIdx ->
                        val realPageIdx = visiblePageIndices.getOrNull(visibleIdx) ?: return@HorizontalPager
                        val pageKeys = layout.pages.getOrNull(realPageIdx).orEmpty()
                        val pageWidgets = layout.widgets.filter { it.pageIndex == realPageIdx }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = horizontalGridPadding)
                        ) {
                            // Placed widgets section snapped cleanly to the 4-column grid
                            if (pageWidgets.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { coords ->
                                            pageWidgetHeightPx[realPageIdx] = coords.size.height.toFloat()
                                        },
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val widgetRows = remember(pageWidgets) {
                                        packWidgetsIntoRows(pageWidgets)
                                    }
                                    widgetRows.forEach { rowWidgets ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            rowWidgets.forEach { widget ->
                                                key(widget.id) {
                                                    val (clampedCol, clampedRow) = WidgetGridMath.clampWidgetSpanToPage(
                                                        colSpan = widget.colSpan,
                                                        rowSpan = widget.rowSpan,
                                                        rowsPerPage = rowsPerPage
                                                    )
                                                    val widgetGapTotal = 8.dp * (GRID_COLUMNS - 1)
                                                    val singleColW = (availableWidth - widgetGapTotal) / GRID_COLUMNS
                                                    val widgetWidth = singleColW * clampedCol + 8.dp * (clampedCol - 1)
                                                    val widgetHeight = (cellHeightDp * clampedRow - 10.dp).coerceAtLeast(88.dp)

                                                    HomeWidgetFrame(
                                                        widget = widget,
                                                        appWidgetHost = appWidgetHost,
                                                        appWidgetManager = appWidgetManager,
                                                        widthDp = widgetWidth,
                                                        heightDp = widgetHeight,
                                                        cellWidthPx = cellWidthPx,
                                                        cellHeightPx = cellHeightPx,
                                                        maxRows = rowsPerPage,
                                                        isEditing = isEditing,
                                                        todos = todos,
                                                        onToggleTodo = onToggleTodo,
                                                        onDeleteTodo = onDeleteTodo,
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
                                    Spacer(modifier = Modifier.height(Spacing.Md))
                                }
                            } else {
                                LaunchedEffect(realPageIdx) {
                                    pageWidgetHeightPx[realPageIdx] = 0f
                                }
                            }

                            // 4-column icon grid below widgets
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                pageKeys.forEachIndexed { itemIdx, appKey ->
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
                                                iconSize = iconSize,
                                                showLabel = true,
                                                onClick = onAppClick,
                                                onLongClick = onAppLongClick,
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

                    // Sliding page indicator dots above the floating glass dock
                    Spacer(modifier = Modifier.height(6.dp))
                    SlidingPageIndicator(
                        pageCount = visiblePageIndices.size,
                        currentPage = pagerState.currentPage,
                        currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            // Floating pink frosted glass dock (4 slots, draggable in edit mode)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 12.dp)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        dockBoundsInRoot = Rect(
                            offset = pos,
                            size = androidx.compose.ui.geometry.Size(
                                coords.size.width.toFloat(),
                                coords.size.height.toFloat()
                            )
                        )
                    }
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

                val highlightDock = hoveredDockSlot != null && activeDrag != null
                val dockAlpha by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (isStudying) 0.35f else 1f,
                    animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                    label = "dockStudyAlpha"
                )

                GlassContainer(
                    cornerRadius = ConcentricMetrics.DockOuterRadius,
                    borderWidth = if (highlightDock) 1.5.dp else dockBorder,
                    borderTopColor = if (highlightDock) Color.White else KumkumColors.GlassBorderTop,
                    borderBottomColor = if (highlightDock) Color.White.copy(alpha = 0.7f) else KumkumColors.GlassBorderBottom,
                    blurRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = dockAlpha }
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
                                                shape = RoundedCornerShape(dockIconRadius)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .then(
                                        if (isEditing) {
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
                                                                val colCount = GRID_COLUMNS
                                                                val relX = (drag.pointerInRoot.x - gridBoundsInRoot.left).coerceAtLeast(0f)
                                                                val widgetOffY = pageWidgetHeightPx[realPage] ?: 0f
                                                                val relY = (drag.pointerInRoot.y - gridBoundsInRoot.top - widgetOffY).coerceAtLeast(0f)
                                                                val colW = (gridBoundsInRoot.width / colCount).coerceAtLeast(1f)
                                                                val rowCount = (currentPageSize / colCount).coerceAtLeast(1)
                                                                val rowH = (gridBoundsInRoot.height / rowCount).coerceAtLeast(1f)
                                                                val col = (relX / colW).toInt().coerceIn(0, colCount - 1)
                                                                val row = (relY / rowH).toInt().coerceIn(0, rowCount - 1)
                                                                val targetGridSlot = (row * colCount + col).coerceIn(0, currentPageSize - 1)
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
                                AppIconItem(
                                    app = dockApp,
                                    appRepository = appRepository,
                                    activePackPackage = activePackPackage,
                                    customOverride = customIcons[dockApp.componentKey],
                                    iconVersion = iconVersion,
                                    iconSize = dockIconSize,
                                    cornerRadius = dockIconRadius,
                                    showLabel = false,
                                    onClick = onAppClick,
                                    onLongClick = onAppLongClick,
                                    isEditing = isEditing,
                                    jiggleDegrees = {
                                        if (isDragged) 0f else jiggle.value * JIGGLE_MAX_DEGREES * direction
                                    },
                                    isDraggedSource = isDragged,
                                    dimForStudy = false // Dock glass layer already fades cleanly to 0.35 alpha
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating dragged icon ghost following the finger across pages and into the dock
        val drag = activeDrag
        if (drag != null) {
            val iconPx = with(density) { draggedIconSizeDp.toPx() }
            val localX = (drag.pointerInRoot.x - rootOriginInWindow.x - iconPx / 2f).roundToInt()
            val localY = (drag.pointerInRoot.y - rootOriginInWindow.y - iconPx / 2f).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(localX, localY) }
                    .graphicsLayer {
                        scaleX = 1.10f
                        scaleY = 1.10f
                        alpha = 0.94f
                    }
            ) {
                AppIconItem(
                    app = drag.app,
                    appRepository = appRepository,
                    activePackPackage = activePackPackage,
                    customOverride = customIcons[drag.app.componentKey],
                    iconVersion = iconVersion,
                    iconSize = draggedIconSizeDp,
                    cornerRadius = iconCornerRadius(draggedIconSizeDp),
                    showLabel = false,
                    interactive = false,
                    onClick = {}
                )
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
    onAddWidget: () -> Unit,
    onCustomise: () -> Unit,
    onEditWallpaper: () -> Unit,
    onEditPages: () -> Unit,
    onDone: () -> Unit
) {
    GlassContainer(
        cornerRadius = ConcentricMetrics.EditMenuOuterRadius,
        borderWidth = ConcentricMetrics.EditMenuBorderWidth,
        blurRadius = 24.dp,
        topTint = Color(0xB86A2343),
        bottomTint = Color(0xCC48152D),
        fallbackTopTint = Color(0xCF652140),
        fallbackBottomTint = Color(0xDB421329),
        borderTopColor = Color(0x99FFE4EF),
        borderBottomColor = Color(0x38FFFFFF),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ConcentricMetrics.EditMenuPadding),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditMenuTile(
                    title = stringResource(R.string.edit_add_widget),
                    icon = { PlusVectorIcon(Color.White, Modifier.size(16.dp)) },
                    onClick = onAddWidget,
                    modifier = Modifier.weight(1f)
                )
                EditMenuTile(
                    title = stringResource(R.string.edit_customise),
                    icon = { PaletteVectorIcon(Color.White, Modifier.size(16.dp)) },
                    onClick = onCustomise,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditMenuTile(
                    title = stringResource(R.string.edit_wallpaper),
                    icon = { GalleryVectorIcon(Color.White, Modifier.size(16.dp)) },
                    onClick = onEditWallpaper,
                    modifier = Modifier.weight(1f)
                )
                EditMenuTile(
                    title = stringResource(R.string.edit_pages),
                    icon = { PagesVectorIcon(Color.White, Modifier.size(16.dp)) },
                    onClick = onEditPages,
                    modifier = Modifier.weight(1f)
                )
            }

            val doneShape = RoundedCornerShape(ConcentricMetrics.EditMenuItemRadius)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Spacing.MinTouchTarget)
                    .clip(doneShape)
                    .background(KumkumColors.SoftWhite)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDone
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.edit_done),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = KumkumColors.ButtonPrimaryText
                    )
                )
            }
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
            .height(Spacing.MinTouchTarget)
            .clip(tileShape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), tileShape)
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
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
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
