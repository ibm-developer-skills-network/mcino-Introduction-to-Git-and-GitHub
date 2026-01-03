package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.viewmodel.ChatViewModel
import com.interlink.mesh.data.local.entity.MessageEntity
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val chatName by viewModel.currentChatName.collectAsState()

    // Check if we are in the special Confessions room
    val isConfessions = (chatName == "Secret Confessions" || chatName.contains("Confession"))

    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto-scroll
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        containerColor = if (isConfessions) Color(0xFFFFF8E1) else Color.White, // Light yellow tint for confessions
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Dynamic Title based on room type
                        Text(
                            text = if (isConfessions) "🤫 Secret Confessions" else chatName,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontSize = 18.sp
                        )
                        // Dynamic Subtitle
                        Text(
                            text = if (isConfessions) "Identity Hidden" else "Active",
                            color = if (isConfessions) Color.Gray else Color(0xFF00C853),
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = if (isConfessions) Color(0xFFFFF8E1) else Color.White
                )
            )
        },
        bottomBar = {
            // 2. Grey Pill Input Bar (Your existing style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFEEEEEE))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(onClick = { /* Add attachment */ }) {
                        Icon(Icons.Default.Add, "Add", tint = Color.Black)
                    }

                    TextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                if (isConfessions) "Spill the tea..." else "Type a message...",
                                color = Color.Gray
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Color.Black
                        )
                    )

                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                viewModel.sendMessage(text)
                                text = ""
                            }
                        }
                    ) {
                        // Change send button color in confession mode for visual feedback
                        Icon(
                            Icons.Default.Send,
                            "Send",
                            tint = if (isConfessions) Color(0xFFFF9800) else Color.Black
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(messages) { msg ->
                ChatItem(msg, isConfessionMode = isConfessions)
            }
        }
    }
}

@Composable
fun ChatItem(msg: MessageEntity, isConfessionMode: Boolean) {
    // Determine Identity & Color
    val (displayName, avatarColor) = if (isConfessionMode && !msg.isMe) {
        // Generate Desi Alias for others in Confession mode
        getDesiIdentity(msg.senderId)
    } else {
        // Default behavior
        val name = msg.senderName ?: "Student"
        val color = Color.Black
        name to color
    }

    // 4. Alignment Logic
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        // --- RECEIVED MESSAGE (Avatar Left) ---
        if (!msg.isMe) {
            // Use the calculated display name (Alias or Real Name) and Color
            Avatar(label = displayName.take(1).uppercase(), backgroundColor = avatarColor)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = displayName,
                    fontWeight = FontWeight.Bold,
                    color = if (isConfessionMode) avatarColor else Color.Black,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(msg.content, color = Color.DarkGray, fontSize = 16.sp)
            }
        }

        // --- SENT MESSAGE (Avatar Right) ---
        else {
            Column(horizontalAlignment = Alignment.End) {
                Text(msg.content, color = Color.Black, fontSize = 16.sp)
                // Optional: Timestamp logic
                Text("Just now", color = Color.LightGray, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Avatar(label = "Me", backgroundColor = Color.Black)
        }
    }
}

@Composable
fun Avatar(label: String, backgroundColor: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        // Handle names that might be just one letter
        val text = if (label.isNotEmpty()) label.take(1) else "?"
        Text(text = text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// --- HELPER: DESI IDENTITY GENERATOR ---
fun getDesiIdentity(userId: String): Pair<String, Color> {
    val identities = listOf(
        "Proxy King", "Chai Addict", "Backbencher", "Maggi Chef",
        "Zero Attendance", "Library Ghost", "Savage Senior", "Crush Hunter",
        "Gully Boy", "Vibe Checker", "Assignment Copier", "Sleepy Head"
    )

    val colors = listOf(
        Color(0xFFE91E63),
        Color(0xFF9C27B0),
        Color(0xFF673AB7),
        Color(0xFF3F51B5),
        Color(0xFF009688),
        Color(0xFF4CAF50),
        Color(0xFFFF5722),
        Color(0xFF795548)
    )

    val index = abs(userId.hashCode()) % identities.size
    val colorIndex = abs(userId.hashCode()) % colors.size

    return identities[index] to colors[colorIndex]
}