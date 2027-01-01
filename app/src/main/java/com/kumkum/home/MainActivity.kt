package com.kumkum.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color as AndroidColor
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.HomeLayoutManager
import com.kumkum.home.data.LauncherHelper
import com.kumkum.home.data.LauncherPreferences
import com.kumkum.home.data.PreferencesStore
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.model.LauncherLayoutState
import com.kumkum.home.ui.components.ShootingStarsSky
import com.kumkum.home.ui.drawer.AppDrawer
import com.kumkum.home.ui.home.HomeScreen
import com.kumkum.home.ui.overlays.CustomiseOverlay
import com.kumkum.home.ui.overlays.EditPagesOverlay
import com.kumkum.home.ui.overlays.IconActionMenuOverlay
import com.kumkum.home.ui.overlays.IconPickerOverlay
import com.kumkum.home.ui.setup.SetupScreen
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.KumkumHomeTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val DrawerSpringSpec = spring<Float>(
    dampingRatio = 0.85f,
    stiffness = 420f
)

class MainActivity : ComponentActivity() {
    private var homePressSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val appRepository = AppRepository(applicationContext)
        val preferencesStore = PreferencesStore(applicationContext)

        setContent {
            KumkumHomeTheme {
                KumkumLauncherApp(
                    appRepository = appRepository,
                    preferencesStore = preferencesStore,
                    homePressCounter = homePressSignal.intValue
                )
            }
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
    homePressCounter: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val prefs by preferencesStore.preferencesFlow.collectAsState(initial = LauncherPreferences())

    var isDefaultLauncher by remember { mutableStateOf(LauncherHelper.isDefaultLauncher(context)) }
    var showHomeAfterSetup by remember { mutableStateOf(isDefaultLauncher) }
    var awaitingSettingsResult by remember { mutableStateOf(false) }
    var showRetryHint by remember { mutableStateOf(false) }
    var settingsError by remember { mutableStateOf(false) }

    var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var layoutState by remember { mutableStateOf(LauncherLayoutState()) }
    var gridPageSize by remember { mutableIntStateOf(12) }
    var isLoadingApps by remember { mutableStateOf(true) }
    var iconVersion by remember { mutableIntStateOf(0) }

    // Active Version 2 UI states
    var isEditing by remember { mutableStateOf(false) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var pickerApp by remember { mutableStateOf<AppEntry?>(null) }
    var showCustomise by remember { mutableStateOf(false) }
    var showEditPages by remember { mutableStateOf(false) }
    var pendingGalleryApp by remember { mutableStateOf<AppEntry?>(null) }

    // Quietly fall back to default icons if the selected icon pack was uninstalled
    LaunchedEffect(prefs.selectedIconPack, iconVersion) {
        val pack = prefs.selectedIconPack
        if (pack.isNotBlank() && !appRepository.iconPackManager.isPackInstalled(pack)) {
            preferencesStore.setSelectedIconPack("")
            preferencesStore.clearCustomIconsForPack(pack)
            iconVersion++
        }
    }

    val appsByKey = remember(allApps) {
        allApps.associateBy { it.componentKey }
    }

    fun persistLayout(next: LauncherLayoutState) {
        layoutState = next
        scope.launch { preferencesStore.saveLayout(next) }
    }

    suspend fun refreshApps() {
        val loadedApps = appRepository.loadApps()
        val loadedDockCandidates = appRepository.loadDockCandidates()
        val savedPrefs = preferencesStore.preferencesFlow.first()

        // Silently clean up an uninstalled pack on startup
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
        isLoadingApps = false
    }

    LaunchedEffect(Unit) {
        refreshApps()
    }

    // Re-check default home status whenever Kumkum Home returns to foreground
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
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

    // Update app list and invalidate cached icons when packages or icon packs change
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

    // Modern zero-permission Android Photo Picker (falls back transparently on API 26-32)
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

    // Home button press closes overlays, edit mode, and drawer smoothly
    LaunchedEffect(homePressCounter) {
        if (homePressCounter > 0) {
            focusManager.clearFocus()
            searchQuery = ""
            menuApp = null
            pickerApp = null
            showCustomise = false
            showEditPages = false
            isEditing = false
            if (drawerProgress.value > 0f) {
                drawerProgress.animateTo(0f, DrawerSpringSpec)
            }
        }
    }

    val launchApp: (AppEntry) -> Unit = { app ->
        val launched = LauncherHelper.launchApp(context, app)
        if (!launched) {
            Toast.makeText(
                context,
                context.getString(R.string.app_launch_error),
                Toast.LENGTH_SHORT
            ).show()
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

    val hasAnyOverlay = menuApp != null || pickerApp != null || showCustomise || showEditPages

    Box(modifier = Modifier.fillMaxSize()) {
        // Shared battery-friendly pink sky + static stars + lifecycle-aware shooting stars
        ShootingStarsSky(modifier = Modifier.fillMaxSize())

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
                // Prioritised Back handling: overlays -> edit mode -> drawer -> stay safely on home
                BackHandler(enabled = hasAnyOverlay) {
                    when {
                        pickerApp != null -> pickerApp = null
                        menuApp != null -> menuApp = null
                        showCustomise -> showCustomise = false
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
                            layout = layoutState,
                            appsByKey = appsByKey,
                            appRepository = appRepository,
                            activePackPackage = prefs.selectedIconPack,
                            customIcons = prefs.customIcons,
                            iconVersion = iconVersion,
                            isEditing = isEditing,
                            onEnterEditMode = {
                                if (!hasAnyOverlay && drawerProgress.value <= 0.02f) {
                                    isEditing = true
                                }
                            },
                            onExitEditMode = { isEditing = false },
                            onOpenCustomise = { showCustomise = true },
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
                            onAppClick = launchApp,
                            onAppLongClick = { app ->
                                if (!isEditing) menuApp = app
                            },
                            onRemoveFromHome = { key ->
                                val next = HomeLayoutManager.removeFromHome(layoutState, key)
                                persistLayout(next)
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.toast_removed_from_home),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onMoveIconToGridSlot = { draggedKey, targetPage, targetSlot, pageSize ->
                                val next = HomeLayoutManager.moveIconToGridSlot(
                                    state = layoutState,
                                    draggedKey = draggedKey,
                                    targetPageIndex = targetPage,
                                    targetSlotIndex = targetSlot,
                                    pageSize = pageSize
                                )
                                persistLayout(next)
                            },
                            onDropIconOntoDockSlot = { draggedKey, targetSlot ->
                                val next = HomeLayoutManager.dropIconOntoDockSlot(
                                    state = layoutState,
                                    draggedKey = draggedKey,
                                    targetDockSlot = targetSlot
                                )
                                persistLayout(next)
                            },
                            onPageSizeChanged = { newSize ->
                                gridPageSize = newSize
                            }
                        )
                    }

                    // Dim scrim behind drawer
                    if (drawerProgress.value > 0.001f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = drawerProgress.value * 0.42f }
                                .background(KumkumColors.DrawerScrim)
                        )
                    }

                    // App Drawer sliding up with spring (~300ms)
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
                                isLoadingApps = isLoadingApps,
                                searchQuery = searchQuery,
                                appRepository = appRepository,
                                activePackPackage = prefs.selectedIconPack,
                                customIcons = prefs.customIcons,
                                iconVersion = iconVersion,
                                onSearchQueryChange = { searchQuery = it },
                                onAppClick = launchApp,
                                onAppLongClick = { app -> menuApp = app },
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

                    // Pink glass icon context menu (shooting stars remain visible behind)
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

                    // Single icon picker overlay (pack icons + gallery + reset)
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

                    // Customise overlay (icon pack settings)
                    AnimatedVisibility(
                        visible = showCustomise,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        CustomiseOverlay(
                            iconPackManager = appRepository.iconPackManager,
                            selectedPackPackage = prefs.selectedIconPack,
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
                            onDismiss = { showCustomise = false }
                        )
                    }

                    // Edit Pages overlay (page thumbnails with show/hide toggles)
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
                }
            }
        }
    }
}
