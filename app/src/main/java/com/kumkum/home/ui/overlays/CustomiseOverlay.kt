package com.kumkum.home.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.IconPackManager
import com.kumkum.home.model.IconPackInfo
import com.kumkum.home.model.ImportantDay
import com.kumkum.home.model.TodoItem
import com.kumkum.home.ui.components.CheckVectorIcon
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.PaletteVectorIcon
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.concentricRadius
import com.kumkum.home.ui.widgets.TodoTaskRow

enum class SettingsTab {
    ICON_PACKS,
    TODO,
    IMPORTANT_DAYS
}

/**
 * Unified concentric pink glass Settings hub (opened from Customise or tapping the
 * Important Day reminder banner): Icon Packs, To Do, and Important Days.
 */
@Composable
fun CustomiseOverlay(
    initialTab: SettingsTab,
    iconPackManager: IconPackManager,
    selectedPackPackage: String,
    todos: List<TodoItem>,
    importantDays: List<ImportantDay>,
    nowMillis: Long,
    onSelectPack: (String) -> Unit,
    onOpenAddTodo: () -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onSaveImportantDay: (ImportantDay) -> Unit,
    onDeleteImportantDay: (ImportantDay) -> Unit,
    onRequestNotificationPermission: (onProceed: () -> Unit) -> Unit,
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
                            .size(38.dp)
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

                Spacer(modifier = Modifier.height(12.dp))

                // Concentric 3-tab switcher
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
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SettingsSegmentPill(
                        label = stringResource(R.string.settings_tab_icons),
                        selected = activeTab == SettingsTab.ICON_PACKS,
                        shape = tabPillShape,
                        onClick = { activeTab = SettingsTab.ICON_PACKS },
                        modifier = Modifier.weight(1f)
                    )
                    SettingsSegmentPill(
                        label = stringResource(R.string.settings_tab_todo),
                        selected = activeTab == SettingsTab.TODO,
                        shape = tabPillShape,
                        onClick = { activeTab = SettingsTab.TODO },
                        modifier = Modifier.weight(1f)
                    )
                    SettingsSegmentPill(
                        label = stringResource(R.string.settings_tab_days),
                        selected = activeTab == SettingsTab.IMPORTANT_DAYS,
                        shape = tabPillShape,
                        onClick = { activeTab = SettingsTab.IMPORTANT_DAYS },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (activeTab) {
                    SettingsTab.ICON_PACKS -> {
                        Text(
                            text = stringResource(R.string.customise_subtitle),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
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
                                PlusVectorIcon(KumkumColors.ButtonPrimaryText, Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.todo_add_button),
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = KumkumColors.ButtonPrimaryText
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

                    SettingsTab.IMPORTANT_DAYS -> {
                        ImportantDaysTabContent(
                            days = importantDays,
                            nowMillis = nowMillis,
                            onSaveDay = onSaveImportantDay,
                            onDeleteDay = onDeleteImportantDay,
                            onRequestNotificationPermission = onRequestNotificationPermission
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSegmentPill(
    label: String,
    selected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp,
                color = if (selected) KumkumColors.ButtonPrimaryText else Color.White.copy(alpha = 0.88f)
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
                CheckVectorIcon(KumkumColors.ButtonPrimaryText, Modifier.size(16.dp))
            }
        }
    }
}
