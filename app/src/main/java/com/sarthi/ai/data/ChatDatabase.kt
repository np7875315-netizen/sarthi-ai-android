package com.sarthi.ai.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations ORDER BY savedAt DESC LIMIT 50")
    suspend fun all(): List<ConversationEntity>

    @Insert
    suspend fun insert(item: ConversationEntity)

    @Query("DELETE FROM conversations")
    suspend fun clear()
}

@Database(entities = [ConversationEntity::class], version = 1, exportSchema = false)
abstract class ChatDatabase : RoomDatabase() {
    abstract fun dao(): ConversationDao
    companion object {
        @Volatile private var instance: ChatDatabase? = null
        fun get(ctx: Context): ChatDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(ctx.applicationContext, ChatDatabase::class.java, "sarthi.db")
                .build().also { instance = it }
        }
    }
}
