package com.interlink.mesh.data.model

enum class MessageStatus {
    SENT,           // Successfully reached Cloud or Destination
    DELIVERED,      // Recipient confirmed receipt
    READ,           // Recipient opened it
    FAILED,         // Failed to send
    QUEUED,         // Waiting for internet (Cloud mode)
    PENDING_RELAY,  // Waiting for a neighbor (Mesh mode)
    RELAYED         // Successfully passed to a neighbor
}