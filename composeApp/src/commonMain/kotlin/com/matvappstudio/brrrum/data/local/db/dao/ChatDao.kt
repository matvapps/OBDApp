package com.matvappstudio.brrrum.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.MessageStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT :limit")
    fun getMessagesWithLimit(limit: Int): Flow<List<ChatMessage>>

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun getTotalMessageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()

    @Query("UPDATE chat_messages SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: MessageStatus)

    @Query("UPDATE chat_messages SET text = :text, fullAnalysis = :fullAnalysis, status = :status WHERE id = :id")
    suspend fun updateMessage(id: Long, text: String, fullAnalysis: String?, status: MessageStatus)

    @Query("UPDATE chat_messages SET progress = :progress WHERE id = :id")
    suspend fun updateProgress(id: Long, progress: Int)

    @Query("UPDATE chat_messages SET progress = :progress, remainingTime = :remainingTime WHERE id = :id")
    suspend fun updateAnalysisProgress(id: Long, progress: Int, remainingTime: Long)

    @Query("SELECT * FROM chat_messages WHERE status = 'ANALYZING' ORDER BY timestamp DESC")
    fun getActiveAnalyses(): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE id = :id")
    suspend fun getMessageById(id: Long): ChatMessage?

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessage(): ChatMessage?

    @Query("SELECT * FROM chat_messages WHERE sender = 'SYSTEM' AND timestamp >= :since ORDER BY timestamp DESC")
    suspend fun getRecentSystemMessages(since: Long): List<ChatMessage>

    @Query("SELECT EXISTS(SELECT 1 FROM chat_messages WHERE sender = 'AGENT')")
    suspend fun hasAgentMessage(): Boolean
}
