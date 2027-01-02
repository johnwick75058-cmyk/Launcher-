package com.kumkum.home

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kumkum.home.data.AppLibraryCategorizer
import com.kumkum.home.data.AppLibrarySection
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.HomeLayoutManager
import com.kumkum.home.data.ImportantDayLogic
import com.kumkum.home.data.LauncherHelper
import com.kumkum.home.data.LauncherPreferences
import com.kumkum.home.data.PreferencesStore
import com.kumkum.home.data.TodoLogic
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.model.ImportantDay
import com.kumkum.home.model.LauncherLayoutState
import com.kumkum.home.model.LiveWallpaperType
import com.kumkum.home.model.PlacedWidget
import com.kumkum.home.model.WidgetKind
import com.kumkum.home.music.MusicMinutesLogic
import com.kumkum.home.music.MusicNotificationListener
import com.kumkum.home.reminders.ReminderScheduler
import com.kumkum.home.study.StudyAlarmScheduler
import com.kumkum.home.study.StudyChimePlayer
import com.kumkum.home.study.StudyTimerLogic
import com.kumkum.home.ui.components.MusicMinutesDetailOverlay
import com.kumkum.home.ui.components.ShootingStarsSky
import com.kumkum.home.ui.home.HomeScreen
import com.kumkum.home.ui.library.AppLibraryCategorySheet
import com.kumkum.home.ui.overlays.AddAppsOverlay
import com.kumkum.home.ui.overlays.CustomiseOverlay
import com.kumkum.home.ui.overlays.EditPagesOverlay
import com.kumkum.home.ui.overlays.IconActionMenuOverlay
import com.kumkum.home.ui.overlays.IconPickerOverlay
import com.kumkum.home.ui.overlays.NotificationRationaleOverlay
import com.kumkum.home.ui.overlays.SettingsTab
import com.kumkum.home.ui.overlays.WallpaperPickerOverlay
import com.kumkum.home.ui.setup.SetupScreen
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.KumkumHomeTheme
import com.kumkum.home.ui.theme.iconCornerRadius
import com.kumkum.home.ui.widgets.AddTodoDialogOverlay
import com.kumkum.home.ui.widgets.WidgetPickerOverlay
import com.kumkum.home.vansh.VanshMessageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt

private const val APPWIDGET_HOST_ID = 1024
private val IosEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private data class PendingWidgetBind(
    val appWidgetId: Int,
    val providerInfo: AppWidgetProviderInfo,
    val colSpan: Int,
    val rowSpan: Int,
    val targetPageIndex: Int
)

private data class AppTransitionSpec(
    val app: AppEntry,
    val bounds: Rect,
    val isClosing: Boolean
)

class MainActivity : ComponentActivity() {
    private var homePressSignal = mutableIntStateOf(0)
    private lateinit var appWidgetHost: AppWidgetHost
    private lateinit var appWidgetManager: AppWidgetManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        requestPreferred90Hz()

        appWidgetHost = AppWidgetHost(applicationContext, APPWIDGET_HOST_ID)
        appWidgetManager = AppWidgetManager.getInstance(applicationContext)
        ReminderScheduler.ensureNotificationChannel(applicationContext)
        VanshMessageProcessor.ensureNotificationChannel(applicationContext)
        StudyAlarmScheduler.ensureNotificationChannel(applicationContext)

        val appRepository = AppRepository(applicationContext)
        val preferencesStore = PreferencesStore(applicationContext)

        setContent {
            KumkumHomeTheme {
                KumkumLauncherApp(
                    appRepository = appRepository,
                    preferencesStore = preferencesStore,
                    appWidgetHost = appWidgetHost,
                    appWidgetManager = appWidgetManager,
                    homePressCounter = homePressSignal.intValue
                )
            }
        }
    }

    /**
     * Politely prefers the 90Hz display mode at the current resolution (e.g. Samsung Galaxy A33)
     * without crashing on devices locked to 60Hz or custom OEM display managers.
     */
    private fun requestPreferred90Hz() {
        try {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val currentMode = activeDisplay.mode
            val modes = activeDisplay.supportedModes
            val targetMode = modes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight &&
                        it.refreshRate >= 89f
                }
                .minByOrNull { kotlin.math.abs(it.refreshRate - 90f) }
            if (targetMode != null) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = targetMode.modeId
                window.attributes = attrs
            }
        } catch (_: Exception) {
            // Leave default refresh rate on restricted OEM displays
        }
    }

    override fun onStart() {
        super.onStart()
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
            // Guard against buggy OEM AppWidgetService states
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
            // Safe guard
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME) || intent.action == Intent.ACTION_MAIN) {
            homePressSignal.intValue++
        }
    }
}

