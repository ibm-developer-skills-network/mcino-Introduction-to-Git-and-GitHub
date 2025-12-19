package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.viewmodel.ChatViewModel

// Colors
val DarkGreyGradientStart = Color(0xFF454545)
val LightGreyGradientEnd = Color(0xFF7D818C)
val ButtonBackground = Color(0xFFE0E0E0)
val ButtonShadow = Color.Black
val BottomNavBackground = Color(0xFF373737)
val IconTint = Color.White
val CloseButtonColor = Color(0xFF3E3E3E)

@Composable
fun HomeScreen(
    viewModel: ChatViewModel,      // 1. Accepts ViewModel
    onNavigateToChat: () -> Unit   // 2. Accepts Navigation Callback (Fixes Red Line)
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkGreyGradientStart, LightGreyGradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp)
        ) {
            TopSection()
            Spacer(modifier = Modifier.height(30.dp))

            // Menu Buttons
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ThreeDMenuButton("Timetable", Icons.Filled.DateRange, Color(0xFF1976D2)) {}
                ThreeDMenuButton("ANNOUNCEMENTS", Icons.Filled.Campaign, Color(0xFFFF6F00)) {}
            }

            Spacer(modifier = Modifier.height(30.dp))
            EventsSection()
        }

        // Bottom Nav
        BottomNavigationBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            onChatClick = onNavigateToChat // 3. Wires it up here
        )
    }
}

@Composable
fun BottomNavigationBar(
    modifier: Modifier = Modifier,
    onChatClick: () -> Unit // Accepts the click here too
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(BottomNavBackground),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = {}) { Icon(Icons.Filled.Home, "Home", tint = IconTint) }
        IconButton(onClick = {}) { Icon(Icons.Filled.Send, "Send", tint = IconTint) }
        IconButton(onClick = {}) { Icon(Icons.Filled.LocationOn, "Location", tint = IconTint) }

        // 👇 This calls the navigation when clicked
        IconButton(onClick = onChatClick) {
            Icon(Icons.Filled.ChatBubble, "Chat", tint = IconTint)
        }
    }
}

// --- Helper Composables (Keep these same as before) ---

@Composable
fun TopSection() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(24.dp, 40.dp, 24.dp, 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = CloseButtonColor) {
                IconButton(onClick = {}) { Icon(Icons.Filled.Close, "Close", tint = Color.Gray) }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Hello User!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.AccountCircle, "Profile", Modifier.size(60.dp))
            Text("Profile", fontSize = 16.sp)
        }
    }
}

@Composable
fun ThreeDMenuButton(text: String, icon: ImageVector, iconColor: Color, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        Surface(modifier = Modifier.fillMaxSize().offset(6.dp, 6.dp).clip(RoundedCornerShape(20.dp)), color = ButtonShadow) {}
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ButtonBackground),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(icon, null, Modifier.size(40.dp), tint = iconColor)
                Spacer(Modifier.width(24.dp))
                Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun EventsSection() {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text("Events", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
        Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
            Surface(modifier = Modifier.fillMaxSize().offset(6.dp, 6.dp).clip(RoundedCornerShape(20.dp)), color = ButtonShadow) {}
            Surface(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(20.dp), color = ButtonBackground) {
                Text("Upcoming events...", fontSize = 18.sp, modifier = Modifier.padding(16.dp))
            }
        }
    }
}