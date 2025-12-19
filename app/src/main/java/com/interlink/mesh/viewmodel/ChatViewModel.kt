package com.interlink.mesh.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.repository.MessageRepository
import com.interlink.mesh.data.util.AndroidConnectivityManager
import com.interlink.mesh.data.util.NetworkConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: MessageRepository,
    private val connectivityManager: AndroidConnectivityManager
) : ViewModel() {
    val messages: StateFlow<List<MessageEntity>> = repository.getAllMessages()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val connectivityStatus: StateFlow<NetworkConnectionState> = connectivityManager.connectivityState
        .stateIn(viewModelScope, SharingStarted.Lazily, NetworkConnectionState.Offline)

    private val _isDemoMode = MutableStateFlow(false)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode

    private var _currentUserId: String = "Unknown_User"
    val currentUserId: String
        get() = _currentUserId


    init {
        // This starts the "Radio Receiver" to listen for cloud messages
        viewModelScope.launch {
            try {
                repository.startReceivingMessages()
            } catch (e: Exception) {
                // Log error if sync fails
                e.printStackTrace()
            }
        }
    }

    fun setUserIdentity(userId: String) {
        _currentUserId = userId
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            val senderId = _currentUserId
            val receiverId = "Class_A"

            // 👇 Just send it. No need to reload messages manually anymore!
            repository.sendMessage(content, senderId, receiverId)
        }
    }

    fun toggleDemoMode() {
        val newState = !_isDemoMode.value
        _isDemoMode.value = newState
        connectivityManager.setSimulatedOffline(newState)

        if (!newState) {
            viewModelScope.launch {
                repository.retryQueuedMessages()
            }
        }
    }
}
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