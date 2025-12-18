package com.interlink.mesh.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.interlink.mesh.data.model.MessageStatus

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val messageId: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long,
    val status: MessageStatus
)
