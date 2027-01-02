package com.kumkum.home.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.kumkum.home.model.LiveWallpaperType
import com.kumkum.home.ui.theme.KumkumColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarPoint(val x: Float, val y: Float, val rDp: Float, val alpha: Float, val glow: Boolean)
private data class PetalSpec(val x: Float, val phase: Float, val speed: Float, val sizeDp: Float, val sway: Float, val rotOffset: Float)
private data class CloudSpec(val y: Float, val widthFrac: Float, val heightFrac: Float, val phase: Float, val speed: Float, val alpha: Float)
private data class HeartBubbleSpec(val x: Float, val phase: Float, val speed: Float, val sizeDp: Float, val alpha: Float)
private data class ShootingStarState(val startX: Float, val startY: Float, val angleRad: Float, val lengthFrac: Float, val tailFrac: Float, val startedSec: Float)

/**
 * Renders the 6 built-in minimal pink live wallpapers plus optional Gallery Photo.
 * - Gentle, slow, smooth sine/ease-out motion (zero LinearEasing animations).
 * - Pauses strictly when screen off or another app is open (repeatOnLifecycle STARTED).
 * - Shifts subtly with horizontal parallax during page swipes (wallpaper static otherwise).
 * - Supports isPreview = true for lightweight static thumbnails in the picker.
 */
