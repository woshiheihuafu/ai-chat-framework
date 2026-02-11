package com.example.aichat.data.model

import com.example.aichat.data.local.entity.MessageEntity
import com.example.aichat.data.local.entity.MessageStatus
import com.example.aichat.data.local.entity.MessageType

/**
 * UI层使用的消息模型
 */
data class Message(
    val id: Long = 0,
    val conversationId: Long,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.SENT,
    val messageType: MessageType = MessageType.TEXT,
    val imageUrl: String? = null,
    val errorMessage: String? = null
) {
    /**
     * 转换为Entity
     */
    fun toEntity(): MessageEntity {
        return MessageEntity(
            id = id,
            conversationId = conversationId,
            content = content,
            isFromUser = isFromUser,
            timestamp = timestamp,
            status = status,
            messageType = messageType,
            imageUrl = imageUrl,
            errorMessage = errorMessage
        )
    }
    
    companion object {
        /**
         * 从Entity创建Message
         */
        fun fromEntity(entity: MessageEntity): Message {
            return Message(
                id = entity.id,
                conversationId = entity.conversationId,
                content = entity.content,
                isFromUser = entity.isFromUser,
                timestamp = entity.timestamp,
                status = entity.status,
                messageType = entity.messageType,
                imageUrl = entity.imageUrl,
                errorMessage = entity.errorMessage
            )
        }
    }
}

/**
 * UI层使用的会话模型
 */
data class Conversation(
    val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val messageCount: Int = 0,
    val isPinned: Boolean = false,
    val modelName: String = "gpt-3.5-turbo",
    val lastMessage: String? = null  // 最后一条消息预览
)
