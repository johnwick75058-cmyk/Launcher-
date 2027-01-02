package com.kumkum.home

import android.content.pm.ApplicationInfo
import com.kumkum.home.data.AppCategory
import com.kumkum.home.data.AppLibraryCategorizer
import com.kumkum.home.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLibraryCategorizerTest {

    @Test
    fun classifiesCommonAppsAndFallsBackToOther() {
        assertEquals(AppCategory.SOCIAL, AppLibraryCategorizer.classifyApp(AppEntry("WhatsApp", "com.whatsapp", "a")))
        assertEquals(AppCategory.SOCIAL, AppLibraryCategorizer.classifyApp(AppEntry("Instagram", "com.instagram.android", "a")))
        assertEquals(AppCategory.MUSIC, AppLibraryCategorizer.classifyApp(AppEntry("Spotify", "com.spotify.music", "a")))
        assertEquals(AppCategory.MUSIC, AppLibraryCategorizer.classifyApp(AppEntry("YT Music", "com.google.android.apps.youtube.music", "a")))
        assertEquals(AppCategory.STUDY, AppLibraryCategorizer.classifyApp(AppEntry("Duolingo", "com.duolingo", "a")))
        assertEquals(AppCategory.SHOPPING, AppLibraryCategorizer.classifyApp(AppEntry("Amazon", "in.amazon.mShop.android.shopping", "a")))
        assertEquals(AppCategory.PRODUCTIVITY_FINANCE, AppLibraryCategorizer.classifyApp(AppEntry("PhonePe", "com.phonepe.app", "a")))
        assertEquals(AppCategory.GAMES, AppLibraryCategorizer.classifyApp(AppEntry("Custom Game", "com.example.foo", "a", category = ApplicationInfo.CATEGORY_GAME)))
        assertEquals(AppCategory.OTHER, AppLibraryCategorizer.classifyApp(AppEntry("Mystery Tool", "com.example.unknownapp", "a")))
    }

    @Test
    fun buildsOrderedNonEmptySectionsWithSuggestionsAndRecentlyAdded() {
        val whatsapp = AppEntry("WhatsApp", "com.whatsapp", "a", firstInstallTime = 100L)
        val spotify = AppEntry("Spotify", "com.spotify.music", "b", firstInstallTime = 500L)
        val mystery = AppEntry("Mystery", "com.example.x", "c", firstInstallTime = 300L)
        val apps = listOf(whatsapp, spotify, mystery)

        val sections = AppLibraryCategorizer.buildSections(
            allApps = apps,
            launchCounts = mapOf(whatsapp.componentKey to 12, spotify.componentKey to 4)
        )

        val order = sections.map { it.category }
        assertEquals(
            listOf(
                AppCategory.SUGGESTIONS,
                AppCategory.RECENTLY_ADDED,
                AppCategory.SOCIAL,
                AppCategory.MUSIC,
                AppCategory.OTHER
            ),
            order
        )
        assertEquals(whatsapp.componentKey, sections[0].apps.first().componentKey)
        assertEquals(spotify.componentKey, sections[1].apps.first().componentKey)
        assertFalse(AppCategory.GAMES in order)
        assertTrue(sections.any { it.category == AppCategory.OTHER && it.apps.single().componentKey == mystery.componentKey })
    }

    @Test
    fun alwaysFillsSuggestionsUpToSevenEvenWithoutLaunches() {
        val apps = listOf(
            AppEntry("App 1", "com.example.one", "a", firstInstallTime = 100L),
            AppEntry("App 2", "com.example.two", "a", firstInstallTime = 200L),
            AppEntry("Spotify", "com.spotify.music", "a", firstInstallTime = 300L),
            AppEntry("WhatsApp", "com.whatsapp", "a", firstInstallTime = 400L),
            AppEntry("Instagram", "com.instagram.android", "a", firstInstallTime = 500L),
            AppEntry("YouTube", "com.google.android.youtube", "a", firstInstallTime = 600L),
            AppEntry("Camera", "com.sec.android.app.camera", "a", firstInstallTime = 700L),
            AppEntry("Phone", "com.samsung.android.dialer", "a", firstInstallTime = 800L),
            AppEntry("Calculator", "com.google.android.calculator", "a", firstInstallTime = 900L)
        )
        val sections = AppLibraryCategorizer.buildSections(apps, emptyMap())
        assertEquals(AppCategory.SUGGESTIONS, sections.first().category)
        assertTrue(sections.first().apps.size >= 7)
        assertEquals("com.samsung.android.dialer", sections.first().apps.first().packageName)
    }
}
