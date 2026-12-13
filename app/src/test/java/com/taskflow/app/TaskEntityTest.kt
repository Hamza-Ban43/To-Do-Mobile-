package com.taskflow.app

import com.taskflow.app.data.local.TaskEntity
import org.junit.Assert.*
import org.junit.Test

class TaskEntityTest {

    @Test
    fun defaultPriorityIsMedium() {

        val task = TaskEntity(title = "Study Android")

        assertEquals("Medium", task.priority)
    }

    @Test
    fun defaultCategoryIsPersonal() {

        val task = TaskEntity(title = "Study Android")

        assertEquals("Personal", task.category)
    }

    @Test
    fun newTaskIsNotCompleted() {

        val task = TaskEntity(title = "Study Android")

        assertFalse(task.isCompleted)
    }

    @Test
    fun defaultDueDateIsNull() {

        val task = TaskEntity(title = "Study Android")

        assertNull(task.dueDate)
    }

    @Test
    fun taskCanBeCompleted() {

        val task = TaskEntity(title = "Study Android")

        val completedTask = task.copy(isCompleted = true)

        assertTrue(completedTask.isCompleted)
    }

    @Test
    fun taskPriorityCanBeUpdated() {

        val task = TaskEntity(title = "Study Android")

        val updatedTask = task.copy(priority = "High")

        assertEquals("High", updatedTask.priority)
    }
}