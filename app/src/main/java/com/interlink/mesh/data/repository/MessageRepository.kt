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

class MessageRepository(
    private val messageDao: MessageDao,
    private val firebaseService: FirebaseService,
    private val connectivityManager: ConnectivityManager,
    private val syncService: SyncService,
    private val relayManager: RelayManager
) {

    /**
     * The Single Source of Truth.
     * UI should ONLY observe this, never fetch from Firebase directly.
     */
    suspend fun getAllMessages(): List<MessageEntity> {
        return messageDao.getAllMessages()
    }

    /**
     * The Core Logic: "Save Locally First, Then Try Cloud"
     */
    suspend fun sendMessage(content: String, senderId: String, receiverId: String) {
        // 1. Create the message object
        val newMessage = MessageEntity(
            messageId = UUID.randomUUID().toString(),
            senderId = senderId,
            receiverId = receiverId,
            content = content,
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.QUEUED // Default to QUEUED
        )

        // 2. ALWAYS save to local database first (Offline-first guarantee)
        messageDao.insertMessage(newMessage)
        Log.d("Repo", "Message saved locally: ${newMessage.messageId}")

        // 3. Check connectivity
        if (connectivityManager.isOnline()) {
            trySyncMessage(newMessage)
        } else {
            Log.d("Repo", "Device is offline. Message stays QUEUED.")
        }
    }

    /**
     * Helper to upload and update status
     */
    private suspend fun trySyncMessage(message: MessageEntity) {
        val success = firebaseService.sendMessage(message)
        if (success) {
            // Update local DB to show "Checkmark" (SENT)
            messageDao.updateStatus(message.messageId, MessageStatus.SENT.name)
            Log.d("Repo", "Message synced & status updated to SENT")
        }
    }

    /**
     * Called when:
     * 1. App starts
     * 2. Connectivity comes back (we will hook this up to a Worker later)
     */
    suspend fun retryQueuedMessages() {
        Log.d("Repo", "Triggering Relay Manager to handle queued messages...")
        relayManager.attemptRelay()
    }
    /**
     * Call this in your ViewModel init block to start receiving messages.
     */
    suspend fun startReceivingMessages() {
        syncService.listenForIncomingMessages().collect { newMessages ->
            // When cloud sends messages, save them to Local DB
            newMessages.forEach { message ->
                messageDao.insertMessage(message)
            }
            Log.d("Repo", "Saved ${newMessages.size} incoming messages to Room")
        }
    }
}