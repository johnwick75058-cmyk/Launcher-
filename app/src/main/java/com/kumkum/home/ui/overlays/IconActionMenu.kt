package com.kumkum.home.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.AppRepository
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.ui.components.AppIconItem
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.InfoVectorIcon
import com.kumkum.home.ui.components.MinusVectorIcon
import com.kumkum.home.ui.components.PaletteVectorIcon
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.ResetVectorIcon
import com.kumkum.home.ui.components.TrashVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors

/**
 * Pink glass long-press context menu for any icon (home, dock, or drawer).
 * Follows concentric corners: 24dp outer - 8dp padding - 1dp border = 15dp inner rows.
 */
@Composable
fun IconActionMenuOverlay(
    app: AppEntry,
    appRepository: AppRepository,
    activePackPackage: String,
    customOverride: CustomIconSpec?,
    iconVersion: Int,
    isOnHome: Boolean,
    onChangeIcon: () -> Unit,
    onResetIcon: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onToggleHome: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x662B0B1B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.MenuOuterRadius,
            borderWidth = ConcentricMetrics.MenuBorderWidth,
            blurRadius = 26.dp,
            topTint = Color(0xCC6B2344),
            bottomTint = Color(0xD945132B),
            fallbackTopTint = Color(0xDE63203F),
            fallbackBottomTint = Color(0xE6401228),
            borderTopColor = Color(0x99FFE0EC),
            borderBottomColor = Color(0x38FFFFFF),
            backdropGlowColor = Color(0x33FFD1E4),
            modifier = Modifier
                .width(264.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // Consume taps inside menu
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConcentricMetrics.MenuPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Header preview row with app icon + label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconItem(
                        app = app,
                        appRepository = appRepository,
                        activePackPackage = activePackPackage,
                        customOverride = customOverride,
                        iconVersion = iconVersion,
                        iconSize = 38.dp,
                        showLabel = false,
                        interactive = false,
                        onClick = {}
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = app.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = KumkumColors.TextPrimary
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                )

                MenuRow(
                    label = stringResource(R.string.menu_change_icon),
                    icon = { PaletteVectorIcon(Color.White, Modifier.size(18.dp)) },
                    onClick = onChangeIcon
                )

                if (customOverride != null) {
                    MenuRow(
                        label = stringResource(R.string.menu_reset_icon),
                        icon = { ResetVectorIcon(Color.White, Modifier.size(18.dp)) },
                        onClick = onResetIcon
                    )
                }

                MenuRow(
                    label = stringResource(
                        if (isOnHome) R.string.menu_remove_from_home else R.string.menu_add_to_home
                    ),
                    icon = {
                        if (isOnHome) {
                            MinusVectorIcon(Color.White, Modifier.size(18.dp))
                        } else {
                            PlusVectorIcon(Color.White, Modifier.size(18.dp))
                        }
                    },
                    onClick = onToggleHome
                )

                MenuRow(
                    label = stringResource(R.string.menu_app_info),
                    icon = { InfoVectorIcon(Color.White, Modifier.size(18.dp)) },
                    onClick = onAppInfo
                )

                MenuRow(
                    label = stringResource(R.string.menu_uninstall),
                    textColor = Color(0xFFFFC2D0),
                    icon = { TrashVectorIcon(Color(0xFFFFC2D0), Modifier.size(18.dp)) },
                    onClick = onUninstall
                )
            }
        }
    }
}

@Composable
private fun MenuRow(
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    textColor: Color = KumkumColors.TextPrimary
) {
    val rowShape = RoundedCornerShape(ConcentricMetrics.MenuItemRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(rowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = textColor
            )
        )
    }
}
