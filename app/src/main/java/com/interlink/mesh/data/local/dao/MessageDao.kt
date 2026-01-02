package com.interlink.mesh.data.local.dao

import androidx.room.*
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.model.MessageStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // FIXED: Accepts a List of statuses (needed for RelayManager to grab QUEUED + PENDING_RELAY)
    @Query("SELECT * FROM messages WHERE status IN (:statuses) ORDER BY timestamp ASC")
    suspend fun getMessagesByStatus(statuses: List<MessageStatus>): List<MessageEntity>

    // FIXED: Renamed parameter to match the query variable
    @Query("UPDATE messages SET status = :newStatus WHERE messageId = :id")
    suspend fun updateMessageStatus(id: String, newStatus: MessageStatus)

    // Fetch all messages for the UI
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE messageId = :id LIMIT 1")
    suspend fun getMessageById(id: String): MessageEntity?

    @Delete
    suspend fun deleteMessage(message: MessageEntity)
}