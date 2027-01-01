package com.kumkum.home.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.model.VanshMessage
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import com.kumkum.home.ui.widgets.HeartGlyph
import kotlinx.coroutines.delay

/**
 * Big soft pink glass card shown at the top of the home screen for 5-10 minutes
 * when a verified message arrives from Vansh.
 * Entrance: scale 0.96 -> 1.0, spring ~300ms. Auto fades out on expiry, swipe to dismiss,
 * tap opens Hamara Khat (com.vansh.hamara_khat) if installed.
 */
@Composable
fun VanshMessageCard(
    message: VanshMessage,
    onTap: () -> Unit,
    onDismiss: (messageId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    key(message.id) {
        val density = LocalDensity.current
        val dismissThresholdPx = with(density) { 100.dp.toPx() }
        var dragX by remember { mutableFloatStateOf(0f) }

        val enterScale = remember { Animatable(0.96f) }
        val cardAlpha = remember { Animatable(0f) }

        // Gentle spring entrance (~300ms) + single shot expiry fade-out (no polling)
        LaunchedEffect(message.id, message.expiresAtMillis) {
            enterScale.snapTo(0.96f)
            cardAlpha.snapTo(0f)
            cardAlpha.animateTo(1f, tween(durationMillis = 240))
            enterScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
            )
            val remainingMs = message.expiresAtMillis - System.currentTimeMillis()
            if (remainingMs > 0L) {
                delay(remainingMs)
            }
            cardAlpha.animateTo(0f, tween(durationMillis = 400))
            onDismiss(message.id)
        }

        val softShadow = remember {
            Shadow(
                color = KumkumColors.TextShadow,
                offset = Offset(0f, 2f),
                blurRadius = 8f
            )
        }

        GlassContainer(
            cornerRadius = ConcentricMetrics.ReminderOuterRadius,
            borderWidth = 1.dp,
            blurRadius = 24.dp,
            topTint = Color(0x78FFF0F6),
            bottomTint = Color(0x4DFAC2D8),
            fallbackTopTint = Color(0x8AFFF2F7),
            fallbackBottomTint = Color(0x66F8BDD4),
            borderTopColor = Color(0xCFFFFFFF),
            borderBottomColor = Color(0x55FFDCEB),
            modifier = modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = enterScale.value
                    scaleY = enterScale.value
                    translationX = dragX
                    alpha = (cardAlpha.value * (1f - (kotlin.math.abs(dragX) / (dismissThresholdPx * 2.2f))))
                        .coerceIn(0f, 1f)
                }
                .pointerInput(message.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (kotlin.math.abs(dragX) >= dismissThresholdPx) {
                                onDismiss(message.id)
                            } else {
                                dragX = 0f
                            }
                        },
                        onDragCancel = { dragX = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragX += dragAmount
                        }
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTap
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeartGlyph(
                        filledFraction = 1f,
                        fillColor = KumkumColors.AccentHeartPink,
                        strokeColor = KumkumColors.SoftWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.vansh_from_label),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = KumkumColors.TextSecondary
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message.text,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        color = Color.White,
                        shadow = softShadow
                    )
                )
            }
        }
    }
}
