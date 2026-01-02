package com.interlink.mesh.data.remote

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.Strategy
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import kotlinx.coroutines.flow.asStateFlow

class MeshNetworkManager(private val context: Context) {

    private val TAG = "MeshNetworkManager"
    private val connectedEndpoints = mutableListOf<String>()
    // 1. Data model for a found person
    data class DiscoveredUser(val endpointId: String, val name: String)

    // 2. The list that the UI will observe
    private val _nearbyUsers = kotlinx.coroutines.flow.MutableStateFlow<Set<DiscoveredUser>>(emptySet())
    val nearbyUsers = _nearbyUsers.asStateFlow() // Use: import kotlinx.coroutines.flow.asStateFlow

    // STRATEGY: P2P_CLUSTER allows us to be both a sender and a receiver (Many-to-Many)
    // This is crucial for a mesh network where everyone talks to everyone.
    private val STRATEGY = Strategy.P2P_CLUSTER
    private val SERVICE_ID = "com.interlink.mesh"
    private var onMessageReceived: ((String) -> Unit)? = null

    fun setOnMessageReceivedListener(listener: (String) -> Unit) {
        this.onMessageReceived = listener
    }

    private val connectionsClient = Nearby.getConnectionsClient(context)

    // --- 1. THE HANDSHAKE MANAGER ---
    // This object handles the events when two phones find each other.
    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {

        // Step A: Someone found us and wants to connect
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            Log.d(TAG, "Connection Initiated: ${info.endpointName}")

            // SECURITY NOTE: In a real app, we would check a "Token" here to verify identity.
            // For this version, we Automatically Accept everyone to make the Mesh work easily.
            connectionsClient.acceptConnection(endpointId, payloadCallback)
        }

        // Step B: The connection succeeded or failed
        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            when (result.status.statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> {
                    Log.d(TAG, "Connected to $endpointId! We can now send data.")
                    connectedEndpoints.add(endpointId)
                }
                ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED -> {
                    Log.d(TAG, "Connection rejected by $endpointId")
                }
                else -> {
                    Log.d(TAG, "Connection failed with code: ${result.status.statusCode}")
                }
            }
        }

        // Step C: They walked away or turned off their phone
        override fun onDisconnected(endpointId: String) {
            Log.d(TAG, "Disconnected from $endpointId")
            connectedEndpoints.remove(endpointId)
        }
    }

    // --- 2. THE DATA RECEIVER ---
    // This handles actual messages coming in. We will fill this later.
    private val payloadCallback = object : com.google.android.gms.nearby.connection.PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: com.google.android.gms.nearby.connection.Payload) {
            val bytes = payload.asBytes()
            if (bytes != null) {
                // 2. Convert to String (JSON)
                val messageJson = String(bytes, Charsets.UTF_8)
                Log.d(TAG, "Received packet from $endpointId: $messageJson")

                // 3. Pass it up to the Repository
                onMessageReceived?.invoke(messageJson)
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: com.google.android.gms.nearby.connection.PayloadTransferUpdate) {
            // Used for progress bars on large files (we can ignore for text for now)
        }
    }

    // --- 3. START ADVERTISING (I am here!) ---
    fun startAdvertising(userNickname: String) {
        val options = AdvertisingOptions.Builder()
            .setStrategy(STRATEGY)
            .build()

        connectionsClient.startAdvertising(
            userNickname,   // The name others will see (e.g., "User_99")
            SERVICE_ID,     // Allows only our app to see our app
            connectionLifecycleCallback, // Who handles the handshake?
            options
        )
            .addOnSuccessListener {
                Log.d(TAG, "Advertising Started... Waiting for neighbors.")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Advertising Failed: ${e.message}")
            }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            Log.d(TAG, "Found neighbor: ${info.endpointName}")
            val foundUser = DiscoveredUser(endpointId, info.endpointName)
            _nearbyUsers.value += foundUser

            // CRITICAL STEP: The Request
            // We found someone advertising. Now we ask: "Can we connect?"
            // We pass 'connectionLifecycleCallback' so we handle the result in the same place as the advertiser.
            connectionsClient.requestConnection(
                "User_Unknown", // Our temp name (The other side will see their own nickname logic)
                endpointId,
                connectionLifecycleCallback
            )
                .addOnSuccessListener {
                    Log.d(TAG, "Connection Requested to $endpointId")
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to request connection: ${e.message}")
                }
        }

        override fun onEndpointLost(endpointId: String) {
            Log.d(TAG, "Lost sight of neighbor: $endpointId")
            _nearbyUsers.value = _nearbyUsers.value.filter { it.endpointId != endpointId }.toSet()
        }
    }

    fun startDiscovery() {
        val options = DiscoveryOptions.Builder()
            .setStrategy(STRATEGY)
            .build()

        connectionsClient.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback,
            options
        )
            .addOnSuccessListener {
                Log.d(TAG, "Discovery Started... Scanning for signals.")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Discovery Failed: ${e.message}")
            }
    }

    fun stopAll() {
        connectionsClient.stopAdvertising()
        connectionsClient.stopDiscovery()
        connectionsClient.stopAllEndpoints()
    }

    fun broadcastPayload(messageJson: String) {
        if (connectedEndpoints.isEmpty()) return
        val bytes = messageJson.toByteArray(Charsets.UTF_8)
        val payload = com.google.android.gms.nearby.connection.Payload.fromBytes(bytes)

        connectionsClient.sendPayload(connectedEndpoints, payload)
            .addOnSuccessListener {
                Log.d(TAG, "Message broadcasted to ${connectedEndpoints.size} neighbors.")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to broadcast: ${e.message}")
            }
    }
}