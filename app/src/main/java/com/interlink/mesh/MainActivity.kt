package com.interlink.mesh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.core.content.edit
import androidx.lifecycle.ViewModelProvider
import com.interlink.mesh.data.local.AppDatabase
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.remote.MeshNetworkManager
import com.interlink.mesh.data.remote.SyncService
import com.interlink.mesh.data.repository.MessageRepository
import com.interlink.mesh.data.util.AndroidConnectivityManager
import com.interlink.mesh.ui.theme.CampusMeshTheme
import com.interlink.mesh.ui.theme.screens.ChatListScreen // <--- Make sure this is imported
import com.interlink.mesh.ui.theme.screens.ChatScreen
import com.interlink.mesh.ui.theme.screens.HomeScreen
import com.interlink.mesh.ui.theme.screens.LoginScreen
import com.interlink.mesh.viewmodel.ChatViewModel
import com.interlink.mesh.viewmodel.ChatViewModelFactory
import android.Manifest
import android.os.Build
import androidx.core.app.ActivityCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- 1. Dependencies ---
        val context = applicationContext
        val database = AppDatabase.getDatabase(context)
        val connectivityManager = AndroidConnectivityManager(context)
        val firebaseService = FirebaseService()
        val syncService = SyncService(firebaseService)
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val savedUser = prefs.getString("user_id", null)
        val meshManager = MeshNetworkManager(this)


        // --- 2. Start Screen Logic ---
        val startScreen = if (savedUser != null) "home" else "login"

        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        ActivityCompat.requestPermissions(this, permissions, 101)

        val relayManager = RelayManager(
            messageDao = database.messageDao(),
            firebaseService = firebaseService,
            connectivityManager = connectivityManager
        )

        val repository = MessageRepository(
            messageDao = database.messageDao(),
            firebaseService = firebaseService,
            connectivityManager = connectivityManager,
            syncService = syncService,
            relayManager = relayManager,
            meshManager = meshManager
        )
        // 4. Start advertising automatically when app opens (For testing)
        // In a real app, you might put this in a "Start Mesh" button
        meshManager.startAdvertising("Student_User")
        meshManager.startDiscovery()

        val factory = ChatViewModelFactory(repository, meshManager)
        val mainViewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]

        if (savedUser != null) {
            mainViewModel.setUserIdentity(savedUser)
            meshManager.startAdvertising(savedUser)
            meshManager.startDiscovery()
        }

        setContent {
            // "currentScreen" now handles 4 states: login, home, chat_list, chat
            var currentScreen by remember { mutableStateOf(startScreen) }
            val discoveredNearbyUsers by mainViewModel.nearbyUsers.collectAsState()

            CampusMeshTheme {
                when (currentScreen) {

                    // 1. LOGIN
                    "login" -> LoginScreen(
                        onLoginSuccess = { username, fullName, studentId, email ->
                            prefs.edit {
                                putString("user_id", username)
                                putString("full_name", fullName)
                                putString("student_id", studentId)
                                putString("email", email)
                            }
                            meshManager.startAdvertising(username) // Start advertising with the new name
                            meshManager.startDiscovery()
                            mainViewModel.setUserIdentity(username)
                            currentScreen = "home"
                        }
                    )

                    // 2. HOME (Your original Dashboard)
                    "home" -> {
                        HomeScreen(
                            chatViewModel = mainViewModel,
                            nearbyUsers = discoveredNearbyUsers.toList(),
                            onNavigateToChat = {
                                // CHANGED: Now goes to the LIST of chats, not directly to chat
                                currentScreen = "chat_list"
                            },
                            viewModel = mainViewModel,
                            onUserClick = { targetId, targetName ->
                                val myId = prefs.getString("user_id", "Me") ?: "Me"
                                val privateChatId = if (myId < targetId) "${myId}_${targetId}" else "${targetId}_${myId}"
                                mainViewModel.setActiveChat(privateChatId, targetName)
                                currentScreen = "chat"
                            }
                        )
                    }

                    // 3. CHAT LIST (The new screen)
                    "chat_list" -> {
                        ChatListScreen(
                            nearbyUsers = discoveredNearbyUsers.toList(),
                            onChatClick = { chatId ->

                                // 1. Find the name of the chat (using your sample list)
                                val clickedChat = com.interlink.mesh.ui.theme.screens.sampleChats.find { it.id == chatId }
                                val name = clickedChat?.name ?: "Chat"

                                // 2. CALL THE GREY FUNCTION HERE
                                // This tells the ViewModel to switch to the specific chat
                                mainViewModel.setActiveChat(chatId, name)

                                // 3. Navigate
                                currentScreen = "chat"
                            },
                            onBack = {
                                currentScreen = "home"
                            }
                        )
                    }

                    // 4. CHAT DETAIL (The conversation)
                    "chat" -> {
                        ChatScreen(
                            viewModel = mainViewModel,
                            onBack = {
                                // Back button takes you to the List, not Home
                                currentScreen = "chat_list"
                            }
                        )
                    }
                }
            }
        }
    }
}