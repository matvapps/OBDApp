package com.matvappstudio.obdapp.data.db.app.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matvappstudio.obdapp.data.db.app.entities.ChatMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()

    @Query("UPDATE chat_messages SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("UPDATE chat_messages SET text = :text, fullAnalysis = :fullAnalysis, status = :status WHERE id = :id")
    suspend fun updateMessage(id: Long, text: String, fullAnalysis: String?, status: String)

    @Query("UPDATE chat_messages SET progress = :progress WHERE id = :id")
    suspend fun updateProgress(id: Long, progress: Int)

    @Query("UPDATE chat_messages SET progress = :progress, remainingTime = :remainingTime WHERE id = :id")
    suspend fun updateAnalysisProgress(id: Long, progress: Int, remainingTime: Long)

    @Query("SELECT * FROM chat_messages WHERE id = :id")
    suspend fun getMessageById(id: Long): ChatMessage?

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessage(): ChatMessage?
}
