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
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.animation.core.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val chatName by viewModel.currentChatName.collectAsState()
    val nearbyUsers by viewModel.nearbyUsers.collectAsState()
    val myId by viewModel.currentUserId.collectAsState()

    // Check if we are in the special Confessions room
    val isConfessions = (chatName == "Secret Confessions" || chatName.contains("Confession"))
    val (myAlias, myColor, _) = if (isConfessions && myId.isNotEmpty()) {
        getDesiIdentity(myId)
    } else {
        Triple("", Color.Black, null)
    }

    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto-scroll logic
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        modifier = Modifier.imePadding(), // Keeps keyboard from covering input
        containerColor = if (isConfessions) Color(0xFFFFF8E1) else Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isConfessions) "🤫 Secret Confessions" else chatName,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontSize = 18.sp
                        )
                        if (isConfessions) {
                            Text(
                                text = "You appear as: $myAlias",
                                color = myColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        } else {
                            Text("Active", color = Color(0xFF00C853), fontSize = 12.sp)
                        }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(messages) { msg ->
                val isSenderNearby = nearbyUsers.any { it.name == msg.senderId }
                ChatItem(msg, isConfessionMode = isConfessions, isNearby = isSenderNearby)
            }
        }
    }
}

@Composable
fun ChatItem(msg: MessageEntity, isConfessionMode: Boolean, isNearby: Boolean) {
    val (displayName, avatarColor, tierBadge) = if (isConfessionMode && !msg.isMe) {
        getDesiIdentity(msg.senderId)
    } else {
        val name = msg.senderName ?: "Student"
        Triple(name, Color.Black, null)
    }

    // Pulse Animation for Nearby Users
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "glow"
    )

    // Bubble Colors
    val bubbleColor = if (msg.isMe) {
        if (isConfessionMode) Color(0xFFFFB74D) else Color(0xFFF0F0F0) // Orange for Confession, Grey for Normal
    } else {
        Color.White // Always white for received
    }

    // Text Color
    val textColor = Color.Black

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        // --- RECEIVED MESSAGE ---
        if (!msg.isMe) {
            // FIX: Removed the duplicate Avatar call here.

            Box(contentAlignment = Alignment.Center) {
                // Glow Effect
                if (isNearby) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E5FF).copy(alpha = alpha))
                    )
                }
                // Single Avatar
                Avatar(label = displayName.take(1).uppercase(), backgroundColor = avatarColor)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                // Name & Badge Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayName,
                        fontWeight = FontWeight.Bold,
                        color = if (isConfessionMode) avatarColor else Color.Black,
                        fontSize = 14.sp
                    )
                    if (tierBadge != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Legend",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = tierBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // FIX: Added Surface Bubble so text is visible on colored backgrounds
                Surface(
                    color = bubbleColor,
                    shape = RoundedCornerShape(
                        topStart = 0.dp, // Flat corner near avatar
                        topEnd = 16.dp,
                        bottomEnd = 16.dp,
                        bottomStart = 16.dp
                    ),
                    shadowElevation = 1.dp
                ) {
                    Text(
                        text = msg.content,
                        color = textColor,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // --- SENT MESSAGE ---
        else {
            Column(horizontalAlignment = Alignment.End) {
                // FIX: Added Surface Bubble
                Surface(
                    color = bubbleColor,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 0.dp, // Flat corner near avatar
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    ),
                    shadowElevation = 1.dp
                ) {
                    Text(
                        text = msg.content,
                        color = textColor,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Text("Just now", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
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
        val text = if (label.isNotEmpty()) label.take(1) else "?"
        Text(text = text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// --- HELPER: DESI IDENTITY GENERATOR ---
fun getDesiIdentity(userId: String): Triple<String, Color, String?> {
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
    val isLegend = kotlin.math.abs(userId.hashCode()) % 5 == 0

    val finalName = if (isLegend) "Legendary ${identities[index]}" else identities[index]
    val badge = if (isLegend) "PRO" else null // The badge text

    return Triple(finalName, colors[colorIndex], badge)
}