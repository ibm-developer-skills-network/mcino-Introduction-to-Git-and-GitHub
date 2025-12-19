package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.util.ConnectivityState
import com.interlink.mesh.data.util.NetworkConnectionState
import com.interlink.mesh.ui.theme.components.MessageBubble
import com.interlink.mesh.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit = {} // Callback to handle back button
) {
    // 1. Observe Live Data from the ViewModel
    val messages by viewModel.messages.collectAsState()
    val connectivityStatus by viewModel.connectivityStatus.collectAsState()
    val isDemoMode by viewModel.isDemoMode.collectAsState()

    // 2. Local state for the input box
    var inputText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            // Custom Top Bar with Status & Demo Switch
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Class Group",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        // Status Indicator text
                        val isOnline = connectivityStatus == NetworkConnectionState.Online
                        val statusText = if (connectivityStatus == NetworkConnectionState.Online) "Online • Mesh Active" else "Offline • Queued"
                        val statusColor = if (connectivityStatus == NetworkConnectionState.Online) Color(0xFF00C853) else Color.Red
                        Text(
                            text = statusText,
                            fontSize = 12.sp,
                            color = statusColor
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Demo Mode Switch (For Hackathon Presentation)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Demo", fontSize = 10.sp)
                        Switch(
                            checked = isDemoMode,
                            onCheckedChange = { viewModel.toggleDemoMode() },
                            modifier = Modifier.scale(0.7f)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // 3. Message List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                reverseLayout = true // Show newest messages at the bottom
            ) {
                // We reverse the list so the newest message is effectively at the bottom
                // due to reverseLayout = true
                items(messages.reversed()) { msg ->
                    // Logic to determine if "I" sent the message
                    // In a real app, compare msg.senderId with currentUserId.
                    // For this hackathon demo, we assume all local messages are ours.
                    val isSentByMe = msg.senderId == viewModel.currentUserId
                    if (!isSentByMe) {
                        Text(
                            text = msg.senderId, // e.g. "Bob"
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 2.dp)
                        )
                    }

                    MessageBubble(
                        message = msg.content,
                        isSentByMe = isSentByMe,
                        status = msg.status
                    )
                }
            }

            // 4. Input Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Type a message...") },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color(0xFFF0F0F0),
                        unfocusedContainerColor = Color(0xFFF0F0F0)
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Send Button
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            viewModel.sendMessage(inputText)
                            inputText = "" // Clear input
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF6200EE), CircleShape)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}