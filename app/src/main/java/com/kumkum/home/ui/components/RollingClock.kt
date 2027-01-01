package com.kumkum.home.ui.components

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.util.ClockFormatter
import com.kumkum.home.util.GreetingPeriod
import java.util.Calendar

private const val DIGIT_ROLL_DURATION_MS = 250

/**
 * Large thin top clock with per-digit 250ms rolling animation on minute changes,
 * English (India) date/day line, and time-of-day greeting for Kumkum.
 */
@Composable
fun RollingClockHeader(
    nowMillis: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val context = LocalContext.current
    val calendar = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    val is24Hour = DateFormat.is24HourFormat(context)
    val formattedTime = remember(hour24, minute, is24Hour) {
        ClockFormatter.formatTime(hour24, minute, is24Hour)
    }
    val digitSlots = remember(formattedTime) { ClockFormatter.toDigitSlots(formattedTime) }
    val formattedDate = remember(calendar.get(Calendar.YEAR), calendar.get(Calendar.DAY_OF_YEAR)) {
        ClockFormatter.formatDateAndDay(calendar)
    }
    val greetingRes = when (ClockFormatter.greetingPeriodForHour(hour24)) {
        GreetingPeriod.MORNING -> R.string.greeting_morning
        GreetingPeriod.AFTERNOON -> R.string.greeting_afternoon
        GreetingPeriod.EVENING -> R.string.greeting_evening
        GreetingPeriod.NIGHT -> R.string.greeting_night
    }

    val softShadow = remember {
        Shadow(
            color = KumkumColors.TextShadow,
            offset = Offset(0f, 2f),
            blurRadius = 10f
        )
    }

    val clockStyle = remember(softShadow, compact) {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Thin,
            fontSize = if (compact) 54.sp else 76.sp,
            lineHeight = if (compact) 58.sp else 80.sp,
            letterSpacing = (-1.5).sp,
            fontFeatureSettings = "tnum",
            color = KumkumColors.TextPrimary,
            shadow = softShadow
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!compact) {
            Text(
                text = stringResource(greetingRes),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    letterSpacing = 0.2.sp,
                    color = KumkumColors.TextSecondary,
                    shadow = softShadow
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            digitSlots.forEach { slot ->
                key(slot.key) {
                    if (slot.key == "sep") {
                        Text(text = slot.char.toString(), style = clockStyle)
                    } else {
                        AnimatedContent(
                            targetState = slot.char,
                            transitionSpec = {
                                (slideInVertically(
                                    animationSpec = tween(
                                        durationMillis = DIGIT_ROLL_DURATION_MS,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { height -> height } + fadeIn(
                                    animationSpec = tween(durationMillis = DIGIT_ROLL_DURATION_MS)
                                )) togetherWith (slideOutVertically(
                                    animationSpec = tween(
                                        durationMillis = DIGIT_ROLL_DURATION_MS,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { height -> -height } + fadeOut(
                                    animationSpec = tween(durationMillis = DIGIT_ROLL_DURATION_MS)
                                ))
                            },
                            label = "clockDigit_${slot.key}",
                            modifier = Modifier.clipToBounds()
                        ) { targetDigit ->
                            Text(text = targetDigit.toString(), style = clockStyle)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (compact) {
                "${stringResource(greetingRes)}  •  $formattedDate"
            } else {
                formattedDate
            },
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = if (compact) 13.sp else 16.sp,
                color = KumkumColors.TextSecondary,
                shadow = softShadow
            )
        )
    }
}
