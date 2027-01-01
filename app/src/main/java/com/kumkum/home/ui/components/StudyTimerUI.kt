package com.kumkum.home.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.model.StudyData
import com.kumkum.home.music.MusicMinutesLogic
import com.kumkum.home.study.StudyTimerLogic
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.Spacing
import com.kumkum.home.ui.widgets.HeartGlyph
import kotlinx.coroutines.launch

private const val HOLD_TO_END_MS = 1000
private const val STUDY_DIGIT_ROLL_MS = 250

/**
 * Home screen Study pill (48dp touch target per DESIGN.md).
 * Idle: tap starts a 25-minute session.
 * Active: hold continuously for 1 second to end early; releasing early cancels immediately.
 */
@Composable
fun StudyPill(
    isStudying: Boolean,
    onStartStudy: () -> Unit,
    onEndEarly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val holdProgress = remember { Animatable(0f) }
    val pillShape = RoundedCornerShape(percent = 50)

    val gestureModifier = if (!isStudying) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStartStudy()
            }
        )
    } else {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                var holdCompleted = false
                val animJob = scope.launch {
                    holdProgress.snapTo(0f)
                    holdProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = HOLD_TO_END_MS, easing = LinearEasing)
                    )
                    holdCompleted = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    holdProgress.snapTo(0f)
                    onEndEarly()
                }
                waitForUpOrCancellation()
                if (!holdCompleted) {
                    animJob.cancel()
                    scope.launch { holdProgress.animateTo(0f, tween(180)) }
                }
            }
        }
    }

    GlassContainer(
        shape = RoundedCornerShape(ConcentricMetrics.ButtonRadius),
        borderWidth = 1.dp,
        topTint = KumkumColors.GlassSurface,
        bottomTint = KumkumColors.GlassPinkTintBottom,
        borderTopColor = KumkumColors.GlassBorder,
        borderBottomColor = KumkumColors.GlassBorderBottom,
        modifier = modifier
            .height(ConcentricMetrics.ButtonHeight)
            .then(gestureModifier)
    ) {
        // Rising horizontal hold-to-confirm indicator (only visible while holding)
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    alpha = if (holdProgress.value > 0.01f) 1f else 0f
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(holdProgress.value.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(KumkumColors.AccentHeartPink.copy(alpha = 0.65f))
            )
        }

        Row(
            modifier = Modifier
                .height(ConcentricMetrics.ButtonHeight)
                .padding(horizontal = Spacing.Lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(KumkumColors.AccentHeartPink)
            )
            Spacer(modifier = Modifier.width(Spacing.Sm))
            Text(
                text = stringResource(
                    if (isStudying) R.string.study_pill_hold_hint else R.string.study_pill_idle
                ),
                maxLines = 1,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = KumkumColors.SoftWhite
                )
            )
            if (!isStudying) {
                Spacer(modifier = Modifier.width(Spacing.Xs))
                ChevronRightVectorIcon(
                    color = KumkumColors.SoftWhite.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Big soft pink countdown ring at the top of the home screen during a 25-minute session.
 * Minutes roll digit by digit (250ms, tabular numerals).
 */
@Composable
fun StudyCountdownRing(
    remainingMinutes: Int,
    progressElapsedFraction: Float,
    modifier: Modifier = Modifier
) {
    val digitSlots = remember(remainingMinutes) {
        MusicMinutesLogic.toNumberSlots(remainingMinutes)
    }

    Box(
        modifier = modifier.size(164.dp),
        contentAlignment = Alignment.Center
    ) {
        // Frosted pink disc behind text (blur never applied over text)
        GlassContainer(
            shape = CircleShape,
            borderWidth = 1.dp,
            blurRadius = 22.dp,
            topTint = Color(0x52FFF7FA),
            bottomTint = Color(0x2EF7C8D8),
            modifier = Modifier.fillMaxSize()
        ) {}

        Canvas(modifier = Modifier.fillMaxSize().padding(Spacing.Sm)) {
            val stroke = 7.dp.toPx()
            drawCircle(
                color = KumkumColors.SoftWhite.copy(alpha = 0.22f),
                style = Stroke(width = stroke)
            )
            val sweep = 360f * (1f - progressElapsedFraction.coerceIn(0f, 1f))
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        KumkumColors.BlushPink,
                        KumkumColors.AccentHeartPink.copy(alpha = 0.9f),
                        KumkumColors.SoftWhite
                    )
                ),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                digitSlots.forEach { slot ->
                    key(slot.key) {
                        AnimatedContent(
                            targetState = slot.char,
                            transitionSpec = {
                                (slideInVertically(
                                    animationSpec = tween(STUDY_DIGIT_ROLL_MS, easing = FastOutSlowInEasing)
                                ) { it } + fadeIn(tween(STUDY_DIGIT_ROLL_MS))) togetherWith
                                    (slideOutVertically(
                                        animationSpec = tween(STUDY_DIGIT_ROLL_MS, easing = FastOutSlowInEasing)
                                    ) { -it } + fadeOut(tween(STUDY_DIGIT_ROLL_MS)))
                            },
                            label = "studyDigit_${slot.key}",
                            modifier = Modifier.clipToBounds()
                        ) { targetDigit ->
                            Text(
                                text = targetDigit.toString(),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Thin,
                                    fontSize = 52.sp,
                                    lineHeight = 56.sp,
                                    fontFeatureSettings = "tnum",
                                    color = KumkumColors.SoftWhite
                                )
                            )
                        }
                    }
                }
            }
            Text(
                text = stringResource(R.string.study_min_left),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = KumkumColors.TextSecondary
                )
            )
        }
    }
}

