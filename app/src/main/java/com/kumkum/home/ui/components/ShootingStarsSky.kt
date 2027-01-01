package com.kumkum.home.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.kumkum.home.ui.theme.KumkumColors
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarPoint(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val alpha: Float,
    val hasGlow: Boolean
)

private data class ShootingStarSpec(
    val startXFraction: Float,
    val startYFraction: Float,
    val angleRad: Float,
    val lengthFraction: Float,
    val tailLengthFraction: Float
)

private const val SHOOTING_STAR_DURATION_MS = 900
private const val SHOOTING_STAR_MIN_DELAY_MS = 6_000L
private const val SHOOTING_STAR_MAX_DELAY_MS = 10_000L
private const val STUDY_MIN_DELAY_MS = 18_000L
private const val STUDY_MAX_DELAY_MS = 26_000L

/**
 * Pink gradient sky with static tiny white stars and an occasional lifecycle-aware shooting star.
 * Zero continuous idle animation: pauses completely when screen turns off or app moves to background.
 * During Study Mode, shooting stars become calmer and less frequent.
 */
@Composable
fun ShootingStarsSky(
    modifier: Modifier = Modifier,
    studyMode: Boolean = false
) {
    val stars = remember { generateDeterministicStars(count = 58, seed = 20270101L) }

    Box(modifier = modifier.fillMaxSize()) {
        // Static sky + stars layer (drawn once, zero per-frame battery cost)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    0.00f to KumkumColors.SkyDeepRose,
                    0.34f to KumkumColors.SkyRose,
                    0.64f to KumkumColors.SkyWarmPink,
                    0.85f to KumkumColors.SkyPetalPink,
                    1.00f to KumkumColors.SkySoftBlush
                )
            )

            // Soft horizon glow behind the dock area
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x40FFF7FA),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.90f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.90f),
                radius = size.width * 0.72f
            )

            stars.forEach { star ->
                val center = Offset(size.width * star.xFraction, size.height * star.yFraction)
                val radiusPx = star.radiusDp * density
                if (star.hasGlow) {
                    drawCircle(
                        color = KumkumColors.StarWhite.copy(alpha = star.alpha * 0.28f),
                        radius = radiusPx * 2.8f,
                        center = center
                    )
                }
                drawCircle(
                    color = KumkumColors.StarWhite.copy(alpha = star.alpha),
                    radius = radiusPx,
                    center = center
                )
            }
        }

        // Isolated shooting star leaf so animating it never recomposes the home grid or clock
        ShootingStarLayer(studyMode = studyMode, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun ShootingStarLayer(
    studyMode: Boolean,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val progress = remember { Animatable(0f) }
    var activeSpec by remember { mutableStateOf<ShootingStarSpec?>(null) }

    LaunchedEffect(lifecycleOwner, studyMode) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            try {
                while (true) {
                    val waitMs = if (studyMode) {
                        Random.nextLong(STUDY_MIN_DELAY_MS, STUDY_MAX_DELAY_MS + 1L)
                    } else {
                        Random.nextLong(SHOOTING_STAR_MIN_DELAY_MS, SHOOTING_STAR_MAX_DELAY_MS + 1L)
                    }
                    delay(waitMs)

                    activeSpec = nextShootingStar()
                    progress.snapTo(0f)
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = SHOOTING_STAR_DURATION_MS,
                            easing = LinearEasing
                        )
                    )
                    activeSpec = null
                    progress.snapTo(0f)
                }
            } finally {
                activeSpec = null
                progress.snapTo(0f)
            }
        }
    }

    Canvas(modifier = modifier) {
        val spec = activeSpec ?: return@Canvas
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas

        // Smooth fade-in then long gentle fade-out (softer in Study Mode)
        val studyDim = if (studyMode) 0.55f else 1f
        val opacity = when {
            t < 0.16f -> t / 0.16f
            t > 0.72f -> ((1f - t) / 0.28f).coerceIn(0f, 1f)
            else -> 1f
        } * studyDim

        val travelPx = size.width * spec.lengthFraction
        val tailPx = size.width * spec.tailLengthFraction
        val dirX = cos(spec.angleRad)
        val dirY = sin(spec.angleRad)

        val headX = size.width * spec.startXFraction + dirX * travelPx * t
        val headY = size.height * spec.startYFraction + dirY * travelPx * t
        val visibleTail = tailPx * (0.45f + 0.55f * (1f - (t - 0.5f).let { it * it } * 2f).coerceIn(0f, 1f))
        val tailX = headX - dirX * visibleTail
        val tailY = headY - dirY * visibleTail

        val head = Offset(headX, headY)
        val tail = Offset(tailX, tailY)

        // Outer soft pink glow trail
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    KumkumColors.StarBlush.copy(alpha = 0.26f * opacity),
                    KumkumColors.StarWhite.copy(alpha = 0.55f * opacity)
                ),
                start = tail,
                end = head
            ),
            start = tail,
            end = head,
            strokeWidth = 4.2f * density,
            cap = StrokeCap.Round
        )

        // Crisp bright white core trail
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    KumkumColors.StarWhite.copy(alpha = 0.35f * opacity),
                    KumkumColors.StarWhite.copy(alpha = 0.95f * opacity)
                ),
                start = tail,
                end = head
            ),
            start = tail,
            end = head,
            strokeWidth = 1.6f * density,
            cap = StrokeCap.Round
        )

        // Luminous star head
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    KumkumColors.StarWhite.copy(alpha = 0.98f * opacity),
                    KumkumColors.StarBlush.copy(alpha = 0.42f * opacity),
                    Color.Transparent
                ),
                center = head,
                radius = 7.5f * density
            ),
            radius = 7.5f * density,
            center = head
        )
    }
}

