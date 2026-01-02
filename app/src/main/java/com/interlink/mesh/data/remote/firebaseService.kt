package com.interlink.mesh.data.remote

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.interlink.mesh.data.local.entity.MessageEntity
import kotlinx.coroutines.tasks.await

class FirebaseService {

    private val db = FirebaseFirestore.getInstance()

    /**
     * Uploads a message to the "messages" collection in Firestore.
     * We use .await() to make it a suspending function (good for Coroutines).
     */
    suspend fun sendMessage(message: MessageEntity): Boolean {
        return try {
            // We store the message using its ID as the document ID
            db.collection("messages")
                .document(message.messageId)
                .set(message)
                .await()
            
            Log.d("FirebaseService", "Message sent successfully: ${message.messageId}")
            true
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error sending message", e)
            false
        }
    }
    fun saveUser(user: com.interlink.mesh.data.model.User) {
        // We use 'username' as the document ID so we don't get duplicates
        db.collection("users").document(user.username).set(user)
            .addOnSuccessListener {
                android.util.Log.d("Firebase", "User saved successfully")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("Firebase", "Error saving user", e)
            }
    }
}