@Composable
fun ShootingStarsSky(
    modifier: Modifier = Modifier,
    wallpaperType: LiveWallpaperType = LiveWallpaperType.DEFAULT,
    customWallpaperBitmap: ImageBitmap? = null,
    studyMode: Boolean = false,
    isPaging: Boolean = false,
    parallaxFraction: Float = 0f,
    isPreview: Boolean = false
) {
    val density = LocalDensity.current.density
    val lifecycleOwner = LocalLifecycleOwner.current

    val stars = remember { generateStars(58, 20270101L) }
    val petals = remember { generatePetals(9, 20270107L) }
    val clouds = remember { generateClouds(5, 20270109L) }
    val hearts = remember { generateHeartBubbles(8, 20270111L) }

    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var bakedStarSky by remember { mutableStateOf<ImageBitmap?>(null) }

    // Pre-bake static deep-rose star field only when Shooting Stars is active
    LaunchedEffect(viewSize, wallpaperType) {
        if (wallpaperType != LiveWallpaperType.SHOOTING_STARS) {
            bakedStarSky = null
            return@LaunchedEffect
        }
        if (viewSize.width <= 0 || viewSize.height <= 0) return@LaunchedEffect
        bakedStarSky = withContext(Dispatchers.Default) {
            renderStaticStarSky(viewSize.width, viewSize.height, density, stars).asImageBitmap()
        }
    }

    // Gentle low-overhead clock driven by frame nanos only while live & visible & not paging
    var timeSec by remember { mutableFloatStateOf(if (isPreview) 4.2f else 0f) }
    var shootingStar by remember { mutableStateOf<ShootingStarState?>(null) }
    var nextStarAtSec by remember { mutableFloatStateOf(if (isPreview) 999f else 5.5f) }

    LaunchedEffect(lifecycleOwner, wallpaperType, studyMode, isPaging, isPreview) {
        if (isPreview || wallpaperType == LiveWallpaperType.CUSTOM_PHOTO || isPaging) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { nanos ->
                    if (lastNanos == 0L) {
                        lastNanos = nanos
                    } else {
                        val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                        lastNanos = nanos
                        val rate = if (studyMode) 0.55f else 1f
                        timeSec += dt * rate

                        if (wallpaperType == LiveWallpaperType.SHOOTING_STARS) {
                            val current = shootingStar
                            if (current == null && timeSec >= nextStarAtSec) {
                                shootingStar = spawnShootingStar(timeSec)
                            } else if (current != null && (timeSec - current.startedSec) >= 0.90f) {
                                shootingStar = null
                                val delaySec = if (studyMode) {
                                    Random.nextFloat() * 8f + 18f
                                } else {
                                    Random.nextFloat() * 4f + 6f
                                }
                                nextStarAtSec = timeSec + delaySec
                            }
                        }
                    }
                }
            }
        }
    }

    val parallaxShiftX = -(parallaxFraction * 36f * density)

    Box(modifier = modifier.fillMaxSize()) {
        if (wallpaperType == LiveWallpaperType.CUSTOM_PHOTO && customWallpaperBitmap != null) {
            Image(
                bitmap = customWallpaperBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        translationX = parallaxShiftX
                    }
            )
            // Soft subtle rose veil so white icons & clock stay crisp on bright photos
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (studyMode) 0.34f else 0.20f }
            ) {
                drawRect(Color(0xFF4A1028))
            }
            return@Box
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { newSize ->
                    if (newSize.width > 0 && newSize.height > 0 && newSize != viewSize) {
                        viewSize = newSize
                    }
                }
        ) {
            when (wallpaperType) {
                LiveWallpaperType.BLUSH_GRADIENT, LiveWallpaperType.CUSTOM_PHOTO -> {
                    // Slow breathing pink gradient (smooth sine shift, no harsh motion)
                    val breath = (sin(timeSec * 0.42f) * 0.5f + 0.5f)
                    val topColor = lerpColor(Color(0xFF7A1E42), Color(0xFF932852), breath)
                    val midColor = lerpColor(Color(0xFFBF5680), Color(0xFFD57299), breath)
                    val botColor = lerpColor(Color(0xFFF4BFD2), Color(0xFFFBE1EA), breath)
                    drawRect(
                        Brush.verticalGradient(
                            0.00f to topColor,
                            0.46f to midColor,
                            1.00f to botColor
                        )
                    )
                    // Subtle parallax glow lobe
                    val lobeX = size.width * (0.50f + 0.14f * sin(timeSec * 0.28f)) + parallaxShiftX * 0.6f
                    val lobeY = size.height * (0.28f + 0.05f * cos(timeSec * 0.24f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x36FFFFFF), Color.Transparent),
                            center = Offset(lobeX, lobeY),
                            radius = size.maxDimension * 0.58f
                        ),
                        radius = size.maxDimension * 0.58f,
                        center = Offset(lobeX, lobeY)
                    )
                }

                LiveWallpaperType.ROSE_PETALS -> {
                    drawRect(
                        Brush.verticalGradient(
                            0.00f to Color(0xFF84224A),
                            0.52f to Color(0xFFD27196),
                            1.00f to Color(0xFFFADCE7)
                        )
                    )
                    for (petal in petals) {
                        val rawY = ((petal.phase + timeSec * petal.speed) % 1.24f) - 0.12f
                        val swayX = sin(timeSec * 0.85f + petal.phase * 9f) * petal.sway
                        val cx = size.width * petal.x + swayX * size.width * 0.08f + parallaxShiftX * 0.45f
                        val cy = size.height * rawY
                        val pSize = petal.sizeDp * density
                        val angle = petal.rotOffset + sin(timeSec * 0.7f + petal.phase * 5f) * 26f
                        rotate(degrees = angle, pivot = Offset(cx, cy)) {
                            val path = Path().apply {
                                moveTo(cx, cy - pSize)
                                cubicTo(cx + pSize * 0.85f, cy - pSize * 0.3f, cx + pSize * 0.7f, cy + pSize * 0.8f, cx, cy + pSize)
                                cubicTo(cx - pSize * 0.7f, cy + pSize * 0.8f, cx - pSize * 0.85f, cy - pSize * 0.3f, cx, cy - pSize)
                                close()
                            }
                            drawPath(path, Color(0x58FFE8F0))
                        }
                    }
                }

                LiveWallpaperType.SHOOTING_STARS -> {
                    val cached = bakedStarSky
                    if (cached != null) {
                        drawImage(
                            image = cached,
                            dstOffset = IntOffset((parallaxShiftX * 0.35f).toInt(), 0),
                            dstSize = IntSize(size.width.toInt(), size.height.toInt())
                        )
                    } else {
                        drawRect(
                            Brush.verticalGradient(
                                0.00f to KumkumColors.SkyDeepRose,
                                0.36f to KumkumColors.SkyRose,
                                0.68f to KumkumColors.SkyWarmPink,
                                1.00f to KumkumColors.SkySoftBlush
                            )
                        )
                    }
                    val active = shootingStar
                    if (active != null && !isPaging) {
                        val rawT = ((timeSec - active.startedSec) / 0.90f).coerceIn(0f, 1f)
                        // Ease-out cubic for natural shooting-star deceleration (no linear!)
                        val easedT = 1f - (1f - rawT) * (1f - rawT) * (1f - rawT)
                        val dim = if (studyMode) 0.50f else 1f
                        val alpha = sin(rawT * PI.toFloat()).coerceIn(0f, 1f) * dim
                        val travel = size.width * active.lengthFrac
                        val tailLen = size.width * active.tailFrac
                        val dx = cos(active.angleRad)
                        val dy = sin(active.angleRad)
                        val head = Offset(
                            size.width * active.startX + dx * travel * easedT,
                            size.height * active.startY + dy * travel * easedT
                        )
                        val tail = Offset(head.x - dx * tailLen * (0.4f + 0.6f * (1f - rawT)), head.y - dy * tailLen * (0.4f + 0.6f * (1f - rawT)))
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(Color.Transparent, Color(0x88FFE6F0).copy(alpha = 0.5f * alpha), Color.White.copy(alpha = 0.95f * alpha)),
                                start = tail,
                                end = head
                            ),
                            start = tail,
                            end = head,
                            strokeWidth = 2.0f * density,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.92f * alpha),
                            radius = 2.6f * density,
                            center = head
                        )
                    }
                }

                LiveWallpaperType.PINK_CLOUDS -> {
                    drawRect(
                        Brush.verticalGradient(
                            0.00f to Color(0xFF932D58),
                            0.50f to Color(0xFFD884A6),
                            1.00f to Color(0xFFFBE1EA)
                        )
                    )
                    for (cloud in clouds) {
                        val drift = ((cloud.phase + timeSec * cloud.speed) % 1.45f) - 0.22f
                        val cx = size.width * drift + parallaxShiftX * 0.5f
                        val cy = size.height * cloud.y
                        val rx = size.width * cloud.widthFrac
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFF2F7).copy(alpha = cloud.alpha),
                                    Color(0xFFFFDCEB).copy(alpha = cloud.alpha * 0.45f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = rx
                            ),
                            radius = rx,
                            center = Offset(cx, cy)
                        )
                    }
                }

                LiveWallpaperType.HEART_BUBBLES -> {
                    drawRect(
                        Brush.verticalGradient(
                            0.00f to Color(0xFF7D1F45),
                            0.48f to Color(0xFFCA668C),
                            1.00f to Color(0xFFF9D5E2)
                        )
                    )
                    for (bubble in hearts) {
                        val raw = ((bubble.phase + timeSec * bubble.speed) % 1.18f)
                        val y = size.height * (1.08f - raw)
                        val sway = sin(timeSec * 0.55f + bubble.phase * 11f) * 14f * density
                        val x = size.width * bubble.x + sway + parallaxShiftX * 0.4f
                        val fade = sin((raw / 1.18f).coerceIn(0f, 1f) * PI.toFloat()).coerceIn(0f, 1f)
                        drawMinimalHeart(
                            center = Offset(x, y),
                            sizePx = bubble.sizeDp * density,
                            color = Color.White.copy(alpha = bubble.alpha * fade)
                        )
                    }
                }

                LiveWallpaperType.MINIMAL_LINES -> {
                    drawRect(
                        Brush.verticalGradient(
                            0.00f to Color(0xFF9C355E),
                            0.50f to Color(0xFFDC8EAD),
                            1.00f to Color(0xFFFBE6EE)
                        )
                    )
                    val sway = sin(timeSec * 0.22f) * 10f * density
                    val strokePx = 1.dp.toPx()
                    for (i in 0..4) {
                        val baseY = size.height * (0.16f + i * 0.16f)
                        val offsetX = parallaxShiftX * (0.25f + i * 0.05f)
                        val path = Path().apply {
                            moveTo(-40f + offsetX, baseY + sway * (if (i % 2 == 0) 1f else -1f))
                            cubicTo(
                                size.width * 0.28f + offsetX, baseY - 38f * density + sway,
                                size.width * 0.72f + offsetX, baseY + 42f * density - sway,
                                size.width + 40f + offsetX, baseY - 8f * density
                            )
                        }
                        drawPath(
                            path = path,
                            color = Color.White.copy(alpha = 0.22f - i * 0.02f),
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawMinimalHeart(center: Offset, sizePx: Float, color: Color) {
    val half = sizePx / 2f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.78f)
        cubicTo(
            center.x - sizePx * 0.85f, center.y + half * 0.15f,
            center.x - sizePx * 0.72f, center.y - half * 0.78f,
            center.x, center.y - half * 0.22f
        )
        cubicTo(
            center.x + sizePx * 0.72f, center.y - half * 0.78f,
            center.x + sizePx * 0.85f, center.y + half * 0.15f,
            center.x, center.y + half * 0.78f
        )
        close()
    }
    drawPath(path, color)
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c
    )
}

