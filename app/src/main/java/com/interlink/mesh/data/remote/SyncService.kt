package com.interlink.mesh.data.remote

import android.util.Log
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.model.MessageStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SyncService(private val firebaseService: FirebaseService) {

    private val db = FirebaseFirestore.getInstance()

    // Pass 'currentUserId' so we know which messages are ours!
    fun listenForIncomingMessages(currentUserId: String): Flow<List<MessageEntity>> = callbackFlow {
        Log.d("SyncService", "Starting live listener...")

        val query = db.collection("messages")

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null) return@addSnapshotListener

            val incomingMessages = mutableListOf<MessageEntity>()

            snapshots?.documentChanges?.forEach { change ->
                if (change.type == DocumentChange.Type.ADDED) {
                    val data = change.document.data
                    val senderId = data["senderId"] as? String ?: "Unknown"

                    // --- FIX 1: Detect if this message is from ME ---
                    // If senderId matches my ID, it is 'Me' (Right Side)
                    val isMyMessage = (senderId == currentUserId)

                    val message = MessageEntity(
                        messageId = change.document.id,
                        senderId = senderId,
                        receiverId = data["receiverId"] as? String ?: "Broadcast",
                        content = data["content"] as? String ?: "",
                        timestamp = (data["timestamp"] as? Long) ?: System.currentTimeMillis(),
                        status = MessageStatus.SENT,

                        // --- FIX 2: Correct Chat ID ---
                        // If we are sender, chat ID is receiver. If we are receiver, chat ID is sender.
                        // Ideally, just trust the field 'chatId' from Firebase
                        chatId = data["chatId"] as? String ?: "general",

                        // --- FIX 3: Correct 'isMe' logic ---
                        isMe = isMyMessage,

                        senderName = data["senderName"] as? String ?: "Unknown"
                    )
                    incomingMessages.add(message)
                }
            }

            if (incomingMessages.isNotEmpty()) {
                trySend(incomingMessages)
            }
        }

        awaitClose { registration.remove() }
    }
}