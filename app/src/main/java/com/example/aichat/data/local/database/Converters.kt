package com.example.aichat.data.local.database

import androidx.room.TypeConverter
import com.example.aichat.data.local.entity.MessageStatus
import com.example.aichat.data.local.entity.MessageType

/**
 * Room 类型转换器
 * 用于转换枚举类型等非基本类型
 */
class Converters {
    
    @TypeConverter
    fun fromMessageStatus(status: MessageStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toMessageStatus(value: String): MessageStatus {
        return MessageStatus.valueOf(value)
    }
    
    @TypeConverter
    fun fromMessageType(type: MessageType): String {
        return type.name
    }
    
    @TypeConverter
    fun toMessageType(value: String): MessageType {
        return MessageType.valueOf(value)
    }
}
