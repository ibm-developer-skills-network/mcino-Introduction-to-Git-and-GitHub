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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.remote.DiscoveredUser

// --- Dummy Data ---
data class ChatPreview(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val isGroup: Boolean = false
)

val sampleChats = listOf(
    // 1. ADDED: The Special Confessions Chat (ID matches logic in ChatScreen)
    ChatPreview("confessions", "Secret Confessions", "Tap to confess anonymously...", "LIVE", 99, true),

    // Existing chats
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
    nearbyUsers: List<DiscoveredUser>,
    onChatClick: (String) -> Unit,
    onBack: () -> Unit
) {
    // Light Theme Colors
    val backgroundColor = Color(0xFFF9F9F9)
    val cardColor = Color.White
    val primaryTextColor = Color.Black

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
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = primaryTextColor)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = Color.Gray,
                tonalElevation = 8.dp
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
                                .background(Color.Black, CircleShape),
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
                        selectedIconColor = Color.Black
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
    // Visual logic for Confessions
    val isConfessions = chat.id == "confessions"
    val avatarBg = if (isConfessions) Color(0xFFFF9800) else Color(0xFFEEEEEE) // Orange for Confessions
    val lastMessageColor = if (isConfessions) Color(0xFFFF9800) else Color.Gray

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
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
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                if (isConfessions) {
                    // Special Emoji for Confessions
                    Text("🤫", fontSize = 22.sp)
                } else if (chat.isGroup) {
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
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = chat.lastMessage,
                    color = lastMessageColor, // Highlighted text for confessions
                    fontSize = 14.sp,
                    maxLines = 1,
                    fontWeight = if (isConfessions) FontWeight.Medium else FontWeight.Normal,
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
                            .background(Color(0xFF00C853), CircleShape),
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