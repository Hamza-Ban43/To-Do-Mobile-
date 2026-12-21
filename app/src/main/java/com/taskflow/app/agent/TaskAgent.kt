package com.taskflow.app.agent

import com.taskflow.app.data.local.TaskDao
import com.taskflow.app.data.local.TaskEntity
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.ZoneId

class TaskAgent(
    private val taskDao: TaskDao,
    private val geminiClient: GeminiApi,
    private val chatHistory: ChatHistoryApi
) {
    var pendingDeleteTask: TaskEntity? = null
        private set

    suspend fun execute(userPrompt: String): String {

        val tasks = taskDao.getAllTasks()

        val context = JSONArray()

        tasks.forEach { task ->
            context.put(
                JSONObject().apply {
                    put("id", task.id)
                    put("title", task.title)
                    put("priority", task.priority)
                    put("category", task.category)
                    put("isCompleted", task.isCompleted)
                }
            )
        }
        val history = chatHistory.getHistory()
        val response = geminiClient.getResponse(
            AgentPrompt.SYSTEM_PROMPT,
            """
                Current date and time: ${LocalDateTime.now()}
                    Time zone: ${ZoneId.systemDefault()}

                Current tasks: $context
                
                Previous conversation: $history

                User request: $userPrompt
            """.trimIndent()
        )

        val action = response.getString("action")

        val result = when (action) {
            "ADD_TASK" -> {

                val title = response.optString("title").trim()
                val dueDate = if (response.isNull("dueDate")) {
                    null
                } else {
                    LocalDateTime.parse(response.getString("dueDate"))
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                }

                require(title.isNotEmpty()) {
                    "Task title is required"
                }

                val priority =
                    response.optString("priority", "Medium")

                require(priority in listOf("Low", "Medium", "High"))

                val task = TaskEntity(
                    title = title,
                    description = response.optString("description"),
                    priority = priority,
                    category = response.optString("category", "Personal"),
                    dueDate = dueDate

                )

                taskDao.insertTask(task)

                "Task '${task.title}' added successfully."
            }

            "LIST_TASKS" -> {

                val filter = response.optString("filter", "All")

                val filteredTasks = when (filter) {
                    "Pending" -> tasks.filter { !it.isCompleted }
                    "Completed" -> tasks.filter { it.isCompleted }
                    else -> tasks
                }

                if (filteredTasks.isEmpty()) {
                    "No tasks found."
                } else {
                    filteredTasks.joinToString("\n") {
                        "${it.title} - ${it.priority}"
                    }
                }
            }

            "COMPLETE_TASK" -> {

                val id = response.getInt("taskId")
                val task = taskDao.getTaskById(id)

                if (task == null) {
                    "Task not found."
                } else {
                    taskDao.updateTaskCompletion(id, true)
                    "'${task.title}' marked as completed."
                }
            }

            "UPDATE_PRIORITY" -> {

                val id = response.getInt("taskId")
                val task = taskDao.getTaskById(id)
                val priority = response.getString("priority")

                require(priority in listOf("Low", "Medium", "High"))

                if (task == null) {
                    "Task not found."
                } else {
                    taskDao.updateTask(
                        task.copy(priority = priority)
                    )

                    "Priority updated to $priority."
                }
            }

            "DELETE_TASK" -> {
                val id = response.getInt("taskId")
                val task = taskDao.getTaskById(id)

                if (task == null) {
                    "Task not found."
                } else {
                    pendingDeleteTask = task
                    "Do you want to delete '${task.title}'?"
                }
            }

            "CHAT" -> {
                response.optString("message")
            }

            else -> {
                "Unsupported action."
            }
        }
        chatHistory.addMessage("user", userPrompt)
        chatHistory.addMessage("assistant", result)

        return result
    }
    suspend fun confirmDelete(): String {

        val task = pendingDeleteTask
            ?: return "No task selected."

        taskDao.deleteTask(task)

        pendingDeleteTask = null
        chatHistory.addMessage(
            "assistant",
            "Task '${task.title}' deleted successfully."
        )

        return "Task '${task.title}' deleted successfully."
    }

    fun cancelDelete(): String {

        pendingDeleteTask = null
        chatHistory.addMessage(
            "assistant",
            "Deletion cancelled."
        )

        return "Deletion cancelled."
    }

    fun getChatHistory() = chatHistory.getHistory()
}
