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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.model.MessageStatus
import com.interlink.mesh.data.util.ConnectivityState
import com.interlink.mesh.viewmodel.ChatViewModel

@Composable
fun HomeScreen(viewModel: ChatViewModel) { // 👈 Accept the ViewModel

    // 2. Observe Real Data from Backend
    val messages by viewModel.messages.collectAsState()
    val connectivityStatus by viewModel.connectivityStatus.collectAsState()
    val isDemoMode by viewModel.isDemoMode.collectAsState()

    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {

        /* ---------- TOP BAR (Now Active) ---------- */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE0E0E0))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Class Group", // Renamed for Context
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                
                // 3. Dynamic Status Indicator
                val statusText = if (connectivityStatus == ConnectivityState.ONLINE) "Online • Mesh Active" else "Offline • Queued"
                val statusColor = if (connectivityStatus == ConnectivityState.ONLINE) Color(0xFF00C853) else Color.Red
                
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }

            // 4. HACKATHON DEMO SWITCH (The Magic Toggle)
            // Use this to force "Offline Mode" during your presentation!
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Demo", fontSize = 10.sp)
                Switch(
                    checked = isDemoMode,
                    onCheckedChange = { viewModel.toggleDemoMode() },
                    modifier = Modifier.scale(0.7f)
                )
            }
        }

        /* ---------- CHAT LIST (Real Database Data) ---------- */
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            reverseLayout = true // Chat usually starts from bottom
        ) {
            // Room returns oldest first, so we reverse to show newest at bottom if needed.
            // Adjust based on your sorting preference. 
            items(messages.reversed()) { msg ->
                
                // You need to define "isSentByMe". 
                // For Hackathon, assume anything WE send is "SentByMe".
                // In production, compare msg.senderId == currentUserId
                val isSentByMe = true 

                MessageBubble(
                    message = msg.content,
                    isSentByMe = isSentByMe,
                    status = msg.status // Pass status to show Checkmark or Clock
                )
            }
        }

        /* ---------- INPUT BAR ---------- */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Type a message...") },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF0F0F0),
                    unfocusedContainerColor = Color(0xFFF0F0F0),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 5. Send Button (Calls ViewModel)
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

// 6. Updated MessageBubble (To show Status Icons)
@Composable
fun MessageBubble(
    message: String,
    isSentByMe: Boolean,
    status: MessageStatus
) {
    val bubbleColor = if (isSentByMe) Color(0xFF6200EE) else Color.White
    val textColor = if (isSentByMe) Color.White else Color.Black
    val alignment = if (isSentByMe) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .padding(8.dp)
                .background(bubbleColor, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                Text(text = message, color = textColor)
                
                if (isSentByMe) {
                    Text(
                        text = if (status == MessageStatus.SENT) "✔ Sent" else "🕒 Queued",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}