package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.model.MessageStatus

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