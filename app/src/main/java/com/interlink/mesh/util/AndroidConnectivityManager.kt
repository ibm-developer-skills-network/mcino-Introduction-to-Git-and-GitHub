package com.interlink.mesh.data.util

import android.content.Context
import android.net.ConnectivityManager as SystemConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidConnectivityManager(context: Context) : ConnectivityManager {

    private val systemConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as SystemConnectivityManager

    // Holds the current state (Reactive)
    private val _connectivityState = MutableStateFlow(ConnectivityState.OFFLINE)
    override val connectivityState: StateFlow<ConnectivityState> = _connectivityState.asStateFlow()

    // Hackathon Feature: Force "Offline Mode" for demos
    private var isSimulatedOffline = false

    init {
        // Start listening to network changes immediately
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
        
        // Initial check
        updateState()
    }

    override val currentState: ConnectivityState
        get() = _connectivityState.value

    override fun isOnline(): Boolean {
        return currentState == ConnectivityState.ONLINE
    }

    /**
     * Call this from your UI Toggle to force the app Offline/Online
     */
    fun setSimulatedOffline(enable: Boolean) {
        isSimulatedOffline = enable
        updateState()
    }

    private fun updateState() {
        if (isSimulatedOffline) {
            _connectivityState.value = ConnectivityState.OFFLINE
            return
        }

        val isConnected = checkForRealConnection()
        _connectivityState.value = if (isConnected) ConnectivityState.ONLINE else ConnectivityState.OFFLINE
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