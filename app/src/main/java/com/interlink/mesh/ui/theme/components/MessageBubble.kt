package com.interlink.mesh.ui.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MessageBubble(
    senderName: String,
    timestamp: String,
    content: String,
    isSentByMe: Boolean,
    status: String = "sent"
) {
    // 1. Main alignment for the whole row
    val alignment = if (isSentByMe) Alignment.CenterEnd else Alignment.CenterStart

    // 2. Text alignment inside the bubble
    val horizontalAlignment = if (isSentByMe) Alignment.End else Alignment.Start

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = alignment
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(0.95f), // Slightly wider to fit content
            horizontalArrangement = if (isSentByMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top // Keep top alignment
        ) {
            // --- LEFT AVATAR (For Others) ---
            if (!isSentByMe) {
                ProfileAvatar(senderName.take(1))
                Spacer(modifier = Modifier.width(12.dp))
            }

            // --- MESSAGE CONTENT COLUMN ---
            // Fix: Add 'weight(1f, fill = false)' to prevent overlap with Avatar
            Column(
                modifier = Modifier.weight(1f, fill = false),
                horizontalAlignment = horizontalAlignment
            ) {
                // Header Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (isSentByMe) Arrangement.End else Arrangement.Start
                ) {
                    if (isSentByMe) {
                        // My Header: Status -> Time -> "You"
                        StatusIcon(status)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(timestamp, fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("You", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                    } else {
                        // Other's Header: Name -> Time
                        Text(senderName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(timestamp, fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Message Body
                Text(
                    text = content,
                    color = Color(0xFF444444),
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Normal,
                    // Fix: Ensure text aligns correctly for multiline
                    textAlign = if (isSentByMe) androidx.compose.ui.text.style.TextAlign.End else androidx.compose.ui.text.style.TextAlign.Start
                )
            }

            // --- RIGHT AVATAR (For Me) ---
            if (isSentByMe) {
                // This Spacer ensures the text never touches the avatar
                Spacer(modifier = Modifier.width(12.dp))
                ProfileAvatar("Me")
            }
        }
    }
}

// --- Helper Functions ---
@Composable
fun StatusIcon(status: String) {
    val icon = when (status.lowercase()) {
        "queued", "pending" -> Icons.Default.Schedule
        "sent" -> Icons.Default.Check
        "delivered" -> Icons.Default.DoneAll
        else -> Icons.Default.Check
    }

    val iconColor = if (status.lowercase() == "queued") Color.Red else Color(0xFF00C853)

    Icon(
        imageVector = icon,
        contentDescription = status,
        modifier = Modifier.size(14.dp),
        tint = iconColor
    )
}

@Composable
fun ProfileAvatar(letter: String) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(Color(0xFF2C2C2C), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.take(2).uppercase(), // Limit to 2 chars (e.g. "ME")
            color = Color.White,
            fontSize = 12.sp, // Slightly smaller font to fit circle
            fontWeight = FontWeight.Bold
        )
    }
}