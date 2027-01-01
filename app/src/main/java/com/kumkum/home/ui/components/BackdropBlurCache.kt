package com.kumkum.home.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Holds the single pre-rendered static blurred sky snapshot sampled by every GlassContainer.
 * Refreshed only when screen size or theme changes — zero per-frame GPU blur recalculation.
 */
object BackdropBlurCache {
    @Volatile
    var blurredSky: ImageBitmap? = null
        private set

    @Volatile
    var screenWidthPx: Float = 1f
        private set

    @Volatile
    var screenHeightPx: Float = 1f
        private set

    // Monotonic version bumped only on resize / theme refresh (not during paging or animations).
    var version by mutableIntStateOf(0)
        private set

    fun update(bitmap: ImageBitmap, widthPx: Int, heightPx: Int) {
        blurredSky = bitmap
        screenWidthPx = widthPx.toFloat().coerceAtLeast(1f)
        screenHeightPx = heightPx.toFloat().coerceAtLeast(1f)
        version++
    }

    /**
     * Fast two-pass separable box blur on a small (~1/6 res) ARGB_8888 bitmap.
     * Runs once off the UI thread so every glass card/dock/menu draws a true frosted slice
     * in a single cheap blit on Android 8 through Android 16+.
     */
    fun boxBlurBitmap(source: Bitmap, radius: Int = 6): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        val tmp = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        repeat(2) {
            blurHorizontal(pixels, tmp, w, h, radius)
            blurVertical(tmp, pixels, w, h, radius)
        }

        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun blurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val window = r * 2 + 1
        for (y in 0 until h) {
            val rowOffset = y * w
            var aSum = 0; var rSum = 0; var gSum = 0; var bSum = 0
            for (i in -r..r) {
                val c = src[rowOffset + i.coerceIn(0, w - 1)]
                aSum += (c ushr 24) and 0xFF
                rSum += (c ushr 16) and 0xFF
                gSum += (c ushr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (x in 0 until w) {
                dst[rowOffset + x] =
                    ((aSum / window) shl 24) or
                        ((rSum / window) shl 16) or
                        ((gSum / window) shl 8) or
                        (bSum / window)
                val outC = src[rowOffset + (x - r).coerceIn(0, w - 1)]
                val inC = src[rowOffset + (x + r + 1).coerceIn(0, w - 1)]
                aSum += ((inC ushr 24) and 0xFF) - ((outC ushr 24) and 0xFF)
                rSum += ((inC ushr 16) and 0xFF) - ((outC ushr 16) and 0xFF)
                gSum += ((inC ushr 8) and 0xFF) - ((outC ushr 8) and 0xFF)
                bSum += (inC and 0xFF) - (outC and 0xFF)
            }
        }
    }

    private fun blurVertical(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val window = r * 2 + 1
        for (x in 0 until w) {
            var aSum = 0; var rSum = 0; var gSum = 0; var bSum = 0
            for (i in -r..r) {
                val c = src[i.coerceIn(0, h - 1) * w + x]
                aSum += (c ushr 24) and 0xFF
                rSum += (c ushr 16) and 0xFF
                gSum += (c ushr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (y in 0 until h) {
                dst[y * w + x] =
                    ((aSum / window) shl 24) or
                        ((rSum / window) shl 16) or
                        ((gSum / window) shl 8) or
                        (bSum / window)
                val outC = src[(y - r).coerceIn(0, h - 1) * w + x]
                val inC = src[(y + r + 1).coerceIn(0, h - 1) * w + x]
                aSum += ((inC ushr 24) and 0xFF) - ((outC ushr 24) and 0xFF)
                rSum += ((inC ushr 16) and 0xFF) - ((outC ushr 16) and 0xFF)
                gSum += ((inC ushr 8) and 0xFF) - ((outC ushr 8) and 0xFF)
                bSum += (inC and 0xFF) - (outC and 0xFF)
            }
        }
    }

    fun toImageBitmapAndRecycle(raw: Bitmap, blurred: Bitmap): ImageBitmap {
        val out = blurred.asImageBitmap()
        if (raw !== blurred) raw.recycle()
        return out
    }
}