/**
 * Celebration card shown when a 25-minute study session finishes:
 * liquid rising heart fill (280ms) + single soft bounce (120ms), "Well done, Kumkum",
 * and total study minutes today.
 */
@Composable
fun StudyCelebrationCard(
    totalMinutesToday: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heartFill = remember { Animatable(0f) }
    val heartBounce = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        heartFill.animateTo(1f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
        heartBounce.animateTo(1.24f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
        heartBounce.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 460f))
    }

    GlassContainer(
        cornerRadius = ConcentricMetrics.ReminderOuterRadius,
        borderWidth = ConcentricMetrics.ReminderBorderWidth,
        blurRadius = 24.dp,
        topTint = Color(0x73FFF7FA),
        bottomTint = Color(0x4AF7C8D8),
        fallbackTopTint = Color(0x8AFFF7FA),
        fallbackBottomTint = Color(0x66F7C8D8),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ConcentricMetrics.ReminderPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        scaleX = heartBounce.value
                        scaleY = heartBounce.value
                    },
                contentAlignment = Alignment.Center
            ) {
                HeartGlyph(
                    filledFraction = heartFill.value,
                    fillColor = KumkumColors.AccentHeartPink,
                    strokeColor = KumkumColors.SoftWhite,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.width(Spacing.Md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.study_well_done),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = KumkumColors.SoftWhite
                    )
                )
                Text(
                    text = stringResource(R.string.study_total_today, totalMinutesToday),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        fontFeatureSettings = "tnum",
                        color = KumkumColors.TextSecondary
                    )
                )
            }
            Spacer(modifier = Modifier.width(Spacing.Sm))
            val btnShape = RoundedCornerShape(ConcentricMetrics.ReminderInnerRadius)
            Box(
                modifier = Modifier
                    .height(Spacing.MinTouchTarget)
                    .clip(btnShape)
                    .background(KumkumColors.SoftWhite)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = Spacing.Lg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.study_dismiss),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = KumkumColors.DeepRose
                    )
                )
            }
        }
    }
}

/**
 * Settings > Study content showing today's total and last 7 days breakdown.
 */
@Composable
fun StudySettingsTab(
    studyData: StudyData,
    nowMillis: Long
) {
    val todayMin = remember(studyData, nowMillis) {
        StudyTimerLogic.todayStudyMinutes(studyData, nowMillis)
    }
    val sevenDays = remember(studyData, nowMillis) {
        StudyTimerLogic.last7DaysBreakdown(studyData, nowMillis)
    }
    val maxDay = remember(sevenDays) {
        sevenDays.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    }
    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.Md)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.24f), cardShape)
                .padding(Spacing.Lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.Xs)
        ) {
            Text(
                text = stringResource(R.string.study_today_label),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    color = KumkumColors.TextSecondary
                )
            )
            Text(
                text = stringResource(R.string.study_minutes_value, todayMin),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 28.sp,
                    fontFeatureSettings = "tnum",
                    color = KumkumColors.SoftWhite
                )
            )
            Text(
                text = stringResource(R.string.study_subtitle),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = KumkumColors.TextMuted
                )
            )
        }

        Text(
            text = stringResource(R.string.study_last_7_days),
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = KumkumColors.TextSecondary
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.Sm)) {
            sevenDays.forEach { (label, minVal) ->
                val fraction = (minVal.toFloat() / maxDay.toFloat()).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.width(80.dp),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 14.sp,
                            color = KumkumColors.SoftWhite
                        )
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(Spacing.Sm)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction.coerceAtLeast(0.05f))
                                    .height(Spacing.Sm)
                                    .clip(RoundedCornerShape(50))
                                    .background(KumkumColors.BlushPink)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(Spacing.Sm))
                    Text(
                        text = stringResource(R.string.study_minutes_value, minVal),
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
    }
}
