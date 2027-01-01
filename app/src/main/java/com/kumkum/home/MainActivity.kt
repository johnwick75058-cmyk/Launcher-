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
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kumkum.home.data.AppCategory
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
import com.kumkum.home.ui.drawer.AppDrawer
import com.kumkum.home.ui.home.HomeScreen
import com.kumkum.home.ui.library.AppLibraryCategorySheet
import com.kumkum.home.ui.overlays.CustomiseOverlay
import com.kumkum.home.ui.overlays.EditPagesOverlay
import com.kumkum.home.ui.overlays.IconActionMenuOverlay
import com.kumkum.home.ui.overlays.IconPickerOverlay
import com.kumkum.home.ui.overlays.NotificationRationaleOverlay
import com.kumkum.home.ui.overlays.SettingsTab
import com.kumkum.home.ui.setup.SetupScreen
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.KumkumHomeTheme
import com.kumkum.home.ui.widgets.AddTodoDialogOverlay
import com.kumkum.home.ui.widgets.WidgetPickerOverlay
import com.kumkum.home.vansh.VanshMessageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val APPWIDGET_HOST_ID = 1024

private val DrawerSpringSpec = spring<Float>(
    dampingRatio = 0.85f,
    stiffness = 420f
)

private data class PendingWidgetBind(
    val appWidgetId: Int,
    val providerInfo: AppWidgetProviderInfo,
    val colSpan: Int,
    val rowSpan: Int,
    val targetPageIndex: Int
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

    override fun onStart() {
        super.onStart()
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
            // Safe guard against buggy OEM AppWidgetService states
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
    val focusManager = LocalFocusManager.current

    val prefs by preferencesStore.preferencesFlow.collectAsState(initial = LauncherPreferences())

    // Shared minute-tick timestamp driving both RollingClockHeader and ImportantDayBanner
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
        ContextCompat.registerReceiver(
            context,
            timeReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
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

    // App Library & Spotlight state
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

    val suggestedApps = remember(librarySections, allApps) {
        librarySections.firstOrNull { it.category == AppCategory.SUGGESTIONS }?.apps
            ?: allApps.take(4)
    }

    // Pre-decode and cache all icons once off the UI thread so paging never decodes bitmaps
    LaunchedEffect(allApps, prefs.selectedIconPack, prefs.customIcons, iconVersion) {
        if (allApps.isNotEmpty()) {
            appRepository.preloadIcons(allApps, prefs.selectedIconPack, prefs.customIcons)
        }
    }

    // UI overlay states
    var isEditing by remember { mutableStateOf(false) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var pickerApp by remember { mutableStateOf<AppEntry?>(null) }
    var settingsTab by remember { mutableStateOf<SettingsTab?>(null) }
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

    // Active reminders for the home screen top banner
    val activeReminders = remember(prefs.importantDays, nowMillis) {
        ImportantDayLogic.getActiveReminders(prefs.importantDays, nowMillis)
    }

    // Active Vansh message (automatically hides after expiry even after sleeping)
    val activeVanshMessage = remember(prefs.vanshMessage, nowMillis) {
        prefs.vanshMessage?.takeIf { VanshMessageProcessor.isActive(it, nowMillis) }
    }

    // Live today music minutes updated on ACTION_TIME_TICK and playback events
    val todayMusicMinutes = remember(prefs.musicData, nowMillis) {
        MusicMinutesLogic.msToMinutes(
            MusicMinutesLogic.liveStatsForToday(prefs.musicData, nowMillis).totalMs
        )
    }

    // Study Timer derived state (AlarmManager handles screen-off/reboot persistence)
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

    // Complete active study session on exact expiry while home screen is open
    LaunchedEffect(prefs.studyData.activeEndsAtMillis) {
        val endsAt = prefs.studyData.activeEndsAtMillis ?: return@LaunchedEffect
        val remaining = endsAt - System.currentTimeMillis()
        if (remaining > 0L) {
            delay(remaining)
        }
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

    // Quietly clear expired Vansh message from DataStore
    LaunchedEffect(prefs.vanshMessage, nowMillis) {
        val msg = prefs.vanshMessage
        if (msg != null && !VanshMessageProcessor.isActive(msg, nowMillis)) {
            preferencesStore.saveVanshMessage(null)
        }
    }

    // Quietly fall back to default icons if selected icon pack is uninstalled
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
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingWidgetBind
        pendingWidgetBind = null
        if (pending != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                placeBoundWidget(pending)
            } else {
                deleteWidgetIdSafely(pending.appWidgetId)
                Toast.makeText(
                    context,
                    context.getString(R.string.widget_config_cancelled),
                    Toast.LENGTH_SHORT
                ).show()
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
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingWidgetBind
        pendingWidgetBind = null
        if (pending != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                proceedToConfigureOrPlace(pending)
            } else {
                deleteWidgetIdSafely(pending.appWidgetId)
                Toast.makeText(
                    context,
                    context.getString(R.string.widget_bind_denied),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Notification permission launcher (Android 13+, asked politely only once)
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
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
        // Keep one-shot AlarmManager reminders and Study Timer state in sync on startup
        ReminderScheduler.syncAllAlarms(context, savedPrefs.importantDays)
        val startupNow = System.currentTimeMillis()
        val (reconciledStudy, studyExpiredOnStart) = StudyTimerLogic.completeIfExpired(
            savedPrefs.studyData,
            startupNow
        )
        if (studyExpiredOnStart) {
            preferencesStore.updateStudyData { StudyTimerLogic.completeIfExpired(it, startupNow).first }
        } else if (reconciledStudy.activeEndsAtMillis != null) {
            StudyAlarmScheduler.scheduleCompletion(context, reconciledStudy.activeEndsAtMillis)
        }
    }

    LaunchedEffect(Unit) {
        refreshApps()
    }

    // Re-check default home status, music access, and study timer on resume
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMusicAccess = MusicNotificationListener.isNotificationAccessGranted(context)
                scope.launch {
                    val resumeNow = System.currentTimeMillis()
                    preferencesStore.updateStudyData { StudyTimerLogic.completeIfExpired(it, resumeNow).first }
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

    // Listen to package add/remove/update for app grid & icon packs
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
        ContextCompat.registerReceiver(
            context,
            packageReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose {
            try {
                context.unregisterReceiver(packageReceiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    // Zero-permission Android Photo Picker for single-icon gallery choice
    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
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
                    Toast.makeText(
                        context,
                        context.getString(R.string.picker_icon_updated),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.picker_gallery_error),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val drawerProgress = remember { Animatable(0f) }
    var searchQuery by remember { mutableStateOf("") }

    // Home button closes overlays, edit mode, and drawer smoothly
    LaunchedEffect(homePressCounter) {
        if (homePressCounter > 0) {
            focusManager.clearFocus()
            searchQuery = ""
            librarySearchQuery = ""
            openLibraryCategory = null
            menuApp = null
            pickerApp = null
            settingsTab = null
            showEditPages = false
            showWidgetPicker = false
            showAddTodoDialog = false
            showMusicDetail = false
            isEditing = false
            if (drawerProgress.value > 0f) {
                drawerProgress.animateTo(0f, DrawerSpringSpec)
            }
        }
    }

    val showStudyBlockedToast: () -> Unit = {
        Toast.makeText(
            context,
            context.getString(R.string.study_toast_blocked, studyRemainingMinutes.coerceAtLeast(1)),
            Toast.LENGTH_SHORT
        ).show()
    }

    val launchApp: (AppEntry) -> Unit = { app ->
        if (isStudying) {
            showStudyBlockedToast()
        } else {
            val launched = LauncherHelper.launchApp(context, app)
            if (launched) {
                scope.launch { preferencesStore.incrementAppLaunchCount(app.componentKey) }
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.app_launch_error),
                    Toast.LENGTH_SHORT
                ).show()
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
            Toast.makeText(
                context,
                context.getString(R.string.picker_icon_reset),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val onToggleTodo: (String) -> Unit = { taskId ->
        scope.launch {
            val updated = TodoLogic.toggleTask(prefs.todoTasks, taskId, System.currentTimeMillis())
            preferencesStore.saveTodos(updated)
        }
    }

    val onDeleteTodo: (String) -> Unit = { taskId ->
        scope.launch {
            val updated = TodoLogic.deleteTask(prefs.todoTasks, taskId)
            preferencesStore.saveTodos(updated)
        }
    }

    val onAddTodo: (String) -> Unit = { text ->
        showAddTodoDialog = false
        scope.launch {
            val updated = TodoLogic.addTask(prefs.todoTasks, text, System.currentTimeMillis())
            preferencesStore.saveTodos(updated)
        }
    }

    val onSaveImportantDay: (ImportantDay) -> Unit = { day ->
        scope.launch {
            val exists = prefs.importantDays.any { it.id == day.id }
            val updated = if (exists) {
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
            val updated = prefs.importantDays.filterNot { it.id == day.id }
            preferencesStore.saveImportantDays(updated)
            ReminderScheduler.cancelForDay(context, day.id)
        }
    }

    val showNotifRationale = pendingNotifCallback != null && !prefs.askedNotificationPermission
    val hasAnyOverlay = menuApp != null || pickerApp != null || settingsTab != null ||
        showEditPages || showWidgetPicker || showAddTodoDialog || showMusicDetail ||
        showNotifRationale || openLibraryCategory != null

    // DESIGN.md: sheets scale the behind-screen softly to 0.92 with subtle dim (spring ~300ms)
    val sheetBehindScale by animateFloatAsState(
        targetValue = if (hasAnyOverlay) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f),
        label = "sheetBehindScale"
    )
    val sheetBehindDim by animateFloatAsState(
        targetValue = if (hasAnyOverlay) 0.24f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "sheetBehindDim"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Single-Canvas sky + stars + shooting stars (paused on screen off, background, or page swipe)
        ShootingStarsSky(
            modifier = Modifier.fillMaxSize(),
            studyMode = isStudying,
            isPaging = isPaging
        )

        AnimatedContent(
            targetState = showHomeAfterSetup,
            transitionSpec = {
                fadeIn(tween(340)) togetherWith fadeOut(tween(260))
            },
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
                        menuApp != null -> menuApp = null
                        openLibraryCategory != null -> openLibraryCategory = null
                        showWidgetPicker -> showWidgetPicker = false
                        settingsTab != null -> settingsTab = null
                        showEditPages -> showEditPages = false
                    }
                }
                BackHandler(enabled = !hasAnyOverlay && isEditing) {
                    isEditing = false
                }
                BackHandler(enabled = !hasAnyOverlay && !isEditing && drawerProgress.value > 0.02f) {
                    focusManager.clearFocus()
                    searchQuery = ""
                    scope.launch { drawerProgress.animateTo(0f, DrawerSpringSpec) }
                }
                BackHandler(enabled = !hasAnyOverlay && !isEditing && drawerProgress.value <= 0.02f) {
                    // Stay safely on Home screen
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val density = LocalDensity.current
                    val screenHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
                    val dragThresholdPx = screenHeightPx * 0.65f

                    val closeDrawer: () -> Unit = {
                        focusManager.clearFocus()
                        searchQuery = ""
                        scope.launch { drawerProgress.animateTo(0f, DrawerSpringSpec) }
                    }

                    val settleDrawer: (Float) -> Unit = { velocityY ->
                        val shouldOpen = when {
                            velocityY < -550f -> true
                            velocityY > 550f -> false
                            else -> drawerProgress.value >= 0.22f
                        }
                        if (!shouldOpen) {
                            focusManager.clearFocus()
                            searchQuery = ""
                        }
                        scope.launch {
                            drawerProgress.animateTo(
                                targetValue = if (shouldOpen) 1f else 0f,
                                animationSpec = DrawerSpringSpec
                            )
                        }
                    }

                    // Home + Drawer layer: scales softly to 0.92 behind modal sheets (DESIGN.md)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = sheetBehindScale
                                scaleY = sheetBehindScale
                            }
                    ) {
                        // Home layer: scales to 0.96 and dims gently behind drawer
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (!isEditing && !hasAnyOverlay) {
                                        Modifier.pointerInput(screenHeightPx) {
                                            var lastVelocity = 0f
                                            detectVerticalDragGestures(
                                                onDragEnd = { settleDrawer(lastVelocity) },
                                                onDragCancel = { settleDrawer(0f) },
                                                onVerticalDrag = { _, dragAmount ->
                                                    lastVelocity = dragAmount * 60f
                                                    val next = (drawerProgress.value - dragAmount / dragThresholdPx)
                                                        .coerceIn(0f, 1f)
                                                    scope.launch { drawerProgress.snapTo(next) }
                                                }
                                            )
                                        }
                                    } else {
                                        Modifier
                                    }
                                )
                                .graphicsLayer {
                                    val p = drawerProgress.value
                                    val homeScale = 1f - (0.04f * p)
                                    scaleX = homeScale
                                    scaleY = homeScale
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
                                onEnterEditMode = {
                                    if (!hasAnyOverlay && !isStudying && drawerProgress.value <= 0.02f) {
                                        isEditing = true
                                    }
                                },
                                onExitEditMode = { isEditing = false },
                                onOpenAddWidget = { showWidgetPicker = true },
                                onOpenCustomise = { settingsTab = SettingsTab.ICON_PACKS },
                                onOpenImportantDays = { settingsTab = SettingsTab.IMPORTANT_DAYS },
                                onOpenWallpaperPicker = {
                                    val opened = LauncherHelper.openWallpaperPicker(
                                        context,
                                        context.getString(R.string.wallpaper_picker_title)
                                    )
                                    if (!opened) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.wallpaper_picker_error),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onOpenEditPages = { showEditPages = true },
                                onMusicPillClick = {
                                    if (hasMusicAccess) {
                                        showMusicDetail = true
                                    } else {
                                        settingsTab = SettingsTab.MUSIC_MINUTES
                                    }
                                },
                                onStartStudy = {
                                    val startNow = System.currentTimeMillis()
                                    isEditing = false
                                    val endAt = startNow + StudyTimerLogic.SESSION_DURATION_MS
                                    scope.launch {
                                        preferencesStore.updateStudyData { current ->
                                            StudyTimerLogic.startSession(current, startNow)
                                        }
                                    }
                                    nowMillis = startNow
                                    StudyAlarmScheduler.scheduleCompletion(context, endAt)
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.study_started_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onEndStudyEarly = {
                                    val stopNow = System.currentTimeMillis()
                                    StudyAlarmScheduler.cancel(context)
                                    scope.launch {
                                        preferencesStore.updateStudyData { current ->
                                            StudyTimerLogic.endEarly(current, stopNow)
                                        }
                                    }
                                    nowMillis = stopNow
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.study_ended_early_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onDismissStudyCelebration = {
                                    scope.launch {
                                        preferencesStore.updateStudyData { current ->
                                            StudyTimerLogic.acknowledgeCelebration(current)
                                        }
                                    }
                                },
                                onStudyBlockedTap = showStudyBlockedToast,
                                onVanshMessageTap = {
                                    if (!VanshMessageProcessor.openHamaraKhat(context)) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.vansh_hamara_khat_missing),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onVanshMessageDismiss = { messageId ->
                                    if (prefs.vanshMessage?.id == messageId) {
                                        scope.launch { preferencesStore.saveVanshMessage(null) }
                                    }
                                },
                                onAppClick = launchApp,
                                onAppLongClick = { app ->
                                    if (!isEditing && !isStudying) menuApp = app
                                },
                                onRemoveFromHome = { key ->
                                    persistLayout(HomeLayoutManager.removeFromHome(layoutState, key))
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.toast_removed_from_home),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onMoveIconToGridSlot = { draggedKey, targetPage, targetSlot, pageSize ->
                                    persistLayout(
                                        HomeLayoutManager.moveIconToGridSlot(
                                            state = layoutState,
                                            draggedKey = draggedKey,
                                            targetPageIndex = targetPage,
                                            targetSlotIndex = targetSlot,
                                            pageSize = pageSize
                                        )
                                    )
                                },
                                onDropIconOntoDockSlot = { draggedKey, targetSlot ->
                                    persistLayout(
                                        HomeLayoutManager.dropIconOntoDockSlot(
                                            state = layoutState,
                                            draggedKey = draggedKey,
                                            targetDockSlot = targetSlot
                                        )
                                    )
                                },
                                onToggleTodo = onToggleTodo,
                                onDeleteTodo = onDeleteTodo,
                                onOpenAddTodo = { showAddTodoDialog = true },
                                onRemoveWidget = { widget ->
                                    if (widget.kind == WidgetKind.APP_WIDGET) {
                                        deleteWidgetIdSafely(widget.appWidgetId)
                                    }
                                    persistLayout(HomeLayoutManager.removeWidget(layoutState, widget.id))
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.widget_removed),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onResizeWidget = { widgetId, newCol, newRow ->
                                    persistLayout(
                                        HomeLayoutManager.resizeWidget(layoutState, widgetId, newCol, newRow)
                                    )
                                },
                                onPageSizeChanged = { newSize -> gridPageSize = newSize },
                                onCurrentPageChanged = { pageIdx -> currentHomePageIndex = pageIdx },
                                onPagingStateChanged = { scrolling -> isPaging = scrolling },
                                onTileSizeChanged = { size -> uniformTileSize = size }
                            )
                        }

                        // Dim scrim behind Spotlight search
                        if (drawerProgress.value > 0.001f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = drawerProgress.value * 0.44f }
                                    .background(KumkumColors.DrawerScrim)
                            )
                        }

                        // iOS Spotlight-style Search overlay (no vertical all-apps scroll)
                        if (drawerProgress.value > 0.001f) {
                            val drawerDragVelocity = remember { floatArrayOf(0f) }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationY = (1f - drawerProgress.value) * screenHeightPx
                                    }
                            ) {
                                AppDrawer(
                                    allApps = allApps,
                                    suggestedApps = suggestedApps,
                                    searchQuery = searchQuery,
                                    appRepository = appRepository,
                                    activePackPackage = prefs.selectedIconPack,
                                    customIcons = prefs.customIcons,
                                    iconVersion = iconVersion,
                                    tileSize = uniformTileSize,
                                    dimForStudy = isStudying,
                                    onSearchQueryChange = { searchQuery = it },
                                    onAppClick = launchApp,
                                    onAppLongClick = { app ->
                                        if (!isStudying) menuApp = app
                                    },
                                    onDragDelta = { dragY ->
                                        drawerDragVelocity[0] = dragY * 60f
                                        val next = (drawerProgress.value - dragY / dragThresholdPx)
                                            .coerceIn(0f, 1f)
                                        scope.launch { drawerProgress.snapTo(next) }
                                    },
                                    onDragEnd = { velocityY ->
                                        val effectiveVelocity =
                                            if (velocityY != 0f) velocityY else drawerDragVelocity[0]
                                        drawerDragVelocity[0] = 0f
                                        settleDrawer(effectiveVelocity)
                                    },
                                    onDismiss = closeDrawer
                                )
                            }
                        }

                        if (sheetBehindDim > 0.001f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = sheetBehindDim }
                                    .background(KumkumColors.DrawerScrim)
                            )
                        }
                    }

                    // App Library full category sheet (behind-screen scale 0.92 + dim spring 300ms)
                    AnimatedVisibility(
                        visible = openLibraryCategory != null,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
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
                            onAppClick = launchApp,
                            onAppLongClick = { app ->
                                if (!isStudying) menuApp = app
                            },
                            onDismiss = { openLibraryCategory = null }
                        )
                    }

                    // Widget Picker overlay
                    AnimatedVisibility(
                        visible = showWidgetPicker,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        WidgetPickerOverlay(
                            appWidgetManager = appWidgetManager,
                            onPickBuiltInTodo = { kind ->
                                showWidgetPicker = false
                                val colSpan = if (kind == WidgetKind.TODO_WIDE) 4 else 2
                                val placed = PlacedWidget(
                                    id = UUID.randomUUID().toString(),
                                    kind = kind,
                                    pageIndex = currentHomePageIndex,
                                    colSpan = colSpan,
                                    rowSpan = 2
                                )
                                persistLayout(HomeLayoutManager.addWidget(layoutState, placed))
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.widget_added),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onPickAndroidWidget = { providerInfo, colSpan, rowSpan ->
                                showWidgetPicker = false
                                val widgetId = try {
                                    appWidgetHost.allocateAppWidgetId()
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.widget_bind_denied),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@WidgetPickerOverlay
                                }
                                val pending = PendingWidgetBind(
                                    appWidgetId = widgetId,
                                    providerInfo = providerInfo,
                                    colSpan = colSpan,
                                    rowSpan = rowSpan,
                                    targetPageIndex = currentHomePageIndex
                                )
                                val allowed = try {
                                    appWidgetManager.bindAppWidgetIdIfAllowed(
                                        widgetId,
                                        providerInfo.provider
                                    )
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
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.widget_bind_denied),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            onDismiss = { showWidgetPicker = false }
                        )
                    }

                    // Icon context menu
                    AnimatedVisibility(
                        visible = menuApp != null,
                        enter = fadeIn(tween(170)),
                        exit = fadeOut(tween(140))
                    ) {
                        val target = menuApp ?: return@AnimatedVisibility
                        val isOnHome = HomeLayoutManager.isOnHome(layoutState, target.componentKey)
                        IconActionMenuOverlay(
                            app = target,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            customOverride = prefs.customIcons[target.componentKey],
                            iconVersion = iconVersion,
                            isOnHome = isOnHome,
                            onChangeIcon = {
                                menuApp = null
                                pickerApp = target
                            },
                            onResetIcon = {
                                menuApp = null
                                resetCustomIcon(target)
                            },
                            onAppInfo = {
                                menuApp = null
                                if (!LauncherHelper.openAppInfo(context, target.packageName)) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.action_error),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onUninstall = {
                                menuApp = null
                                if (!LauncherHelper.openUninstallPrompt(context, target.packageName)) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.action_error),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onToggleHome = {
                                menuApp = null
                                if (isOnHome) {
                                    persistLayout(
                                        HomeLayoutManager.removeFromHome(layoutState, target.componentKey)
                                    )
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.toast_removed_from_home),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    persistLayout(
                                        HomeLayoutManager.addToHome(
                                            state = layoutState,
                                            componentKey = target.componentKey,
                                            pageSize = gridPageSize
                                        )
                                    )
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.toast_added_to_home),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onDismiss = { menuApp = null }
                        )
                    }

                    // Single icon picker
                    AnimatedVisibility(
                        visible = pickerApp != null,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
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
                                    preferencesStore.setCustomIcon(
                                        target.componentKey,
                                        CustomIconSpec.PackIcon(packPkg, drawableName)
                                    )
                                    iconVersion++
                                    pickerApp = null
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.picker_icon_updated),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onChooseFromGallery = {
                                pendingGalleryApp = target
                                galleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onResetIcon = {
                                pickerApp = null
                                resetCustomIcon(target)
                            },
                            onDismiss = { pickerApp = null }
                        )
                    }

                    // Settings / Customise hub (Icon Packs | To Do | Music Minutes | Study | Important Days | From Vansh)
                    AnimatedVisibility(
                        visible = settingsTab != null,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        val initial = settingsTab ?: return@AnimatedVisibility
                        CustomiseOverlay(
                            initialTab = initial,
                            iconPackManager = appRepository.iconPackManager,
                            selectedPackPackage = prefs.selectedIconPack,
                            todos = prefs.todoTasks,
                            importantDays = prefs.importantDays,
                            musicData = prefs.musicData,
                            studyData = prefs.studyData,
                            hasNotificationAccess = hasMusicAccess,
                            vanshSenderAccount = prefs.vanshSenderAccount,
                            nowMillis = nowMillis,
                            onSelectPack = { packPkg ->
                                scope.launch {
                                    preferencesStore.setSelectedIconPack(packPkg)
                                    iconVersion++
                                    Toast.makeText(
                                        context,
                                        context.getString(
                                            if (packPkg.isBlank()) {
                                                R.string.customise_default_applied
                                            } else {
                                                R.string.customise_pack_applied
                                            }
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
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.music_settings_error),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onSaveImportantDay = onSaveImportantDay,
                            onDeleteImportantDay = onDeleteImportantDay,
                            onRequestNotificationPermission = ::requestNotificationOnceIfNeeded,
                            onSaveVanshSenderAccount = { uid ->
                                scope.launch {
                                    preferencesStore.saveVanshSenderAccount(uid)
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.vansh_sender_saved),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onSendTestVanshMessage = {
                                val testMsg = VanshMessageProcessor.createTestMessage(
                                    text = context.getString(R.string.vansh_test_message),
                                    nowMillis = System.currentTimeMillis(),
                                    minutes = VanshMessageProcessor.DEFAULT_MINUTES
                                )
                                scope.launch {
                                    preferencesStore.saveVanshMessage(testMsg)
                                }
                                settingsTab = null
                                isEditing = false
                            },
                            onDismiss = { settingsTab = null }
                        )
                    }

                    // Music Minutes detail overlay
                    AnimatedVisibility(
                        visible = showMusicDetail,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        MusicMinutesDetailOverlay(
                            musicData = prefs.musicData,
                            nowMillis = nowMillis,
                            onManageAccess = {
                                showMusicDetail = false
                                settingsTab = SettingsTab.MUSIC_MINUTES
                            },
                            onDismiss = { showMusicDetail = false }
                        )
                    }

                    // Edit Pages overlay
                    AnimatedVisibility(
                        visible = showEditPages,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        EditPagesOverlay(
                            layout = layoutState,
                            onTogglePage = { pageIndex ->
                                val next = HomeLayoutManager.togglePageVisibility(layoutState, pageIndex)
                                if (next != null) {
                                    persistLayout(next)
                                } else {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.pages_last_visible),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onDismiss = { showEditPages = false }
                        )
                    }

                    // Add To Do dialog (above both home widgets and Settings > To Do)
                    AnimatedVisibility(
                        visible = showAddTodoDialog,
                        enter = fadeIn(tween(150)),
                        exit = fadeOut(tween(120))
                    ) {
                        AddTodoDialogOverlay(
                            onAdd = onAddTodo,
                            onDismiss = { showAddTodoDialog = false }
                        )
                    }

                    // Polite one-time notification rationale card (Android 13+)
                    AnimatedVisibility(
                        visible = showNotifRationale,
                        enter = fadeIn(tween(160)),
                        exit = fadeOut(tween(120))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x662B0B1B)),
                            contentAlignment = Alignment.Center
                        ) {
                            NotificationRationaleOverlay(
                                onAllow = {
                                    scope.launch {
                                        preferencesStore.markNotificationPermissionAsked()
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val cb = pendingNotifCallback
                                        pendingNotifCallback = null
                                        cb?.invoke()
                                    }
                                },
                                onLater = {
                                    scope.launch {
                                        preferencesStore.markNotificationPermissionAsked()
                                    }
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
