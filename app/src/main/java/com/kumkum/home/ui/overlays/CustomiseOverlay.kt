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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.IconPackManager
import com.kumkum.home.model.IconPackInfo
import com.kumkum.home.ui.components.CheckVectorIcon
import com.kumkum.home.ui.components.CloseVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.PaletteVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors

/**
 * Customise settings overlay showing installed ADW/Nova icon packs plus Default icons.
 * Shooting stars keep shining behind the pink frosted glass sheet.
 */
@Composable
fun CustomiseOverlay(
    iconPackManager: IconPackManager,
    selectedPackPackage: String,
    onSelectPack: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var packs by remember { mutableStateOf<List<IconPackInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val packCounts = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(Unit) {
        val discovered = iconPackManager.discoverIconPacks()
        packs = discovered
        isLoading = false
        discovered.forEach { pack ->
            packCounts[pack.packageName] = iconPackManager.getPackIconCount(pack.packageName)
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
            .padding(horizontal = 16.dp, vertical = 20.dp),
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
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConcentricMetrics.SheetPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.customise_title),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 21.sp,
                                color = KumkumColors.TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.customise_subtitle),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 13.sp,
                                color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                            )
                        )
                    }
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

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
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

                    if (!isLoading && packs.isEmpty()) {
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
        }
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
