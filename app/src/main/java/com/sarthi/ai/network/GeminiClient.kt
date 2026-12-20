package com.sarthi.ai.network

import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class GeminiReply(val text: String, val keyId: String?)

class GeminiClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS).build()
    private val gson = Gson()
    private val model = "gemini-2.5-flash"
    private val systemPrompt = """You are SARTHI AI, created and developed by Abhishek.
Identity: "I am SARTHI AI, created and developed by Abhishek."
Be concise, helpful, friendly. When you cannot answer, say so honestly."""

    suspend fun chat(keys: List<String>, message: String, imageBase64: String? = null, mime: String = "image/jpeg"): GeminiReply =
        withContext(Dispatchers.IO) {
            if (keys.isEmpty()) throw RuntimeException("No Gemini API key configured. Add one in API Keys settings.")
            val ring = KeyRing(keys)
            val errors = mutableListOf<String>()
            for ((idx, key) in ring.ordered().withIndex()) {
                try {
                    val root = JsonObject().apply {
                        add("contents", com.google.gson.JsonArray().apply {
                            add(JsonObject().apply {
                                addProperty("role", "user")
                                add("parts", com.google.gson.JsonArray().apply {
                                    add(JsonObject().apply {
                                        addProperty("text", "$systemPrompt\n\nUser request: $message")
                                    })
                                    if (imageBase64 != null) add(JsonObject().apply {
                                        add("inline_data", JsonObject().apply {
                                            addProperty("mime_type", mime)
                                            addProperty("data", imageBase64)
                                        })
                                    })
                                })
                            })
                        })
                        add("generationConfig", JsonObject().apply {
                            addProperty("temperature", 0.6)
                            addProperty("maxOutputTokens", 1200)
                        })
                    }
                    val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"
                    val req = Request.Builder().url(url)
                        .post(gson.toJson(root).toRequestBody("application/json".toMediaType())).build()
                    http.newCall(req).execute().use { resp ->
                        if (resp.code in listOf(401, 403, 429, 500, 502, 503, 504)) {
                            errors += "Key slot ${idx + 1}: HTTP ${resp.code}"
                            return@use null
                        }
                        if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code}")
                        val body = gson.fromJson(resp.body?.string(), JsonObject::class.java)
                        val parts = body.getAsJsonArray("candidates")
                            ?.get(0)?.asJsonObject
                            ?.getAsJsonObject("content")
                            ?.getAsJsonArray("parts")
                        val text = parts?.joinToString("") {
                            it.asJsonObject.get("text")?.asString ?: ""
                        } ?: ""
                        ring.markSuccess(key)
                        return@withContext GeminiReply(text.ifBlank { "I did not receive a response." }, ring.safeActiveId)
                    }
                } catch (e: Exception) {
                    errors += "Key slot ${idx + 1}: ${e.javaClass.simpleName}"
                }
            }
            throw RuntimeException("Gemini failed. ${errors.joinToString("; ")}")
        }

    fun toBase64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)
}
