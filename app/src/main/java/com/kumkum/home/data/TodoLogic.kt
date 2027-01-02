package com.kumkum.home.data

import com.kumkum.home.model.TodoItem
import java.util.UUID

/**
 * Pure task operations for the built-in To Do widget and Settings > To Do.
 */
object TodoLogic {
    fun sortTasks(items: List<TodoItem>): List<TodoItem> {
        return items.sortedWith(
            compareBy<TodoItem> { if (it.isDone) 1 else 0 }
                .thenBy { if (it.isDone) 0 else it.sortOrder }
                .thenBy { if (it.isDone) (it.completedAt ?: it.createdAt) else it.createdAt }
        )
    }

    fun addTask(items: List<TodoItem>, rawText: String, nowMillis: Long): List<TodoItem> {
        val text = rawText.trim()
        if (text.isEmpty()) return items
        val nextOrder = (items.filter { !it.isDone }.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val next = items + TodoItem(
            id = UUID.randomUUID().toString(),
            text = text,
            isDone = false,
            createdAt = nowMillis,
            sortOrder = nextOrder
        )
        return sortTasks(next)
    }

    fun toggleTask(items: List<TodoItem>, id: String, nowMillis: Long): List<TodoItem> {
        val updated = items.map { item ->
            if (item.id == id) {
                val nowDone = !item.isDone
                item.copy(
                    isDone = nowDone,
                    completedAt = if (nowDone) nowMillis else null
                )
            } else {
                item
            }
        }
        return sortTasks(updated)
    }

    fun deleteTask(items: List<TodoItem>, id: String): List<TodoItem> {
        return sortTasks(items.filterNot { it.id == id })
    }

    /**
     * Reorders an active task to the position of [targetId], normalizing sequential sortOrder.
     * Completed tasks remain faded at the bottom.
     */
    fun reorderTask(items: List<TodoItem>, draggedId: String, targetId: String): List<TodoItem> {
        if (draggedId == targetId) return items
        val sorted = sortTasks(items)
        val active = sorted.filter { !it.isDone }.toMutableList()
        val done = sorted.filter { it.isDone }

        val fromIndex = active.indexOfFirst { it.id == draggedId }
        val toIndex = active.indexOfFirst { it.id == targetId }
        if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return sorted

        val moved = active.removeAt(fromIndex)
        active.add(toIndex, moved)
        val reindexedActive = active.mapIndexed { idx, item -> item.copy(sortOrder = idx) }
        return reindexedActive + done
    }

    fun remainingCount(items: List<TodoItem>): Int {
        return items.count { !it.isDone }
    }
}
