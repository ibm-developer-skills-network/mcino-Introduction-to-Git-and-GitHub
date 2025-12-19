package com.interlink.mesh.data.util

sealed class NetworkConnectionState {
    data object Online : NetworkConnectionState()
    data object Offline : NetworkConnectionState()
}

