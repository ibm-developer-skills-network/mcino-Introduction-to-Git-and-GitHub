package com.interlink.mesh.data.repository

import android.util.Log
import com.interlink.mesh.data.local.dao.MessageDao
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.model.MessageStatus
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.remote.SyncService
import com.interlink.mesh.data.util.ConnectivityManager
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect

class MessageRepository(
    private val messageDao: MessageDao,
    private val firebaseService: FirebaseService,
    private val connectivityManager: ConnectivityManager,
    private val syncService: SyncService,
    private val relayManager: RelayManager
) {

    // 1. Live Data Stream for UI
    fun getAllMessages(): Flow<List<MessageEntity>> {
        return messageDao.getAllMessages()
    }

    // 2. Incoming Messages Listener
    suspend fun startReceivingMessages() {
        Log.d("Repo", "Starting receiver...")
        try {
            syncService.listenForIncomingMessages().collect { newMessages ->
                Log.d("Repo", "Received ${newMessages.size} messages from Cloud")
                newMessages.forEach { message ->
                    messageDao.insertMessage(message)
                }
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error receiving messages", e)
        }
    }

    // 3. Sending Logic
    suspend fun sendMessage(content: String, senderId: String, receiverId: String) {
        val newMessage = MessageEntity(
            messageId = UUID.randomUUID().toString(),
            senderId = senderId,
            receiverId = receiverId,
            content = content,
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.QUEUED
        )

        // Save Locally (UI shows Queued)
        messageDao.insertMessage(newMessage)
        Log.d("Repo", "Message ${newMessage.messageId} saved as QUEUED")

        // Trigger Sync
        if (connectivityManager.isOnline()) {
            Log.d("Repo", "Online detected. Attempting Relay...")
            relayManager.attemptRelay()
        } else {
            Log.d("Repo", "Offline. Message stays QUEUED until connection returns.")
        }
    }

    // 4. Retry Logic
    suspend fun retryQueuedMessages() {
        relayManager.attemptRelay()
    }
}