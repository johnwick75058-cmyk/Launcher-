package com.kumkum.home.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kumkum.home.R
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.util.ClockFormatter
import com.kumkum.home.util.GreetingPeriod
import java.util.Calendar

private const val DIGIT_ROLL_DURATION_MS = 250

/**
 * Large thin top clock with per-digit 250ms rolling animation on minute changes,
 * English (India) date/day line, and time-of-day greeting for Kumkum.
 * Updated purely via Android's ACTION_TIME_TICK system broadcast (no polling or wake locks).
 */
@Composable
fun RollingClockHeader(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context, lifecycleOwner) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                nowMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                nowMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Receiver already unregistered
            }
        }
    }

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

    val clockStyle = remember(softShadow) {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Thin,
            fontSize = 78.sp,
            lineHeight = 82.sp,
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
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            digitSlots.forEach { slot ->
                key(slot.key) {
                    if (slot.key == "sep") {
                        Text(
                            text = slot.char.toString(),
                            style = clockStyle
                        )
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
                            Text(
                                text = targetDigit.toString(),
                                style = clockStyle
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formattedDate,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = KumkumColors.TextSecondary,
                shadow = softShadow
            )
        )
    }
}
