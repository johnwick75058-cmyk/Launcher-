package com.kumkum.home

import com.kumkum.home.data.TodoLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodoLogicTest {

    @Test
    fun addsTasksTrimsWhitespaceAndIgnoresBlankInput() {
        var list = TodoLogic.addTask(emptyList(), "   ", nowMillis = 1L)
        assertTrue(list.isEmpty())

        list = TodoLogic.addTask(list, "  Buy flowers  ", nowMillis = 100L)
        list = TodoLogic.addTask(list, "Revise optics notes", nowMillis = 200L)
        assertEquals(listOf("Buy flowers", "Revise optics notes"), list.map { it.text })
        assertEquals(2, TodoLogic.remainingCount(list))
    }

    @Test
    fun togglingDoneMovesTaskToBottomAndUncheckingRestoresIt() {
        var list = TodoLogic.addTask(emptyList(), "Task A", nowMillis = 10L)
        list = TodoLogic.addTask(list, "Task B", nowMillis = 20L)
        list = TodoLogic.addTask(list, "Task C", nowMillis = 30L)
        val taskAId = list[0].id

        list = TodoLogic.toggleTask(list, taskAId, nowMillis = 100L)
        assertEquals(listOf("Task B", "Task C", "Task A"), list.map { it.text })
        assertTrue(list.last().isDone)
        assertEquals(2, TodoLogic.remainingCount(list))

        // Unchecking puts it back among active tasks ordered by createdAt
        list = TodoLogic.toggleTask(list, taskAId, nowMillis = 200L)
        assertEquals(listOf("Task A", "Task B", "Task C"), list.map { it.text })
        assertFalse(list[0].isDone)
        assertEquals(3, TodoLogic.remainingCount(list))
    }

    @Test
    fun deleteTaskRemovesMatchingItemOnly() {
        var list = TodoLogic.addTask(emptyList(), "Keep", nowMillis = 1L)
        list = TodoLogic.addTask(list, "Delete me", nowMillis = 2L)
        val removed = TodoLogic.deleteTask(list, list[1].id)
        assertEquals(listOf("Keep"), removed.map { it.text })
    }

    @Test
    fun reorderTaskMovesActiveItemsWhileKeepingDoneAtBottom() {
        var list = TodoLogic.addTask(emptyList(), "One", nowMillis = 10L)
        list = TodoLogic.addTask(list, "Two", nowMillis = 20L)
        list = TodoLogic.addTask(list, "Three", nowMillis = 30L)
        list = TodoLogic.addTask(list, "DoneItem", nowMillis = 40L)
        val doneId = list.first { it.text == "DoneItem" }.id
        list = TodoLogic.toggleTask(list, doneId, nowMillis = 50L)

        val threeId = list.first { it.text == "Three" }.id
        val oneId = list.first { it.text == "One" }.id
        val reordered = TodoLogic.reorderTask(list, draggedId = threeId, targetId = oneId)

        assertEquals(listOf("Three", "One", "Two", "DoneItem"), reordered.map { it.text })
        assertTrue(reordered.last().isDone)
    }
}
