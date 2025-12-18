package com.interlink.mesh.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.repository.MessageRepository
import com.interlink.mesh.data.util.AndroidConnectivityManager
import com.interlink.mesh.data.util.ConnectivityState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: MessageRepository,
    private val connectivityManager: AndroidConnectivityManager
) : ViewModel() {
    private var currentUserId: String = "Unknown_User"

    // 1. Stream of Messages (UI auto-updates when this changes)
    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages

    // 2. Stream of Connectivity Status (For the "Offline" badge)
    val connectivityStatus: StateFlow<ConnectivityState> = connectivityManager.connectivityState
        .stateIn(viewModelScope, SharingStarted.Lazily, ConnectivityState.OFFLINE)

    // 3. Helper for the UI to know if we are in "Demo Mode"
    private val _isDemoMode = MutableStateFlow(false)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode

    init {
        loadMessages()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            // In a real app, this would be a Flow from Room. 
            // For hackathon, we poll or fetch on events. 
            // Let's keep it simple: fetch once, and re-fetch on send.
            _messages.value = repository.getAllMessages()
        }
    }
    fun setUserIdentity(userId: String) {
        currentUserId = userId
    }

    /**
     * User clicked "Send"
     */
    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            // Hardcoded IDs for Demo (You can change these later)
            val senderId = currentUserId 
            val receiverId = "Class_A" // Broadcast to class

            repository.sendMessage(content, senderId, receiverId)
            
            // Refresh list
            _messages.value = repository.getAllMessages()
        }
    }

    /**
     * TOGGLE: "Simulate Offline" (The Hackathon Magic Button)
     */
    fun toggleDemoMode() {
        val newState = !_isDemoMode.value
        _isDemoMode.value = newState
        connectivityManager.setSimulatedOffline(newState)
        
        // If we just went back Online, try to sync the queue!
        if (!newState) {
            viewModelScope.launch {
                repository.retryQueuedMessages()
                _messages.value = repository.getAllMessages() // Refresh to see checkmarks
            }
        }
    }
}

/**
 * Factory to create the ViewModel (Needed because we pass arguments to it)
 */
class ChatViewModelFactory(
    private val repository: MessageRepository,
    private val connectivityManager: AndroidConnectivityManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(repository, connectivityManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}