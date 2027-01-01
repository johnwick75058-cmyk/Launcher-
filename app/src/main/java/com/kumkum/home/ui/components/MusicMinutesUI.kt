package com.kumkum.home.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.model.MusicTrackerData
import com.kumkum.home.music.MusicMinutesLogic
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors

private const val MUSIC_DIGIT_ROLL_MS = 250

@Composable
fun MusicNoteVectorIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()
        // Stem
        drawLine(
            color = color,
            start = Offset(w * 0.56f, h * 0.72f),
            end = Offset(w * 0.56f, h * 0.20f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Flag
        drawLine(
            color = color,
            start = Offset(w * 0.56f, h * 0.20f),
            end = Offset(w * 0.84f, h * 0.34f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Note head
        drawCircle(
            color = color,
            radius = w * 0.17f,
            center = Offset(w * 0.41f, h * 0.74f)
        )
    }
}

/**
 * Small pink glass pill sitting under the home clock.
 * Rolls only the changed digits (250ms) when music minutes update.
 */
@Composable
fun MusicMinutesPill(
    hasAccess: Boolean,
    todayMinutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(percent = 50)
    val digitSlots = remember(todayMinutes) { MusicMinutesLogic.toNumberSlots(todayMinutes) }

    val textStyle = remember {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            fontFeatureSettings = "tnum",
            color = KumkumColors.SoftWhite
        )
    }

    GlassContainer(
        shape = pillShape,
        borderWidth = 1.dp,
        topTint = KumkumColors.GlassSurface,
        bottomTint = KumkumColors.GlassPinkTintBottom,
        borderTopColor = KumkumColors.GlassBorder,
        borderBottomColor = KumkumColors.GlassBorderBottom,
        modifier = modifier
            .height(50.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .height(50.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MusicNoteVectorIcon(
                color = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (!hasAccess) {
                Text(
                    text = stringResource(R.string.music_pill_setup),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = textStyle
                )
            } else {
                Text(
                    text = stringResource(R.string.music_pill_prefix),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = textStyle
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    digitSlots.forEach { slot ->
                        key(slot.key) {
                            AnimatedContent(
                                targetState = slot.char,
                                transitionSpec = {
                                    (slideInVertically(
                                        animationSpec = tween(MUSIC_DIGIT_ROLL_MS, easing = FastOutSlowInEasing)
                                    ) { it } + fadeIn(tween(MUSIC_DIGIT_ROLL_MS))) togetherWith
                                        (slideOutVertically(
                                            animationSpec = tween(MUSIC_DIGIT_ROLL_MS, easing = FastOutSlowInEasing)
                                        ) { -it } + fadeOut(tween(MUSIC_DIGIT_ROLL_MS)))
                                },
                                label = "musicDigit_${slot.key}",
                                modifier = Modifier.clipToBounds()
                            ) { targetDigit ->
                                Text(text = targetDigit.toString(), style = textStyle)
                            }
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.music_pill_unit),
                    maxLines = 1,
                    style = textStyle
                )
            }
        }
    }
}

/**
 * Simple concentric pink glass detail card showing today's Spotify / YouTube Music / Other
 * breakdown plus last 7 days totals.
 */
@Composable
fun MusicMinutesDetailOverlay(
    musicData: MusicTrackerData,
    nowMillis: Long,
    onManageAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val todayStats = remember(musicData, nowMillis) {
        MusicMinutesLogic.liveStatsForToday(musicData, nowMillis)
    }
    val sevenDays = remember(musicData, nowMillis) {
        MusicMinutesLogic.last7DaysBreakdown(musicData, nowMillis)
    }
    val maxDayMin = remember(sevenDays) {
        sevenDays.maxOfOrNull { MusicMinutesLogic.msToMinutes(it.second.totalMs) }?.coerceAtLeast(1) ?: 1
    }

    val spotifyMin = MusicMinutesLogic.msToMinutes(todayStats.spotifyMs)
    val ytMin = MusicMinutesLogic.msToMinutes(todayStats.ytMusicMs)
    val otherMin = MusicMinutesLogic.msToMinutes(todayStats.otherMs)
    val totalMin = MusicMinutesLogic.msToMinutes(todayStats.totalMs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x5A2B0B1B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 20.dp),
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
                    MusicNoteVectorIcon(Color.White, Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.music_detail_title),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "${stringResource(R.string.music_today_label)}: " +
                                stringResource(R.string.music_minutes_value, totalMin),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                fontFeatureSettings = "tnum",
                                color = KumkumColors.TextSecondary
                            )
                        )
                    }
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

                Spacer(modifier = Modifier.height(14.dp))

                // Per-app breakdown cards
                val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MusicStatTile(stringResource(R.string.music_spotify), spotifyMin, cardShape, Modifier.weight(1f))
                    MusicStatTile(stringResource(R.string.music_youtube_music), ytMin, cardShape, Modifier.weight(1f))
                    MusicStatTile(stringResource(R.string.music_other), otherMin, cardShape, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.music_last_7_days),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = KumkumColors.TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sevenDays.forEach { (label, stats) ->
                        val minVal = MusicMinutesLogic.msToMinutes(stats.totalMs)
                        val fraction = (minVal.toFloat() / maxDayMin.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.width(76.dp),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 14.sp,
                                    color = KumkumColors.SoftWhite.copy(alpha = 0.9f)
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                if (fraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction.coerceAtLeast(0.04f))
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(KumkumColors.BlushPink)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.music_minutes_value, minVal),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    fontFeatureSettings = "tnum",
                                    color = KumkumColors.SoftWhite
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(cardShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), cardShape)
                        .clickable(onClick = onManageAccess),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.music_manage_button),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = KumkumColors.SoftWhite
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MusicStatTile(
    label: String,
    minutes: Int,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), shape)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.music_minutes_value, minutes),
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                fontFeatureSettings = "tnum",
                color = KumkumColors.SoftWhite
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                color = KumkumColors.TextSecondary.copy(alpha = 0.9f)
            )
        )
    }
}
