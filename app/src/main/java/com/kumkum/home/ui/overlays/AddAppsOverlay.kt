package com.kumkum.home.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.kumkum.home.data.AppRepository
import com.kumkum.home.data.DockResolver
import com.kumkum.home.data.HomeLayoutManager
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.model.LauncherLayoutState
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.SearchVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing
import com.kumkum.home.ui.theme.iconCornerRadius

/**
 * Searchable iOS 18 sheet letting Kumkum tap any installed app to add it directly
 * to the current home screen page.
 */
@Composable
fun AddAppsOverlay(
    allApps: List<AppEntry>,
    layout: LauncherLayoutState,
    appRepository: AppRepository,
    activePackPackage: String,
    customIcons: Map<String, CustomIconSpec>,
    iconVersion: Int,
    onAddApp: (AppEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(allApps, searchQuery) {
        DockResolver.filterApps(allApps, searchQuery)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = Spacing.ScreenMargin, vertical = Spacing.Xl),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = 0.75.dp,
            topTint = KumkumColors.DrawerGlassTop,
            bottomTint = KumkumColors.DrawerGlassBottom,
            borderTopColor = KumkumColors.DrawerBorderTop,
            borderBottomColor = KumkumColors.DrawerBorderBottom,
            elevation = 10.dp,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.add_apps_title),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 21.sp,
                            color = KumkumColors.SoftWhite
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    val closeCd = stringResource(R.string.cd_close)
                    val closeShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    Box(
                        modifier = Modifier
                            .size(Spacing.MinTouchTarget)
                            .clip(closeShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.75.dp, KumkumColors.GlassBorder, closeShape)
                            .clickable(onClick = onDismiss)
                            .semantics { contentDescription = closeCd },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseVectorIcon(KumkumColors.SoftWhite, Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.Md))

                // iOS pill search bar (50dp height, 25dp radius)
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
                            .padding(start = Spacing.Lg, end = Spacing.Xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SearchVectorIcon(KumkumColors.SoftWhite.copy(alpha = 0.85f), Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(Spacing.Sm))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.add_apps_search),
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 15.sp,
                                        color = KumkumColors.SoftWhite.copy(alpha = 0.70f)
                                    )
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                cursorBrush = SolidColor(KumkumColors.SoftWhite),
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 15.sp,
                                    color = KumkumColors.SoftWhite
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(Spacing.MinTouchTarget)
                                    .clickable { searchQuery = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                CloseVectorIcon(KumkumColors.SoftWhite, Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.Md))

                if (filteredApps.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.drawer_empty_search),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 15.sp,
                                color = KumkumColors.TextSecondary
                            )
                        )
                    }
                } else {
                    val rowShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    val onHomeText = stringResource(R.string.add_apps_on_home)
                    val addText = stringResource(R.string.add_apps_add)

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(Spacing.Sm),
                        contentPadding = PaddingValues(bottom = Spacing.Md),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items = filteredApps, key = { it.componentKey }) { app ->
                            val isOnHome = HomeLayoutManager.isOnHome(layout, app.componentKey)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(Color.White.copy(alpha = if (isOnHome) 0.08f else 0.14f))
                                    .border(0.75.dp, Color.White.copy(alpha = if (isOnHome) 0.14f else 0.24f), rowShape)
                                    .clickable(enabled = !isOnHome) { onAddApp(app) }
                                    .padding(horizontal = Spacing.Md, vertical = Spacing.Sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconItem(
                                    app = app,
                                    appRepository = appRepository,
                                    activePackPackage = activePackPackage,
                                    customOverride = customIcons[app.componentKey],
                                    iconVersion = iconVersion,
                                    iconSize = 44.dp,
                                    cornerRadius = iconCornerRadius(44.dp),
                                    showLabel = false,
                                    interactive = false,
                                    onClick = {}
                                )
                                Spacer(modifier = Modifier.width(Spacing.Md))
                                Text(
                                    text = app.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp,
                                        color = KumkumColors.SoftWhite.copy(alpha = if (isOnHome) 0.65f else 1f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(Spacing.Sm))
                                if (isOnHome) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = onHomeText,
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp,
                                                color = KumkumColors.SoftWhite.copy(alpha = 0.78f)
                                            )
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(KumkumColors.AccentHeartPink)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PlusVectorIcon(KumkumColors.SoftWhite, Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = addText,
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = KumkumColors.SoftWhite
                                            )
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
}
