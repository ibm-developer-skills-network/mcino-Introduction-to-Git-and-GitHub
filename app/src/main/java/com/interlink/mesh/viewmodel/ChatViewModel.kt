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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow


class ChatViewModel(
    private val repository: MessageRepository,
    private val meshManager: MeshNetworkManager
) : ViewModel() {

    // --- VARIABLES ---
    private var _currentUserId = MutableStateFlow("")
    val currentUserId = _currentUserId.asStateFlow()

    // Tracks which chat is currently open (e.g. "Engineering Group")
    private val _currentChatId = MutableStateFlow("general")
    private val _currentChatName = MutableStateFlow("Chat")

    val currentChatName = _currentChatName.asStateFlow()

    val nearbyUsers = meshManager.nearbyUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )
    private val confessionTtl = 60 * 1000L // 1 Minute Time-To-Live

    // This ticks every 5 seconds to force the UI to refresh and remove old messages
    private val timeTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(5000)
        }
    }

    // --- 5. MAIN MESSAGE STREAM ---
    // Combines Database + Chat Choice + Time
    val messages = combine(
        repository.getAllMessages(),
        _currentChatId,
        timeTicker
    ) { allMessages, currentId, now ->

        allMessages.filter { msg ->
            // Rule A: Must belong to current chat
            if (msg.chatId != currentId) return@filter false

            // Rule B: If Confessions, check Expiry
            if (currentId == "confessions") {
                val isExpired = (now - msg.timestamp) > confessionTtl
                !isExpired // Hide if expired
            } else {
                true // Show everything else
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- FUNCTIONS ---

    fun setUserIdentity(userId: String) {
        _currentUserId.value = userId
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
            val senderId = _currentUserId.value.ifBlank { "Unknown" }

            val msg = MessageEntity(
                messageId = UUID.randomUUID().toString(),
                senderId = senderId,
                receiverId = targetId,
                content = content,
                timestamp = System.currentTimeMillis(),
                status = MessageStatus.QUEUED,
                chatId = targetId,
                isMe = true,
                senderName = senderId
            )
            repository.sendMessage(msg)
        }
    }
}