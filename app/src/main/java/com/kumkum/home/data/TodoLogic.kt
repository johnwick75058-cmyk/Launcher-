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
                .thenBy { if (it.isDone) (it.completedAt ?: it.createdAt) else it.createdAt }
        )
    }

    fun addTask(items: List<TodoItem>, rawText: String, nowMillis: Long): List<TodoItem> {
        val text = rawText.trim()
        if (text.isEmpty()) return items
        val next = items + TodoItem(
            id = UUID.randomUUID().toString(),
            text = text,
            isDone = false,
            createdAt = nowMillis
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
        return items.filterNot { it.id == id }
    }

    fun remainingCount(items: List<TodoItem>): Int {
        return items.count { !it.isDone }
    }
}
