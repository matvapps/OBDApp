package com.matvappstudio.brrrum.data.db.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatStepId

enum class MessageSender {
    AGENT, USER, SYSTEM
}

enum class MessageStatus {
    SENT, ANALYZING, COMPLETED, FAILED
}

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: MessageSender,
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.SENT,
    val options: List<String>? = null, // Options presented to the user at this step
    val progress: Int = 0,
    val duration: Long = 0, // Duration in ms for analysis
    val title: String? = null, // Title for analysis bubbles
    val selectedIds: List<String>? = null, // Ids selected by user in MultiSelect
    val fullAnalysis: String? = null,
    val stepId: ChatStepId? = null,
    val optionId: String? = null,
    val analysisType: AnalysisWorkflow? = null,
    val resId: Int? = null, // Resource ID for localized system messages
    val formatArgs: List<String>? = null, // Arguments for the resource string
    val remainingTime: Long = 0, // Remaining time in ms for analysis
    val carName: String? = null // Name of the car for analysis
)
