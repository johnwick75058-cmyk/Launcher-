package com.kumkum.home.data

import com.kumkum.home.model.AppEntry

data class DockCandidates(
    val phonePackage: String? = null,
    val messagesPackage: String? = null,
    val cameraPackage: String? = null,
    val whatsAppPackages: List<String> = listOf("com.whatsapp", "com.whatsapp.w4b")
)

object DockResolver {
    private val phoneFallbacks = listOf(
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.android.dialer",
        "com.android.phone",
        "com.oneplus.dialer",
        "com.oplus.dialer"
    )

    private val messagesFallbacks = listOf(
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.mms",
        "com.oneplus.mms",
        "com.oplus.mms"
    )

    private val cameraFallbacks = listOf(
        "com.google.android.GoogleCamera",
        "com.sec.android.app.camera",
        "com.android.camera2",
        "com.android.camera",
        "com.oneplus.camera",
        "com.oplus.camera",
        "com.oppo.camera",
        "com.miui.camera"
    )

    /**
     * Resolves up to 4 dock slots in order: Phone, Messages, Camera, WhatsApp (if installed).
     */
    fun resolveDockApps(
        allApps: List<AppEntry>,
        candidates: DockCandidates
    ): List<AppEntry> {
        if (allApps.isEmpty()) return emptyList()
        val pickedKeys = LinkedHashSet<String>()
        val result = ArrayList<AppEntry>(4)

        fun pickFirst(preferredPackage: String?, fallbackPackages: List<String>) {
            val match = findMatchingApp(allApps, preferredPackage, fallbackPackages, pickedKeys)
            if (match != null) {
                pickedKeys.add(match.componentKey)
                result.add(match)
            }
        }

        pickFirst(candidates.phonePackage, phoneFallbacks)
        pickFirst(candidates.messagesPackage, messagesFallbacks)
        pickFirst(candidates.cameraPackage, cameraFallbacks)
        pickFirst(null, candidates.whatsAppPackages)

        return result
    }

    private fun findMatchingApp(
        allApps: List<AppEntry>,
        preferredPackage: String?,
        fallbackPackages: List<String>,
        alreadyPicked: Set<String>
    ): AppEntry? {
        if (!preferredPackage.isNullOrBlank() && preferredPackage != "android") {
            allApps.firstOrNull {
                it.packageName == preferredPackage && it.componentKey !in alreadyPicked
            }?.let { return it }
        }
        for (pkg in fallbackPackages) {
            allApps.firstOrNull {
                it.packageName == pkg && it.componentKey !in alreadyPicked
            }?.let { return it }
        }
        return null
    }

    private val instagramFallbacks = listOf("com.instagram.android", "com.instagram.lite")
    private val youTubeFallbacks = listOf("com.google.android.youtube")
    private val spotifyFallbacks = listOf("com.spotify.music")
    private val galleryFallbacks = listOf(
        "com.sec.android.gallery3d",
        "com.google.android.apps.photos",
        "com.miui.gallery",
        "com.oneplus.gallery",
        "com.coloros.gallery3d"
    )

    fun resolveHomeGridApps(
        allApps: List<AppEntry>,
        dockApps: List<AppEntry>
    ): List<AppEntry> {
        if (dockApps.isEmpty()) return allApps
        val dockKeys = dockApps.mapTo(HashSet()) { it.componentKey }
        return allApps.filterNot { it.componentKey in dockKeys }
    }

    /**
     * Resolves the curated first-run home page apps (excluding apps already placed in the dock):
     * Phone, Messages, Camera, WhatsApp, Instagram, YouTube, Spotify, Gallery.
     */
    fun resolveFirstRunHomeGridApps(
        allApps: List<AppEntry>,
        dockApps: List<AppEntry>,
        candidates: DockCandidates
    ): List<AppEntry> {
        if (allApps.isEmpty()) return emptyList()
        val pickedKeys = dockApps.mapTo(LinkedHashSet()) { it.componentKey }
        val result = ArrayList<AppEntry>(8)

        fun pickFirst(preferredPackage: String?, fallbacks: List<String>) {
            val match = findMatchingApp(allApps, preferredPackage, fallbacks, pickedKeys)
            if (match != null) {
                pickedKeys.add(match.componentKey)
                result.add(match)
            }
        }

        pickFirst(candidates.phonePackage, phoneFallbacks)
        pickFirst(candidates.messagesPackage, messagesFallbacks)
        pickFirst(candidates.cameraPackage, cameraFallbacks)
        pickFirst(null, candidates.whatsAppPackages)
        pickFirst(null, instagramFallbacks)
        pickFirst(null, youTubeFallbacks)
        pickFirst(null, spotifyFallbacks)
        pickFirst(null, galleryFallbacks)

        return result
    }

    fun filterApps(apps: List<AppEntry>, query: String): List<AppEntry> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return apps
        val lowered = trimmed.lowercase()
        return apps.filter { it.label.lowercase().contains(lowered) }
    }

    fun paginateApps(apps: List<AppEntry>, pageSize: Int): List<List<AppEntry>> {
        if (pageSize <= 0 || apps.isEmpty()) return listOf(emptyList())
        return apps.chunked(pageSize)
    }
}
