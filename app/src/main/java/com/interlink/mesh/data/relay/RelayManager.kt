package com.interlink.mesh.data.relay

import android.util.Log
import com.interlink.mesh.data.local.dao.MessageDao
import com.interlink.mesh.data.model.MessageStatus
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.util.ConnectivityManager

/**
 * Handles the "Store-and-Forward" logic.
 * This component acts as a bridge: if this device has internet,
 * it helps forward messages that are currently stuck in the local queue.
 */
class RelayManager(
    private val messageDao: MessageDao,
    private val firebaseService: FirebaseService,
    private val connectivityManager: ConnectivityManager
) {

    /**
     * Scans the local database for ANY queued messages and attempts to upload them.
     * In a full mesh system, these messages would have arrived via Bluetooth.
     * In this simulation, we treat any local QUEUED message as a candidate for relay.
     */
    suspend fun attemptRelay() {
        // 1. If I am offline, I cannot act as a relay.
        if (!connectivityManager.isOnline()) {
            Log.d("RelayManager", "Device offline. Cannot relay messages.")
            return
        }

        // 2. Fetch all stuck messages
        val stuckMessages = messageDao.getMessagesByStatus(listOf(MessageStatus.QUEUED))
        
        if (stuckMessages.isEmpty()) {
            return
        }

        Log.d("RelayManager", "Found ${stuckMessages.size} messages to relay...")

        // 3. Forward them to the cloud
        stuckMessages.forEach { message ->
            val success = firebaseService.sendMessage(message)
            
            if (success) {
                // Mark as SENT so we don't try again
                messageDao.updateMessageStatus(message.messageId, MessageStatus.SENT)
                Log.d("RelayManager", "Successfully relayed message: ${message.messageId}")
            } else {
                Log.e("RelayManager", "Failed to relay message: ${message.messageId}")
            }
        }
    }
}