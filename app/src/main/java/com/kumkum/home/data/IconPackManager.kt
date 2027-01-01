package com.kumkum.home.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.IconPackInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParserFactory
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

/**
 * Discovers installed ADW/Nova-compatible icon packs, parses appfilter.xml/drawable.xml,
 * and resolves icon drawables safely off the UI thread.
 */
class IconPackManager(context: Context) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val ownPackage = appContext.packageName

    private val loadedPacks = ConcurrentHashMap<String, LoadedPack>()

    private data class LoadedPack(
        val resources: Resources,
        val filter: ParsedAppFilter
    )

    suspend fun discoverIconPacks(): List<IconPackInfo> = withContext(Dispatchers.IO) {
        val intents = listOf(
            Intent("org.adw.launcher.THEMES"),
            Intent("org.adw.launcher.icons.ACTION_PICK_ICON"),
            Intent("com.novalauncher.THEME"),
            Intent("com.teslacoilsw.launcher.THEME"),
            Intent("com.anddoes.launcher.THEME"),
            Intent("com.dlto.atom.launcher.THEME"),
            Intent("com.gau.go.launcherex.theme"),
            Intent(Intent.ACTION_MAIN).addCategory("com.anddoes.launcher.THEME"),
            Intent(Intent.ACTION_MAIN).addCategory("com.teslacoilsw.launcher.THEME"),
            Intent(Intent.ACTION_MAIN).addCategory("com.fede.launcher.THEME_ICONPACK")
        )

        val unique = LinkedHashMap<String, IconPackInfo>()
        for (intent in intents) {
            val matches = queryIntentActivitiesCompat(intent)
            for (info in matches) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == ownPackage || pkg in unique) continue
                val label = try {
                    val appInfo = getApplicationInfoCompat(pkg)
                    packageManager.getApplicationLabel(appInfo)?.toString()?.trim()
                } catch (_: Exception) {
                    null
                }.orEmpty().ifEmpty { pkg }
                unique[pkg] = IconPackInfo(packageName = pkg, label = label)
            }
        }
        unique.values.sortedBy { it.label.lowercase() }
    }

    fun isPackInstalled(packPackage: String): Boolean {
        if (packPackage.isBlank()) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packPackage, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packPackage, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun invalidatePack(packPackage: String) {
        loadedPacks.remove(packPackage)
    }

    suspend fun getDrawableNames(packPackage: String): List<String> = withContext(Dispatchers.IO) {
        if (packPackage.isBlank()) return@withContext emptyList()
        ensurePackLoaded(packPackage)?.filter?.drawableNames.orEmpty()
    }

    suspend fun getPackIconCount(packPackage: String): Int = withContext(Dispatchers.IO) {
        ensurePackLoaded(packPackage)?.filter?.drawableNames?.size ?: 0
    }

    suspend fun resolveAppDrawable(app: AppEntry, packPackage: String): Drawable? =
        withContext(Dispatchers.IO) {
            if (packPackage.isBlank()) return@withContext null
            val loaded = ensurePackLoaded(packPackage) ?: return@withContext null
            val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
            val drawableName = loaded.filter.lookupDrawable(
                componentKey = app.componentKey,
                packageName = app.packageName,
                dayOfMonth = dayOfMonth
            ) ?: return@withContext null
            loadDrawableFromResources(loaded.resources, packPackage, drawableName)
        }

    suspend fun loadPackDrawable(packPackage: String, drawableName: String): Drawable? =
        withContext(Dispatchers.IO) {
            if (packPackage.isBlank() || drawableName.isBlank()) return@withContext null
            val loaded = ensurePackLoaded(packPackage) ?: return@withContext null
            loadDrawableFromResources(loaded.resources, packPackage, drawableName)
        }

    private fun ensurePackLoaded(packPackage: String): LoadedPack? {
        loadedPacks[packPackage]?.let { return it }
        if (!isPackInstalled(packPackage)) return null

        val resources = try {
            packageManager.getResourcesForApplication(packPackage)
        } catch (_: PackageManager.NameNotFoundException) {
            return null
        }

        val builder = AppFilterBuilder()
        parseXmlOrAsset(resources, packPackage, "appfilter") { parser ->
            AppFilterParser.parseAppFilter(parser, builder)
        }
        // Merge drawable.xml so alternate pack icons appear in the single-icon picker
        parseXmlOrAsset(resources, packPackage, "drawable") { parser ->
            AppFilterParser.parseDrawableList(parser, builder)
        }

        val loaded = LoadedPack(resources = resources, filter = builder.build())
        loadedPacks[packPackage] = loaded
        return loaded
    }

    @SuppressLint("DiscouragedApi")
    private fun parseXmlOrAsset(
        resources: Resources,
        packPackage: String,
        name: String,
        consume: (org.xmlpull.v1.XmlPullParser) -> Unit
    ) {
        val xmlResId = resources.getIdentifier(name, "xml", packPackage)
        if (xmlResId != 0) {
            try {
                resources.getXml(xmlResId).use { parser ->
                    consume(parser)
                }
                return
            } catch (_: Exception) {
                // Fall back to assets/<name>.xml below
            }
        }

        try {
            resources.assets.open("$name.xml").use { input ->
                val factory = XmlPullParserFactory.newInstance()
                val parser = factory.newPullParser()
                parser.setInput(input, "UTF-8")
                consume(parser)
            }
        } catch (_: Exception) {
            // Optional XML not bundled by this pack
        }
    }

    @SuppressLint("DiscouragedApi")
    private fun loadDrawableFromResources(
        resources: Resources,
        packPackage: String,
        drawableName: String
    ): Drawable? {
        val drawableId = resources.getIdentifier(drawableName, "drawable", packPackage)
            .takeIf { it != 0 }
            ?: resources.getIdentifier(drawableName, "mipmap", packPackage)
        if (drawableId == 0) return null
        return try {
            ResourcesCompat.getDrawable(resources, drawableId, null)
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun queryIntentActivitiesCompat(intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }
    }

    @Suppress("DEPRECATION")
    private fun getApplicationInfoCompat(pkg: String) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            packageManager.getApplicationInfo(pkg, 0)
        }
}
