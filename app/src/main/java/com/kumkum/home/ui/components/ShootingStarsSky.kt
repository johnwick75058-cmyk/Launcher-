package com.kumkum.home.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.kumkum.home.ui.theme.KumkumColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.max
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
 * Single-Canvas pink shooting-stars sky (#7A1E42 -> #F9D3E0).
 * Static gradient + star field are baked once into an ImageBitmap (and a downscaled
 * blurred copy populates BackdropBlurCache for every frosted glass surface).
 * Only the moving shooting star animates; pauses automatically when screen is off,
 * app is in background, or user is swiping pages.
 */
@Composable
fun ShootingStarsSky(
    modifier: Modifier = Modifier,
    studyMode: Boolean = false,
    isPaging: Boolean = false
) {
    val density = LocalDensity.current.density
    val lifecycleOwner = LocalLifecycleOwner.current
    val stars = remember { generateDeterministicStars(count = 58, seed = 20270101L) }

    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var staticSkyBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    // Bake static sky + stars once per screen size and refresh the static blurred glass snapshot
    LaunchedEffect(viewSize) {
        if (viewSize.width <= 0 || viewSize.height <= 0) return@LaunchedEffect
        val (skyImg, blurredImg) = withContext(Dispatchers.Default) {
            val fullW = viewSize.width
            val fullH = viewSize.height
            val fullBmp = renderStaticSkyBitmap(fullW, fullH, density, stars)

            val smallW = max(120, fullW / 6)
            val smallH = max(240, fullH / 6)
            val scaled = Bitmap.createScaledBitmap(fullBmp, smallW, smallH, true)
            val blurred = BackdropBlurCache.boxBlurBitmap(scaled, radius = 6)
            val blurredImage = BackdropBlurCache.toImageBitmapAndRecycle(scaled, blurred)
            fullBmp.asImageBitmap() to blurredImage
        }
        staticSkyBitmap = skyImg
        BackdropBlurCache.update(blurredImg, viewSize.width, viewSize.height)
    }

    val progress = remember { Animatable(0f) }
    var activeSpec by remember { mutableStateOf<ShootingStarSpec?>(null) }

    // Pause shooting stars during page swipe, screen off, or background
    LaunchedEffect(lifecycleOwner, studyMode, isPaging) {
        if (isPaging) {
            activeSpec = null
            progress.snapTo(0f)
            return@LaunchedEffect
        }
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

    // Single Canvas layer for sky, static star field, and active shooting star
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { newSize ->
                if (newSize.width > 0 && newSize.height > 0 && newSize != viewSize) {
                    viewSize = newSize
                }
            }
    ) {
        val cachedSky = staticSkyBitmap
        if (cachedSky != null) {
            drawImage(
                image = cachedSky,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    0.00f to KumkumColors.SkyDeepRose,
                    0.34f to KumkumColors.SkyRose,
                    0.64f to KumkumColors.SkyWarmPink,
                    0.85f to KumkumColors.SkyPetalPink,
                    1.00f to KumkumColors.SkySoftBlush
                )
            )
        }

        val spec = activeSpec ?: return@Canvas
        val t = progress.value
        if (t <= 0f || t >= 1f || isPaging) return@Canvas

        val studyDim = if (studyMode) 0.50f else 1f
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
        val head = Offset(headX, headY)
        val tail = Offset(headX - dirX * visibleTail, headY - dirY * visibleTail)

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

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    KumkumColors.StarWhite.copy(alpha = 0.35f * opacity),
                    KumkumColors.StarWhite.copy(alpha = 0.96f * opacity)
                ),
                start = tail,
                end = head
            ),
            start = tail,
            end = head,
            strokeWidth = 1.6f * density,
            cap = StrokeCap.Round
        )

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

private fun renderStaticSkyBitmap(
    width: Int,
    height: Int,
    density: Float,
    stars: List<StarPoint>
): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.shader = LinearGradient(
        0f, 0f, 0f, height.toFloat(),
        intArrayOf(
            KumkumColors.SkyDeepRose.toArgb(),
            KumkumColors.SkyRose.toArgb(),
            KumkumColors.SkyWarmPink.toArgb(),
            KumkumColors.SkyPetalPink.toArgb(),
            KumkumColors.SkySoftBlush.toArgb()
        ),
        floatArrayOf(0f, 0.34f, 0.64f, 0.85f, 1f),
        Shader.TileMode.CLAMP
    )
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

    // Soft horizon ambient glow behind dock
    val glowRadius = width * 0.72f
    val glowX = width * 0.5f
    val glowY = height * 0.90f
    paint.shader = RadialGradient(
        glowX, glowY, glowRadius,
        intArrayOf(Color(0x45FFF0F5).toArgb(), Color.Transparent.toArgb()),
        null,
        Shader.TileMode.CLAMP
    )
    canvas.drawCircle(glowX, glowY, glowRadius, paint)
    paint.shader = null

    for (star in stars) {
        val cx = width * star.xFraction
        val cy = height * star.yFraction
        val radiusPx = star.radiusDp * density
        if (star.hasGlow) {
            paint.color = KumkumColors.StarWhite.copy(alpha = star.alpha * 0.28f).toArgb()
            canvas.drawCircle(cx, cy, radiusPx * 2.8f, paint)
        }
        paint.color = KumkumColors.StarWhite.copy(alpha = star.alpha).toArgb()
        canvas.drawCircle(cx, cy, radiusPx, paint)
    }
    return bmp
}

private fun nextShootingStar(): ShootingStarSpec {
    val goRight = Random.nextBoolean()
    val startX = if (goRight) Random.nextFloat() * 0.45f + 0.08f else Random.nextFloat() * 0.42f + 0.50f
    val startY = Random.nextFloat() * 0.26f + 0.06f
    val degrees = if (goRight) {
        Random.nextFloat() * 10f + 26f
    } else {
        Random.nextFloat() * 10f + 144f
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
    return List(count) { idx ->
        val topWeighted = rng.nextFloat().let { it * it } * 0.88f + 0.03f
        StarPoint(
            xFraction = rng.nextFloat() * 0.94f + 0.03f,
            yFraction = topWeighted,
            radiusDp = rng.nextFloat() * 1.1f + 0.6f,
            alpha = rng.nextFloat() * 0.48f + 0.42f,
            hasGlow = idx % 5 == 0
        )
    }
}
