package com.example.aichat.data.repository

import com.example.aichat.data.local.dao.ConversationDao
import com.example.aichat.data.local.dao.MessageDao
import com.example.aichat.data.local.entity.ConversationEntity
import com.example.aichat.data.local.entity.MessageEntity
import com.example.aichat.data.local.entity.MessageStatus
import com.example.aichat.data.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 聊天仓库
 * 统一管理聊天数据的访问
 */
class ChatRepository(
    private val messageDao: MessageDao,
    private val conversationDao: ConversationDao
) {
    
    // ========== 消息相关操作 ==========
    
    /**
     * 发送消息
     */
    suspend fun sendMessage(message: Message): Long {
        val messageId = messageDao.insertMessage(message.toEntity())
        // 更新会话时间戳
        conversationDao.updateConversationTimestamp(
            message.conversationId,
            System.currentTimeMillis()
        )
        return messageId
    }
    
    /**
     * 更新消息状态
     */
    suspend fun updateMessageStatus(messageId: Long, status: MessageStatus, errorMessage: String? = null) {
        val message = messageDao.getMessageById(messageId)
        message?.let {
            messageDao.updateMessage(
                it.copy(
                    status = status,
                    errorMessage = errorMessage
                )
            )
        }
    }
    
    /**
     * 获取会话的所有消息
     */
    fun getMessages(conversationId: Long): Flow<List<Message>> {
        return messageDao.getMessagesByConversationId(conversationId)
            .map { entities ->
                entities.map { Message.fromEntity(it) }
            }
    }
    
    /**
     * 删除消息
     */
    suspend fun deleteMessage(messageId: Long) {
        messageDao.deleteMessageById(messageId)
    }
    
    /**
     * 搜索消息
     */
    fun searchMessages(conversationId: Long, keyword: String): Flow<List<Message>> {
        return messageDao.searchMessages(conversationId, keyword)
            .map { entities ->
                entities.map { Message.fromEntity(it) }
            }
    }
    
    // ========== 会话相关操作 ==========
    
    /**
     * 创建新会话
     */
    suspend fun createConversation(title: String, modelName: String = "gpt-3.5-turbo"): Long {
        val conversation = ConversationEntity(
            title = title,
            modelName = modelName
        )
        return conversationDao.insertConversation(conversation)
    }
    
    /**
     * 获取所有会话
     */
    fun getAllConversations(): Flow<List<ConversationEntity>> {
        return conversationDao.getAllConversations()
    }
    
    /**
     * 获取会话详情
     */
    fun getConversation(conversationId: Long): Flow<ConversationEntity?> {
        return conversationDao.getConversationByIdFlow(conversationId)
    }
    
    /**
     * 更新会话标题
     */
    suspend fun updateConversationTitle(conversationId: Long, title: String) {
        val conversation = conversationDao.getConversationById(conversationId)
        conversation?.let {
            conversationDao.updateConversation(it.copy(title = title))
        }
    }
    
    /**
     * 删除会话（同时删除所有消息）
     */
    suspend fun deleteConversation(conversationId: Long) {
        messageDao.deleteMessagesByConversationId(conversationId)
        conversationDao.deleteConversationById(conversationId)
    }
    
    /**
     * 切换会话置顶状态
     */
    suspend fun toggleConversationPin(conversationId: Long, isPinned: Boolean) {
        conversationDao.togglePin(conversationId, isPinned)
    }
    
    /**
     * 更新会话消息数量
     */
    suspend fun updateConversationMessageCount(conversationId: Long) {
        val count = messageDao.getMessageCount(conversationId)
        conversationDao.updateMessageCount(conversationId, count)
    }
}
