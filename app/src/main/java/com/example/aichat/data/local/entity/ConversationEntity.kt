package com.example.aichat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

/**
 * 会话实体类
 * 存储聊天会话的基本信息
 */
@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "title")
    val title: String,  // 会话标题
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),  // 创建时间
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),  // 最后更新时间
    
    @ColumnInfo(name = "message_count")
    val messageCount: Int = 0,  // 消息数量
    
    @ColumnInfo(name = "is_pinned")
    val isPinned: Boolean = false,  // 是否置顶
    
    @ColumnInfo(name = "model_name")
    val modelName: String = "gpt-3.5-turbo"  // 使用的AI模型
)
