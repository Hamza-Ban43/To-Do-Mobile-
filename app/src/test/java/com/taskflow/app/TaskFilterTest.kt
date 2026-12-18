package com.taskflow.app

import com.taskflow.app.data.local.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskFilterTest {

    private val sampleTasks = listOf(
        TaskEntity(id = 1, title = "Task 1", priority = "Low", isCompleted = false, dueDate = 1000L),
        TaskEntity(id = 2, title = "Task 2", priority = "High", isCompleted = true, dueDate = 500L),
        TaskEntity(id = 3, title = "Task 3", priority = "Medium", isCompleted = false, dueDate = 2000L)
    )

    @Test
    fun testFilterAll() {
        val selectedFilter = "All"
        val filtered = when (selectedFilter) {
            "Pending" -> sampleTasks.filter { !it.isCompleted }
            "Completed" -> sampleTasks.filter { it.isCompleted }
            else -> sampleTasks
        }
        assertEquals(3, filtered.size)
    }

    @Test
    fun testFilterPending() {
        val selectedFilter = "Pending"
        val filtered = when (selectedFilter) {
            "Pending" -> sampleTasks.filter { !it.isCompleted }
            "Completed" -> sampleTasks.filter { it.isCompleted }
            else -> sampleTasks
        }
        assertEquals(2, filtered.size)
        assertEquals(listOf(1, 3), filtered.map { it.id })
    }

    @Test
    fun testFilterCompleted() {
        val selectedFilter = "Completed"
        val filtered = when (selectedFilter) {
            "Pending" -> sampleTasks.filter { !it.isCompleted }
            "Completed" -> sampleTasks.filter { it.isCompleted }
            else -> sampleTasks
        }
        assertEquals(1, filtered.size)
        assertEquals(2, filtered[0].id)
    }

    @Test
    fun testSortByPriority() {
        val sorted = sampleTasks.sortedWith(
            compareBy {
                when (it.priority) {
                    "High" -> 1
                    "Medium" -> 2
                    else -> 3
                }
            }
        )
        // High (Task 2), Medium (Task 3), Low (Task 1)
        assertEquals(listOf(2, 3, 1), sorted.map { it.id })
    }

    @Test
    fun testSortByDate() {
        val sorted = sampleTasks.sortedBy { it.dueDate ?: Long.MAX_VALUE }
        // Due dates: 500 (Task 2), 1000 (Task 1), 2000 (Task 3)
        assertEquals(listOf(2, 1, 3), sorted.map { it.id })
    }
}
