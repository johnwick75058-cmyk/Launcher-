package com.kumkum.home.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.CustomIconSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.Collator
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Loads launchable apps, resolves icon packs & custom gallery overrides, and caches crisp
 * icon bitmaps off the UI thread.
 */
class AppRepository(
    context: Context,
    val iconPackManager: IconPackManager = IconPackManager(context)
) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val ownPackageName = appContext.packageName
    private val iconSizePx = 168
    private val galleryIconSizePx = 192
    private val customIconsDir = File(appContext.filesDir, "custom_icons")

    // Byte-budgeted LRU cache (~36 MB max) covering all app icons and icon pack previews
    private val iconCache = object : LruCache<String, CachedIcon>(36 * 1024) {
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
        val collator = Collator.getInstance(Locale("en", "IN")).apply {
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
            val appCategory = activityInfo.applicationInfo?.category ?: -1
            val installTime = try {
                packageManager.getPackageInfo(pkg, 0).firstInstallTime
            } catch (_: Exception) {
                0L
            }
            unique[key] = AppEntry(
                label = label,
                packageName = pkg,
                activityName = act,
                category = appCategory,
                firstInstallTime = installTime
            )
        }

        unique.values.sortedWith { a, b ->
            val cmp = collator.compare(a.label, b.label)
            if (cmp != 0) cmp else a.packageName.compareTo(b.packageName)
        }
    }

    suspend fun preloadIcons(
        apps: List<AppEntry>,
        activePackPackage: String,
        customIcons: Map<String, CustomIconSpec>
    ) = withContext(Dispatchers.IO) {
        for (app in apps) {
            val custom = customIcons[app.componentKey]
            val key = cacheKeyFor(app, activePackPackage, custom)
            if (iconCache.get(key) == null) {
                loadIcon(app, activePackPackage, custom)
            }
        }
    }

    suspend fun loadDockCandidates(): DockCandidates = withContext(Dispatchers.IO) {
        LauncherHelper.resolveDockCandidates(packageManager)
    }

    fun cacheKeyFor(
        app: AppEntry,
        activePackPackage: String,
        customOverride: CustomIconSpec?
    ): String {
        val source = customOverride?.encode() ?: activePackPackage.ifBlank { "default" }
        return "$source||${app.componentKey}"
    }

    fun getCachedIcon(cacheKey: String): ImageBitmap? {
        return iconCache.get(cacheKey)?.imageBitmap
    }

    suspend fun loadIcon(
        app: AppEntry,
        activePackPackage: String,
        customOverride: CustomIconSpec?
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val cacheKey = cacheKeyFor(app, activePackPackage, customOverride)
        iconCache.get(cacheKey)?.let { return@withContext it.imageBitmap }

        val bitmap: Bitmap? = when (customOverride) {
            is CustomIconSpec.GalleryImage -> loadSquareBitmapFromFile(customOverride.filePath)
            is CustomIconSpec.PackIcon -> {
                val packDrawable = iconPackManager.loadPackDrawable(
                    packPackage = customOverride.packPackage,
                    drawableName = customOverride.drawableName
                )
                packDrawable?.let { renderDrawableToBitmap(it, iconSizePx) }
                    ?: loadOriginalAppBitmap(app)
            }

            null -> {
                val packDrawable = if (activePackPackage.isNotBlank()) {
                    iconPackManager.resolveAppDrawable(app, activePackPackage)
                } else {
                    null
                }
                packDrawable?.let { renderDrawableToBitmap(it, iconSizePx) }
                    ?: loadOriginalAppBitmap(app)
            }
        }

        if (bitmap == null) return@withContext null
        val imageBitmap = bitmap.asImageBitmap()
        iconCache.put(cacheKey, CachedIcon(imageBitmap, bitmap.allocationByteCount))
        imageBitmap
    }

    suspend fun loadPackPreviewIcon(
        packPackage: String,
        drawableName: String
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "preview||$packPackage|$drawableName"
        iconCache.get(cacheKey)?.let { return@withContext it.imageBitmap }
        val drawable = iconPackManager.loadPackDrawable(packPackage, drawableName) ?: return@withContext null
        val bitmap = renderDrawableToBitmap(drawable, 128)
        val imageBitmap = bitmap.asImageBitmap()
        iconCache.put(cacheKey, CachedIcon(imageBitmap, bitmap.allocationByteCount))
        imageBitmap
    }

    /**
     * Copies, safely downscales, center-crops to a square PNG inside app-private storage,
     * so custom gallery icons survive restarts without needing persistent URI permissions.
     */
    suspend fun saveGalleryIcon(uri: Uri, componentKey: String): CustomIconSpec.GalleryImage? =
        withContext(Dispatchers.IO) {
            try {
                if (!customIconsDir.exists()) customIconsDir.mkdirs()
                val decoded = decodeUriBitmap(uri, galleryIconSizePx * 2) ?: return@withContext null
                val cropped = centerCropSquare(decoded, galleryIconSizePx)
                val fileName = "${sha256Short(componentKey)}_${System.currentTimeMillis()}.png"
                val outFile = File(customIconsDir, fileName)
                FileOutputStream(outFile).use { stream ->
                    cropped.compress(Bitmap.CompressFormat.PNG, 95, stream)
                }
                if (cropped !== decoded) decoded.recycle()
                cropped.recycle()
                CustomIconSpec.GalleryImage(outFile.absolutePath)
            } catch (_: Exception) {
                null
            }
        }

    fun deleteGalleryIconFile(filePath: String) {
        try {
            val target = File(filePath)
            val rootCanonical = customIconsDir.canonicalPath
            if (target.canonicalPath.startsWith(rootCanonical) && target.exists()) {
                target.delete()
            }
        } catch (_: Exception) {
            // Best-effort cleanup
        }
    }

    suspend fun saveGalleryWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val decoded = decodeUriBitmap(uri, 1600) ?: return@withContext null
            val outFile = File(appContext.filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
            // Remove older saved custom wallpaper files so storage stays tiny
            appContext.filesDir.listFiles()?.forEach { f ->
                if (f.name.startsWith("custom_wallpaper_") && f.name.endsWith(".jpg")) {
                    f.delete()
                }
            }
            FileOutputStream(outFile).use { stream ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            }
            decoded.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun loadWallpaperBitmap(filePath: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (filePath.isBlank()) return@withContext null
        try {
            val file = File(filePath)
            if (!file.exists()) return@withContext null
            val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return@withContext null
            bmp.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun invalidatePackage(packageName: String) {
        val pkgMarker = "||$packageName/"
        val packMarker = "pack:$packageName|"
        val previewMarker = "preview||$packageName|"
        val snapshot = iconCache.snapshot()
        for (key in snapshot.keys) {
            if (key.contains(pkgMarker) || key.startsWith(packMarker) || key.startsWith(previewMarker)) {
                iconCache.remove(key)
            }
        }
        iconPackManager.invalidatePack(packageName)
    }

    private fun loadOriginalAppBitmap(app: AppEntry): Bitmap? {
        val drawable = try {
            packageManager.getActivityIcon(ComponentName(app.packageName, app.activityName))
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } ?: return null
        return renderDrawableToBitmap(drawable, iconSizePx)
    }

    private fun loadSquareBitmapFromFile(filePath: String): Bitmap? {
        return try {
            val file = File(filePath)
            if (!file.exists()) return null
            val raw = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            if (raw.width == iconSizePx && raw.height == iconSizePx) {
                raw
            } else {
                val cropped = centerCropSquare(raw, iconSizePx)
                if (cropped !== raw) raw.recycle()
                cropped
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeUriBitmap(uri: Uri, targetMaxPx: Int): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(appContext.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val minSide = min(info.size.width, info.size.height)
                if (minSide > targetMaxPx) {
                    val sample = (minSide / targetMaxPx).coerceAtLeast(1)
                    decoder.setTargetSampleSize(sample)
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val minSide = min(bounds.outWidth, bounds.outHeight)
            if (minSide <= 0) return null
            var sampleSize = 1
            while (minSide / (sampleSize * 2) >= targetMaxPx) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }
    }

    private fun centerCropSquare(source: Bitmap, outSize: Int): Bitmap {
        val w = source.width
        val h = source.height
        val side = min(w, h)
        val x = (w - side) / 2
        val y = (h - side) / 2
        val cropped = Bitmap.createBitmap(source, x, y, side, side)
        if (side == outSize) return cropped
        val scaled = Bitmap.createScaledBitmap(cropped, outSize, outSize, true)
        if (scaled !== cropped) cropped.recycle()
        return scaled
    }

    private fun renderDrawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val workDrawable = drawable.constantState?.newDrawable(appContext.resources)?.mutate()
            ?: drawable.mutate()

        if (workDrawable is AdaptiveIconDrawable) {
            // Adaptive icons use a 108dp canvas with a 72dp visible center zone (1.5x scale).
            val expanded = (sizePx * 1.5f).roundToInt()
            val offset = -((expanded - sizePx) / 2f).roundToInt()
            workDrawable.background?.let {
                it.setBounds(offset, offset, offset + expanded, offset + expanded)
                it.draw(canvas)
            }
            workDrawable.foreground?.let {
                it.setBounds(offset, offset, offset + expanded, offset + expanded)
                it.draw(canvas)
            }
        } else {
            val intrinsicW = workDrawable.intrinsicWidth
            val intrinsicH = workDrawable.intrinsicHeight
            if (intrinsicW > 0 && intrinsicH > 0) {
                val maxSide = maxOf(intrinsicW, intrinsicH).toFloat()
                val scale = (sizePx.toFloat() * 0.92f) / maxSide
                val drawW = (intrinsicW * scale).roundToInt()
                val drawH = (intrinsicH * scale).roundToInt()
                val left = (sizePx - drawW) / 2
                val top = (sizePx - drawH) / 2
                workDrawable.setBounds(left, top, left + drawW, top + drawH)
            } else {
                workDrawable.setBounds(0, 0, sizePx, sizePx)
            }
            workDrawable.draw(canvas)
        }

        return bitmap
    }

    private fun sha256Short(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.take(8).joinToString("") { "%02x".format(it) }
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
