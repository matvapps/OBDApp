package com.matvappstudio.brrrum.domain.model

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import org.jetbrains.compose.resources.StringResource

enum class MessageSender {
    AGENT, USER, SYSTEM
}

enum class MessageStatus {
    SENT, ANALYZING, COMPLETED, FAILED
}

@Immutable
@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: MessageSender,
    val text: String = "",
    val timestamp: Long = 0,
    val status: MessageStatus = MessageStatus.SENT,
    val options: List<String>? = null,
    val progress: Int = 0,
    val duration: Long = 0,
    val title: String? = null,
    val selectedIds: List<String>? = null,
    val fullAnalysis: String? = null,
    val stepId: ChatStepId? = null,
    val optionId: String? = null,
    val analysisType: AnalysisWorkflow? = null,
    val resId: StringResource? = null,
    val formatArgs: List<String>? = null,
    val remainingTime: Long = 0,
    val carName: String? = null,
    @ColumnInfo(defaultValue = "0") val analysisSessionId: Long = 0
)
