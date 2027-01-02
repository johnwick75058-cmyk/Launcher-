package com.kumkum.home.data

import android.content.pm.ApplicationInfo
import com.kumkum.home.model.AppEntry

enum class AppCategory(val displayName: String) {
    SUGGESTIONS("Suggestions"),
    RECENTLY_ADDED("Recently Added"),
    SOCIAL("Social"),
    UTILITIES("Utilities"),
    PRODUCTIVITY_FINANCE("Productivity & Finance"),
    PHOTO_VIDEO("Photo & Video"),
    MUSIC("Music"),
    STUDY("Study"),
    SHOPPING("Shopping"),
    GAMES("Games"),
    OTHER("Other")
}

data class AppLibrarySection(
    val category: AppCategory,
    val apps: List<AppEntry>
)

/**
 * Pure categorizer for the iPhone-style App Library page.
 * Uses Android ApplicationInfo.category plus curated common/Indian app mappings.
 * Unknown apps always fall into Other so nothing is ever lost; empty sections are hidden.
 */
object AppLibraryCategorizer {

    private val exactSocial = setOf(
        "com.whatsapp", "com.whatsapp.w4b", "com.instagram.android", "org.telegram.messenger",
        "org.telegram.plus", "com.snapchat.android", "com.facebook.katana", "com.facebook.orca",
        "com.facebook.lite", "com.twitter.android", "com.zhiliaoapp.musically", "com.discord",
        "org.thoughtcrime.securesms", "com.linkedin.android", "com.pinterest", "com.reddit.frontpage",
        "com.vansh.hamara_khat", "in.mohalla.sharechat", "com.imo.android.imoim", "com.skype.raider",
        "com.instagram.barcelona", "com.bumble.app", "com.tinder"
    )

    private val exactMusic = setOf(
        "com.spotify.music", "com.google.android.apps.youtube.music", "com.apple.android.music",
        "com.jio.media.jiobeats", "com.gaana", "com.bsbportal.music", "com.soundcloud.android",
        "com.amazon.mp3", "deezer.android.app", "com.pandora.android", "com.shazam.android",
        "com.samsung.android.app.music.chn", "com.sec.android.app.music", "com.miui.player"
    )

    private val exactPhotoVideo = setOf(
        "com.google.android.youtube", "com.netflix.mediaclient", "com.amazon.avod.thirdpartyclient",
        "in.startv.hotstar", "com.jio.jioplay.tv", "com.google.android.apps.photos",
        "com.sec.android.gallery3d", "com.sec.android.app.camera", "com.android.camera",
        "com.android.camera2", "com.lemon.lvoverseas", "com.niksoftware.snapseed",
        "com.adobe.lrmobile", "com.picsart.studio", "com.canva.editor", "com.mxtech.videoplayer.ad",
        "org.videolan.vlc", "com.camerasideas.instashot", "com.miui.gallery"
    )

    private val exactProductivityFinance = setOf(
        "com.phonepe.app", "com.google.android.apps.nbu.paisa.user", "net.one97.paytm",
        "in.org.npci.upiapp", "com.dreamplug.androidapp", "com.amazon.mShop.android.shopping.pay",
        "com.google.android.gm", "com.microsoft.office.outlook", "com.google.android.apps.docs",
        "com.google.android.apps.docs.editors.docs", "com.google.android.apps.docs.editors.sheets",
        "com.google.android.apps.docs.editors.slides", "com.google.android.calendar",
        "com.google.android.keep", "com.samsung.android.app.notes", "notion.id",
        "com.todoist", "com.Slack", "us.zoom.videomeetings", "com.microsoft.teams",
        "com.microsoft.office.word", "com.microsoft.office.excel", "com.adobe.reader",
        "com.google.android.apps.meetings", "com.sbi.lotusintouch", "com.csam.icici.bank.imobile",
        "com.axis.mobile", "com.hdfc.mbanking", "com.snapwork.hdfc", "com.kotak.mobile.banking"
    )

