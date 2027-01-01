package com.kumkum.home

import com.kumkum.home.data.DockCandidates
import com.kumkum.home.data.DockResolver
import com.kumkum.home.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class DockResolverTest {

    private val phone = AppEntry("फ़ोन", "com.google.android.dialer", "Dialer")
    private val messages = AppEntry("संदेश", "com.google.android.apps.messaging", "Messages")
    private val camera = AppEntry("कैमरा", "com.android.camera2", "Camera")
    private val whatsapp = AppEntry("WhatsApp", "com.whatsapp", "Main")
    private val whatsappBiz = AppEntry("WhatsApp Business", "com.whatsapp.w4b", "Main")
    private val calculator = AppEntry("कैलकुलेटर", "com.android.calculator2", "Calc")
    private val music = AppEntry("Music", "com.example.music", "Main")

    @Test
    fun resolvesFourDockSlotsInOrderWhenWhatsAppInstalled() {
        val all = listOf(calculator, music, whatsapp, camera, messages, phone)
        val dock = DockResolver.resolveDockApps(
            allApps = all,
            candidates = DockCandidates(
                phonePackage = phone.packageName,
                messagesPackage = messages.packageName,
                cameraPackage = camera.packageName
            )
        )
        assertEquals(listOf(phone, messages, camera, whatsapp), dock)
    }

    @Test
    fun omitsFourthSlotWhenWhatsAppMissingAndFallsBackToKnownPackages() {
        val all = listOf(calculator, camera, messages, phone)
        val dock = DockResolver.resolveDockApps(all, DockCandidates())
        assertEquals(listOf(phone, messages, camera), dock)
    }

    @Test
    fun fallsBackToWhatsAppBusinessIfMainNotInstalled() {
        val all = listOf(phone, messages, camera, whatsappBiz)
        val dock = DockResolver.resolveDockApps(all, DockCandidates())
        assertEquals(listOf(phone, messages, camera, whatsappBiz), dock)
    }

    @Test
    fun excludesDockAppsFromHomeGridWithoutDroppingOtherApps() {
        val all = listOf(calculator, camera, messages, music, phone, whatsapp)
        val dock = listOf(phone, messages, camera, whatsapp)
        val grid = DockResolver.resolveHomeGridApps(all, dock)
        assertEquals(listOf(calculator, music), grid)
    }

    @Test
    fun filterAppsMatchesCaseInsensitiveHindiAndEnglish() {
        val all = listOf(calculator, camera, music, whatsapp)
        assertEquals(listOf(whatsapp), DockResolver.filterApps(all, "whats"))
        assertEquals(listOf(camera), DockResolver.filterApps(all, "कैम"))
        assertEquals(all, DockResolver.filterApps(all, "   "))
    }

    @Test
    fun paginateAppsAlwaysProducesAtLeastOnePage() {
        assertEquals(listOf(emptyList<AppEntry>()), DockResolver.paginateApps(emptyList(), 12))
        val items = (1..10).map { AppEntry("App $it", "pkg.$it", "Act") }
        val pages = DockResolver.paginateApps(items, 4)
        assertEquals(3, pages.size)
        assertEquals(4, pages[0].size)
        assertEquals(4, pages[1].size)
        assertEquals(2, pages[2].size)
    }
}
