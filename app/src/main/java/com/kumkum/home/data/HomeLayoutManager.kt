package com.kumkum.home.data

import com.kumkum.home.model.AppEntry
import com.kumkum.home.model.LauncherLayoutState

/**
 * Pure layout engine for home pages, dock slots, drag-and-drop rearrangement,
 * page visibility toggles, and Add/Remove from home without uninstalling.
 */
object HomeLayoutManager {
    const val MAX_DOCK_SLOTS = 4

    fun reconcile(
        saved: LauncherLayoutState?,
        allApps: List<AppEntry>,
        dockCandidates: DockCandidates,
        pageSize: Int
    ): LauncherLayoutState {
        val safePageSize = pageSize.coerceAtLeast(4)
        val validKeys = allApps.mapTo(HashSet()) { it.componentKey }

        if (saved == null) {
            val dockApps = DockResolver.resolveDockApps(allApps, dockCandidates)
            val curatedGrid = DockResolver.resolveFirstRunHomeGridApps(allApps, dockApps, dockCandidates)
            val placedDockKeys = dockApps.map { it.componentKey }.take(MAX_DOCK_SLOTS)

            val page0Keys = if (curatedGrid.isNotEmpty()) {
                curatedGrid.map { it.componentKey }.take(safePageSize)
            } else {
                // Fallback when none of the curated apps are installed (e.g. blank emulator)
                DockResolver.resolveHomeGridApps(allApps, dockApps)
                    .map { it.componentKey }
                    .take(safePageSize)
            }

            val placedOnHome = HashSet<String>().apply {
                addAll(placedDockKeys)
                addAll(page0Keys)
            }
            val offHomeKeys = allApps.map { it.componentKey }
                .filterTo(LinkedHashSet()) { it !in placedOnHome }

            return LauncherLayoutState(
                dockKeys = placedDockKeys,
                pages = listOf(page0Keys),
                hiddenPageIndices = emptySet(),
                removedKeys = offHomeKeys
            )
        }

        val seen = HashSet<String>()
        val dockKeys = saved.dockKeys
            .filter { it in validKeys && seen.add(it) }
            .take(MAX_DOCK_SLOTS)

        val pages = saved.pages.map { page ->
            page.filter { it in validKeys && seen.add(it) }.toMutableList()
        }.toMutableList()

        if (pages.isEmpty()) {
            pages.add(mutableListOf())
        }

        val removedKeys = saved.removedKeys.filterTo(LinkedHashSet()) { it in validKeys && it !in seen }
        val newKeys = allApps.map { it.componentKey }.filter { it !in seen && it !in removedKeys }

        for (newKey in newKeys) {
            val targetPage = pages.firstOrNull { it.size < safePageSize }
            if (targetPage != null) {
                targetPage.add(newKey)
            } else {
                pages.add(mutableListOf(newKey))
            }
        }

        val normalizedHidden = saved.hiddenPageIndices
            .filter { it in pages.indices }
            .toMutableSet()
        // Never leave all pages hidden
        if (normalizedHidden.size >= pages.size) {
            normalizedHidden.remove(0)
        }

        val normalizedWidgets = saved.widgets.map { w ->
            w.copy(pageIndex = w.pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0)))
        }

        return LauncherLayoutState(
            dockKeys = dockKeys,
            pages = pages,
            hiddenPageIndices = normalizedHidden,
            removedKeys = removedKeys,
            widgets = normalizedWidgets
        )
    }

    fun isOnHome(state: LauncherLayoutState, componentKey: String): Boolean {
        return componentKey in state.dockKeys || state.pages.any { componentKey in it }
    }

    fun removeFromHome(state: LauncherLayoutState, componentKey: String): LauncherLayoutState {
        val updatedDock = state.dockKeys.filterNot { it == componentKey }
        val updatedPages = state.pages.map { page -> page.filterNot { it == componentKey } }
            .ifEmpty { listOf(emptyList()) }
        val updatedRemoved = state.removedKeys + componentKey
        return state.copy(
            dockKeys = updatedDock,
            pages = updatedPages,
            removedKeys = updatedRemoved
        )
    }

    fun addToHome(
        state: LauncherLayoutState,
        componentKey: String,
        pageSize: Int
    ): LauncherLayoutState {
        if (isOnHome(state, componentKey)) {
            return state.copy(removedKeys = state.removedKeys - componentKey)
        }
        val safePageSize = pageSize.coerceAtLeast(4)
        val mutablePages = state.pages.map { it.toMutableList() }.toMutableList()
        if (mutablePages.isEmpty()) mutablePages.add(mutableListOf())

        val visibleIndices = visiblePageIndices(state)
        val targetIndex = visibleIndices.firstOrNull { mutablePages[it].size < safePageSize }
            ?: mutablePages.indices.firstOrNull { mutablePages[it].size < safePageSize }

        if (targetIndex != null) {
            mutablePages[targetIndex].add(componentKey)
        } else {
            mutablePages.add(mutableListOf(componentKey))
        }

        return state.copy(
            pages = mutablePages,
            removedKeys = state.removedKeys - componentKey
        )
    }

    /**
     * Adds an app directly to [targetPageIndex] (falling back to next available page if full).
     */
    fun addToHomeOnPage(
        state: LauncherLayoutState,
        componentKey: String,
        targetPageIndex: Int,
        pageSize: Int
    ): LauncherLayoutState {
        if (isOnHome(state, componentKey)) {
            return state.copy(removedKeys = state.removedKeys - componentKey)
        }
        val safePageSize = pageSize.coerceAtLeast(4)
        val mutablePages = state.pages.map { it.toMutableList() }.toMutableList()
        while (mutablePages.size <= targetPageIndex) {
            mutablePages.add(mutableListOf())
        }
        val preferred = mutablePages[targetPageIndex]
        if (preferred.size < safePageSize) {
            preferred.add(componentKey)
        } else {
            val nextOpen = mutablePages.indices.firstOrNull { mutablePages[it].size < safePageSize }
            if (nextOpen != null) {
                mutablePages[nextOpen].add(componentKey)
            } else {
                mutablePages.add(mutableListOf(componentKey))
            }
        }
        return state.copy(
            pages = mutablePages,
            removedKeys = state.removedKeys - componentKey
        )
    }

    /**
     * Moves a dragged icon (from a grid page OR from the dock) into [targetPageIndex]/[targetSlotIndex].
     * Shifts icons aside cleanly and overflows extra items onto the next page if needed.
     */
    fun moveIconToGridSlot(
        state: LauncherLayoutState,
        draggedKey: String,
        targetPageIndex: Int,
        targetSlotIndex: Int,
        pageSize: Int
    ): LauncherLayoutState {
        val safePageSize = pageSize.coerceAtLeast(4)
        val mutableDock = state.dockKeys.toMutableList()
        val mutablePages = state.pages.map { it.toMutableList() }.toMutableList()
        while (mutablePages.size <= targetPageIndex) {
            mutablePages.add(mutableListOf())
        }

        // Remove from original location first
        val wasInDock = mutableDock.remove(draggedKey)
        if (!wasInDock) {
            mutablePages.forEach { it.remove(draggedKey) }
        }

        val targetPage = mutablePages[targetPageIndex]
        val clampedIndex = targetSlotIndex.coerceIn(0, targetPage.size)
        targetPage.add(clampedIndex, draggedKey)

        // Cascade overflow forward to keep every page within pageSize
        var idx = targetPageIndex
        while (idx < mutablePages.size) {
            while (mutablePages[idx].size > safePageSize) {
                val overflow = mutablePages[idx].removeAt(mutablePages[idx].lastIndex)
                if (idx + 1 >= mutablePages.size) {
                    mutablePages.add(mutableListOf(overflow))
                } else {
                    mutablePages[idx + 1].add(0, overflow)
                }
            }
            idx++
        }

        return state.copy(
            dockKeys = mutableDock,
            pages = mutablePages,
            removedKeys = state.removedKeys - draggedKey
        )
    }

    /**
     * Drops any home/dock icon into [targetDockSlot].
     * Swaps cleanly with the previous dock occupant so no icon is lost.
     */
    fun dropIconOntoDockSlot(
        state: LauncherLayoutState,
        draggedKey: String,
        targetDockSlot: Int,
        maxSlots: Int = MAX_DOCK_SLOTS
    ): LauncherLayoutState {
        val mutableDock = state.dockKeys.toMutableList()
        val mutablePages = state.pages.map { it.toMutableList() }.toMutableList()
        val existingDockIndex = mutableDock.indexOf(draggedKey)

        if (existingDockIndex >= 0) {
            val clampedTarget = targetDockSlot.coerceIn(0, mutableDock.lastIndex)
            if (clampedTarget != existingDockIndex) {
                val temp = mutableDock[clampedTarget]
                mutableDock[clampedTarget] = draggedKey
                mutableDock[existingDockIndex] = temp
            }
            return state.copy(dockKeys = mutableDock)
        }

        // Remove dragged app from its source grid page while remembering exact coordinates
        var sourcePageIdx = -1
        var sourceItemIdx = -1
        for (p in mutablePages.indices) {
            val pos = mutablePages[p].indexOf(draggedKey)
            if (pos >= 0) {
                sourcePageIdx = p
                sourceItemIdx = pos
                mutablePages[p].removeAt(pos)
                break
            }
        }

        if (targetDockSlot in mutableDock.indices) {
            val displaced = mutableDock[targetDockSlot]
            mutableDock[targetDockSlot] = draggedKey
            if (sourcePageIdx >= 0) {
                val insertAt = sourceItemIdx.coerceIn(0, mutablePages[sourcePageIdx].size)
                mutablePages[sourcePageIdx].add(insertAt, displaced)
            } else {
                if (mutablePages.isEmpty()) mutablePages.add(mutableListOf())
                mutablePages.last().add(displaced)
            }
        } else if (mutableDock.size < maxSlots) {
            mutableDock.add(draggedKey)
        }

        return state.copy(
            dockKeys = mutableDock.take(maxSlots),
            pages = mutablePages,
            removedKeys = state.removedKeys - draggedKey
        )
    }

    /**
     * Toggles visibility of [pageIndex]. Returns null if this would hide the last visible page.
     */
    fun togglePageVisibility(state: LauncherLayoutState, pageIndex: Int): LauncherLayoutState? {
        if (pageIndex !in state.pages.indices) return state
        val hidden = state.hiddenPageIndices.toMutableSet()
        if (pageIndex in hidden) {
            hidden.remove(pageIndex)
        } else {
            val currentlyVisible = state.pages.indices.count { it !in hidden }
            if (currentlyVisible <= 1) return null
            hidden.add(pageIndex)
        }
        return state.copy(hiddenPageIndices = hidden)
    }

    fun visiblePageIndices(state: LauncherLayoutState): List<Int> {
        val visible = state.pages.indices.filter { it !in state.hiddenPageIndices }
        return visible.ifEmpty { listOf(0) }
    }

    fun addWidget(state: LauncherLayoutState, widget: com.kumkum.home.model.PlacedWidget): LauncherLayoutState {
        val mutablePages = state.pages.map { it.toMutableList() }.toMutableList()
        while (mutablePages.size <= widget.pageIndex) {
            mutablePages.add(mutableListOf())
        }
        return state.copy(
            pages = mutablePages,
            widgets = state.widgets + widget
        )
    }

    fun removeWidget(state: LauncherLayoutState, widgetId: String): LauncherLayoutState {
        return state.copy(widgets = state.widgets.filterNot { it.id == widgetId })
    }

    fun resizeWidget(
        state: LauncherLayoutState,
        widgetId: String,
        colSpan: Int,
        rowSpan: Int
    ): LauncherLayoutState {
        val updated = state.widgets.map { w ->
            if (w.id == widgetId) {
                val safeCol = colSpan.coerceIn(1, 4)
                val safeRow = rowSpan.coerceIn(1, 5)
                val updatedKind = when (w.kind) {
                    com.kumkum.home.model.WidgetKind.TODO_SMALL,
                    com.kumkum.home.model.WidgetKind.TODO_WIDE,
                    com.kumkum.home.model.WidgetKind.TODO_LARGE,
                    com.kumkum.home.model.WidgetKind.TODO_XLARGE -> when {
                        safeCol >= 3 && safeRow >= 5 -> com.kumkum.home.model.WidgetKind.TODO_XLARGE
                        safeCol >= 3 && safeRow >= 4 -> com.kumkum.home.model.WidgetKind.TODO_LARGE
                        safeCol >= 3 -> com.kumkum.home.model.WidgetKind.TODO_WIDE
                        else -> com.kumkum.home.model.WidgetKind.TODO_SMALL
                    }
                    com.kumkum.home.model.WidgetKind.APP_WIDGET -> w.kind
                }
                w.copy(kind = updatedKind, colSpan = safeCol, rowSpan = safeRow)
            } else {
                w
            }
        }
        return state.copy(widgets = updated)
    }
}
