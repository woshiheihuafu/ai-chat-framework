package com.example.aichat.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.aichat.data.repository.ChatRepository

/**
 * ChatViewModel 工厂
 * 用于创建带参数的ViewModel
 */
class ChatViewModelFactory(
    private val repository: ChatRepository,
    private val conversationId: Long
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(repository, conversationId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
