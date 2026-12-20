package com.sarthi.ai.data

import android.content.Context
import android.content.SharedPreferences

class ApiKeysRepository(ctx: Context) {
    private val prefs: SharedPreferences = ctx.getSharedPreferences("sarthi_keys", Context.MODE_PRIVATE)

    val slots = listOf(
        "GROQ_API_KEY" to 5,
        "GEMINI_API_KEY" to 3,
        "GROQ_WHISPER_API_KEY" to 2,
        "TAVILY_API_KEY" to 2,
        "CLOUDFLARE_API_TOKEN" to 2,
        "CLOUDFLARE_ACCOUNT_ID" to 2,
        "ELEVENLABS_API_KEY" to 2,
        "ELEVENLABS_VOICE_ID" to 2
    )

    fun get(group: String, index: Int): String = prefs.getString("${group}_${index + 1}", "") ?: ""
    fun set(group: String, index: Int, value: String) {
        prefs.edit().putString("${group}_${index + 1}", value).apply()
    }
    fun geminiKeys(): List<String> = (0 until 3).map { get("GEMINI_API_KEY", it) }.filter { it.isNotBlank() }
    fun groqKeys(): List<String> = (0 until 5).map { get("GROQ_API_KEY", it) }.filter { it.isNotBlank() }
}
