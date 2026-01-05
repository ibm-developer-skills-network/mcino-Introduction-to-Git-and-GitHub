package com.interlink.mesh.ui.theme.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.util.NotificationUtils // Import the util we created
import com.interlink.mesh.viewmodel.ChatViewModel

// ... (Your existing Data Models: CampusAlert, AlertPriority, sampleAlerts) ...
data class CampusAlert(
    val title: String,
    val description: String,
    val time: String,
    val priority: AlertPriority = AlertPriority.NORMAL
)
enum class AlertPriority { NORMAL, HIGH }

val sampleAlerts = listOf(
    CampusAlert("Server Crash", "Exam results delayed. Panic accordingly.", "2 hrs ago", AlertPriority.HIGH),
    CampusAlert("Hackathon Registration", "Last day to register for Interlink!", "5 hrs ago", AlertPriority.NORMAL),
    CampusAlert("Canteen Update", "Samosas are back in stock.", "Just now", AlertPriority.NORMAL),
    CampusAlert("Lost Identity", "Someone left their ID card in Lab 3.", "Yesterday", AlertPriority.NORMAL)
)

@Composable
fun HomeScreen(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit,
    chatViewModel: ChatViewModel,
    nearbyUsers: List<com.interlink.mesh.data.remote.DiscoveredUser>,
    onUserClick: (String, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    // Context and Haptics for the Summon Button
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Get User Name for the notification (Simulated retrieval)
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    val userName = prefs.getString("full_name", "The Protagonist") ?: "The Protagonist"

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                onChatClick = onNavigateToChat,
                onSummonClick = {
                    // 1. THE FEEL: Heavy Haptic Feedback
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                    // 2. VISUAL FEEDBACK: Toast
                    Toast.makeText(context, "Summoning Minions...", Toast.LENGTH_SHORT).show()

                    // 3. THE ACTION: Simulate Notification
                    NotificationUtils.showSummonNotification(context, userName)
                }
            )
        }
    ) { paddingValues ->
        // ... (Rest of your existing Column code remains unchanged) ...
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // ... (Top Bar, Search, Nearby, Toggle, List Content) ...
            // --- 1. Custom Top Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(24.dp))
                Text(
                    text = "Error 404: Name Not Found",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C2C2C)
                )
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.size(28.dp)
                )
            }

            // --- 2. Search Bar ---
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Troubleshooting social skills...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. Nearby Devices List ---
            Text(
                text = "Nearby NPCs",
                modifier = Modifier.padding(horizontal = 24.dp),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (nearbyUsers.isEmpty()) {
                    item {
                        CampusItem(
                            name = "  Finding Brains...",
                            label = "Results: None  ",
                            icon = Icons.Default.WifiTethering,
                            onClick = {}
                        )
                    }
                } else {
                    items(nearbyUsers) { user ->
                        CampusItem(
                            name = user.name,
                            label = "Student",
                            icon = Icons.Default.Person,
                            onClick = { onUserClick(user.endpointId, user.name) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 4. TOGGLE (Messages / Alerts) ---
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE0E0E0))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (selectedTab == 0) Color.Black else Color.Transparent)
                            .clickable { selectedTab = 0 },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Messages", fontWeight = FontWeight.Bold, color = if (selectedTab == 0) Color.White else Color.Black)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (selectedTab == 1) Color.Black else Color.Transparent)
                            .clickable { selectedTab = 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Alerts", fontWeight = FontWeight.Bold, color = if (selectedTab == 1) Color.White else Color.Black)
                    }
                }
            }

            // --- 5. LIST CONTENT ---
            Column(modifier = Modifier.weight(1f)) {
                if (selectedTab == 0) {
                    // MESSAGES
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { MessageCard("Open_Source_Lover", "Bhai, send the assignment plzzzz.", "Just now", onClick = onNavigateToChat) }
                        item { MessageCard("Rebrand_Expert", "Send PDF. Will edit name and submit.", "10 min", onClick = onNavigateToChat) }
                        item { MessageCard("Internet_Explorer", "Bhai, is the assignment due today?", "Yesterday", onClick = onNavigateToChat) }
                    }
                } else {
                    // ALERTS (Styled exactly like Messages)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(sampleAlerts) { alert ->
                            AlertCard(alert)
                        }
                    }
                }
            }
        }
    }
}

// ... (Your existing Item Components: CampusItem, MessageCard, AlertCard) ...
@Composable
fun CampusItem(name: String, label: String, onClick: () -> Unit, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (name == "  Finding Brains...") Color.LightGray.copy(alpha = 0.4f) else Color(0xFFE0E0E0))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center),
                tint = if (name == "  Finding Brains...") Color.Gray else Color.Black
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun MessageCard(user: String, text: String, time: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0).copy(alpha = 0.6f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.Gray))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = user, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = time, fontSize = 12.sp, color = Color.Gray)
                }
                Text(text = text, fontSize = 13.sp, color = Color.DarkGray, maxLines = 1)
            }
        }
    }
}

// --- UPDATED ALERT CARD (Matches MessageCard Style) ---
@Composable
fun AlertCard(alert: CampusAlert) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        // EXACT SAME COLOR AS MESSAGES
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0).copy(alpha = 0.6f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Icon Background Circle (Like Avatar)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (alert.priority == AlertPriority.HIGH) Color(0xFFFFEBEE) else Color(0xFFE3F2FD)), // Light Red or Light Blue bg
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (alert.priority == AlertPriority.HIGH) Icons.Default.Warning else Icons.Default.Notifications,
                    contentDescription = null,
                    tint = if (alert.priority == AlertPriority.HIGH) Color.Red else Color(0xFF2196F3),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = alert.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = alert.time, fontSize = 12.sp, color = Color.Gray)
                }
                Text(text = alert.description, fontSize = 13.sp, color = Color.DarkGray, maxLines = 2)
            }
        }
    }
}

// Update the Navigation Bar to accept the click listener
@Composable
fun BottomNavigationBar(onChatClick: () -> Unit, onSummonClick: () -> Unit) { // Added Parameter
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, selected = false, onClick = {})
        NavigationBarItem(icon = { Icon(Icons.Default.Search, null) }, selected = false, onClick = {})

        // THE SUMMON BUTTON
        FloatingActionButton(
            onClick = onSummonClick, // Hooked up the lambda
            shape = CircleShape,
            containerColor = Color(0xFFE0E0E0),
            modifier = Modifier.size(48.dp).align(Alignment.CenterVertically)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Summon")
        }

        NavigationBarItem(icon = { Icon(Icons.Default.ChatBubble, null) }, selected = false, onClick = onChatClick)
        NavigationBarItem(icon = { Icon(Icons.Default.Groups, null) }, selected = false, onClick = {})
    }
}