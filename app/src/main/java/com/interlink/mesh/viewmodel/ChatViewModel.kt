package com.interlink.mesh.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.model.MessageStatus
import com.interlink.mesh.data.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.lifecycle.viewModelScope
import com.interlink.mesh.data.remote.MeshNetworkManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


class ChatViewModel(
    private val repository: MessageRepository,
    private val meshManager: MeshNetworkManager
) : ViewModel() {

    // --- VARIABLES ---
    private var _currentUserId: String? = null

    // Tracks which chat is currently open (e.g. "Engineering Group")
    private val _currentChatId = MutableStateFlow("general")
    private val _currentChatName = MutableStateFlow("Chat")

    val currentChatName = _currentChatName.asStateFlow()

    // --- FIX #1: SEPARATE CHATS ---
    // Instead of just giving 'repository.allMessages', we FILTER it.
    // We combine the "All Messages" list with the "Current Chat ID".
    // Result: The UI only receives messages belonging to the active chat.
    val messages = repository.getAllMessages().combine(_currentChatId) { allMessages, currentId ->
        allMessages.filter { it.chatId == currentId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val nearbyUsers = meshManager.nearbyUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )


    // --- FUNCTIONS ---

    fun setUserIdentity(userId: String) {
        _currentUserId = userId
        // Start listening for incoming messages for this user
        viewModelScope.launch {
            try {
                repository.startReceivingMessages(userId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setActiveChat(chatId: String, chatName: String) {
        _currentChatId.value = chatId
        _currentChatName.value = chatName
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            val targetId = _currentChatId.value
            val senderId = _currentUserId ?: "Unknown"

            // --- FIX #2: ALIGNMENT (RIGHT SIDE) ---
            val msg = MessageEntity(
                messageId = UUID.randomUUID().toString(),
                senderId = senderId,
                receiverId = targetId,
                content = content,
                timestamp = System.currentTimeMillis(),
                status = MessageStatus.QUEUED,

                // These 3 lines fix the "Left Side" and "Wrong Chat" bugs
                chatId = targetId,   // 1. Tags it for this specific room
                isMe = true,         // 2. Forces it to the RIGHT side
                senderName = senderId
            )
            repository.sendMessage(msg)
        }
    }
}