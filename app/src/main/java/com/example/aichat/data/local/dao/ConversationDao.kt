package com.example.aichat.data.local.dao

import androidx.room.*
import com.example.aichat.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

/**
 * 会话数据访问对象
 * 提供会话的增删改查操作
 */
@Dao
interface ConversationDao {
    
    /**
     * 插入新会话
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity): Long
    
    /**
     * 更新会话
     */
    @Update
    suspend fun updateConversation(conversation: ConversationEntity)
    
    /**
     * 删除会话
     */
    @Delete
    suspend fun deleteConversation(conversation: ConversationEntity)
    
    /**
     * 根据ID删除会话
     */
    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversationById(conversationId: Long)
    
    /**
     * 获取所有会话（Flow，实时更新）
     * 按更新时间降序，置顶的排在前面
     */
    @Query("SELECT * FROM conversations ORDER BY is_pinned DESC, updated_at DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>
    
    /**
     * 获取所有会话（一次性）
     */
    @Query("SELECT * FROM conversations ORDER BY is_pinned DESC, updated_at DESC")
    suspend fun getAllConversationsOnce(): List<ConversationEntity>
    
    /**
     * 根据ID获取会话
     */
    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    suspend fun getConversationById(conversationId: Long): ConversationEntity?
    
    /**
     * 根据ID获取会话（Flow）
     */
    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    fun getConversationByIdFlow(conversationId: Long): Flow<ConversationEntity?>
    
    /**
     * 更新会话的更新时间
     */
    @Query("UPDATE conversations SET updated_at = :timestamp WHERE id = :conversationId")
    suspend fun updateConversationTimestamp(conversationId: Long, timestamp: Long)
    
    /**
     * 更新会话的消息数量
     */
    @Query("UPDATE conversations SET message_count = :count WHERE id = :conversationId")
    suspend fun updateMessageCount(conversationId: Long, count: Int)
    
    /**
     * 切换置顶状态
     */
    @Query("UPDATE conversations SET is_pinned = :isPinned WHERE id = :conversationId")
    suspend fun togglePin(conversationId: Long, isPinned: Boolean)
    
    /**
     * 搜索会话标题
     */
    @Query("SELECT * FROM conversations WHERE title LIKE '%' || :keyword || '%' ORDER BY updated_at DESC")
    fun searchConversations(keyword: String): Flow<List<ConversationEntity>>
}