private fun renderStaticStarSky(width: Int, height: Int, density: Float, stars: List<StarPoint>): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(
        0f, 0f, 0f, height.toFloat(),
        intArrayOf(
            KumkumColors.SkyDeepRose.toArgb(),
            KumkumColors.SkyRose.toArgb(),
            KumkumColors.SkyWarmPink.toArgb(),
            KumkumColors.SkySoftBlush.toArgb()
        ),
        floatArrayOf(0f, 0.36f, 0.68f, 1f),
        Shader.TileMode.CLAMP
    )
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    paint.shader = RadialGradient(
        width * 0.5f, height * 0.9f, width * 0.72f,
        intArrayOf(Color(0x30FFF0F5).toArgb(), Color.Transparent.toArgb()),
        null, Shader.TileMode.CLAMP
    )
    canvas.drawCircle(width * 0.5f, height * 0.9f, width * 0.72f, paint)
    paint.shader = null
    for (s in stars) {
        val cx = width * s.x
        val cy = height * s.y
        val r = s.rDp * density
        if (s.glow) {
            paint.color = Color.White.copy(alpha = s.alpha * 0.25f).toArgb()
            canvas.drawCircle(cx, cy, r * 2.5f, paint)
        }
        paint.color = Color.White.copy(alpha = s.alpha).toArgb()
        canvas.drawCircle(cx, cy, r, paint)
    }
    return bmp
}

