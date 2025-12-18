package com.interlink.mesh.data.model

/**
 * Represents the lifecycle state of a message.
 */
enum class MessageStatus {
    QUEUED,      // Stored locally, waiting for network
    SENT,        // Uploaded to backend
    DELIVERED,   // Received by target
    FAILED       // Delivery attempt failed
}
