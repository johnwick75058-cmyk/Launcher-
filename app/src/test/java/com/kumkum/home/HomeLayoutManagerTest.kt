package com.kumkum.home

import com.kumkum.home.data.DockCandidates
import com.kumkum.home.data.HomeLayoutManager
import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.LauncherLayoutState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLayoutManagerTest {

    private fun app(id: String) = AppEntry(id, "com.example.$id", "Main")

    @Test
    fun reconcileInitializesDockAndPagesAndPreservesRemovedApps() {
        val apps = listOf(app("phone"), app("msg"), app("cam"), app("wa"), app("a"), app("b"), app("c"))
        val candidates = DockCandidates(
            phonePackage = "com.example.phone",
            messagesPackage = "com.example.msg",
            cameraPackage = "com.example.cam"
        )
        val initial = HomeLayoutManager.reconcile(
            saved = null,
            allApps = apps,
            dockCandidates = candidates,
            pageSize = 4
        )
        assertEquals(
            listOf("com.example.phone/Main", "com.example.msg/Main", "com.example.cam/Main"),
            initial.dockKeys
        )
        assertEquals(listOf(listOf("com.example.wa/Main", "com.example.a/Main", "com.example.b/Main", "com.example.c/Main")), initial.pages)

        // Removing an app from home adds it to removedKeys and keeps it off home on next reconcile
        val removed = HomeLayoutManager.removeFromHome(initial, "com.example.b/Main")
        assertFalse(HomeLayoutManager.isOnHome(removed, "com.example.b/Main"))
        val afterRestart = HomeLayoutManager.reconcile(removed, apps, candidates, pageSize = 4)
        assertFalse(HomeLayoutManager.isOnHome(afterRestart, "com.example.b/Main"))

        // Adding back restores it cleanly
        val reAdded = HomeLayoutManager.addToHome(afterRestart, "com.example.b/Main", pageSize = 4)
        assertTrue(HomeLayoutManager.isOnHome(reAdded, "com.example.b/Main"))
    }

    @Test
    fun moveIconRearrangesWithinAndAcrossPagesWithOverflow() {
        val state = LauncherLayoutState(
            dockKeys = listOf("d0", "d1"),
            pages = listOf(
                listOf("a", "b", "c", "d"),
                listOf("e", "f")
            )
        )

        // Same-page reorder
        val reordered = HomeLayoutManager.moveIconToGridSlot(state, "d", targetPageIndex = 0, targetSlotIndex = 0, pageSize = 4)
        assertEquals(listOf("d", "a", "b", "c"), reordered.pages[0])
        assertEquals(listOf("e", "f"), reordered.pages[1])

        // Move across page overflowing last item smoothly
        val movedCross = HomeLayoutManager.moveIconToGridSlot(state, "f", targetPageIndex = 0, targetSlotIndex = 1, pageSize = 4)
        assertEquals(listOf("a", "f", "b", "c"), movedCross.pages[0])
        assertEquals(listOf("d", "e"), movedCross.pages[1])
    }

    @Test
    fun dropIconOntoDockSwapsCleanlyAndNeverLosesApps() {
        val state = LauncherLayoutState(
            dockKeys = listOf("d0", "d1"),
            pages = listOf(listOf("a", "b"))
        )

        // Grid -> occupied dock slot swaps
        val swappedFromGrid = HomeLayoutManager.dropIconOntoDockSlot(state, "b", targetDockSlot = 0)
        assertEquals(listOf("b", "d1"), swappedFromGrid.dockKeys)
        assertEquals(listOf(listOf("a", "d0")), swappedFromGrid.pages)

        // Dock -> dock slot swaps
        val swappedDock = HomeLayoutManager.dropIconOntoDockSlot(state, "d0", targetDockSlot = 1)
        assertEquals(listOf("d1", "d0"), swappedDock.dockKeys)
    }

    @Test
    fun togglePageVisibilityPreventsHidingLastVisiblePage() {
        val state = LauncherLayoutState(
            pages = listOf(listOf("a"), listOf("b"))
        )
        val hideSecond = HomeLayoutManager.togglePageVisibility(state, 1)!!
        assertEquals(listOf(0), HomeLayoutManager.visiblePageIndices(hideSecond))

        // Cannot hide the last remaining visible page
        assertNull(HomeLayoutManager.togglePageVisibility(hideSecond, 0))

        // Can show hidden page again
        val showSecond = HomeLayoutManager.togglePageVisibility(hideSecond, 1)!!
        assertEquals(listOf(0, 1), HomeLayoutManager.visiblePageIndices(showSecond))
    }
}
