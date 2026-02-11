package com.example.aichat.data.local.dao

import androidx.room.*
import com.example.aichat.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * 消息数据访问对象
 * 提供消息的增删改查操作
 */
@Dao
interface MessageDao {
    
    /**
     * 插入单条消息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long
    
    /**
     * 批量插入消息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)
    
    /**
     * 更新消息
     */
    @Update
    suspend fun updateMessage(message: MessageEntity)
    
    /**
     * 删除消息
     */
    @Delete
    suspend fun deleteMessage(message: MessageEntity)
    
    /**
     * 根据ID删除消息
     */
    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: Long)
    
    /**
     * 删除指定会话的所有消息
     */
    @Query("DELETE FROM messages WHERE conversation_id = :conversationId")
    suspend fun deleteMessagesByConversationId(conversationId: Long)
    
    /**
     * 获取指定会话的所有消息（Flow，实时更新）
     */
    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId ORDER BY timestamp ASC")
    fun getMessagesByConversationId(conversationId: Long): Flow<List<MessageEntity>>
    
    /**
     * 获取指定会话的所有消息（一次性）
     */
    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId ORDER BY timestamp ASC")
    suspend fun getMessagesByConversationIdOnce(conversationId: Long): List<MessageEntity>
    
    /**
     * 根据ID获取消息
     */
    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: Long): MessageEntity?
    
    /**
     * 获取最新的N条消息
     */
    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessages(conversationId: Long, limit: Int): List<MessageEntity>
    
    /**
     * 获取会话的消息数量
     */
    @Query("SELECT COUNT(*) FROM messages WHERE conversation_id = :conversationId")
    suspend fun getMessageCount(conversationId: Long): Int
    
    /**
     * 搜索消息内容
     */
    @Query("SELECT * FROM messages WHERE conversation_id = :conversationId AND content LIKE '%' || :keyword || '%' ORDER BY timestamp DESC")
    fun searchMessages(conversationId: Long, keyword: String): Flow<List<MessageEntity>>
}
