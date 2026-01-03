package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.viewmodel.ChatViewModel

@Composable
fun HomeScreen(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit,
    chatViewModel: ChatViewModel,
    nearbyUsers: List<com.interlink.mesh.data.remote.DiscoveredUser>,
    onUserClick: (String, String) -> Unit
) {
    Scaffold(
        bottomBar = { BottomNavigationBar(onNavigateToChat) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5)) // Match the light grey background
        ) {
            // --- 1. Custom Top Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(24.dp)) // For centering
                Text(
                    text = "Campus Login",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C2C2C)
                )
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.size(28.dp)
                )
            }

            // --- 2. Search Bar ---
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Enter your student ID") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. Nearby Devices List (Dynamic Mesh Discovery) ---
            Text(
                text = "Nearby on Mesh",
                modifier = Modifier.padding(horizontal = 24.dp),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // The Dynamic Mesh items
                if (nearbyUsers.isEmpty()) {
                    item {
                        CampusItem(
                            name = "Searching...",
                            label = "Mesh Active",
                            icon = Icons.Default.WifiTethering, // Uses Wifi icon as Radar
                            onClick = {}
                        )
                    }
                } else {
                    items(nearbyUsers) { user ->
                        CampusItem(
                            name = user.name,
                            label = "Student",
                            icon = Icons.Default.Person,
                            onClick = { onUserClick(user.endpointId, user.name) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 4. Messages / Alerts Toggle with Badge ---
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE0E0E0))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Messages", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Alerts", color = Color.Black)
                    }
                }
            }

            // --- 5. Message List ---
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { MessageCard("User123", "New alert: Event starting soon!", "Just now", onClick = onNavigateToChat) }
                item { MessageCard("User456", "Reminder: Submit your project by Friday.", "5 min.", onClick = onNavigateToChat) }
                item { MessageCard("User789", "Update: Campus will close early today.", "2 d.", onClick = onNavigateToChat) }
            }
        }
    }
}

@Composable
fun CampusItem(name: String, label: String, onClick: () -> Unit, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (name == "Searching...") Color.LightGray.copy(alpha = 0.4f) else Color(0xFFE0E0E0))
        ) {
            // Placeholder for the campus images
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center),
                tint = if (name == "Searching...") Color.Gray else Color.Black
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun MessageCard(user: String, text: String, time: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0).copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.Gray))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = user, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = time, fontSize = 12.sp, color = Color.Gray)
                }
                Text(text = text, fontSize = 13.sp, color = Color.DarkGray, maxLines = 1)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(onChatClick: () -> Unit) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, selected = false, onClick = {})
        NavigationBarItem(icon = { Icon(Icons.Default.Search, null) }, selected = false, onClick = {})
        FloatingActionButton(
            onClick = {},
            shape = CircleShape,
            containerColor = Color(0xFFE0E0E0),
            modifier = Modifier.size(48.dp).align(Alignment.CenterVertically)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
        }
        NavigationBarItem(icon = { Icon(Icons.Default.ChatBubble, null) }, selected = false, onClick = onChatClick)
        NavigationBarItem(icon = { Icon(Icons.Default.Groups, null) }, selected = false, onClick = {})
    }
}