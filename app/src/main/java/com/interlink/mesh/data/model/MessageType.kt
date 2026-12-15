package com.interlink.mesh.data.model

enum class MessageType {
    CHAT,           // Normal message
    CONFESSION,     // Anonymous message (Student ID hidden)
    ACK,            // "Acknowledgement" signal (Receipt)
    HEARTBEAT       // Just checking if neighbor is alive
}