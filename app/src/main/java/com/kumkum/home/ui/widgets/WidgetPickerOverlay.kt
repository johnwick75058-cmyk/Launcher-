package com.kumkum.home.ui.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.WidgetGridMath
import com.kumkum.home.model.WidgetKind
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.SearchVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.concentricRadius
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class WidgetEntry(
    val appLabel: String,
    val widgetLabel: String,
    val colSpan: Int,
    val rowSpan: Int,
    val providerInfo: AppWidgetProviderInfo
)

private data class WidgetGroup(
    val appLabel: String,
    val widgets: List<WidgetEntry>
)

/**
 * Searchable pink glass Widget Picker showing Kumkum Home's built-in To Do widgets
 * (Small & Wide) plus all installed Android widgets grouped by app.
 */
@Composable
fun WidgetPickerOverlay(
    appWidgetManager: AppWidgetManager,
    onPickBuiltInTodo: (WidgetKind) -> Unit,
    onPickAndroidWidget: (providerInfo: AppWidgetProviderInfo, colSpan: Int, rowSpan: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var searchQuery by remember { mutableStateOf("") }
    var groups by remember { mutableStateOf<List<WidgetGroup>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        groups = withContext(Dispatchers.IO) {
            loadGroupedWidgets(context, appWidgetManager)
        }
        isLoading = false
    }

    val builtinSmallLabel = stringResource(R.string.widget_todo_small)
    val builtinWideLabel = stringResource(R.string.widget_todo_wide)
    val builtinLargeLabel = stringResource(R.string.widget_todo_large)
    val builtinXLargeLabel = stringResource(R.string.widget_todo_xlarge)
    val builtinGroupLabel = stringResource(R.string.widget_picker_builtin)

    val q = searchQuery.trim().lowercase()
    val todoMatch = q.isEmpty() ||
        builtinGroupLabel.lowercase().contains(q) ||
        "to do".contains(q) || "todo".contains(q)
    val showSmallTodo = todoMatch || builtinSmallLabel.lowercase().contains(q)
    val showWideTodo = todoMatch || builtinWideLabel.lowercase().contains(q) || "medium".contains(q)
    val showLargeTodo = todoMatch || builtinLargeLabel.lowercase().contains(q) || "large".contains(q)
    val showXLargeTodo = todoMatch || builtinXLargeLabel.lowercase().contains(q) || "extra".contains(q) || "xl".contains(q)

    val filteredGroups = remember(groups, q) {
        if (q.isEmpty()) {
            groups
        } else {
            groups.mapNotNull { group ->
                val matchesApp = group.appLabel.lowercase().contains(q)
                val matchedWidgets = if (matchesApp) {
                    group.widgets
                } else {
                    group.widgets.filter { it.widgetLabel.lowercase().contains(q) }
                }
                if (matchedWidgets.isEmpty()) null else group.copy(widgets = matchedWidgets)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x662B0B1B))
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
                .fillMaxHeight(0.86f)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.widget_picker_title),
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
                            .size(48.dp)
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

                // Concentric search bar (iOS pill radius 25dp)
                GlassContainer(
                    cornerRadius = ConcentricMetrics.SearchPillRadius,
                    borderWidth = 0.75.dp,
                    topTint = KumkumColors.SearchGlassTop,
                    bottomTint = KumkumColors.SearchGlassBottom,
                    borderTopColor = KumkumColors.SearchBorderTop,
                    borderBottomColor = KumkumColors.SearchBorderBottom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ConcentricMetrics.SearchPillHeight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SearchVectorIcon(Color.White.copy(alpha = 0.85f), Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.widget_picker_search),
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.68f)
                                    )
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                cursorBrush = SolidColor(Color.White),
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 14.sp,
                                    color = Color.White
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            val clearShape = RoundedCornerShape(
                                concentricRadius(ConcentricMetrics.SheetInnerRadius, 5.dp, 1.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(clearShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .clickable { searchQuery = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                CloseVectorIcon(Color.White, Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val showAnyTodo = showSmallTodo || showWideTodo || showLargeTodo || showXLargeTodo
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (showAnyTodo) {
                        item(key = "builtin_header") {
                            GroupHeader(builtinGroupLabel)
                        }
                        if (showSmallTodo) {
                            item(key = "builtin_todo_small") {
                                BuiltInTodoPickerRow(
                                    title = builtinSmallLabel,
                                    sizeLabel = stringResource(R.string.widget_size_label, 2, 2),
                                    isWide = false,
                                    onClick = { onPickBuiltInTodo(WidgetKind.TODO_SMALL) }
                                )
                            }
                        }
                        if (showWideTodo) {
                            item(key = "builtin_todo_wide") {
                                BuiltInTodoPickerRow(
                                    title = builtinWideLabel,
                                    sizeLabel = stringResource(R.string.widget_size_label, 4, 2),
                                    isWide = true,
                                    onClick = { onPickBuiltInTodo(WidgetKind.TODO_WIDE) }
                                )
                            }
                        }
                        if (showLargeTodo) {
                            item(key = "builtin_todo_large") {
                                BuiltInTodoPickerRow(
                                    title = builtinLargeLabel,
                                    sizeLabel = stringResource(R.string.widget_size_label, 4, 4),
                                    isWide = true,
                                    onClick = { onPickBuiltInTodo(WidgetKind.TODO_LARGE) }
                                )
                            }
                        }
                        if (showXLargeTodo) {
                            item(key = "builtin_todo_xlarge") {
                                BuiltInTodoPickerRow(
                                    title = builtinXLargeLabel,
                                    sizeLabel = stringResource(R.string.widget_size_label, 4, 5),
                                    isWide = true,
                                    onClick = { onPickBuiltInTodo(WidgetKind.TODO_XLARGE) }
                                )
                            }
                        }
                    }

                    if (isLoading) {
                        item(key = "loading") {
                            Text(
                                text = stringResource(R.string.widget_picker_loading),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 13.sp,
                                    color = KumkumColors.TextSecondary
                                ),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        filteredGroups.forEach { group ->
                            item(key = "header_${group.appLabel}") {
                                GroupHeader(group.appLabel)
                            }
                            items(
                                items = group.widgets,
                                key = { it.providerInfo.provider.flattenToShortString() }
                            ) { entry ->
                                AndroidWidgetPickerRow(
                                    entry = entry,
                                    onClick = {
                                        onPickAndroidWidget(
                                            entry.providerInfo,
                                            entry.colSpan,
                                            entry.rowSpan
                                        )
                                    }
                                )
                            }
                        }

                        if (!showAnyTodo && filteredGroups.isEmpty()) {
                            item(key = "empty") {
                                Text(
                                    text = stringResource(R.string.widget_picker_empty),
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 14.sp,
                                        color = KumkumColors.TextSecondary
                                    ),
                                    modifier = Modifier.padding(vertical = 20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupHeader(title: String) {
    Text(
        text = title,
        style = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
        ),
        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
    )
}

@Composable
private fun BuiltInTodoPickerRow(
    title: String,
    sizeLabel: String,
    isWide: Boolean,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    val badgeShape = RoundedCornerShape(ConcentricMetrics.SheetInnerBadgeRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.30f), cardShape)
            .clickable(onClick = onClick)
            .padding(ConcentricMetrics.SheetInnerCardPadding + 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(if (isWide) 68.dp else 44.dp)
                .height(44.dp)
                .clip(badgeShape)
                .background(Color(0x55FFD6E8))
                .border(1.dp, Color.White.copy(alpha = 0.45f), badgeShape),
            contentAlignment = Alignment.Center
        ) {
            HeartGlyph(
                filledFraction = 1f,
                fillColor = Color(0xFFFF6D9E),
                strokeColor = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )
            Text(
                text = sizeLabel,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                )
            )
        }
    }
}

@Composable
private fun AndroidWidgetPickerRow(
    entry: WidgetEntry,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var preview by remember(entry.providerInfo.provider) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(entry.providerInfo.provider) {
        preview = withContext(Dispatchers.IO) {
            loadWidgetPreviewBitmap(context, entry.providerInfo)
        }
    }

    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    val badgeShape = RoundedCornerShape(ConcentricMetrics.SheetInnerBadgeRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Color.White.copy(alpha = 0.11f))
            .border(1.dp, Color.White.copy(alpha = 0.20f), cardShape)
            .clickable(onClick = onClick)
            .padding(ConcentricMetrics.SheetInnerCardPadding + 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(44.dp)
                .clip(badgeShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = preview
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = entry.widgetLabel,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.widgetLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )
            Text(
                text = stringResource(R.string.widget_size_label, entry.colSpan, entry.rowSpan),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                )
            )
        }
    }
}

private fun loadGroupedWidgets(
    context: Context,
    appWidgetManager: AppWidgetManager
): List<WidgetGroup> {
    val pm = context.packageManager
    val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
    val providers = try {
        appWidgetManager.installedProviders
    } catch (_: Exception) {
        emptyList()
    }

    val grouped = LinkedHashMap<String, MutableList<WidgetEntry>>()
    for (info in providers) {
        val pkg = info.provider?.packageName ?: continue
        val appLabel = try {
            val appInfo = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(appInfo)?.toString()?.trim()
        } catch (_: Exception) {
            null
        }.orEmpty().ifEmpty { pkg }

        val widgetLabel = try {
            info.loadLabel(pm)?.trim()
        } catch (_: Exception) {
            null
        }.orEmpty().ifEmpty { appLabel }

        val minWDp = (info.minWidth / density).toInt()
        val minHDp = (info.minHeight / density).toInt()
        val targetW = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellWidth else 0
        val targetH = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellHeight else 0
        val (colSpan, rowSpan) = WidgetGridMath.spanForMinSize(
            minWidthDp = minWDp,
            minHeightDp = minHDp,
            targetCellWidth = targetW,
            targetCellHeight = targetH
        )

        grouped.getOrPut(appLabel) { mutableListOf() }.add(
            WidgetEntry(
                appLabel = appLabel,
                widgetLabel = widgetLabel,
                colSpan = colSpan,
                rowSpan = rowSpan,
                providerInfo = info
            )
        )
    }

    return grouped.entries
        .sortedBy { it.key.lowercase() }
        .map { (appLabel, items) ->
            WidgetGroup(
                appLabel = appLabel,
                widgets = items.sortedBy { it.widgetLabel.lowercase() }
            )
        }
}

private fun loadWidgetPreviewBitmap(context: Context, info: AppWidgetProviderInfo): ImageBitmap? {
    return try {
        val drawable: Drawable = info.loadPreviewImage(context, context.resources.displayMetrics.densityDpi)
            ?: info.loadIcon(context, context.resources.displayMetrics.densityDpi)
            ?: return null
        val w = drawable.intrinsicWidth.coerceIn(64, 240)
        val h = drawable.intrinsicHeight.coerceIn(64, 160)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        bmp.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
