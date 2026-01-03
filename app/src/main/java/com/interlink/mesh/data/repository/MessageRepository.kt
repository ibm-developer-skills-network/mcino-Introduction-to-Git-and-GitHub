package com.interlink.mesh.data.repository

import android.util.Log
import com.google.gson.Gson // Ensure this import is here
import com.interlink.mesh.data.local.dao.MessageDao
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.model.MessageStatus
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.remote.MeshNetworkManager
import com.interlink.mesh.data.remote.SyncService
import com.interlink.mesh.data.util.ConnectivityManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MessageRepository(
    private val messageDao: MessageDao,
    private val firebaseService: FirebaseService,
    private val connectivityManager: ConnectivityManager,
    private val syncService: SyncService,
    private val relayManager: RelayManager,
    private val meshManager: MeshNetworkManager // <--- 1. NEW DEPENDENCY
) {

    // Helper to turn messages into text for Bluetooth
    private val gson = Gson()
    init {
        // Listen for MESH messages
        meshManager.setOnMessageReceivedListener { jsonString ->
            receiveMeshMessage(jsonString)
        }
    }

    // 1. Live Data Stream for UI
    fun getAllMessages(): Flow<List<MessageEntity>> {
        return messageDao.getAllMessages()
    }

    // 2. Incoming Messages Listener
    suspend fun startReceivingMessages(myUserId: String) {
        Log.d("Repo", "Starting receiver for user: $myUserId")
        try {
            syncService.listenForIncomingMessages(myUserId).collect { newMessages ->
                Log.d("Repo", "Received ${newMessages.size} messages from Cloud")
                newMessages.forEach { message ->
                    messageDao.insertMessage(message)
                }
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error receiving messages", e)
        }
    }

    // 3. SEND FUNCTION (Updated for Mesh)
    suspend fun sendMessage(message: MessageEntity) {

        // LOGIC: Is this a "Fixed Room" (Group/Confessions) or a "Dynamic Private Chat"?
        val isFixedRoom = message.receiverId == "confessions" ||
                message.receiverId.startsWith("group_") ||
                // For the hardcoded 'user_' samples, treat them as rooms so they work instantly for the demo
                message.receiverId.startsWith("user_")

        val finalMessage = if (isFixedRoom) {
            // Case A: It's a Group/Fixed Chat. DO NOT CHANGE THE ID.
            message
        } else {
            // Case B: It's a Mesh Peer (Private 1-on-1).
            // We must sort IDs to ensure both phones generate the same Chat ID (A_B)
            val myId = message.senderId
            val targetId = message.receiverId
            val privateChatId = if (myId < targetId) "${myId}_${targetId}" else "${targetId}_${myId}"

            message.copy(chatId = privateChatId)
        }

        // 2. Save Locally
        messageDao.insertMessage(finalMessage)
        Log.d("Repo", "Message saved for Chat: ${finalMessage.chatId}")

        // 3. Routing
        if (connectivityManager.isOnline()) {
            relayManager.attemptRelay()
        } else {
            sendViaMesh(finalMessage)
        }
    }

    // 4. MESH SENDER (The new logic)
    private suspend fun sendViaMesh(message: MessageEntity) {
        // A. Update status locally so UI knows it's waiting for a neighbor
        // (Create a copy with new status because data classes are immutable)
        val meshMessage = message.copy(status = MessageStatus.PENDING_RELAY)
        messageDao.insertMessage(meshMessage)

        // B. Convert to JSON
        val jsonPayload = gson.toJson(meshMessage)

        // C. Broadcast to neighbors
        meshManager.broadcastPayload(jsonPayload)
    }

    // 5. Retry Logic
    suspend fun retryQueuedMessages() {
        if (connectivityManager.isOnline()) {
            relayManager.attemptRelay()
        } else {
            // If still offline, try broadcasting mesh packets again
            // (Optional: You could grab all QUEUED messages and re-broadcast them here)
        }
    }
    private fun receiveMeshMessage(jsonString: String) {
        // Use repoScope.launch if you set that up, otherwise GlobalScope is fine for the hackathon
        kotlinx.coroutines.GlobalScope.launch {
            try {
                val incomingMsg = gson.fromJson(jsonString, MessageEntity::class.java)

                // 1. DEDUPLICATION (Stop infinite loops)
                if (messageDao.getMessageById(incomingMsg.messageId) != null) {
                    Log.d("Repo", "Duplicate message ignored: ${incomingMsg.messageId}")
                    return@launch
                }

                // TODO: HARDCODED ID FOR DEMO - Change this to your actual logic!
                val myUserId = "user_A"

                if (incomingMsg.receiverId == myUserId) {
                    // --- CASE 1: IT IS FOR ME ---
                    Log.d("Repo", "🎉 Message reached destination (Me)!")

                    // We mark it as DELIVERED so the UI knows it's a valid received message
                    val myMessage = incomingMsg.copy(status = MessageStatus.DELIVERED)
                    messageDao.insertMessage(myMessage)

                } else {
                    // --- CASE 2: I AM A RELAY NODE ---
                    Log.d("Repo", "This is for ${incomingMsg.receiverId}. I will pass it on.")

                    // Step A: Save it as PENDING_RELAY first (so we don't lose it)
                    val relayMessage = incomingMsg.copy(status = MessageStatus.PENDING_RELAY)
                    messageDao.insertMessage(relayMessage)

                    // Step B: Decide how to pass it on
                    if (connectivityManager.isOnline()) {
                        // We have internet! Let RelayManager upload it to cloud later.
                        Log.d("Repo", "I have internet. Holding for Cloud Relay.")
                    } else {
                        // We are OFFLINE! Hot Potato Mode.
                        // Re-broadcast immediately to neighbors.
                        Log.d("Repo", "Offline. Re-broadcasting to mesh...")

                        // Small random delay prevents packet collision if 2 phones hear it at once
                        kotlinx.coroutines.delay((100..500).random().toLong())

                        meshManager.broadcastPayload(jsonString)

                        // Step C: Update status to RELAYED so we know we did our job
                        messageDao.updateMessageStatus(incomingMsg.messageId, MessageStatus.RELAYED)
                    }
                }

            } catch (e: Exception) {
                Log.e("Repo", "Failed to parse mesh message", e)
            }
        }
    }
}