package com.kumkum.home.ui.setup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.theme.concentricRadius
import kotlinx.coroutines.delay

enum class SetupFlowState {
    IDLE,
    WAITING_FOR_USER,
    VERIFYING_SUCCESS,
    SUCCESS
}

/**
 * Friendly Hindi onboarding card shown on first open when Kumkum Home is not yet default.
 * Features the morphing button micro-interaction: becomes its own loader, then draws a checkmark.
 */
@Composable
fun SetupScreen(
    isDefaultLauncher: Boolean,
    showRetryHint: Boolean,
    settingsError: Boolean,
    onOpenHomeSettings: () -> Unit,
    onPreviewHome: () -> Unit,
    onSetupCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var flowState by remember { mutableStateOf(SetupFlowState.IDLE) }

    // Transition smoothly into loader -> drawn checkmark when default home status is detected
    LaunchedEffect(isDefaultLauncher) {
        if (isDefaultLauncher && flowState != SetupFlowState.SUCCESS && flowState != SetupFlowState.VERIFYING_SUCCESS) {
            flowState = SetupFlowState.VERIFYING_SUCCESS
            delay(620L)
            flowState = SetupFlowState.SUCCESS
            delay(950L)
            onSetupCompleted()
        }
    }

    // Reset button to idle when user returns from settings without selecting Kumkum Home
    LaunchedEffect(showRetryHint, isDefaultLauncher) {
        if (showRetryHint && !isDefaultLauncher && flowState == SetupFlowState.WAITING_FOR_USER) {
            flowState = SetupFlowState.IDLE
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            GlassContainer(
                cornerRadius = ConcentricMetrics.SetupCardRadius,
                borderWidth = ConcentricMetrics.SetupCardBorderWidth,
                topTint = KumkumColors.CardGlassTop,
                bottomTint = KumkumColors.CardGlassBottom,
                borderTopColor = KumkumColors.CardBorderTop,
                borderBottomColor = KumkumColors.CardBorderBottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ConcentricMetrics.SetupCardPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Concentric inner emblem tile (32dp - 16dp - 1dp = 15dp)
                    val emblemShape = RoundedCornerShape(ConcentricMetrics.SetupInnerRadius)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(emblemShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFFA73466),
                                        Color(0xFFDF729E)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.55f),
                                shape = emblemShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ShootingStarEmblem(modifier = Modifier.size(40.dp))
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = stringResource(
                            if (flowState == SetupFlowState.SUCCESS) {
                                R.string.setup_cta_success
                            } else {
                                R.string.setup_title
                            }
                        ),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            lineHeight = 34.sp,
                            color = KumkumColors.TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(
                            if (flowState == SetupFlowState.SUCCESS) {
                                R.string.setup_success_hint
                            } else {
                                R.string.setup_subtitle
                            }
                        ),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = KumkumColors.TextSecondary
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Concentric note chip inside card
                    val noteRadius = ConcentricMetrics.SetupInnerRadius
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(noteRadius))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(noteRadius)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.setup_privacy_note),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = KumkumColors.TextPrimary
                            )
                        )
                    }

                    if (showRetryHint && flowState == SetupFlowState.IDLE) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.setup_retry_hint),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = Color(0xFFFFF4C2)
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }

                    if (settingsError) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.setup_settings_error),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = Color(0xFFFFD6D6)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Signature morphing setup button: becomes its own loader, then draws checkmark
                    SetupMorphButton(
                        state = flowState,
                        onClick = {
                            if (flowState == SetupFlowState.IDLE) {
                                flowState = SetupFlowState.WAITING_FOR_USER
                                onOpenHomeSettings()
                            } else if (flowState == SetupFlowState.SUCCESS) {
                                onSetupCompleted()
                            }
                        }
                    )
                }
            }

            if (flowState == SetupFlowState.IDLE) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onPreviewHome) {
                    Text(
                        text = stringResource(R.string.setup_preview_button),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = KumkumColors.TextPrimary.copy(alpha = 0.9f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupMorphButton(
    state: SetupFlowState,
    onClick: () -> Unit
) {
    val isCompact = state == SetupFlowState.WAITING_FOR_USER ||
        state == SetupFlowState.VERIFYING_SUCCESS ||
        state == SetupFlowState.SUCCESS

    val buttonHeight = 54.dp
    val cornerRadius by animateDpAsState(
        targetValue = if (isCompact) buttonHeight / 2f else ConcentricMetrics.SetupInnerRadius,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "setupButtonCorner"
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (state == SetupFlowState.SUCCESS) {
            KumkumColors.ButtonSuccess
        } else {
            KumkumColors.ButtonPrimary
        },
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "setupButtonBg"
    )

    val checkProgress = remember { Animatable(0f) }
    LaunchedEffect(state) {
        if (state == SetupFlowState.SUCCESS) {
            checkProgress.snapTo(0f)
            checkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            checkProgress.snapTo(0f)
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    val innerRimRadius = concentricRadius(cornerRadius, 4.dp, 1.dp)

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val targetWidth by animateDpAsState(
            targetValue = if (isCompact) buttonHeight else maxWidth,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            label = "setupButtonWidth"
        )

        Box(
            modifier = Modifier
                .width(targetWidth)
                .height(buttonHeight)
                .clip(shape)
                .background(backgroundColor)
                .border(1.dp, Color.White.copy(alpha = 0.7f), shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle concentric inner rim ring
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(4.dp)
                    .border(
                        width = 0.5.dp,
                        color = if (state == SetupFlowState.SUCCESS) {
                            Color.White.copy(alpha = 0.25f)
                        } else {
                            KumkumColors.SkyRose.copy(alpha = 0.14f)
                        },
                        shape = RoundedCornerShape(innerRimRadius)
                    )
            )

            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "setupButtonContent"
            ) { targetState ->
                when (targetState) {
                    SetupFlowState.IDLE -> {
                        Text(
                            text = stringResource(R.string.setup_cta_default),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = KumkumColors.ButtonPrimaryText
                            )
                        )
                    }

                    SetupFlowState.WAITING_FOR_USER,
                    SetupFlowState.VERIFYING_SUCCESS -> {
                        val spinTransition = rememberInfiniteTransition(label = "setupLoaderSpin")
                        val spinAngle by spinTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 850, easing = LinearEasing)
                            ),
                            label = "setupSpinAngle"
                        )
                        Canvas(modifier = Modifier.size(26.dp)) {
                            val strokeWidth = 3.dp.toPx()
                            drawCircle(
                                color = KumkumColors.ButtonPrimaryText.copy(alpha = 0.18f),
                                style = Stroke(width = strokeWidth)
                            )
                            rotate(degrees = spinAngle) {
                                drawArc(
                                    color = KumkumColors.ButtonPrimaryText,
                                    startAngle = -90f,
                                    sweepAngle = 225f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    SetupFlowState.SUCCESS -> {
                        val path = remember { Path() }
                        val segment = remember { Path() }
                        val pathMeasure = remember { PathMeasure() }
                        Canvas(modifier = Modifier.size(28.dp)) {
                            val w = size.width
                            val h = size.height
                            path.reset()
                            path.moveTo(w * 0.20f, h * 0.52f)
                            path.lineTo(w * 0.42f, h * 0.74f)
                            path.lineTo(w * 0.80f, h * 0.30f)

                            pathMeasure.setPath(path, forceClosed = false)
                            segment.reset()
                            pathMeasure.getSegment(
                                startDistance = 0f,
                                stopDistance = pathMeasure.length * checkProgress.value,
                                destination = segment,
                                startWithMoveTo = true
                            )

                            drawPath(
                                path = segment,
                                color = KumkumColors.ButtonSuccessContent,
                                style = Stroke(
                                    width = 3.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShootingStarEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val start = Offset(w * 0.15f, h * 0.28f)
        val end = Offset(w * 0.62f, h * 0.54f)

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.85f)),
                start = start,
                end = end
            ),
            start = start,
            end = end,
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        val cx = w * 0.64f
        val cy = h * 0.54f
        val rOuter = w * 0.24f
        val rInner = w * 0.08f
        val starPath = Path().apply {
            moveTo(cx, cy - rOuter)
            lineTo(cx + rInner, cy - rInner)
            lineTo(cx + rOuter, cy)
            lineTo(cx + rInner, cy + rInner)
            lineTo(cx, cy + rOuter)
            lineTo(cx - rInner, cy + rInner)
            lineTo(cx - rOuter, cy)
            lineTo(cx - rInner, cy - rInner)
            close()
        }
        drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = rOuter * 0.95f,
            center = Offset(cx, cy)
        )
        drawPath(starPath, color = Color.White)
    }
}
