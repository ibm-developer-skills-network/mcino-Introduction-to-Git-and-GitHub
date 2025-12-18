package com.interlink.mesh.data.model

/**
 * Core message model used across the app.
 * This class is UI-agnostic and backend-first.
 */
data class Message(
    val messageId: String,          // Unique ID (UUID)
    val senderId: String,            // User who sends the message
    val receiverId: String,          // User ID or Group/Class ID
    val content: String,             // Message body
    val timestamp: Long,             // Time of creation (epoch millis)
    val status: MessageStatus        // Delivery state
)
