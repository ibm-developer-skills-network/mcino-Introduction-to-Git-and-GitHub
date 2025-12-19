package com.interlink.mesh.data.local.dao

import androidx.room.*
import com.interlink.mesh.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE status = :status ORDER BY timestamp ASC")
    suspend fun getMessagesByStatus(status: String): List<MessageEntity>

    // Update the status of a message
    @Query("UPDATE messages SET status = :newStatus WHERE messageId = :id")
    suspend fun updateStatus(id: String, newStatus: String)

    // Fetch all messages ordered by timestamp
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Delete
    suspend fun deleteMessage(message: MessageEntity)
}
