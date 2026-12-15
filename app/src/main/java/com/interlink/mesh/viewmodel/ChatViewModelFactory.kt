package com.interlink.mesh.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.interlink.mesh.data.remote.MeshNetworkManager
import com.interlink.mesh.data.repository.MessageRepository

class ChatViewModelFactory(
    private val repository: MessageRepository,
    private val meshManager: MeshNetworkManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(repository, meshManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}