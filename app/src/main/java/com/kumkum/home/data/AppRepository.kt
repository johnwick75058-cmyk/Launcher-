package com.kumkum.home.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.kumkum.home.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Loads launchable apps and renders/caches crisp icon bitmaps off the UI thread.
 */
class AppRepository(context: Context) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val ownPackageName = appContext.packageName
    private val iconSizePx = 168

    // Byte-budgeted LRU cache (~24 MB max) to keep icons fast on mid-range phones
    private val iconCache = object : LruCache<String, CachedIcon>(24 * 1024) {
        override fun sizeOf(key: String, value: CachedIcon): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    private data class CachedIcon(
        val imageBitmap: ImageBitmap,
        val byteCount: Int
    )

    suspend fun loadApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolvedList = queryIntentActivitiesCompat(intent)
        val collator = Collator.getInstance(Locale("hi", "IN")).apply {
            strength = Collator.PRIMARY
        }

        val unique = LinkedHashMap<String, AppEntry>(resolvedList.size)
        for (info in resolvedList) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == ownPackageName) continue

            val act = activityInfo.name ?: continue
            val key = "$pkg/$act"
            if (key in unique) continue

            val rawLabel = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
            val label = rawLabel.ifEmpty { pkg }
            unique[key] = AppEntry(
                label = label,
                packageName = pkg,
                activityName = act
            )
        }

        unique.values.sortedWith { a, b ->
            val cmp = collator.compare(a.label, b.label)
            if (cmp != 0) cmp else a.packageName.compareTo(b.packageName)
        }
    }

    suspend fun loadDockCandidates(): DockCandidates = withContext(Dispatchers.IO) {
        LauncherHelper.resolveDockCandidates(packageManager)
    }

    fun getCachedIcon(componentKey: String): ImageBitmap? {
        return iconCache.get(componentKey)?.imageBitmap
    }

    suspend fun loadIcon(app: AppEntry): ImageBitmap? = withContext(Dispatchers.IO) {
        iconCache.get(app.componentKey)?.let { return@withContext it.imageBitmap }

        val drawable = try {
            packageManager.getActivityIcon(ComponentName(app.packageName, app.activityName))
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } ?: return@withContext null

        val bitmap = renderDrawableToBitmap(drawable, iconSizePx)
        val imageBitmap = bitmap.asImageBitmap()
        iconCache.put(app.componentKey, CachedIcon(imageBitmap, bitmap.allocationByteCount))
        imageBitmap
    }

    fun invalidatePackage(packageName: String) {
        val prefix = "$packageName/"
        val snapshot = iconCache.snapshot()
        for (key in snapshot.keys) {
            if (key.startsWith(prefix)) {
                iconCache.remove(key)
            }
        }
    }

    private fun renderDrawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (drawable is AdaptiveIconDrawable) {
            // Adaptive icons use a 108dp canvas with a 72dp visible center zone (1.5x scale).
            val expanded = (sizePx * 1.5f).roundToInt()
            val offset = -((expanded - sizePx) / 2f).roundToInt()
            val bg = drawable.background
            val fg = drawable.foreground
            bg?.let {
                it.setBounds(offset, offset, offset + expanded, offset + expanded)
                it.draw(canvas)
            }
            fg?.let {
                it.setBounds(offset, offset, offset + expanded, offset + expanded)
                it.draw(canvas)
            }
        } else {
            // Preserve aspect ratio with gentle inset for legacy icons inside rounded tiles
            val intrinsicW = drawable.intrinsicWidth
            val intrinsicH = drawable.intrinsicHeight
            if (intrinsicW > 0 && intrinsicH > 0) {
                val maxSide = maxOf(intrinsicW, intrinsicH).toFloat()
                val scale = (sizePx.toFloat() * 0.92f) / maxSide
                val drawW = (intrinsicW * scale).roundToInt()
                val drawH = (intrinsicH * scale).roundToInt()
                val left = (sizePx - drawW) / 2
                val top = (sizePx - drawH) / 2
                drawable.setBounds(left, top, left + drawW, top + drawH)
            } else {
                drawable.setBounds(0, 0, sizePx, sizePx)
            }
            drawable.draw(canvas)
        }

        return bitmap
    }

    @Suppress("DEPRECATION")
    private fun queryIntentActivitiesCompat(intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }
    }
}
