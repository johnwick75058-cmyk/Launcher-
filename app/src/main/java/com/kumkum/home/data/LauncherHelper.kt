package com.kumkum.home.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.kumkum.home.model.AppEntry

object LauncherHelper {

    fun isDefaultLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = resolveActivityCompat(context.packageManager, intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    /**
     * Opens Android's default home-app settings screen with safe fallbacks across Android OEMs.
     */
    fun openDefaultHomeSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        return startFirstAvailable(context, candidates)
    }

    fun launchApp(context: Context, app: AppEntry): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        return startSafe(context, intent)
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, intent)
    }

    fun openUninstallPrompt(context: Context, packageName: String): Boolean {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, intent)
    }

    fun openWallpaperPicker(context: Context, chooserTitle: String): Boolean {
        val wallpaperIntent = Intent(Intent.ACTION_SET_WALLPAPER)
        val chooser = Intent.createChooser(wallpaperIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, chooser) || startSafe(context, wallpaperIntent.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun resolveDockCandidates(packageManager: PackageManager): DockCandidates {
        val phonePkg = resolvePackageName(
            packageManager,
            Intent(Intent.ACTION_DIAL)
        )
        val messagesPkg = resolvePackageName(
            packageManager,
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)
        ) ?: resolvePackageName(
            packageManager,
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
        )
        val cameraPkg = resolvePackageName(
            packageManager,
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        ) ?: resolvePackageName(
            packageManager,
            Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        )
        return DockCandidates(
            phonePackage = phonePkg,
            messagesPackage = messagesPkg,
            cameraPackage = cameraPkg
        )
    }

    private fun startFirstAvailable(context: Context, intents: List<Intent>): Boolean {
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (startSafe(context, intent)) return true
        }
        return false
    }

    private fun startSafe(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun resolvePackageName(packageManager: PackageManager, intent: Intent): String? {
        val info = resolveActivityCompat(packageManager, intent, PackageManager.MATCH_DEFAULT_ONLY)
        val pkg = info?.activityInfo?.packageName
        return pkg?.takeIf { it.isNotBlank() && it != "android" }
    }

    @Suppress("DEPRECATION")
    private fun resolveActivityCompat(
        packageManager: PackageManager,
        intent: Intent,
        flags: Int
    ): ResolveInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(flags.toLong()))
        } else {
            packageManager.resolveActivity(intent, flags)
        }
    }
}
