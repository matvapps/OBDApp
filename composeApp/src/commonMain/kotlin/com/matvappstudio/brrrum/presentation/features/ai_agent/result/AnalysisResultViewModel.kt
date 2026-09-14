package com.matvappstudio.brrrum.presentation.features.ai_agent.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.db.dao.ChatDao
import com.matvappstudio.brrrum.domain.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnalysisResultViewModel(
    private val chatDao: ChatDao,
    private val messageId: Long
) : ViewModel() {

    private val _message = MutableStateFlow<ChatMessage?>(null)
    val message = _message.asStateFlow()

    init {
        loadMessage()
    }

    private fun loadMessage() {
        viewModelScope.launch {
            _message.value = chatDao.getMessageById(messageId)
        }
    }

    fun updateContent(newContent: String) {
        viewModelScope.launch {
            val current = _message.value ?: return@launch
            // Avoid redundant updates if content is same
            if (current.fullAnalysis == newContent) return@launch
            
            val updated = current.copy(fullAnalysis = newContent)
            chatDao.insertMessage(updated)
            _message.value = updated
        }
    }
}
