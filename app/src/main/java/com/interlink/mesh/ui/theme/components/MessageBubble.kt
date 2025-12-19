package com.interlink.mesh.ui.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.model.MessageStatus

@Composable
fun MessageBubble(
    message: String,
    isSentByMe: Boolean,
    status: MessageStatus = MessageStatus.SENT // Default for received messages
) {
    // Colors: Purple for me, Gray for others
    val bubbleColor = if (isSentByMe) Color(0xFF6200EE) else Color(0xFFE0E0E0)
    val textColor = if (isSentByMe) Color.White else Color.Black
    val alignment = if (isSentByMe) Alignment.End else Alignment.Start

    // Shape: Round all corners except the one "pointing" to the user
    val bubbleShape = if (isSentByMe) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp), // Spacing between messages
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp) // Don't let bubble stretch too wide
                .background(bubbleColor, bubbleShape)
                .padding(12.dp)
        ) {
            Column {
                // The actual message text
                Text(
                    text = message,
                    color = textColor,
                    fontSize = 16.sp
                )

                // The "Offline/Online" Status Indicator
                // Only show this for messages I sent
                if (isSentByMe) {
                    Spacer(modifier = Modifier.height(4.dp))

                    val statusText = if (status == MessageStatus.SENT) "✔ Sent" else "🕒 Queued"
                    val statusAlpha = 0.7f

                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor.copy(alpha = statusAlpha),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}