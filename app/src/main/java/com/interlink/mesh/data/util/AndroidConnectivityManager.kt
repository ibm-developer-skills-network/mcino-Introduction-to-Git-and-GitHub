package com.interlink.mesh.data.util

import android.content.Context
import android.net.ConnectivityManager as SystemConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
// Removed malformed line: import android.net.NetworkRequestimport
// Removed invalid line: androidx.privacysandbox...
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
// Removed redundant/circular import: import com.interlink.mesh.data.util.NetworkConnectionState

class AndroidConnectivityManager(context: Context) : ConnectivityManager {

    private val systemConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as SystemConnectivityManager

    private val _connectivityState = MutableStateFlow<NetworkConnectionState>(NetworkConnectionState.Offline)
    override val connectivityState: StateFlow<NetworkConnectionState> = _connectivityState.asStateFlow()

    private var isSimulatedOffline = false

    init {
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        systemConnectivityManager.registerNetworkCallback(networkRequest, object : SystemConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                updateState()
            }

            override fun onLost(network: Network) {
                updateState()
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                updateState()
            }
        })

        updateState()
    }

    override val currentState: NetworkConnectionState
        get() = _connectivityState.value

    override fun isOnline(): Boolean {
        return currentState == NetworkConnectionState.Online
    }

    fun setSimulatedOffline(enable: Boolean) {
        isSimulatedOffline = enable
        updateState()
    }

    private fun updateState() {
        if (isSimulatedOffline) {
            _connectivityState.value = NetworkConnectionState.Offline
            return
        }

        val isConnected = checkForRealConnection()
        _connectivityState.value = if (isConnected) NetworkConnectionState.Online else NetworkConnectionState.Offline
    }

    private fun checkForRealConnection(): Boolean {
        val network = systemConnectivityManager.activeNetwork ?: return false
        val activeNetwork = systemConnectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}
