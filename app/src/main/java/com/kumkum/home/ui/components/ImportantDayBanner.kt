package com.kumkum.home.ui.components

import android.text.format.DateFormat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.ActiveReminder
import com.kumkum.home.data.ImportantDayLogic
import com.kumkum.home.data.ReminderUrgency
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors

/**
 * Big soft pink glass reminder card appearing at the top of the home screen from 24h before
 * ("Tomorrow: <title>") through the end of the day ("Today: <title>").
 * Features a gentle ~2-second pulsing rim light drawn solely in the render phase.
 */
@Composable
fun ImportantDayBanner(
    activeReminders: List<ActiveReminder>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeReminders.isEmpty()) return
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val primary = activeReminders.first()
    val secondary = activeReminders.getOrNull(1)
    val extraCount = (activeReminders.size - 2).coerceAtLeast(0)

    // Slow gentle ~2 second pulse cycle (1000ms up + 1000ms down)
    val pulseTransition = rememberInfiniteTransition(label = "reminderRimPulse")
    val rimAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rimAlpha"
    )

    val softShadow = remember {
        Shadow(
            color = KumkumColors.TextShadow,
            offset = Offset(0f, 1.5f),
            blurRadius = 6f
        )
    }

    val primaryText = when (primary.urgency) {
        ReminderUrgency.TODAY -> stringResource(R.string.days_today_prefix, primary.day.title)
        ReminderUrgency.TOMORROW -> stringResource(R.string.days_tomorrow_prefix, primary.day.title)
    }
    val primaryTime = ImportantDayLogic.formatTimeOptional(primary.day.hour, primary.day.minute, is24Hour)
    val outerRadius = ConcentricMetrics.ReminderOuterRadius

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .drawWithContent {
                drawContent()
                val r = outerRadius.toPx()
                // Gentle pulsing rim glow drawn over border without triggering recomposition
                drawRoundRect(
                    color = Color(0xFFFFF2F7).copy(alpha = rimAlpha * 0.85f),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
    ) {
        GlassContainer(
            cornerRadius = outerRadius,
            borderWidth = ConcentricMetrics.ReminderBorderWidth,
            blurRadius = 22.dp,
            topTint = Color(0x6BFFEAF3),
            bottomTint = Color(0x47F9C1D7),
            fallbackTopTint = Color(0x7DFFEDF5),
            fallbackBottomTint = Color(0x5CF6BBD2),
            borderTopColor = Color(0xAAFFFFFF),
            borderBottomColor = Color(0x44FFDCEB),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = ConcentricMetrics.ReminderPadding)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = primaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp,
                            color = Color.White,
                            shadow = softShadow
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (primaryTime != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val chipShape = RoundedCornerShape(ConcentricMetrics.ReminderInnerRadius)
                        Box(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(Color.White.copy(alpha = 0.24f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = primaryTime,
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

                if (secondary != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val secondaryText = when (secondary.urgency) {
                        ReminderUrgency.TODAY -> stringResource(R.string.days_today_prefix, secondary.day.title)
                        ReminderUrgency.TOMORROW -> stringResource(R.string.days_tomorrow_prefix, secondary.day.title)
                    }
                    val tail = if (extraCount > 0) {
                        "  •  " + stringResource(R.string.days_more_count, extraCount)
                    } else {
                        ""
                    }
                    Text(
                        text = secondaryText + tail,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = KumkumColors.TextSecondary.copy(alpha = 0.92f)
                        )
                    )
                }
            }
        }
    }
}
