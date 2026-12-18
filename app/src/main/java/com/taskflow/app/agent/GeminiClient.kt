package com.taskflow.app.agent

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiClient(private val apiKey: String) {

    private val client = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    private val model = "gemini-3.1-flash-lite"

    private val url =
        "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"

    suspend fun getResponse(
        systemPrompt: String,
        userPrompt: String
    ): JSONObject = withContext(Dispatchers.IO) {

        val body = JSONObject().apply {

            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(
                    JSONObject().put("text", systemPrompt)
                ))
            })

            put("contents", JSONArray().put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(
                        JSONObject().put("text", userPrompt)
                    ))
                }
            ))

            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
            })
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .post(
                body.toString().toRequestBody(
                    "application/json".toMediaType()
                )
            )
            .build()

        client.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                throw Exception("Gemini API Error: ${response.code}")
            }

            val result = JSONObject(
                response.body?.string()
                    ?: throw Exception("Empty response")
            )

            val text = result
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            JSONObject(text)
        }
    }
}