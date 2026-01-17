package com.interlink.mesh

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import com.interlink.mesh.ui.theme.screens.*
import com.interlink.mesh.util.NotificationUtils
import com.interlink.mesh.viewmodel.ChatViewModel
import com.interlink.mesh.viewmodel.ChatViewModelFactory

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
            val user = prefs.getString("user_id", "Student") ?: "Student"
        }
    }

    // Rank Helper: Defines "Depth" for sliding animations
    // Splash(0) -> Login(1) -> Home(2) -> Search/Profile/ChatList(3) -> Chat(4)
    private fun getScreenRank(route: String): Int {
        return when (route) {
            "splash" -> 0
            "login" -> 1
            "home" -> 2
            "search" -> 3      // Same depth as ChatList
            "profile" -> 3     // Same depth as ChatList
            "chat_list" -> 3
            "chat" -> 4        // Deepest level
            else -> 2
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Mesh)
        super.onCreate(savedInstanceState)

        // 1. Initialize Notification Channel (Required for Android 8+)
        NotificationUtils.createNotificationChannel(this)

        // --- Dependencies ---
        val context = applicationContext
        val database = AppDatabase.getDatabase(context)
        val connectivityManager = AndroidConnectivityManager(context)
        val firebaseService = FirebaseService()
        val syncService = SyncService(firebaseService)
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val savedUser = prefs.getString("user_id", null)
        val meshManager = MeshNetworkManager(this)

        // --- Logic & Repositories ---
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

        val factory = ChatViewModelFactory(repository, meshManager)
        val mainViewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]

        if (savedUser != null) {
            mainViewModel.setUserIdentity(savedUser)
        }

        setContent {
            var currentScreen by remember { mutableStateOf("splash") }
            val discoveredNearbyUsers by mainViewModel.nearbyUsers.collectAsState()

            CampusMeshTheme {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        val initialRank = getScreenRank(initialState)
                        val targetRank = getScreenRank(targetState)
                        val animDuration = 400

                        if (initialState == "splash") {
                            // SPLASH -> ANY: Zoom In + Fade Out
                            fadeIn(animationSpec = tween(700)) + scaleIn(initialScale = 0.92f, animationSpec = tween(700)) togetherWith
                                    fadeOut(animationSpec = tween(700))
                        }
                        else if (targetRank > initialRank) {
                            // FORWARD: New Screen slides in from Right (On Top), Old Screen slides Left (Behind)
                            (slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(animDuration)) togetherWith
                                    slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(animDuration)) + fadeOut(targetAlpha = 0.9f)).apply {
                                targetContentZIndex = 1f
                            }
                        }
                        else {
                            // BACKWARD: Old Screen slides out to Right (On Top), New Screen slides in from Left (Behind)
                            (slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(animDuration)) + fadeIn(initialAlpha = 0.9f) togetherWith
                                    slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(animDuration))).apply {
                                targetContentZIndex = -1f
                            }
                        }
                    },
                    label = "ScreenTransition",
                    modifier = Modifier.fillMaxSize()
                ) { targetState ->

                    when (targetState) {
                        "splash" -> {
                            SplashScreen(
                                onTimeout = {
                                    if (savedUser != null) {
                                        meshManager.startAdvertising(savedUser)
                                        meshManager.startDiscovery()
                                        currentScreen = "home"
                                    } else {
                                        // Permissions for Android 12, 13+
                                        val neededPermissions =
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                arrayOf(
                                                    Manifest.permission.BLUETOOTH_SCAN,
                                                    Manifest.permission.BLUETOOTH_ADVERTISE,
                                                    Manifest.permission.BLUETOOTH_CONNECT,
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.POST_NOTIFICATIONS
                                                )
                                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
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

                                        permissionLauncher.launch(neededPermissions)
                                        currentScreen = "login"
                                    }
                                }
                            )
                        }

                        "login" -> {
                            LoginScreen(
                                onLoginSuccess = { username, fullName, studentId, email ->
                                    prefs.edit {
                                        putString("user_id", username)
                                        putString("full_name", fullName)
                                        putString("student_id", studentId)
                                        putString("email", email)
                                    }
                                    mainViewModel.setUserIdentity(username)
                                    meshManager.startAdvertising(username)
                                    meshManager.startDiscovery()
                                    currentScreen = "home"
                                }
                            )
                        }

                        "home" -> {
                            HomeScreen(
                                chatViewModel = mainViewModel,
                                nearbyUsers = discoveredNearbyUsers.toList(),
                                viewModel = mainViewModel,
                                // Navigation Actions
                                onNavigateToChat = { currentScreen = "chat_list" },
                                onNavigateToSearch = { currentScreen = "search" },
                                onNavigateToProfile = { currentScreen = "profile" },

                                onUserClick = { targetId, targetName ->
                                    val myId = prefs.getString("user_id", "Me") ?: "Me"
                                    val privateChatId = if (myId < targetId) "${myId}_${targetId}" else "${targetId}_${myId}"
                                    mainViewModel.setActiveChat(privateChatId, targetName)
                                    currentScreen = "chat"
                                }
                            )
                        }

                        // --- NEW SCREENS ---

                        "search" -> {
                            SearchScreen(
                                onBack = { currentScreen = "home" },
                                onUserClick = { targetId, targetName ->
                                    // Start chat from search
                                    val myId = prefs.getString("user_id", "Me") ?: "Me"
                                    val privateChatId = if (myId < targetId) "${myId}_${targetId}" else "${targetId}_${myId}"
                                    mainViewModel.setActiveChat(privateChatId, targetName)
                                    currentScreen = "chat"
                                }
                            )
                        }

                        "profile" -> {
                            ProfileScreen(
                                onBack = { currentScreen = "home" },
                                onLogout = {
                                    prefs.edit().clear().apply()
                                    // Optional: Stop meshManager here
                                    currentScreen = "login"
                                }
                            )
                        }

                        // --- CHAT FLOW ---

                        "chat_list" -> {
                            ChatListScreen(
                                nearbyUsers = discoveredNearbyUsers.toList(),
                                onChatClick = { chatId ->
                                    val clickedChat = com.interlink.mesh.ui.theme.screens.sampleChats.find { it.id == chatId }
                                    val name = clickedChat?.name ?: "Chat"
                                    mainViewModel.setActiveChat(chatId, name)
                                    currentScreen = "chat"
                                },
                                onBack = { currentScreen = "home" }
                            )
                        }

                        "chat" -> {
                            ChatScreen(
                                viewModel = mainViewModel,
                                onBack = { currentScreen = "chat_list" }
                            )
                        }
                    }
                }
            }
        }
    }
}