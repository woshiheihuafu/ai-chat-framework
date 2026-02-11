package com.example.aichat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

/**
 * 消息实体类
 * 存储单条聊天消息的所有信息
 */
@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "conversation_id")
    val conversationId: Long,  // 所属会话ID
    
    @ColumnInfo(name = "content")
    val content: String,  // 消息内容
    
    @ColumnInfo(name = "is_from_user")
    val isFromUser: Boolean,  // true: 用户消息, false: AI回复
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),  // 时间戳
    
    @ColumnInfo(name = "status")
    val status: MessageStatus = MessageStatus.SENT,  // 消息状态
    
    @ColumnInfo(name = "message_type")
    val messageType: MessageType = MessageType.TEXT,  // 消息类型
    
    @ColumnInfo(name = "image_url")
    val imageUrl: String? = null,  // 图片URL（如果是图片消息）
    
    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null  // 错误信息（如果发送失败）
)

/**
 * 消息状态枚举
 */
enum class MessageStatus {
    SENDING,    // 发送中
    SENT,       // 已发送
    FAILED,     // 发送失败
    RECEIVED,   // 已接收
    RECEIVING   // 接收中（AI 流式回复中）
}

/**
 * 消息类型枚举
 */
enum class MessageType {
    TEXT,       // 文本消息
    IMAGE,      // 图片消息
    SYSTEM      // 系统消息
}