    private val exactShopping = setOf(
        "in.amazon.mShop.android.shopping", "com.amazon.mShop.android.shopping",
        "com.flipkart.android", "com.myntra.android", "com.meesho.supply",
        "com.grofers.customerapp", "com.zeptoconsumerapp", "in.swiggy.android",
        "com.application.zomato", "com.ril.ajio", "com.fsn.nykaa", "com.bigbasket.mobileapp",
        "com.tul.tatacliq", "com.snapdeal.main", "com.ebay.mobile", "com.alibaba.aliexpresshd",
        "com.urbanclap.urbanclap", "com.ikea.kompis"
    )

    private val exactStudy = setOf(
        "com.duolingo", "org.khanacademy.android", "org.coursera.android", "com.udemy.android",
        "com.ichi2.anki", "com.quizlet.quizletandroid", "com.unacademyapp",
        "xyz.penpencil.physicswala", "com.byjus.thelearningapp", "com.linkedin.android.learning",
        "com.google.android.apps.classroom", "com.microblink.photomath", "com.wolfram.android.alpha",
        "com.brainly", "com.toppr.app", "com.merriamwebster", "com.dictionary", "com.chegg",
        "com.amazon.kindle", "com.google.android.apps.books"
    )

    private val exactUtilities = setOf(
        "com.android.settings", "com.samsung.android.dialer", "com.google.android.dialer",
        "com.android.dialer", "com.samsung.android.messaging", "com.google.android.apps.messaging",
        "com.android.mms", "com.android.contacts", "com.samsung.android.app.contacts",
        "com.android.chrome", "com.sec.android.app.sbrowser", "org.mozilla.firefox",
        "com.brave.browser", "com.google.android.apps.maps", "com.sec.android.app.popupcalculator",
        "com.google.android.calculator", "com.sec.android.app.clockpackage",
        "com.google.android.deskclock", "com.google.android.apps.nbu.files",
        "com.sec.android.app.myfiles", "com.android.documentsui", "com.android.vending",
        "com.samsung.android.app.weather", "com.google.android.apps.translate",
        "com.google.android.googlequicksearchbox", "com.uber", "com.olacabs.customer"
    )

    fun classifyApp(app: AppEntry): AppCategory {
        val pkg = app.packageName.lowercase()
        val label = app.label.lowercase()

        when {
            pkg in exactSocial -> return AppCategory.SOCIAL
            pkg in exactMusic -> return AppCategory.MUSIC
            pkg in exactStudy -> return AppCategory.STUDY
            pkg in exactShopping -> return AppCategory.SHOPPING
            pkg in exactPhotoVideo -> return AppCategory.PHOTO_VIDEO
            pkg in exactProductivityFinance -> return AppCategory.PRODUCTIVITY_FINANCE
            pkg in exactUtilities -> return AppCategory.UTILITIES
        }

        // Android platform category fallback (API 26+) before loose keyword heuristics
        when (app.category) {
            ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
            ApplicationInfo.CATEGORY_AUDIO -> return AppCategory.MUSIC
            ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.PHOTO_VIDEO
            ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY_FINANCE
            ApplicationInfo.CATEGORY_MAPS -> return AppCategory.UTILITIES
        }

        // Lightweight keyword heuristics for Indian & common apps without an Android category
        val tokens = pkg.split('.', '_', '-').toSet()
        return when {
            pkg.contains("music") || pkg.contains("audio") || pkg.contains("podcast") ||
                pkg.contains("radio") || pkg.contains("saavn") || label.contains("music") ->
                AppCategory.MUSIC

            "study" in tokens || "learn" in tokens || "learning" in tokens || "edu" in tokens ||
                "school" in tokens || "exam" in tokens || "exams" in tokens || "optom" in tokens ||
                "optometry" in tokens || "ncert" in tokens || "flashcard" in tokens ||
                label.contains("study") || label.contains("classroom") || label.contains("dictionary") ->
                AppCategory.STUDY

            "shop" in tokens || "shopping" in tokens || "mart" in tokens || "grocery" in tokens ||
                "delivery" in tokens || "fashion" in tokens ->
                AppCategory.SHOPPING

            pkg.contains("camera") || pkg.contains("gallery") || pkg.contains("photo") ||
                pkg.contains("video") || pkg.contains("netflix") ->
                AppCategory.PHOTO_VIDEO

            "bank" in tokens || "banking" in tokens || "pay" in tokens || "upi" in tokens ||
                "wallet" in tokens || "finance" in tokens || "notes" in tokens ||
                "mail" in tokens || "office" in tokens || "docs" in tokens ||
                "calendar" in tokens || "pdf" in tokens ->
                AppCategory.PRODUCTIVITY_FINANCE

            "chat" in tokens || "social" in tokens || "messenger" in tokens ||
                pkg.contains("whatsapp") || pkg.contains("telegram") ->
                AppCategory.SOCIAL

            "game" in tokens || "games" in tokens || "puzzle" in tokens || "arcade" in tokens ||
                "clash" in tokens || "pubg" in tokens || "bgmi" in tokens || "ludo" in tokens ||
                "chess" in tokens ->
                AppCategory.GAMES

            "calc" in tokens || "calculator" in tokens || "clock" in tokens || "alarm" in tokens ||
                "weather" in tokens || "files" in tokens || "browser" in tokens ||
                "compass" in tokens || "scanner" in tokens || "torch" in tokens ||
                "flashlight" in tokens || "settings" in tokens || "dialer" in tokens ||
                "contacts" in tokens || "maps" in tokens ->
                AppCategory.UTILITIES

            else -> AppCategory.OTHER
        }
    }

