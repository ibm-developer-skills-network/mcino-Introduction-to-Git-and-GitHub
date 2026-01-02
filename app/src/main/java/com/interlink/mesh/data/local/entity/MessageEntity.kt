package com.interlink.mesh.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.interlink.mesh.data.model.MessageStatus
import com.interlink.mesh.data.model.MessageType

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val messageId: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long,
    val status: MessageStatus,
    val chatId: String,
    val isMe: Boolean,
    val senderName: String,
    val type: MessageType = MessageType.CHAT,
    val originalSenderId: String = senderId,
    val hopCount: Int = 0,
    val maxHops: Int = 10,
    val isRelayed: Boolean = false
)
