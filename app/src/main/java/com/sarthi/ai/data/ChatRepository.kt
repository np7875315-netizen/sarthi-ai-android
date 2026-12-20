package com.sarthi.ai.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ChatRepository(ctx: Context) {
    private val dao = ChatDatabase.get(ctx).dao()
    private val gson = Gson()

    suspend fun save(messages: List<ChatMessage>) {
        val title = messages.firstOrNull { it.role == "user" }?.content?.take(65) ?: "Conversation"
        val json = gson.toJson(messages)
        dao.insert(ConversationEntity(title = title, savedAt = System.currentTimeMillis(), messagesJson = json))
    }

    suspend fun list(): List<ConversationEntity> = dao.all()
    suspend fun clear() = dao.clear()

    fun decode(json: String): List<ChatMessage> {
        val type = object : TypeToken<List<ChatMessage>>() {}.type
        return try { gson.fromJson(json, type) } catch (e: Exception) { emptyList() }
    }
}
