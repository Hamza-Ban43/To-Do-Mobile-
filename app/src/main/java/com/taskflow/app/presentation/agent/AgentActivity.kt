package com.taskflow.app.presentation.agent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.taskflow.app.BuildConfig
import com.taskflow.app.agent.GeminiClient
import com.taskflow.app.agent.TaskAgent
import com.taskflow.app.data.local.TaskDatabase
import com.taskflow.app.ui.theme.TaskFlowTheme
import com.taskflow.app.agent.ChatHistory

class AgentActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = TaskDatabase.getInstance(this)

        val geminiClient = GeminiClient(
            BuildConfig.GEMINI_API_KEY
        )

        val chatHistory = ChatHistory(this)

        val taskAgent = TaskAgent(
            db.taskDao(),
            geminiClient,
            chatHistory
        )

        setContent {
            TaskFlowTheme {
                AgentScreen(
                    taskAgent = taskAgent,
                    onBackClick = { finish() }
                )
            }
        }
    }
}