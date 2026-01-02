package com.interlink.mesh

import android.app.Application
import com.interlink.mesh.data.local.AppDatabase
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.remote.MeshNetworkManager
import com.interlink.mesh.data.remote.SyncService
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.repository.MessageRepository
import com.interlink.mesh.data.util.AndroidConnectivityManager
import com.interlink.mesh.viewmodel.ChatViewModelFactory

class MeshApplication : Application() {

    // 1. Create the Database (Singleton)
    private val database by lazy { AppDatabase.getDatabase(this) }

    // 2. Create the Low-Level Services
    // (Assuming these classes have simple constructors or use Context)
    private val meshManager by lazy { MeshNetworkManager(this) }
    // Change 'ConnectivityManager' to 'AndroidConnectivityManager'
    private val connectivityManager by lazy { AndroidConnectivityManager(this) }
    private val firebaseService by lazy { FirebaseService() }

    // 3. Create Intermediate Services
    private val relayManager by lazy {
        RelayManager(
            messageDao = database.messageDao(),
            firebaseService = firebaseService,
            connectivityManager = connectivityManager
        )
    }
    private val syncService by lazy {
        SyncService(firebaseService)
    }

    // 4. Create the Repository (injecting everything above)
    val messageRepository by lazy {
        MessageRepository(
            messageDao = database.messageDao(),
            firebaseService = firebaseService,
            connectivityManager = connectivityManager,
            syncService = syncService,
            relayManager = relayManager,
            meshManager = meshManager
        )
    }

    // 5. Create the ViewModel Factory
    // This allows the Activity to just ask for "ChatViewModel" without knowing all the messy details above.
    val viewModelFactory by lazy {
        ChatViewModelFactory(
            messageRepository,
            meshManager
        )
    }

    override fun onCreate() {
        super.onCreate()
        // Optional: Initialize things that need to start immediately
        // meshManager.initialize()
    }
}