package com.taskflow.app

import com.taskflow.app.agent.ChatHistoryApi
import com.taskflow.app.agent.GeminiApi
import com.taskflow.app.agent.TaskAgent
import com.taskflow.app.data.local.TaskDao
import com.taskflow.app.data.local.TaskEntity
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.ArrayList
import java.util.HashMap

class FakeGeminiClient : GeminiApi {
    var responseToReturn: JSONObject = JSONObject()
    var shouldThrow: Boolean = false

    override suspend fun getResponse(systemPrompt: String, userPrompt: String): JSONObject {
        if (shouldThrow) {
            throw RuntimeException("API Error")
        }
        return responseToReturn
    }
}

class FakeTaskDao : TaskDao {
    private val tasks = ArrayList<TaskEntity>()
    val insertedTasks = ArrayList<TaskEntity>()
    val updatedTasks = ArrayList<TaskEntity>()
    val deletedTasks = ArrayList<TaskEntity>()
    val completionUpdates = HashMap<Int, Boolean>()

    override suspend fun getAllTasks(): List<TaskEntity> = tasks

    override suspend fun getTaskById(id: Int): TaskEntity? {
        for (task in tasks) {
            if (task.id == id) return task
        }
        return null
    }

    override suspend fun insertTask(task: TaskEntity) {
        insertedTasks.add(task)
        val newId = if (task.id == 0) tasks.size + 1 else task.id
        tasks.add(task.copy(id = newId))
    }

    override suspend fun updateTask(task: TaskEntity) {
        updatedTasks.add(task)
        for (i in 0 until tasks.size) {
            if (tasks[i].id == task.id) {
                tasks[i] = task
                break
            }
        }
    }

    override suspend fun deleteTask(task: TaskEntity) {
        deletedTasks.add(task)
        tasks.removeIf { it.id == task.id }
    }

    override suspend fun updateTaskCompletion(id: Int, isCompleted: Boolean) {
        completionUpdates[id] = isCompleted
        for (i in 0 until tasks.size) {
            if (tasks[i].id == id) {
                tasks[i] = tasks[i].copy(isCompleted = isCompleted)
                break
            }
        }
    }

    fun addTask(task: TaskEntity) {
        tasks.add(task)
    }
}

class FakeChatHistory : ChatHistoryApi {
    val messages = ArrayList<ArrayList<String>>()

    override fun getHistory(): JSONArray {
        val arr = JSONArray()
        for (msg in messages) {
            arr.put(JSONObject().put("role", msg[0]).put("message", msg[1]))
        }
        return arr
    }

    override fun addMessage(role: String, message: String) {
        val list = ArrayList<String>()
        list.add(role)
        list.add(message)
        messages.add(list)
    }

    override fun clearHistory() {
        messages.clear()
    }
}

class TaskAgentTest {

    private lateinit var taskDao: FakeTaskDao
    private lateinit var fakeGeminiClient: FakeGeminiClient
    private lateinit var chatHistory: FakeChatHistory
    private lateinit var taskAgent: TaskAgent

    @Before
    fun setUp() {
        taskDao = FakeTaskDao()
        fakeGeminiClient = FakeGeminiClient()
        chatHistory = FakeChatHistory()
        
        taskAgent = TaskAgent(
            taskDao,
            fakeGeminiClient,
            chatHistory
        )
    }

    private fun mockResponse(response: JSONObject) {
        fakeGeminiClient.responseToReturn = response
        fakeGeminiClient.shouldThrow = false
    }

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

        assertEquals(1, taskDao.insertedTasks.size)
        assertEquals("Study Android", taskDao.insertedTasks[0].title)
        assertTrue(result.contains("successfully"))
    }

    @Test
    fun showTasksSuccessfully() = runTest {
        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )
        taskDao.addTask(task)

        mockResponse(
            JSONObject()
                .put("action", "LIST_TASKS")
                .put("filter", "All")
        )

        val result = taskAgent.execute("Show tasks")

        assertTrue(result.contains("Study Android"))
    }

    @Test
    fun completeTaskSuccessfully() = runTest {
        val task = TaskEntity(
            id = 1,
            title = "Study Android",
            isCompleted = false
        )
        taskDao.addTask(task)

        mockResponse(
            JSONObject()
                .put("action", "COMPLETE_TASK")
                .put("taskId", 1)
        )

        taskAgent.execute("Complete Android task")

        assertEquals(true, taskDao.completionUpdates[1])
    }

    @Test
    fun updatePrioritySuccessfully() = runTest {
        val task = TaskEntity(
            id = 1,
            title = "Study Android",
            priority = "Low"
        )
        taskDao.addTask(task)

        mockResponse(
            JSONObject()
                .put("action", "UPDATE_PRIORITY")
                .put("taskId", 1)
                .put("priority", "High")
        )

        taskAgent.execute("Change priority to High")

        assertEquals("High", taskDao.updatedTasks[0].priority)
    }

    @Test
    fun deleteTaskAfterConfirmation() = runTest {
        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )
        taskDao.addTask(task)

        mockResponse(
            JSONObject()
                .put("action", "DELETE_TASK")
                .put("taskId", 1)
        )

        taskAgent.execute("Delete Android task")

        assertEquals(task, taskAgent.pendingDeleteTask)
        assertEquals(0, taskDao.deletedTasks.size)

        taskAgent.confirmDelete()

        assertEquals(1, taskDao.deletedTasks.size)
        assertNull(taskAgent.pendingDeleteTask)
    }

    @Test
    fun cancelTaskDeletion() = runTest {
        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )
        taskDao.addTask(task)

        mockResponse(
            JSONObject()
                .put("action", "DELETE_TASK")
                .put("taskId", 1)
        )

        taskAgent.execute("Delete Android task")

        taskAgent.cancelDelete()

        assertEquals(0, taskDao.deletedTasks.size)
        assertNull(taskAgent.pendingDeleteTask)
    }

    @Test
    fun completeNonExistingTask() = runTest {
        mockResponse(
            JSONObject()
                .put("action", "COMPLETE_TASK")
                .put("taskId", 999)
        )

        val result = taskAgent.execute("Complete task")

        assertEquals("Task not found.", result)
    }

    @Test
    fun conversationIsSaved() = runTest {
        mockResponse(
            JSONObject()
                .put("action", "CHAT")
                .put("message", "Hello!")
        )

        val result = taskAgent.execute("Hello")

        assertEquals("Hello!", result)
        assertEquals(2, chatHistory.messages.size)
    }

    @Test
    fun handleGeminiApiError() = runTest {
        fakeGeminiClient.shouldThrow = true

        val result = runCatching { taskAgent.execute("Hello") }
        assertTrue(result.isFailure)
    }
}