private fun nextShootingStar(): ShootingStarSpec {
    // Streak diagonally either top-right -> lower-left or top-left -> lower-right
    val goRight = Random.nextBoolean()
    val startX = if (goRight) Random.nextFloat() * 0.45f + 0.08f else Random.nextFloat() * 0.42f + 0.50f
    val startY = Random.nextFloat() * 0.26f + 0.06f
    val degrees = if (goRight) {
        Random.nextFloat() * 10f + 26f // 26..36 deg downward-right
    } else {
        Random.nextFloat() * 10f + 144f // 144..154 deg downward-left
    }
    val angleRad = Math.toRadians(degrees.toDouble()).toFloat()
    return ShootingStarSpec(
        startXFraction = startX,
        startYFraction = startY,
        angleRad = angleRad,
        lengthFraction = Random.nextFloat() * 0.14f + 0.36f,
        tailLengthFraction = Random.nextFloat() * 0.08f + 0.22f
    )
}

private fun generateDeterministicStars(count: Int, seed: Long): List<StarPoint> {
    val rng = Random(seed)
    return List(count) { index ->
        // Bias vertical distribution toward the upper rose sky while keeping subtle sparkles lower down
        val rawY = rng.nextFloat()
        val yFraction = (rawY * rawY * 0.72f) + 0.025f
        val xFraction = rng.nextFloat() * 0.94f + 0.03f
        val isBright = index % 8 == 0
        val radiusDp = if (isBright) rng.nextFloat() * 0.55f + 1.25f else rng.nextFloat() * 0.65f + 0.55f
        val fadeByHeight = (1f - yFraction * 0.7f).coerceIn(0.35f, 1f)
        val baseAlpha = if (isBright) rng.nextFloat() * 0.22f + 0.68f else rng.nextFloat() * 0.38f + 0.26f
        StarPoint(
            xFraction = xFraction,
            yFraction = yFraction,
            radiusDp = radiusDp,
            alpha = (baseAlpha * fadeByHeight).coerceIn(0.18f, 0.92f),
            hasGlow = isBright
        )
    }
}
