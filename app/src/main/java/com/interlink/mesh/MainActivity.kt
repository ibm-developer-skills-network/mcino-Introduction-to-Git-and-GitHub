package com.interlink.mesh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.* // Using Material3 as per your dependencies
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.interlink.mesh.data.worker.SyncWorker
import java.util.concurrent.TimeUnit

// If you have a theme file, uncomment and fix the package below:
// import com.interlink.mesh.ui.theme.MeshTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 1. Database
        val database = AppDatabase.getDatabase(applicationContext)
        val messageDao = database.messageDao()

        // 2. Services
        val firebaseService = FirebaseService()
        val syncService = SyncService()
        val connectivityManager = AndroidConnectivityManager(applicationContext)

        // 3. Relay Manager (The Mesh Simulator)
        val relayManager = RelayManager(messageDao, firebaseService, connectivityManager)

        // 4. Repository (The Brain)
        val repository = MessageRepository(
            messageDao, firebaseService, connectivityManager, syncService, relayManager
        )

        // 5. ViewModel
        val viewModelFactory = ChatViewModelFactory(repository, connectivityManager)
        val viewModel = ViewModelProvider(this, viewModelFactory)[ChatViewModel::class.java]

        // 6. Background Worker (Crash-proof sync)
        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "MeshBackgroundSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
        setContent {
            MaterialTheme {
                // simple navigation state
                var isLoggedIn by remember { mutableStateOf(false) }

                if (isLoggedIn) {
                    // Show Chat Screen
                    HomeScreen(viewModel = viewModel)
                } else {
                    // Show Login Screen
                    MeshXLoginScreen(
                        viewModel = viewModel,
                        onLoginSuccess = {
                            isLoggedIn = true // This triggers the swap!
                        }
                    )
                }
            }
        }
}

@Composable
fun MeshXLoginScreen() {
    // Basic layout structure for your login screen
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Login", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = buildAnnotatedString {
                withLink(
                    link = LinkAnnotation.Clickable("forgot_password") { /* Handle click */ }
                ) {
                    append("Forgot Password?")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MaterialTheme {
        MeshXLoginScreen()
    }
}

                


