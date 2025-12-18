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

class SyncService {

    private val db = FirebaseFirestore.getInstance()

    /**
     * Opens a Live Connection to Firestore.
     * Whenever a new message appears in the cloud, this function instantly "emits" it.
     *
     * We use Kotlin Flow (callbackFlow) to handle the stream of data safely.
     */
    fun listenForIncomingMessages(): Flow<List<MessageEntity>> = callbackFlow {
        Log.d("SyncService", "Starting live listener for messages...")

        // 1. Define the query
        // For Hackathon: Listen to ALL messages (easiest to demo).
        // For Production: You would filter by .whereEqualTo("receiverId", myUserId)
        val query = db.collection("messages")
            //.whereEqualTo("receiverId", "Student_1") // Uncomment this later if you want privacy

        // 2. Attach the listener
        val registration: ListenerRegistration = query.addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.e("SyncService", "Listen failed.", e)
                return@addSnapshotListener
            }

            val incomingMessages = mutableListOf<MessageEntity>()

            if (snapshots != null) {
                for (change in snapshots.documentChanges) {
                    // We only care about NEWLY ADDED messages
                    if (change.type == DocumentChange.Type.ADDED) {
                        try {
                            val data = change.document.data
                            
                            // Convert Firestore data back to our MessageEntity
                            // We use safe calls (?.) to prevent crashes if fields are missing
                            val message = MessageEntity(
                                messageId = change.document.id,
                                senderId = data["senderId"] as? String ?: "Unknown",
                                receiverId = data["receiverId"] as? String ?: "Broadcast",
                                content = data["content"] as? String ?: "",
                                timestamp = (data["timestamp"] as? Long) ?: System.currentTimeMillis(),
                                status = MessageStatus.DELIVERED // It came from cloud, so it is Delivered
                            )
                            incomingMessages.add(message)
                        } catch (err: Exception) {
                            Log.e("SyncService", "Error parsing message", err)
                        }
                    }
                }
            }

            // 3. Send the new messages to whoever is listening (The Repository)
            if (incomingMessages.isNotEmpty()) {
                Log.d("SyncService", "Received ${incomingMessages.size} new messages from Cloud")
                trySend(incomingMessages)
            }
        }

        // 4. Cleanup: When the app stops listening, close the connection
        awaitClose {
            Log.d("SyncService", "Stopping live listener")
            registration.remove()
        }
    }
}