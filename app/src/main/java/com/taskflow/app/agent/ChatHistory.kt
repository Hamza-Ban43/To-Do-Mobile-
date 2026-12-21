package com.taskflow.app.agent

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

interface ChatHistoryApi {
    fun getHistory(): JSONArray
    fun addMessage(role: String, message: String)
    fun clearHistory()
}

class ChatHistory(context: Context) : ChatHistoryApi {

    private val preferences = context.getSharedPreferences(
        "agent_history",
        Context.MODE_PRIVATE
    )

    override fun getHistory(): JSONArray {
        val history = preferences.getString("messages", "[]")
        return JSONArray(history ?: "[]")
    }

    override fun addMessage(role: String, message: String) {

        val history = getHistory()

        history.put(
            JSONObject().apply {
                put("role", role)
                put("message", message)
            }
        )

        while (history.length() > 20) {
            history.remove(0)
        }

        preferences.edit()
            .putString("messages", history.toString())
            .apply()
    }

    override fun clearHistory() {
        preferences.edit().clear().apply()
    }
}
