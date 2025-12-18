package com.interlink.mesh.data.util

import kotlinx.coroutines.flow.StateFlow

interface ConnectivityManager {
    // Current snapshot of state
    val currentState: ConnectivityState

    // A stream of updates (so the app reacts instantly when net drops)
    val connectivityState: StateFlow<ConnectivityState>
    
    // Check if we are considered "Online" right now
    fun isOnline(): Boolean
}