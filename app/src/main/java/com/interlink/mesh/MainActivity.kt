package com.interlink.mesh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.interlink.mesh.data.local.AppDatabase
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.remote.SyncService
import com.interlink.mesh.data.repository.MessageRepository
import com.interlink.mesh.data.util.AndroidConnectivityManager
import com.interlink.mesh.ui.theme.screens.ChatScreen
import com.interlink.mesh.ui.theme.screens.HomeScreen
import com.interlink.mesh.viewmodel.ChatViewModel
import com.interlink.mesh.viewmodel.ChatViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize Dependencies cleanly (Dependency Injection Root)
        // We do this ONCE here, so the ViewModel survives screen rotations.
        val context = applicationContext
        val database = AppDatabase.getDatabase(context)
        val connectivityManager = AndroidConnectivityManager(context)
        val firebaseService = FirebaseService()
        val syncService = SyncService()

        // 2. Setup Relay Manager
        val relayManager = RelayManager(
            messageDao = database.messageDao(),
            firebaseService = firebaseService,
            connectivityManager = connectivityManager
        )

        // 3. Create Repository
        val repository = MessageRepository(
            messageDao = database.messageDao(),
            firebaseService = firebaseService,
            connectivityManager = connectivityManager,
            syncService = syncService,
            relayManager = relayManager
        )

        // 4. Create ViewModel Factory & ViewModel
        // This attaches the ViewModel to the Activity Lifecycle
        val factory = ChatViewModelFactory(repository, connectivityManager)
        val mainViewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]

        setContent {
            MaterialTheme {
                // Simple Navigation State: "login" -> "home" -> "chat"
                var currentScreen by remember { mutableStateOf("login") }

                when (currentScreen) {
                    "login" -> {
                        LoginScreen(
                            onLogin = { username ->
                                if (username.isNotBlank()) {
                                    // CRITICAL FIX: Tell the ViewModel who logged in!
                                    // This prevents the "Unknown_User" bug.
                                    mainViewModel.setUserIdentity(username)
                                    currentScreen = "home"
                                }
                            },
                            onForgotPassword = {
                                // Handle forgot password logic
                            }
                        )
                    }
                    "home" -> {
                        HomeScreen(
                            viewModel = mainViewModel, // Pass the SAME existing ViewModel
                            onNavigateToChat = { currentScreen = "chat" }
                        )
                    }
                    "chat" -> {
                        ChatScreen(
                            viewModel = mainViewModel, // Pass the SAME existing ViewModel
                            onBack = { currentScreen = "home" }
                        )
                    }
                }
            }
        }
    }
}

// --- Login Screen Composable ---

@Composable
fun LoginScreen(
    onLogin: (String) -> Unit,
    onForgotPassword: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Login", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { onLogin(username) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log in")
        }

        Spacer(modifier = Modifier.height(12.dp))

        ClickableText(
            text = AnnotatedString("Forgot Password?"),
            onClick = { onForgotPassword() },
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MaterialTheme {
        LoginScreen(onLogin = {}, onForgotPassword = {})
    }
}