@Composable
private fun KumkumLauncherApp(
    appRepository: AppRepository,
    preferencesStore: PreferencesStore,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    homePressCounter: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val prefs by preferencesStore.preferencesFlow.collectAsState(initial = LauncherPreferences())

    // Shared minute-tick timestamp driving clock, reminders, music, and study
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    DisposableEffect(context, lifecycleOwner) {
        val timeReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                nowMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(context, timeReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                nowMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                context.unregisterReceiver(timeReceiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    var isDefaultLauncher by remember { mutableStateOf(LauncherHelper.isDefaultLauncher(context)) }
    var showHomeAfterSetup by remember { mutableStateOf(isDefaultLauncher) }
    var awaitingSettingsResult by remember { mutableStateOf(false) }
    var showRetryHint by remember { mutableStateOf(false) }
    var settingsError by remember { mutableStateOf(false) }

    var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var layoutState by remember { mutableStateOf(LauncherLayoutState()) }
    var gridPageSize by remember { mutableIntStateOf(12) }
    var currentHomePageIndex by remember { mutableIntStateOf(0) }
    var iconVersion by remember { mutableIntStateOf(0) }
    var uniformTileSize by remember { mutableStateOf(58.dp) }
    var isPaging by remember { mutableStateOf(false) }
    var parallaxFraction by remember { mutableFloatStateOf(0f) }

    // Custom gallery wallpaper bitmap loaded off the UI thread
    var customWallpaperBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(prefs.customWallpaperPath) {
        customWallpaperBitmap = appRepository.loadWallpaperBitmap(prefs.customWallpaperPath)
    }

    // App Library state (cached categorization off main thread)
    var librarySearchQuery by remember { mutableStateOf("") }
    var openLibraryCategory by remember { mutableStateOf<AppLibrarySection?>(null) }
    var librarySections by remember { mutableStateOf<List<AppLibrarySection>>(emptyList()) }

    LaunchedEffect(allApps, prefs.appLaunchCounts) {
        if (allApps.isNotEmpty()) {
            librarySections = withContext(Dispatchers.Default) {
                AppLibraryCategorizer.buildSections(allApps, prefs.appLaunchCounts)
            }
        }
    }

    // Pre-decode and cache icons once off the UI thread so paging never decodes bitmaps
    LaunchedEffect(allApps, prefs.selectedIconPack, prefs.customIcons, iconVersion) {
        if (allApps.isNotEmpty()) {
            appRepository.preloadIcons(allApps, prefs.selectedIconPack, prefs.customIcons)
        }
    }

    // Overlay & menu states
    var isEditing by remember { mutableStateOf(false) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var menuAppBounds by remember { mutableStateOf<Rect?>(null) }
    var pickerApp by remember { mutableStateOf<AppEntry?>(null) }
    var settingsTab by remember { mutableStateOf<SettingsTab?>(null) }
    var showAddApps by remember { mutableStateOf(false) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    var showEditPages by remember { mutableStateOf(false) }
    var showWidgetPicker by remember { mutableStateOf(false) }
    var showAddTodoDialog by remember { mutableStateOf(false) }
    var showMusicDetail by remember { mutableStateOf(false) }
    var hasMusicAccess by remember {
        mutableStateOf(MusicNotificationListener.isNotificationAccessGranted(context))
    }
    var pendingGalleryApp by remember { mutableStateOf<AppEntry?>(null) }
    var pendingWidgetBind by remember { mutableStateOf<PendingWidgetBind?>(null) }
    var pendingNotifCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    // App open/close shared-element zoom state
    var appTransition by remember { mutableStateOf<AppTransitionSpec?>(null) }
    var lastLaunchedTarget by remember { mutableStateOf<Pair<AppEntry, Rect>?>(null) }
    var leftHomeForApp by remember { mutableStateOf(false) }

    val activeReminders = remember(prefs.importantDays, nowMillis) {
        ImportantDayLogic.getActiveReminders(prefs.importantDays, nowMillis)
    }
    val activeVanshMessage = remember(prefs.vanshMessage, nowMillis) {
        prefs.vanshMessage?.takeIf { VanshMessageProcessor.isActive(it, nowMillis) }
    }
    val todayMusicMinutes = remember(prefs.musicData, nowMillis) {
        MusicMinutesLogic.msToMinutes(MusicMinutesLogic.liveStatsForToday(prefs.musicData, nowMillis).totalMs)
    }
    val isStudying = remember(prefs.studyData, nowMillis) {
        StudyTimerLogic.isStudying(prefs.studyData, nowMillis)
    }
    val studyRemainingMinutes = remember(prefs.studyData, nowMillis) {
        StudyTimerLogic.remainingMinutesCeil(prefs.studyData, nowMillis)
    }
    val studyProgressFraction = remember(prefs.studyData, nowMillis) {
        StudyTimerLogic.progressElapsedFraction(prefs.studyData, nowMillis)
    }
    val todayStudyMinutes = remember(prefs.studyData, nowMillis) {
        StudyTimerLogic.todayStudyMinutes(prefs.studyData, nowMillis)
    }
    val showStudyCelebration = prefs.studyData.pendingCelebration && !isStudying

    LaunchedEffect(prefs.studyData.activeEndsAtMillis) {
        val endsAt = prefs.studyData.activeEndsAtMillis ?: return@LaunchedEffect
        val remaining = endsAt - System.currentTimeMillis()
        if (remaining > 0L) delay(remaining)
        val completedNow = System.currentTimeMillis()
        var justFinished = false
        preferencesStore.updateStudyData { current ->
            val (updated, completed) = StudyTimerLogic.completeIfExpired(current, completedNow)
            justFinished = completed
            updated
        }
        if (justFinished) {
            nowMillis = completedNow
            StudyAlarmScheduler.cancel(context)
            StudyChimePlayer.playSoftChime()
        }
    }

    LaunchedEffect(prefs.vanshMessage, nowMillis) {
        val msg = prefs.vanshMessage
        if (msg != null && !VanshMessageProcessor.isActive(msg, nowMillis)) {
            preferencesStore.saveVanshMessage(null)
        }
    }

    LaunchedEffect(prefs.selectedIconPack, iconVersion) {
        val pack = prefs.selectedIconPack
        if (pack.isNotBlank() && !appRepository.iconPackManager.isPackInstalled(pack)) {
            preferencesStore.setSelectedIconPack("")
            preferencesStore.clearCustomIconsForPack(pack)
            iconVersion++
        }
    }

    val appsByKey = remember(allApps) { allApps.associateBy { it.componentKey } }

    fun persistLayout(next: LauncherLayoutState) {
        layoutState = next
        scope.launch { preferencesStore.saveLayout(next) }
    }

    fun deleteWidgetIdSafely(appWidgetId: Int) {
        if (appWidgetId >= 0) {
            try {
                appWidgetHost.deleteAppWidgetId(appWidgetId)
            } catch (_: Exception) {
                // Safe guard
            }
        }
    }

    fun placeBoundWidget(pending: PendingWidgetBind) {
        val placed = PlacedWidget(
            id = UUID.randomUUID().toString(),
            kind = WidgetKind.APP_WIDGET,
            appWidgetId = pending.appWidgetId,
            providerComponent = pending.providerInfo.provider.flattenToShortString(),
            pageIndex = pending.targetPageIndex,
            colSpan = pending.colSpan,
            rowSpan = pending.rowSpan
        )
        persistLayout(HomeLayoutManager.addWidget(layoutState, placed))
        Toast.makeText(context, context.getString(R.string.widget_added), Toast.LENGTH_SHORT).show()
    }

    val configureWidgetLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingWidgetBind
        pendingWidgetBind = null
        if (pending != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                placeBoundWidget(pending)
            } else {
                deleteWidgetIdSafely(pending.appWidgetId)
                Toast.makeText(context, context.getString(R.string.widget_config_cancelled), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun proceedToConfigureOrPlace(pending: PendingWidgetBind) {
        val configComponent = pending.providerInfo.configure
        if (configComponent != null) {
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = configComponent
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pending.appWidgetId)
            }
            try {
                pendingWidgetBind = pending
                configureWidgetLauncher.launch(intent)
            } catch (_: Exception) {
                placeBoundWidget(pending)
            }
        } else {
            placeBoundWidget(pending)
        }
    }

    val bindWidgetLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingWidgetBind
        pendingWidgetBind = null
        if (pending != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                proceedToConfigureOrPlace(pending)
            } else {
                deleteWidgetIdSafely(pending.appWidgetId)
                Toast.makeText(context, context.getString(R.string.widget_bind_denied), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        val callback = pendingNotifCallback
        pendingNotifCallback = null
        callback?.invoke()
    }

    fun requestNotificationOnceIfNeeded(onProceed: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onProceed()
            return
        }
        val alreadyGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (alreadyGranted || prefs.askedNotificationPermission) {
            onProceed()
        } else {
            pendingNotifCallback = onProceed
        }
    }

    suspend fun refreshApps() {
        val loadedApps = appRepository.loadApps()
        val loadedDockCandidates = appRepository.loadDockCandidates()
        val savedPrefs = preferencesStore.preferencesFlow.first()

        if (savedPrefs.selectedIconPack.isNotBlank() &&
            !appRepository.iconPackManager.isPackInstalled(savedPrefs.selectedIconPack)
        ) {
            preferencesStore.setSelectedIconPack("")
            preferencesStore.clearCustomIconsForPack(savedPrefs.selectedIconPack)
        }

        val reconciled = HomeLayoutManager.reconcile(
            saved = savedPrefs.layout,
            allApps = loadedApps,
            dockCandidates = loadedDockCandidates,
            pageSize = gridPageSize
        )
        allApps = loadedApps
        layoutState = reconciled
        if (savedPrefs.layout == null) {
            preferencesStore.saveLayout(reconciled)
        }
        ReminderScheduler.syncAllAlarms(context, savedPrefs.importantDays)
        val startupNow = System.currentTimeMillis()
        val (reconciledStudy, studyExpiredOnStart) = StudyTimerLogic.completeIfExpired(savedPrefs.studyData, startupNow)
        if (studyExpiredOnStart) {
            preferencesStore.updateStudyData { StudyTimerLogic.completeIfExpired(it, startupNow).first }
        } else if (reconciledStudy.activeEndsAtMillis != null) {
            StudyAlarmScheduler.scheduleCompletion(context, reconciledStudy.activeEndsAtMillis)
        }
    }

    LaunchedEffect(Unit) { refreshApps() }

    // Re-check default home status, music access, study timer, and play return-to-icon close animation
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && lastLaunchedTarget != null) {
                leftHomeForApp = true
            }
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMusicAccess = MusicNotificationListener.isNotificationAccessGranted(context)
                scope.launch {
                    val resumeNow = System.currentTimeMillis()
                    preferencesStore.updateStudyData { StudyTimerLogic.completeIfExpired(it, resumeNow).first }
                }
                val returnTarget = lastLaunchedTarget
                if (leftHomeForApp && returnTarget != null) {
                    leftHomeForApp = false
                    lastLaunchedTarget = null
                    appTransition = AppTransitionSpec(returnTarget.first, returnTarget.second, isClosing = true)
                } else if (appTransition?.isClosing == false) {
                    appTransition = null
                }

                val nowDefault = LauncherHelper.isDefaultLauncher(context)
                isDefaultLauncher = nowDefault
                if (nowDefault) {
                    showRetryHint = false
                    settingsError = false
                    awaitingSettingsResult = false
                } else if (awaitingSettingsResult) {
                    showRetryHint = true
                    awaitingSettingsResult = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(context, appRepository) {
        val packageReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                if (!pkg.isNullOrBlank()) {
                    appRepository.invalidatePackage(pkg)
                    iconVersion++
                }
                scope.launch { refreshApps() }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            try {
                context.unregisterReceiver(packageReceiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    val galleryIconLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetApp = pendingGalleryApp
        pendingGalleryApp = null
        if (uri != null && targetApp != null) {
            scope.launch {
                val previous = prefs.customIcons[targetApp.componentKey]
                val saved = appRepository.saveGalleryIcon(uri, targetApp.componentKey)
                if (saved != null) {
                    if (previous is CustomIconSpec.GalleryImage) {
                        appRepository.deleteGalleryIconFile(previous.filePath)
                    }
                    preferencesStore.setCustomIcon(targetApp.componentKey, saved)
                    iconVersion++
                    pickerApp = null
                    Toast.makeText(context, context.getString(R.string.picker_icon_updated), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, context.getString(R.string.picker_gallery_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val galleryWallpaperLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = appRepository.saveGalleryWallpaper(uri)
                if (path != null) {
                    preferencesStore.saveWallpaper(LiveWallpaperType.CUSTOM_PHOTO, path)
                    Toast.makeText(context, context.getString(R.string.wallpaper_updated), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, context.getString(R.string.wallpaper_gallery_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Home button closes overlays and edit mode cleanly
    LaunchedEffect(homePressCounter) {
        if (homePressCounter > 0) {
            librarySearchQuery = ""
            openLibraryCategory = null
            menuApp = null
            menuAppBounds = null
            pickerApp = null
            settingsTab = null
            showWallpaperPicker = false
            showEditPages = false
            showWidgetPicker = false
            showAddTodoDialog = false
            showMusicDetail = false
            isEditing = false
        }
    }

    val showStudyBlockedToast: () -> Unit = {
        Toast.makeText(
            context,
            context.getString(R.string.study_toast_blocked, studyRemainingMinutes.coerceAtLeast(1)),
            Toast.LENGTH_SHORT
        ).show()
    }

    val launchAppWithTransition: (AppEntry, Rect?) -> Unit = { app, bounds ->
        if (isStudying) {
            showStudyBlockedToast()
        } else {
            if (bounds != null && bounds.width > 0f) {
                lastLaunchedTarget = app to bounds
                appTransition = AppTransitionSpec(app, bounds, isClosing = false)
                scope.launch {
                    delay(140L) // Start launching seamlessly mid-zoom (total open feel 300ms)
                    val launched = LauncherHelper.launchApp(context, app)
                    if (launched) {
                        preferencesStore.incrementAppLaunchCount(app.componentKey)
                    } else {
                        lastLaunchedTarget = null
                        appTransition = null
                        Toast.makeText(context, context.getString(R.string.app_launch_error), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                val launched = LauncherHelper.launchApp(context, app)
                if (launched) {
                    scope.launch { preferencesStore.incrementAppLaunchCount(app.componentKey) }
                } else {
                    Toast.makeText(context, context.getString(R.string.app_launch_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val resetCustomIcon: (AppEntry) -> Unit = { app ->
        scope.launch {
            val previous = prefs.customIcons[app.componentKey]
            if (previous is CustomIconSpec.GalleryImage) {
                appRepository.deleteGalleryIconFile(previous.filePath)
            }
            preferencesStore.removeCustomIcon(app.componentKey)
            iconVersion++
            Toast.makeText(context, context.getString(R.string.picker_icon_reset), Toast.LENGTH_SHORT).show()
        }
    }

    val onToggleTodo: (String) -> Unit = { taskId ->
        scope.launch {
            preferencesStore.saveTodos(TodoLogic.toggleTask(prefs.todoTasks, taskId, System.currentTimeMillis()))
        }
    }
    val onDeleteTodo: (String) -> Unit = { taskId ->
        scope.launch {
            preferencesStore.saveTodos(TodoLogic.deleteTask(prefs.todoTasks, taskId))
        }
    }
    val onReorderTodo: (String, String) -> Unit = { draggedId, targetId ->
        scope.launch {
            preferencesStore.saveTodos(TodoLogic.reorderTask(prefs.todoTasks, draggedId, targetId))
        }
    }
    val onAddTodo: (String) -> Unit = { text ->
        showAddTodoDialog = false
        scope.launch {
            preferencesStore.saveTodos(TodoLogic.addTask(prefs.todoTasks, text, System.currentTimeMillis()))
        }
    }
    val onSaveImportantDay: (ImportantDay) -> Unit = { day ->
        scope.launch {
            val updated = if (prefs.importantDays.any { it.id == day.id }) {
                prefs.importantDays.map { if (it.id == day.id) day else it }
            } else {
                prefs.importantDays + day
            }
            preferencesStore.saveImportantDays(updated)
            ReminderScheduler.scheduleForDay(context, day)
        }
    }
    val onDeleteImportantDay: (ImportantDay) -> Unit = { day ->
        scope.launch {
            preferencesStore.saveImportantDays(prefs.importantDays.filterNot { it.id == day.id })
            ReminderScheduler.cancelForDay(context, day.id)
        }
    }
    val onSelectWallpaper: (LiveWallpaperType) -> Unit = { wp ->
        scope.launch { preferencesStore.saveWallpaper(wp) }
    }
    val onOpenSystemWallpapers: () -> Unit = {
        val opened = LauncherHelper.openWallpaperPicker(context, context.getString(R.string.wallpaper_picker_title))
        if (!opened) {
            Toast.makeText(context, context.getString(R.string.wallpaper_picker_error), Toast.LENGTH_SHORT).show()
        }
    }

    val showNotifRationale = pendingNotifCallback != null && !prefs.askedNotificationPermission
    val hasAnyOverlay = menuApp != null || pickerApp != null || settingsTab != null ||
        showAddApps || showWallpaperPicker || showEditPages || showWidgetPicker ||
        showAddTodoDialog || showMusicDetail || showNotifRationale || openLibraryCategory != null

    val sheetBehindScale by animateFloatAsState(
        targetValue = if (hasAnyOverlay) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 1.0f, stiffness = 400f),
        label = "sheetBehindScale"
    )
    val sheetBehindDim by animateFloatAsState(
        targetValue = if (hasAnyOverlay) 0.24f else 0f,
        animationSpec = tween(durationMillis = 220, easing = IosEaseOut),
        label = "sheetBehindDim"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 6 built-in minimal pink live wallpapers (+ Gallery Photo) with subtle horizontal parallax
        ShootingStarsSky(
            modifier = Modifier.fillMaxSize(),
            wallpaperType = prefs.selectedWallpaper,
            customWallpaperBitmap = customWallpaperBitmap,
            studyMode = isStudying,
            isPaging = isPaging,
            parallaxFraction = parallaxFraction
        )

        AnimatedContent(
            targetState = showHomeAfterSetup,
            transitionSpec = { fadeIn(tween(300, easing = IosEaseOut)) togetherWith fadeOut(tween(220, easing = IosEaseOut)) },
            label = "launcherRootScreen"
        ) { showingHome ->
            if (!showingHome) {
                SetupScreen(
                    isDefaultLauncher = isDefaultLauncher,
                    showRetryHint = showRetryHint,
                    settingsError = settingsError,
                    onOpenHomeSettings = {
                        settingsError = false
                        showRetryHint = false
                        awaitingSettingsResult = true
                        val opened = LauncherHelper.openDefaultHomeSettings(context)
                        if (!opened) {
                            awaitingSettingsResult = false
                            settingsError = true
                            showRetryHint = false
                        }
                    },
                    onPreviewHome = { showHomeAfterSetup = true },
                    onSetupCompleted = { showHomeAfterSetup = true }
                )
            } else {
                BackHandler(enabled = hasAnyOverlay) {
                    when {
                        showNotifRationale -> {
                            val cb = pendingNotifCallback
                            pendingNotifCallback = null
                            cb?.invoke()
                        }
                        showAddTodoDialog -> showAddTodoDialog = false
                        showMusicDetail -> showMusicDetail = false
                        pickerApp != null -> pickerApp = null
                        menuApp != null -> { menuApp = null; menuAppBounds = null }
                        openLibraryCategory != null -> openLibraryCategory = null
                        showAddApps -> showAddApps = false
                        showWallpaperPicker -> showWallpaperPicker = false
                        showWidgetPicker -> showWidgetPicker = false
                        settingsTab != null -> settingsTab = null
                        showEditPages -> showEditPages = false
                    }
                }
                BackHandler(enabled = !hasAnyOverlay && isEditing) {
                    isEditing = false
                }
                BackHandler(enabled = !hasAnyOverlay && !isEditing) {
                    // Stay safely on Home screen (no swipe-up search drawer in v7)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = sheetBehindScale
                                scaleY = sheetBehindScale
                            }
                    ) {
                        HomeScreen(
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
                            layout = layoutState,
                            allApps = allApps,
                            appsByKey = appsByKey,
                            librarySections = librarySections,
                            librarySearchQuery = librarySearchQuery,
                            onLibrarySearchQueryChange = { librarySearchQuery = it },
                            onOpenLibraryCategory = { section -> openLibraryCategory = section },
                            appRepository = appRepository,
                            appWidgetHost = appWidgetHost,
                            appWidgetManager = appWidgetManager,
                            activePackPackage = prefs.selectedIconPack,
                            customIcons = prefs.customIcons,
                            todos = prefs.todoTasks,
                            iconVersion = iconVersion,
                            isEditing = isEditing,
                            hideDockForOverlay = hasAnyOverlay,
                            onEnterEditMode = {
                                if (!hasAnyOverlay && !isStudying) isEditing = true
                            },
                            onExitEditMode = { isEditing = false },
                            onOpenAddApps = { showAddApps = true },
                            onOpenAddWidget = { showWidgetPicker = true },
                            onOpenCustomise = { settingsTab = SettingsTab.ICON_PACKS },
                            onOpenImportantDays = { settingsTab = SettingsTab.IMPORTANT_DAYS },
                            onOpenWallpaperPicker = { showWallpaperPicker = true },
                            onOpenEditPages = { showEditPages = true },
                            onMusicPillClick = {
                                if (hasMusicAccess) showMusicDetail = true
                                else settingsTab = SettingsTab.MUSIC_MINUTES
                            },
                            onStartStudy = {
                                val startNow = System.currentTimeMillis()
                                isEditing = false
                                val endAt = startNow + StudyTimerLogic.SESSION_DURATION_MS
                                scope.launch {
                                    preferencesStore.updateStudyData { StudyTimerLogic.startSession(it, startNow) }
                                }
                                nowMillis = startNow
                                StudyAlarmScheduler.scheduleCompletion(context, endAt)
                                Toast.makeText(context, context.getString(R.string.study_started_toast), Toast.LENGTH_SHORT).show()
                            },
                            onEndStudyEarly = {
                                val stopNow = System.currentTimeMillis()
                                StudyAlarmScheduler.cancel(context)
                                scope.launch {
                                    preferencesStore.updateStudyData { StudyTimerLogic.endEarly(it, stopNow) }
                                }
                                nowMillis = stopNow
                                Toast.makeText(context, context.getString(R.string.study_ended_early_toast), Toast.LENGTH_SHORT).show()
                            },
                            onDismissStudyCelebration = {
                                scope.launch {
                                    preferencesStore.updateStudyData { StudyTimerLogic.acknowledgeCelebration(it) }
                                }
                            },
                            onStudyBlockedTap = showStudyBlockedToast,
                            onVanshMessageTap = {
                                if (!VanshMessageProcessor.openHamaraKhat(context)) {
                                    Toast.makeText(context, context.getString(R.string.vansh_hamara_khat_missing), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onVanshMessageDismiss = { messageId ->
                                if (prefs.vanshMessage?.id == messageId) {
                                    scope.launch { preferencesStore.saveVanshMessage(null) }
                                }
                            },
                            onAppClick = launchAppWithTransition,
                            onAppLongClick = { app, bounds ->
                                if (!isEditing && !isStudying) {
                                    menuApp = app
                                    menuAppBounds = bounds
                                }
                            },
                            onRemoveFromHome = { key ->
                                persistLayout(HomeLayoutManager.removeFromHome(layoutState, key))
                                Toast.makeText(context, context.getString(R.string.toast_removed_from_home), Toast.LENGTH_SHORT).show()
                            },
                            onMoveIconToGridSlot = { draggedKey, targetPage, targetSlot, pageSize ->
                                persistLayout(HomeLayoutManager.moveIconToGridSlot(layoutState, draggedKey, targetPage, targetSlot, pageSize))
                            },
                            onDropIconOntoDockSlot = { draggedKey, targetSlot ->
                                persistLayout(HomeLayoutManager.dropIconOntoDockSlot(layoutState, draggedKey, targetSlot))
                            },
                            onToggleTodo = onToggleTodo,
                            onDeleteTodo = onDeleteTodo,
                            onReorderTodo = onReorderTodo,
                            onOpenAddTodo = { showAddTodoDialog = true },
                            onRemoveWidget = { widget ->
                                if (widget.kind == WidgetKind.APP_WIDGET) deleteWidgetIdSafely(widget.appWidgetId)
                                persistLayout(HomeLayoutManager.removeWidget(layoutState, widget.id))
                                Toast.makeText(context, context.getString(R.string.widget_removed), Toast.LENGTH_SHORT).show()
                            },
                            onResizeWidget = { widgetId, newCol, newRow ->
                                persistLayout(HomeLayoutManager.resizeWidget(layoutState, widgetId, newCol, newRow))
                            },
                            onPageSizeChanged = { newSize -> gridPageSize = newSize },
                            onCurrentPageChanged = { pageIdx -> currentHomePageIndex = pageIdx },
                            onPagingStateChanged = { scrolling -> isPaging = scrolling },
                            onParallaxChanged = { frac -> parallaxFraction = frac },
                            onTileSizeChanged = { size -> uniformTileSize = size }
                        )

                        if (sheetBehindDim > 0.001f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = sheetBehindDim }
                                    .background(KumkumColors.DrawerScrim)
                            )
                        }
                    }

                    // Shared-element style app open / close zoom overlay
                    appTransition?.let { spec ->
                        AppLaunchZoomOverlay(
                            spec = spec,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            customOverride = prefs.customIcons[spec.app.componentKey],
                            onFinished = {
                                if (appTransition === spec) appTransition = null
                            }
                        )
                    }

                    // App Library full category sheet (scales up + 20ms staggered icon entrance)
                    AnimatedVisibility(
                        visible = openLibraryCategory != null,
                        enter = fadeIn(tween(180, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        val section = openLibraryCategory ?: return@AnimatedVisibility
                        AppLibraryCategorySheet(
                            section = section,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            customIcons = prefs.customIcons,
                            iconVersion = iconVersion,
                            tileSize = uniformTileSize,
                            dimForStudy = isStudying,
                            onAppClick = launchAppWithTransition,
                            onAppLongClick = { app, bounds ->
                                if (!isStudying) {
                                    menuApp = app
                                    menuAppBounds = bounds
                                }
                            },
                            onDismiss = { openLibraryCategory = null }
                        )
                    }

                    // Add Apps picker overlay (opened from Edit Mode > Add Apps)
                    AnimatedVisibility(
                        visible = showAddApps,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        AddAppsOverlay(
                            allApps = allApps,
                            layout = layoutState,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            customIcons = prefs.customIcons,
                            iconVersion = iconVersion,
                            onAddApp = { app ->
                                persistLayout(
                                    HomeLayoutManager.addToHomeOnPage(
                                        layoutState,
                                        app.componentKey,
                                        currentHomePageIndex,
                                        gridPageSize
                                    )
                                )
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.toast_added_to_home),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onDismiss = { showAddApps = false }
                        )
                    }

                    // Wallpaper Picker overlay (opened from Edit Mode > Edit Wallpaper)
                    AnimatedVisibility(
                        visible = showWallpaperPicker,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        WallpaperPickerOverlay(
                            selectedWallpaper = prefs.selectedWallpaper,
                            customWallpaperBitmap = customWallpaperBitmap,
                            onSelectWallpaper = onSelectWallpaper,
                            onPickGalleryPhoto = {
                                galleryWallpaperLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onOpenSystemWallpapers = onOpenSystemWallpapers,
                            onDismiss = { showWallpaperPicker = false }
                        )
                    }

                    // Widget Picker overlay
                    AnimatedVisibility(
                        visible = showWidgetPicker,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        WidgetPickerOverlay(
                            appWidgetManager = appWidgetManager,
                            onPickBuiltInTodo = { kind ->
                                showWidgetPicker = false
                                val (colSpan, rowSpan) = when (kind) {
                                    WidgetKind.TODO_SMALL -> 2 to 2
                                    WidgetKind.TODO_WIDE -> 4 to 2
                                    WidgetKind.TODO_LARGE -> 4 to 4
                                    WidgetKind.TODO_XLARGE -> 4 to 5
                                    WidgetKind.APP_WIDGET -> 2 to 2
                                }
                                val placed = PlacedWidget(
                                    id = UUID.randomUUID().toString(),
                                    kind = kind,
                                    pageIndex = currentHomePageIndex,
                                    colSpan = colSpan,
                                    rowSpan = rowSpan
                                )
                                persistLayout(HomeLayoutManager.addWidget(layoutState, placed))
                                Toast.makeText(context, context.getString(R.string.widget_added), Toast.LENGTH_SHORT).show()
                            },
                            onPickAndroidWidget = { providerInfo, colSpan, rowSpan ->
                                showWidgetPicker = false
                                val widgetId = try {
                                    appWidgetHost.allocateAppWidgetId()
                                } catch (_: Exception) {
                                    Toast.makeText(context, context.getString(R.string.widget_bind_denied), Toast.LENGTH_SHORT).show()
                                    return@WidgetPickerOverlay
                                }
                                val pending = PendingWidgetBind(widgetId, providerInfo, colSpan, rowSpan, currentHomePageIndex)
                                val allowed = try {
                                    appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, providerInfo.provider)
                                } catch (_: Exception) {
                                    false
                                }
                                if (allowed) {
                                    proceedToConfigureOrPlace(pending)
                                } else {
                                    val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
                                    }
                                    try {
                                        pendingWidgetBind = pending
                                        bindWidgetLauncher.launch(bindIntent)
                                    } catch (_: Exception) {
                                        deleteWidgetIdSafely(widgetId)
                                        Toast.makeText(context, context.getString(R.string.widget_bind_denied), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onDismiss = { showWidgetPicker = false }
                        )
                    }

                    // Anchored iOS 18 long-press context menu (scales 0.9->1.0 + lifts icon)
                    menuApp?.let { target ->
                        val isOnHome = HomeLayoutManager.isOnHome(layoutState, target.componentKey)
                        IconActionMenuOverlay(
                            app = target,
                            anchorBounds = menuAppBounds,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            customOverride = prefs.customIcons[target.componentKey],
                            iconVersion = iconVersion,
                            isOnHome = isOnHome,
                            onChangeIcon = { menuApp = null; menuAppBounds = null; pickerApp = target },
                            onResetIcon = { menuApp = null; menuAppBounds = null; resetCustomIcon(target) },
                            onAppInfo = {
                                menuApp = null; menuAppBounds = null
                                if (!LauncherHelper.openAppInfo(context, target.packageName)) {
                                    Toast.makeText(context, context.getString(R.string.action_error), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onUninstall = {
                                menuApp = null; menuAppBounds = null
                                if (!LauncherHelper.openUninstallPrompt(context, target.packageName)) {
                                    Toast.makeText(context, context.getString(R.string.action_error), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onToggleHome = {
                                menuApp = null; menuAppBounds = null
                                if (isOnHome) {
                                    persistLayout(HomeLayoutManager.removeFromHome(layoutState, target.componentKey))
                                    Toast.makeText(context, context.getString(R.string.toast_removed_from_home), Toast.LENGTH_SHORT).show()
                                } else {
                                    persistLayout(HomeLayoutManager.addToHomeOnPage(layoutState, target.componentKey, currentHomePageIndex, gridPageSize))
                                    Toast.makeText(context, context.getString(R.string.toast_added_to_home), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDismiss = { menuApp = null; menuAppBounds = null }
                        )
                    }

                    // Single icon picker
                    AnimatedVisibility(
                        visible = pickerApp != null,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        val target = pickerApp ?: return@AnimatedVisibility
                        IconPickerOverlay(
                            app = target,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            hasCustomOverride = prefs.customIcons[target.componentKey] != null,
                            onPickPackDrawable = { packPkg, drawableName ->
                                scope.launch {
                                    val previous = prefs.customIcons[target.componentKey]
                                    if (previous is CustomIconSpec.GalleryImage) {
                                        appRepository.deleteGalleryIconFile(previous.filePath)
                                    }
                                    preferencesStore.setCustomIcon(target.componentKey, CustomIconSpec.PackIcon(packPkg, drawableName))
                                    iconVersion++
                                    pickerApp = null
                                    Toast.makeText(context, context.getString(R.string.picker_icon_updated), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onChooseFromGallery = {
                                pendingGalleryApp = target
                                galleryIconLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onResetIcon = { pickerApp = null; resetCustomIcon(target) },
                            onDismiss = { pickerApp = null }
                        )
                    }

                    // Settings hub (Wallpaper | Icon Packs | To Do | Music Minutes | Study | Important Days | From Vansh)
                    AnimatedVisibility(
                        visible = settingsTab != null,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        val initial = settingsTab ?: return@AnimatedVisibility
                        CustomiseOverlay(
                            initialTab = initial,
                            iconPackManager = appRepository.iconPackManager,
                            selectedPackPackage = prefs.selectedIconPack,
                            selectedWallpaper = prefs.selectedWallpaper,
                            customWallpaperBitmap = customWallpaperBitmap,
                            todos = prefs.todoTasks,
                            importantDays = prefs.importantDays,
                            musicData = prefs.musicData,
                            studyData = prefs.studyData,
                            hasNotificationAccess = hasMusicAccess,
                            vanshSenderAccount = prefs.vanshSenderAccount,
                            nowMillis = nowMillis,
                            onSelectWallpaper = onSelectWallpaper,
                            onPickGalleryWallpaper = {
                                galleryWallpaperLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onOpenSystemWallpapers = onOpenSystemWallpapers,
                            onSelectPack = { packPkg ->
                                scope.launch {
                                    preferencesStore.setSelectedIconPack(packPkg)
                                    iconVersion++
                                    Toast.makeText(
                                        context,
                                        context.getString(
                                            if (packPkg.isBlank()) R.string.customise_default_applied else R.string.customise_pack_applied
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onOpenAddTodo = { showAddTodoDialog = true },
                            onToggleTodo = onToggleTodo,
                            onDeleteTodo = onDeleteTodo,
                            onOpenNotificationAccess = {
                                if (!MusicNotificationListener.openNotificationAccessSettings(context)) {
                                    Toast.makeText(context, context.getString(R.string.music_settings_error), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onSaveImportantDay = onSaveImportantDay,
                            onDeleteImportantDay = onDeleteImportantDay,
                            onRequestNotificationPermission = ::requestNotificationOnceIfNeeded,
                            onSaveVanshSenderAccount = { uid ->
                                scope.launch {
                                    preferencesStore.saveVanshSenderAccount(uid)
                                    Toast.makeText(context, context.getString(R.string.vansh_sender_saved), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onSendTestVanshMessage = {
                                val testMsg = VanshMessageProcessor.createTestMessage(
                                    text = context.getString(R.string.vansh_test_message),
                                    nowMillis = System.currentTimeMillis(),
                                    minutes = VanshMessageProcessor.DEFAULT_MINUTES
                                )
                                scope.launch { preferencesStore.saveVanshMessage(testMsg) }
                                settingsTab = null
                                isEditing = false
                            },
                            onDismiss = { settingsTab = null }
                        )
                    }

                    AnimatedVisibility(
                        visible = showMusicDetail,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        MusicMinutesDetailOverlay(
                            musicData = prefs.musicData,
                            nowMillis = nowMillis,
                            onManageAccess = { showMusicDetail = false; settingsTab = SettingsTab.MUSIC_MINUTES },
                            onDismiss = { showMusicDetail = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = showEditPages,
                        enter = fadeIn(tween(200, easing = IosEaseOut)),
                        exit = fadeOut(tween(160, easing = IosEaseOut))
                    ) {
                        EditPagesOverlay(
                            layout = layoutState,
                            onTogglePage = { pageIndex ->
                                val next = HomeLayoutManager.togglePageVisibility(layoutState, pageIndex)
                                if (next != null) persistLayout(next)
                                else Toast.makeText(context, context.getString(R.string.pages_last_visible), Toast.LENGTH_SHORT).show()
                            },
                            onDismiss = { showEditPages = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = showAddTodoDialog,
                        enter = fadeIn(tween(180, easing = IosEaseOut)),
                        exit = fadeOut(tween(140, easing = IosEaseOut))
                    ) {
                        AddTodoDialogOverlay(onAdd = onAddTodo, onDismiss = { showAddTodoDialog = false })
                    }

                    AnimatedVisibility(
                        visible = showNotifRationale,
                        enter = fadeIn(tween(180, easing = IosEaseOut)),
                        exit = fadeOut(tween(140, easing = IosEaseOut))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x66200611)),
                            contentAlignment = Alignment.Center
                        ) {
                            NotificationRationaleOverlay(
                                onAllow = {
                                    scope.launch { preferencesStore.markNotificationPermissionAsked() }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val cb = pendingNotifCallback
                                        pendingNotifCallback = null
                                        cb?.invoke()
                                    }
                                },
                                onLater = {
                                    scope.launch { preferencesStore.markNotificationPermissionAsked() }
                                    val cb = pendingNotifCallback
                                    pendingNotifCallback = null
                                    cb?.invoke()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shared-element style icon zoom on app open (300ms ease-out) and return on app close (280ms ease-out).
 */
@Composable
private fun AppLaunchZoomOverlay(
    spec: AppTransitionSpec,
    appRepository: AppRepository,
    activePackPackage: String,
    customOverride: CustomIconSpec?,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    val progress = remember(spec) { Animatable(if (spec.isClosing) 1f else 0f) }
    val cacheKey = remember(spec.app.componentKey, activePackPackage, customOverride) {
        appRepository.cacheKeyFor(spec.app, activePackPackage, customOverride)
    }
    val bitmap = remember(cacheKey) { appRepository.getCachedIcon(cacheKey) }

    LaunchedEffect(spec) {
        progress.animateTo(
            targetValue = if (spec.isClosing) 0f else 1f,
            animationSpec = tween(durationMillis = if (spec.isClosing) 280 else 300, easing = IosEaseOut)
        )
        onFinished()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        val p = progress.value
        val curW = spec.bounds.width + (screenW - spec.bounds.width) * p
        val curH = spec.bounds.height + (screenH - spec.bounds.height) * p
        val curX = spec.bounds.left + (0f - spec.bounds.left) * p
        val curY = spec.bounds.top + (0f - spec.bounds.top) * p
        val cornerDp = with(density) {
            (iconCornerRadius(spec.bounds.width.toDp()).toPx() * (1f - p)).toDp()
        }
        val alpha = if (spec.isClosing) (p * 0.92f).coerceIn(0f, 1f) else (1f - p * 0.25f).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .offset { IntOffset(curX.roundToInt(), curY.roundToInt()) }
                .size(with(density) { curW.toDp() }, with(density) { curH.toDp() })
                .graphicsLayer { this.alpha = alpha }
                .clip(RoundedCornerShape(cornerDp))
                .background(KumkumColors.DeepRose),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