    /**
     * Builds the ordered list of non-empty App Library sections:
     * Suggestions, Recently Added, Social, Utilities, Productivity & Finance,
     * Photo & Video, Music, Study, Shopping, Games, Other.
     */
    fun buildSections(
        allApps: List<AppEntry>,
        launchCounts: Map<String, Int>,
        maxSuggestions: Int = 8,
        maxRecentlyAdded: Int = 8
    ): List<AppLibrarySection> {
        if (allApps.isEmpty()) return emptyList()

        val result = ArrayList<AppLibrarySection>(AppCategory.entries.size)

        // 1. Suggestions (most used first, always filled up to 3 large + 4 mini = 7 apps)
        val suggestionTarget = maxSuggestions.coerceAtLeast(7)
        val priorityPackages = listOf(
            "com.google.android.dialer", "com.samsung.android.dialer",
            "com.google.android.apps.messaging", "com.samsung.android.messaging",
            "com.sec.android.app.camera", "com.google.android.GoogleCamera",
            "com.whatsapp", "com.instagram.android", "com.google.android.youtube",
            "com.spotify.music", "com.sec.android.gallery3d", "com.google.android.apps.photos",
            "com.android.chrome", "com.android.settings"
        )
        val priorityIndex = priorityPackages.withIndex().associate { it.value to it.index }
        val suggested = allApps
            .sortedWith(
                compareByDescending<AppEntry> { launchCounts[it.componentKey] ?: 0 }
                    .thenBy { priorityIndex[it.packageName] ?: Int.MAX_VALUE }
                    .thenBy { it.label.lowercase() }
            )
            .take(suggestionTarget)
        if (suggested.isNotEmpty()) {
            result.add(AppLibrarySection(AppCategory.SUGGESTIONS, suggested))
        }

        // 2. Recently Added (newest installs first)
        val recent = allApps
            .filter { it.firstInstallTime > 0L }
            .sortedByDescending { it.firstInstallTime }
            .take(maxRecentlyAdded)
        if (recent.isNotEmpty()) {
            result.add(AppLibrarySection(AppCategory.RECENTLY_ADDED, recent))
        }

        // 3..11. Category buckets in exact DESIGN order (hide empty)
        val buckets = LinkedHashMap<AppCategory, MutableList<AppEntry>>()
        for (app in allApps) {
            val cat = classifyApp(app)
            buckets.getOrPut(cat) { ArrayList() }.add(app)
        }

        val orderedBuckets = listOf(
            AppCategory.SOCIAL,
            AppCategory.UTILITIES,
            AppCategory.PRODUCTIVITY_FINANCE,
            AppCategory.PHOTO_VIDEO,
            AppCategory.MUSIC,
            AppCategory.STUDY,
            AppCategory.SHOPPING,
            AppCategory.GAMES,
            AppCategory.OTHER
        )
        for (cat in orderedBuckets) {
            val apps = buckets[cat]
            if (!apps.isNullOrEmpty()) {
                result.add(AppLibrarySection(cat, apps))
            }
        }
        return result
    }
}
