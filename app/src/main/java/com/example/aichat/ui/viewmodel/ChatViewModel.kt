package com.example.aichat.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aichat.data.local.entity.MessageStatus
import com.example.aichat.data.local.entity.MessageType
import com.example.aichat.data.model.Message
import com.example.aichat.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * 聊天ViewModel
 * 管理聊天界面的状态和业务逻辑
 */
class ChatViewModel(
    private val repository: ChatRepository,
    private val conversationId: Long
) : ViewModel() {
    
    // UI状态
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()
    
    // 消息列表
    val messages: StateFlow<List<Message>> = repository.getMessages(conversationId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val messagesReversed: StateFlow<List<Message>> = repository.getMessages(conversationId)
        .map { it.reversed() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    init {
        loadMessages()
    }
    
    /**
     * 加载消息
     */
    private fun loadMessages() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // 消息已通过Flow自动加载
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message
                    ) 
                }
            }
        }
    }
    
    /**
     * 发送消息
     */
    fun sendMessage(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. 保存用户消息
                val userMessage = Message(
                    conversationId = conversationId,
                    content = content,
                    isFromUser = true,
                    status = MessageStatus.SENT,
                    messageType = MessageType.TEXT
                )
                repository.sendMessage(userMessage)
                
                // 2. 显示AI正在输入
                _uiState.update { it.copy(isAiTyping = true) }
                
                // 3. 调用AI API获取回复
                val aiResponse = getAiResponse(content)
                
                // 4. 保存AI回复
                val aiMessage = Message(
                    conversationId = conversationId,
                    content = aiResponse,
                    isFromUser = false,
                    status = MessageStatus.RECEIVED,
                    messageType = MessageType.TEXT
                )
                repository.sendMessage(aiMessage)
                
                _uiState.update { it.copy(isAiTyping = false) }
                
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isAiTyping = false,
                        error = "发送失败: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * 流式发送消息（支持实时显示AI回复）
     */
    fun sendMessageWithStreaming(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. 保存用户消息
                val userMessage = Message(
                    conversationId = conversationId,
                    content = content,
                    isFromUser = true,
                    status = MessageStatus.SENT
                )
                repository.sendMessage(userMessage)
                
                // 2. 创建AI消息占位符
                val aiMessage = Message(
                    conversationId = conversationId,
                    content = "",
                    isFromUser = false,
                    status = MessageStatus.RECEIVING
                )
                val aiMessageId = repository.sendMessage(aiMessage)
                
                _uiState.update { it.copy(isAiTyping = true, streamingMessageId = aiMessageId) }
                
                // 3. 流式接收AI回复
                getAiResponseStreaming(content).collect { chunk ->
                    _uiState.update { state ->
                        state.copy(
                            streamingContent = state.streamingContent + chunk
                        )
                    }
                }
                
                // 4. 更新完整消息到数据库
                // 这里需要实现更新逻辑
                
                _uiState.update { 
                    it.copy(
                        isAiTyping = false,
                        streamingMessageId = null,
                        streamingContent = ""
                    ) 
                }
                
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isAiTyping = false,
                        streamingMessageId = null,
                        streamingContent = "",
                        error = "发送失败: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * 删除消息
     */
    fun deleteMessage(messageId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteMessage(messageId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "删除失败: ${e.message}") }
            }
        }
    }
    
    /**
     * 重新发送失败的消息
     */
    fun retryMessage(message: Message) {
        sendMessage(message.content)
    }
    
    /**
     * 清空错误信息
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    // ========== AI API 调用（需要根据实际API实现） ==========
    
    /**
     * 获取AI回复（模拟）
     * 实际使用时需要调用真实的AI API
     */
    private suspend fun getAiResponse(userMessage: String): String {
        // 模拟网络延迟
        delay(1000)
        
        // TODO: 替换为实际的AI API调用
        // 例如: OpenAI API, Claude API 等
        return "这是一个模拟的AI回复，针对你的问题：「$userMessage」"
    }
    
    /**
     * 流式获取AI回复（模拟）
     */
    private fun getAiResponseStreaming(userMessage: String): Flow<String> = flow {
        // 模拟流式响应
        val response = "这是一个流式的AI回复示例，会逐字显示给用户。"
        response.forEach { char ->
            emit(char.toString())
            delay(50) // 模拟流式延迟
        }
    }
}

/**
 * 聊天界面UI状态
 */
data class ChatUiState(
    val isLoading: Boolean = false,
    val isAiTyping: Boolean = false,
    val error: String? = null,
    val streamingMessageId: Long? = null,  // 正在流式接收的消息ID
    val streamingContent: String = ""  // 流式接收的内容
)
