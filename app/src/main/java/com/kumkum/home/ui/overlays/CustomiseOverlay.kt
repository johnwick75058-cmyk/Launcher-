package com.kumkum.home.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.BuildConfig
import com.kumkum.home.R
import com.kumkum.home.data.IconPackManager
import com.kumkum.home.model.IconPackInfo
import com.kumkum.home.model.ImportantDay
import com.kumkum.home.model.LiveWallpaperType
import com.kumkum.home.model.MusicTrackerData
import com.kumkum.home.model.StudyData
import com.kumkum.home.model.TodoItem
import com.kumkum.home.music.MusicMinutesLogic
import com.kumkum.home.ui.components.CheckVectorIcon
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.MusicNoteVectorIcon
import com.kumkum.home.ui.components.PaletteVectorIcon
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.StudySettingsTab
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing
import com.kumkum.home.ui.theme.concentricRadius
import com.kumkum.home.ui.widgets.HeartGlyph
import com.kumkum.home.ui.widgets.TodoTaskRow

enum class SettingsTab {
    WALLPAPERS,
    ICON_PACKS,
    TODO,
    MUSIC_MINUTES,
    STUDY,
    IMPORTANT_DAYS,
    VANSH_MESSAGE
}

/**
 * Unified iOS 18 Settings hub covering Wallpaper, Icon Packs, To Do,
 * Music Minutes, Study, Important Days, and Big Message from Vansh.
 */
