package com.taskflow.app.agent

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ChatHistory(context: Context) {

    private val preferences = context.getSharedPreferences(
        "agent_history",
        Context.MODE_PRIVATE
    )

    fun getHistory(): JSONArray {
        val history = preferences.getString("messages", "[]")
        return JSONArray(history ?: "[]")
    }

    fun addMessage(role: String, message: String) {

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

    fun clearHistory() {
        preferences.edit().clear().apply()
    }
}