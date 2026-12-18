package com.taskflow.app

import com.taskflow.app.agent.AgentPrompt
import com.taskflow.app.agent.ChatHistory
import com.taskflow.app.agent.GeminiClient
import com.taskflow.app.agent.TaskAgent
import com.taskflow.app.data.local.TaskDao
import com.taskflow.app.data.local.TaskEntity
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

class TaskAgentTest {

    @Mock
    private lateinit var taskDao: TaskDao

    @Mock
    private lateinit var geminiClient: GeminiClient

    @Mock
    private lateinit var chatHistory: ChatHistory

    private lateinit var taskAgent: TaskAgent

    private var mocks: AutoCloseable? = null
    @Before
    fun setUp() = runTest {

        mocks = MockitoAnnotations.openMocks(this@TaskAgentTest)
        taskAgent = TaskAgent(
            taskDao,
            geminiClient,
            chatHistory
        )

        `when`(taskDao.getAllTasks())
            .thenReturn(emptyList())

        `when`(chatHistory.getHistory())
            .thenReturn(JSONArray())
    }

    @After
    fun tearDown() {
        mocks?.close()
    }

    private suspend fun mockResponse(response: JSONObject) {

        doReturn(response)
            .`when`(geminiClient)
            .getResponse(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString()
            )
    }

    // Test 1: Add Task
    @Test
    fun addTaskSuccessfully() = runTest {

        mockResponse(
            JSONObject()
                .put("action", "ADD_TASK")
                .put("title", "Study Android")
                .put("priority", "High")
                .put("category", "Study")
        )

        val result = taskAgent.execute(
            "Add a task to study Android"
        )

        verify(taskDao).insertTask(
            TaskEntity(
                title = "Study Android",
                priority = "High",
                category = "Study"
            )
        )

        assertTrue(result.contains("successfully"))
    }

    // Test 2: Show Tasks
    @Test
    fun showTasksSuccessfully() = runTest {

        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )

        `when`(taskDao.getAllTasks())
            .thenReturn(listOf(task))

        mockResponse(
            JSONObject()
                .put("action", "LIST_TASKS")
                .put("filter", "All")
        )

        val result = taskAgent.execute("Show tasks")

        assertTrue(result.contains("Study Android"))
    }

    // Test 3: Complete Task
    @Test
    fun completeTaskSuccessfully() = runTest {

        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )

        `when`(taskDao.getAllTasks())
            .thenReturn(listOf(task))

        `when`(taskDao.getTaskById(1))
            .thenReturn(task)

        mockResponse(
            JSONObject()
                .put("action", "COMPLETE_TASK")
                .put("taskId", 1)
        )

        taskAgent.execute("Complete Android task")

        verify(taskDao).updateTaskCompletion(1, true)
    }

    // Test 4: Update Priority
    @Test
    fun updatePrioritySuccessfully() = runTest {

        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )

        `when`(taskDao.getAllTasks())
            .thenReturn(listOf(task))

        `when`(taskDao.getTaskById(1))
            .thenReturn(task)

        mockResponse(
            JSONObject()
                .put("action", "UPDATE_PRIORITY")
                .put("taskId", 1)
                .put("priority", "High")
        )

        taskAgent.execute("Change priority to High")

        verify(taskDao).updateTask(
            task.copy(priority = "High")
        )
    }

    // Test 5: Delete Confirmation
    @Test
    fun deleteTaskAfterConfirmation() = runTest {

        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )

        `when`(taskDao.getAllTasks())
            .thenReturn(listOf(task))

        `when`(taskDao.getTaskById(1))
            .thenReturn(task)

        mockResponse(
            JSONObject()
                .put("action", "DELETE_TASK")
                .put("taskId", 1)
        )

        taskAgent.execute("Delete Android task")

        assertEquals(task, taskAgent.pendingDeleteTask)

        verify(taskDao, never()).deleteTask(task)

        taskAgent.confirmDelete()

        verify(taskDao).deleteTask(task)

        assertNull(taskAgent.pendingDeleteTask)
    }

    // Test 6: Cancel Deletion
    @Test
    fun cancelTaskDeletion() = runTest {

        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )

        `when`(taskDao.getAllTasks())
            .thenReturn(listOf(task))

        `when`(taskDao.getTaskById(1))
            .thenReturn(task)

        mockResponse(
            JSONObject()
                .put("action", "DELETE_TASK")
                .put("taskId", 1)
        )

        taskAgent.execute("Delete Android task")

        taskAgent.cancelDelete()

        verify(taskDao, never()).deleteTask(task)

        assertNull(taskAgent.pendingDeleteTask)
    }

    // Test 7: Task Not Found
    @Test
    fun completeNonExistingTask() = runTest {

        `when`(taskDao.getTaskById(999))
            .thenReturn(null)

        mockResponse(
            JSONObject()
                .put("action", "COMPLETE_TASK")
                .put("taskId", 999)
        )

        val result = taskAgent.execute("Complete task")

        assertEquals("Task not found.", result)

        verify(taskDao, never())
            .updateTaskCompletion(999, true)
    }

    // Test 8: Conversation History
    @Test
    fun conversationIsSaved() = runTest {

        mockResponse(
            JSONObject()
                .put("action", "CHAT")
                .put("message", "Hello!")
        )

        val result = taskAgent.execute("Hello")

        verify(chatHistory).addMessage("user", "Hello")

        verify(chatHistory).addMessage(
            "assistant",
            "Hello!"
        )

        assertEquals("Hello!", result)
    }
}