@Composable
fun CustomiseOverlay(
    initialTab: SettingsTab,
    iconPackManager: IconPackManager,
    selectedPackPackage: String,
    selectedWallpaper: LiveWallpaperType,
    customWallpaperBitmap: ImageBitmap?,
    todos: List<TodoItem>,
    importantDays: List<ImportantDay>,
    musicData: MusicTrackerData,
    studyData: StudyData,
    hasNotificationAccess: Boolean,
    vanshSenderAccount: String,
    nowMillis: Long,
    onSelectWallpaper: (LiveWallpaperType) -> Unit,
    onPickGalleryWallpaper: () -> Unit,
    onOpenSystemWallpapers: () -> Unit,
    onSelectPack: (String) -> Unit,
    onOpenAddTodo: () -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onSaveImportantDay: (ImportantDay) -> Unit,
    onDeleteImportantDay: (ImportantDay) -> Unit,
    onRequestNotificationPermission: (onProceed: () -> Unit) -> Unit,
    onSaveVanshSenderAccount: (String) -> Unit,
    onSendTestVanshMessage: () -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var packs by remember { mutableStateOf<List<IconPackInfo>>(emptyList()) }
    var isLoadingPacks by remember { mutableStateOf(true) }
    val packCounts = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(activeTab) {
        if (activeTab == SettingsTab.ICON_PACKS && isLoadingPacks) {
            val discovered = iconPackManager.discoverIconPacks()
            packs = discovered
            isLoadingPacks = false
            discovered.forEach { pack ->
                packCounts[pack.packageName] = iconPackManager.getPackIconCount(pack.packageName)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x522B0B1B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = ConcentricMetrics.SheetBorderWidth,
            blurRadius = 26.dp,
            topTint = Color(0xCC6B2344),
            bottomTint = Color(0xD945132B),
            fallbackTopTint = Color(0xDE63203F),
            fallbackBottomTint = Color(0xE6401228),
            borderTopColor = Color(0x99FFE0EC),
            borderBottomColor = Color(0x38FFFFFF),
            backdropGlowColor = Color(0x36FFD4E7),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 21.sp,
                            color = KumkumColors.TextPrimary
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
                            .border(1.dp, Color.White.copy(alpha = 0.28f), closeShape)
                            .clickable(onClick = onDismiss)
                            .semantics { contentDescription = closeCd },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseVectorIcon(Color.White, Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.Md))

                // Horizontally scrollable concentric tab pills so every full label stays readable
                val tabTrackShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                val tabPillShape = RoundedCornerShape(
                    concentricRadius(ConcentricMetrics.SheetInnerRadius, 4.dp, 1.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tabTrackShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.20f), tabTrackShape)
                        .horizontalScroll(rememberScrollState())
                        .padding(Spacing.Xs),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Xs)
                ) {
                    SettingsSegmentPill(stringResource(R.string.settings_tab_wallpapers), activeTab == SettingsTab.WALLPAPERS, tabPillShape) {
                        activeTab = SettingsTab.WALLPAPERS
                    }
                    SettingsSegmentPill(stringResource(R.string.settings_tab_icons), activeTab == SettingsTab.ICON_PACKS, tabPillShape) {
                        activeTab = SettingsTab.ICON_PACKS
                    }
                    SettingsSegmentPill(stringResource(R.string.settings_tab_todo), activeTab == SettingsTab.TODO, tabPillShape) {
                        activeTab = SettingsTab.TODO
                    }
                    SettingsSegmentPill(stringResource(R.string.settings_tab_music), activeTab == SettingsTab.MUSIC_MINUTES, tabPillShape) {
                        activeTab = SettingsTab.MUSIC_MINUTES
                    }
                    SettingsSegmentPill(stringResource(R.string.settings_tab_study), activeTab == SettingsTab.STUDY, tabPillShape) {
                        activeTab = SettingsTab.STUDY
                    }
                    SettingsSegmentPill(stringResource(R.string.settings_tab_days), activeTab == SettingsTab.IMPORTANT_DAYS, tabPillShape) {
                        activeTab = SettingsTab.IMPORTANT_DAYS
                    }
                    SettingsSegmentPill(stringResource(R.string.settings_tab_vansh), activeTab == SettingsTab.VANSH_MESSAGE, tabPillShape) {
                        activeTab = SettingsTab.VANSH_MESSAGE
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (activeTab) {
                    SettingsTab.WALLPAPERS -> {
                        WallpaperPickerContent(
                            selectedWallpaper = selectedWallpaper,
                            customWallpaperBitmap = customWallpaperBitmap,
                            onSelectWallpaper = onSelectWallpaper,
                            onPickGalleryPhoto = onPickGalleryWallpaper,
                            onOpenSystemWallpapers = onOpenSystemWallpapers
                        )
                    }

                    SettingsTab.ICON_PACKS -> {
                        Text(
                            text = stringResource(R.string.customise_subtitle),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item(key = "default") {
                                IconPackOptionRow(
                                    title = stringResource(R.string.customise_default_icons),
                                    subtitle = stringResource(R.string.customise_default_icons_desc),
                                    selected = selectedPackPackage.isBlank(),
                                    onClick = { onSelectPack("") }
                                )
                            }

                            items(items = packs, key = { it.packageName }) { pack ->
                                val count = packCounts[pack.packageName]
                                val subtitle = if (count != null && count > 0) {
                                    stringResource(R.string.customise_pack_count, count)
                                } else {
                                    pack.packageName
                                }
                                IconPackOptionRow(
                                    title = pack.label,
                                    subtitle = subtitle,
                                    selected = selectedPackPackage == pack.packageName,
                                    onClick = { onSelectPack(pack.packageName) }
                                )
                            }

                            if (!isLoadingPacks && packs.isEmpty()) {
                                item(key = "empty") {
                                    val hintShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(hintShape)
                                            .background(Color.White.copy(alpha = 0.10f))
                                            .border(1.dp, Color.White.copy(alpha = 0.18f), hintShape)
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.customise_no_packs),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp,
                                                color = KumkumColors.TextSecondary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsTab.TODO -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.todo_title),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            val btnShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                            Row(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(btnShape)
                                    .background(Color.White)
                                    .clickable(onClick = onOpenAddTodo)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlusVectorIcon(KumkumColors.TextOnLightGlass, Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.todo_add_button),
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = KumkumColors.TextOnLightGlass
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        if (todos.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.todo_empty),
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 14.sp,
                                        color = KumkumColors.TextSecondary
                                    )
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(items = todos, key = { it.id }) { task ->
                                    TodoTaskRow(
                                        task = task,
                                        compact = false,
                                        interactive = true,
                                        onToggle = { onToggleTodo(task.id) },
                                        onDelete = { onDeleteTodo(task.id) },
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    }

                    SettingsTab.MUSIC_MINUTES -> {
                        MusicMinutesSettingsTab(
                            musicData = musicData,
                            hasAccess = hasNotificationAccess,
                            nowMillis = nowMillis,
                            onOpenAccessSettings = onOpenNotificationAccess
                        )
                    }

                    SettingsTab.STUDY -> {
                        StudySettingsTab(
                            studyData = studyData,
                            nowMillis = nowMillis
                        )
                    }

                    SettingsTab.IMPORTANT_DAYS -> {
                        ImportantDaysTabContent(
                            days = importantDays,
                            nowMillis = nowMillis,
                            onSaveDay = onSaveImportantDay,
                            onDeleteDay = onDeleteImportantDay,
                            onRequestNotificationPermission = onRequestNotificationPermission
                        )
                    }

                    SettingsTab.VANSH_MESSAGE -> {
                        VanshSettingsTab(
                            savedSenderAccount = vanshSenderAccount,
                            onSaveSenderAccount = onSaveVanshSenderAccount,
                            onSendTestMessage = onSendTestVanshMessage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicMinutesSettingsTab(
    musicData: MusicTrackerData,
    hasAccess: Boolean,
    nowMillis: Long,
    onOpenAccessSettings: () -> Unit
) {
    val todayStats = remember(musicData, nowMillis) {
        MusicMinutesLogic.liveStatsForToday(musicData, nowMillis)
    }
    val totalMin = MusicMinutesLogic.msToMinutes(todayStats.totalMs)
    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.24f), cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MusicNoteVectorIcon(Color.White, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.music_setup_title),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                )
            }
            Text(
                text = stringResource(R.string.music_setup_body),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = KumkumColors.TextSecondary
                )
            )
            if (hasAccess) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF3FA36C)),
                        contentAlignment = Alignment.Center
                    ) {
                        CheckVectorIcon(Color.White, Modifier.size(11.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.music_enabled_badge) +
                            " • " + stringResource(R.string.music_minutes_value, totalMin),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(cardShape)
                .background(if (hasAccess) Color.White.copy(alpha = 0.18f) else Color.White)
                .border(1.dp, Color.White.copy(alpha = 0.32f), cardShape)
                .clickable(onClick = onOpenAccessSettings),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(
                    if (hasAccess) R.string.music_manage_button else R.string.music_setup_button
                ),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (hasAccess) Color.White else KumkumColors.TextOnLightGlass
                )
            )
        }
    }
}

