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
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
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
import com.kumkum.home.data.DockResolver
import com.kumkum.home.data.LauncherHelper
import com.kumkum.home.model.AppEntry
import com.kumkum.home.ui.components.ShootingStarsSky
import com.kumkum.home.ui.drawer.AppDrawer
import com.kumkum.home.ui.home.HomeScreen
import com.kumkum.home.ui.setup.SetupScreen
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.KumkumHomeTheme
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

        setContent {
            KumkumHomeTheme {
                KumkumLauncherApp(
                    appRepository = appRepository,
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
    homePressCounter: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var isDefaultLauncher by remember { mutableStateOf(LauncherHelper.isDefaultLauncher(context)) }
    var showHomeAfterSetup by remember { mutableStateOf(isDefaultLauncher) }
    var awaitingSettingsResult by remember { mutableStateOf(false) }
    var showRetryHint by remember { mutableStateOf(false) }
    var settingsError by remember { mutableStateOf(false) }

    var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var dockApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var homeGridApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var isLoadingApps by remember { mutableStateOf(true) }
    var iconVersion by remember { mutableIntStateOf(0) }

    suspend fun refreshApps() {
        val apps = appRepository.loadApps()
        val dockCandidates = appRepository.loadDockCandidates()
        val resolvedDock = DockResolver.resolveDockApps(apps, dockCandidates)
        val resolvedGrid = DockResolver.resolveHomeGridApps(apps, resolvedDock)
        allApps = apps
        dockApps = resolvedDock
        homeGridApps = resolvedGrid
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

    // Update app list and invalidate cached icons when packages are installed/removed/updated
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

    val drawerProgress = remember { Animatable(0f) }
    var searchQuery by remember { mutableStateOf("") }

    // Pressing the Home button while Kumkum Home is active closes the drawer cleanly
    LaunchedEffect(homePressCounter) {
        if (homePressCounter > 0) {
            focusManager.clearFocus()
            searchQuery = ""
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
                    onPreviewHome = {
                        showHomeAfterSetup = true
                    },
                    onSetupCompleted = {
                        showHomeAfterSetup = true
                    }
                )
            } else {
                // System Back closes drawer if open; otherwise stays safely on Home screen
                BackHandler(enabled = drawerProgress.value > 0.02f) {
                    focusManager.clearFocus()
                    searchQuery = ""
                    scope.launch { drawerProgress.animateTo(0f, DrawerSpringSpec) }
                }
                BackHandler(enabled = drawerProgress.value <= 0.02f) {
                    // Home launcher consumes back safely instead of exiting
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

                    // Home layer: scales to 0.96 and dims gently behind the drawer
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(screenHeightPx) {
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
                            .graphicsLayer {
                                val p = drawerProgress.value
                                val homeScale = 1f - (0.04f * p)
                                scaleX = homeScale
                                scaleY = homeScale
                            }
                    ) {
                        HomeScreen(
                            gridApps = homeGridApps,
                            dockApps = dockApps,
                            appRepository = appRepository,
                            iconVersion = iconVersion,
                            onAppClick = launchApp
                        )
                    }

                    // Subtle dim overlay over home behind drawer
                    if (drawerProgress.value > 0.001f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = drawerProgress.value * 0.42f
                                }
                                .background(KumkumColors.DrawerScrim)
                        )
                    }

                    // App Drawer sliding up with spring animation (~300ms)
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
                                iconVersion = iconVersion,
                                onSearchQueryChange = { searchQuery = it },
                                onAppClick = { app ->
                                    launchApp(app)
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
                }
            }
        }
    }
}
