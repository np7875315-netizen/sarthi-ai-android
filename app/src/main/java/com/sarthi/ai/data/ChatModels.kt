package com.sarthi.ai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val savedAt: Long,
    val messagesJson: String
)

data class ChatMessage(
    val role: String,
    val content: String,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
