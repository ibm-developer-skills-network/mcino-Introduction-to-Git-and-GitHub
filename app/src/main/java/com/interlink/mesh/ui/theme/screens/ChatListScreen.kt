package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.remote.MeshNetworkManager

// --- Dummy Data (Same as before) ---
data class ChatPreview(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val isGroup: Boolean = false
)

val sampleChats = listOf(
    ChatPreview("1", "Engineering Group", "Alex: The hackathon starts at 9!", "10:30 AM", 3, true),
    ChatPreview("2", "Sarah Jenkins", "Did you get the notes?", "10:15 AM", 1, false),
    ChatPreview("3", "Design Team", "Nina: Check the new logo draft.", "9:45 AM", 0, true),
    ChatPreview("4", "Mark Thompson", "See you in class.", "Yesterday", 0, false),
    ChatPreview("5", "Dr. Sharma (HOD)", "Please submit the report by Friday.", "Yesterday", 0, false),
    ChatPreview("6", "Library Committee", "Meeting postponed to 4 PM.", "2 days ago", 5, true),
    ChatPreview("7", "Emily R.", "Thanks!", "2 days ago", 0, false),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    nearbyUsers: List<MeshNetworkManager.DiscoveredUser>,
    onChatClick: (String) -> Unit,
    onBack: () -> Unit
) {
    // Light Theme Colors
    val backgroundColor = Color(0xFFF9F9F9) // Very light grey for background
    val cardColor = Color.White             // Pure white for cards
    val primaryTextColor = Color.Black
    val secondaryTextColor = Color.Gray

    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Chats", fontWeight = FontWeight.Bold, color = primaryTextColor)
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = backgroundColor
                ),
                actions = {
                    IconButton(onClick = { /* TODO: Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        // Change Icon to Black
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = primaryTextColor)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White, // White bottom bar
                contentColor = Color.Gray,
                tonalElevation = 8.dp // Slight shadow so it separates from list
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = { onBack() },
                    icon = { Icon(Icons.Default.Home, "Home") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Black, CircleShape), // Black button pops on white
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, "New Chat", tint = Color.White)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.ChatBubble, "Chats") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedIconColor = Color.Black // Active icon is Black
                    )
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sampleChats) { chat ->
                ChatListItem(
                    chat = chat,
                    cardColor = cardColor,
                    textColor = primaryTextColor,
                    onClick = { onChatClick(chat.id) }
                )
            }
        }
    }
}

@Composable
fun ChatListItem(
    chat: ChatPreview,
    cardColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        // Add a soft shadow to make the white card pop against the light grey background
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().height(80.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEEEEE)), // Light Grey placeholder
                contentAlignment = Alignment.Center
            ) {
                if (chat.isGroup) {
                    Icon(Icons.Default.Groups, null, tint = Color.Gray)
                } else {
                    Text(
                        text = chat.name.take(1),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Name & Message
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chat.name,
                    color = textColor, // Black
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = chat.lastMessage,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Time & Unread
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = chat.time,
                    color = if (chat.unreadCount > 0) Color(0xFF00C853) else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                )

                if (chat.unreadCount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color(0xFF00C853), CircleShape), // Green Badge
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chat.unreadCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}