@Composable
private fun VanshSettingsTab(
    savedSenderAccount: String,
    onSaveSenderAccount: (String) -> Unit,
    onSendTestMessage: () -> Unit
) {
    var senderDraft by remember(savedSenderAccount) { mutableStateOf(savedSenderAccount) }
    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    val innerShape = RoundedCornerShape(ConcentricMetrics.SheetInnerBadgeRadius)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.24f), cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeartGlyph(1f, Color(0xFFFF6D9E), Color.White, Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.vansh_from_label),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                )
            }
            Text(
                text = stringResource(
                    if (BuildConfig.FIREBASE_CONFIGURED) {
                        R.string.vansh_firebase_connected
                    } else {
                        R.string.vansh_firebase_unconfigured
                    }
                ),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = KumkumColors.TextSecondary
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(Color.White.copy(alpha = 0.11f))
                .border(1.dp, Color.White.copy(alpha = 0.20f), cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.vansh_sender_label),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Color.White
                )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(innerShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.30f), innerShape)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (senderDraft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.vansh_sender_placeholder),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    )
                }
                BasicTextField(
                    value = senderDraft,
                    onValueChange = { senderDraft = it },
                    singleLine = true,
                    cursorBrush = SolidColor(Color.White),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        color = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(innerShape)
                    .background(Color.White.copy(alpha = 0.20f))
                    .clickable { onSaveSenderAccount(senderDraft.trim()) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.vansh_save_sender),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                )
            }
        }

        // Local preview trigger requested when Firebase isn't configured yet
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(cardShape)
                .background(Color.White)
                .clickable(onClick = onSendTestMessage),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.vansh_send_test),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = KumkumColors.TextOnLightGlass
                )
            )
        }
    }
}

@Composable
private fun SettingsSegmentPill(
    label: String,
    selected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(Spacing.MinTouchTarget)
            .clip(shape)
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.Md),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                color = if (selected) KumkumColors.TextOnLightGlass else Color.White.copy(alpha = 0.88f)
            )
        )
    }
}

@Composable
private fun IconPackOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    val badgeShape = RoundedCornerShape(ConcentricMetrics.SheetInnerBadgeRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                if (selected) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.11f)
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.20f),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = ConcentricMetrics.SheetInnerCardPadding + 6.dp,
                vertical = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(badgeShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            PaletteVectorIcon(Color.White, Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = KumkumColors.TextPrimary
                )
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                )
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(badgeShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                CheckVectorIcon(KumkumColors.TextOnLightGlass, Modifier.size(16.dp))
            }
        }
    }
}
