package com.interlink.mesh.data.util

import kotlinx.coroutines.flow.StateFlow

/** * Interface for observing network connectivity.
 */
interface ConnectivityManager {
    val connectivityState: StateFlow<NetworkConnectionState>
    val currentState: NetworkConnectionState
    fun isOnline(): Boolean
}
