package com.interlink.mesh.ui.theme.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.MainActivity
import com.interlink.mesh.ui.theme.Black80
import com.interlink.mesh.ui.theme.CampusMeshTheme
import kotlinx.coroutines.delay
import android.app.ActivityOptions
import kotlinx.coroutines.isActive

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check Login State
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val savedUser = prefs.getString("user_id", null)

        setContent {
            CampusMeshTheme {
                SplashScreen(
                    onTimeout = {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        val options = ActivityOptions.makeCustomAnimation(
                            this,
                            android.R.anim.slide_in_left, // Next screen slides in from Right (standard nav) OR try slide_in_up if you have custom anims
                            android.R.anim.fade_out     // Splash fades out slightly
                        )
                        startActivity(intent, options.toBundle())
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // 1. The Relatable Quotes Library
    val quote = remember {
        listOf(
            "Routing packets past the Dean's office...",
            "Calculating minimum attendance required to pass...",
            "C:\\> Loading... (Faster than the Exam Result server)_",
            "Powered by Caffeine and Last-Minute Submissions.",
            "Searching for: Attendance & Good Vibes.",
            "What happens on Mesh, stays on Mesh.",
            "Bypassing the Matrix... I mean, the Firewall.",
            "Initializing... hoping the HOD doesn't see this.",
            "Syncing... faster than you copy assignments.",
            "Locating the friend with the finished assignment...",
        ).random()
    }

    // 2. Typewriter Effect State
    var displayedText by remember { mutableStateOf("") }
    var showCursor by remember { mutableStateOf(true) }
    var isTyping by remember { mutableStateOf(true) }

    // 3. Animation Logic
    LaunchedEffect(key1 = true) {
        // A. Type out the text char by char
        quote.forEachIndexed { index, char ->
            displayedText = quote.substring(0, index + 1)
            delay(70) // Typing speed (adjust for feel)
        }
        isTyping = false

        // B. Wait a bit so they can read it
        delay(1500)

        // C. Trigger Navigation
        onTimeout()
    }

    // 4. Blinking Cursor Logic
    LaunchedEffect(key1 = isTyping) {
        if (isTyping) {
            while (isActive) {
                showCursor = !showCursor
                delay(200) //Cursor Blinking speed (adjust for feel)
            }
        } else {
            showCursor = false
        }
    }

    // 5. UI Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White), // Matches your App Theme
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            // Static Logo (Clean Brand Color)
            Icon(
                imageVector = Icons.Default.Apartment,
                contentDescription = "Logo",
                tint = Color(0xFF000000), // Primary Brand Color
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "CampusMesh",
                color = Color.Black,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // The Typewriter Text
            Text(
                text = displayedText + if (showCursor) "_" else "", // Animates live!
                color = Color.Gray,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                minLines = 2 // Prevents jumping when text wraps
            )
        }

        // Subtle Loader at bottom
        CircularProgressIndicator(
            color = Color(0xFF000000),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .size(32.dp),
            strokeWidth = 3.dp
        )
    }
}