private fun spawnShootingStar(nowSec: Float): ShootingStarState {
    val goRight = Random.nextBoolean()
    val startX = if (goRight) Random.nextFloat() * 0.42f + 0.08f else Random.nextFloat() * 0.40f + 0.52f
    val startY = Random.nextFloat() * 0.24f + 0.06f
    val deg = if (goRight) Random.nextFloat() * 10f + 26f else Random.nextFloat() * 10f + 144f
    return ShootingStarState(
        startX = startX,
        startY = startY,
        angleRad = Math.toRadians(deg.toDouble()).toFloat(),
        lengthFrac = Random.nextFloat() * 0.14f + 0.36f,
        tailFrac = Random.nextFloat() * 0.08f + 0.22f,
        startedSec = nowSec
    )
}

private fun generateStars(count: Int, seed: Long): List<StarPoint> {
    val rng = Random(seed)
    return List(count) { idx ->
        StarPoint(
            x = rng.nextFloat() * 0.94f + 0.03f,
            y = rng.nextFloat().let { it * it } * 0.88f + 0.03f,
            rDp = rng.nextFloat() * 1.0f + 0.6f,
            alpha = rng.nextFloat() * 0.48f + 0.40f,
            glow = idx % 5 == 0
        )
    }
}

private fun generatePetals(count: Int, seed: Long): List<PetalSpec> {
    val rng = Random(seed)
    return List(count) {
        PetalSpec(
            x = rng.nextFloat() * 0.90f + 0.05f,
            phase = rng.nextFloat() * 1.24f,
            speed = rng.nextFloat() * 0.025f + 0.022f,
            sizeDp = rng.nextFloat() * 4.5f + 6.5f,
            sway = rng.nextFloat() * 0.6f + 0.4f,
            rotOffset = rng.nextFloat() * 360f
        )
    }
}

private fun generateClouds(count: Int, seed: Long): List<CloudSpec> {
    val rng = Random(seed)
    return List(count) { idx ->
        CloudSpec(
            y = 0.14f + idx * 0.16f + rng.nextFloat() * 0.05f,
            widthFrac = rng.nextFloat() * 0.28f + 0.42f,
            heightFrac = rng.nextFloat() * 0.12f + 0.18f,
            phase = rng.nextFloat() * 1.45f,
            speed = rng.nextFloat() * 0.012f + 0.008f,
            alpha = rng.nextFloat() * 0.14f + 0.14f
        )
    }
}

private fun generateHeartBubbles(count: Int, seed: Long): List<HeartBubbleSpec> {
    val rng = Random(seed)
    return List(count) {
        HeartBubbleSpec(
            x = rng.nextFloat() * 0.86f + 0.07f,
            phase = rng.nextFloat() * 1.18f,
            speed = rng.nextFloat() * 0.018f + 0.016f,
            sizeDp = rng.nextFloat() * 10f + 12f,
            alpha = rng.nextFloat() * 0.16f + 0.16f
        )
    }
}
