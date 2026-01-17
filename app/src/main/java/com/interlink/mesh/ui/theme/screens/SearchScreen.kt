package com.interlink.mesh.ui.theme.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onUserClick: (String, String) -> Unit // Id, Name
) {
    var searchText by remember { mutableStateOf("") }

    // Mock Data for the "Pop" effect (In real app, filter nearbyUsers + firebase)
    val allUsers = remember {
        listOf(
            "Proxy King", "Chai Addict", "Zero Attendance",
            "Legendary Senior", "Backbencher Pro", "Gully Boy",
            "System Owner", "Data Sovereign"
        )
    }

    var displayedText by remember { mutableStateOf("") }
    val scanningText = "Scanning for intelligent life..."

    // Typewriter effect for the radar text
    LaunchedEffect(Unit) {
        scanningText.forEachIndexed { index, _ ->
            displayedText = scanningText.substring(0, index + 1)
            delay(50)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)) // Matches Home Theme
    ) {
        // --- 1. THE RADAR BACKGROUND (Layer 0) ---
        // Always visible, pulsing in the background
        RadarBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // --- 2. FLOATING SEARCH BAR (Layer 1) ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp) // Status bar spacing
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Gray)
                }

                TextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Troubleshooting social skills...", color = Color.LightGray) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color.Black
                    ),
                    singleLine = true
                )

                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- 3. CONTENT LAYER (Layer 2) ---
            if (searchText.isBlank()) {
                // Empty State: Center Text over Radar
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayedText,
                        color = Color.Gray,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                // Results: Pop up as cards
                val results = allUsers.filter { it.contains(searchText, ignoreCase = true) }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(results) { user ->
                        SearchResultCard(name = user, onClick = { onUserClick("mock_id", user) })
                    }
                }
            }
        }
    }
}

@Composable
fun RadarBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")

    // Create 3 circles with staggered start times for continuous ripple
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing)
        ), label = "p1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            initialStartOffset = StartOffset(1000) // Corrected position
        ), label = "p2"
    )
    val phase3 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            initialStartOffset = StartOffset(2000) // Corrected position
        ), label = "p3"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxRadius = size.width * 0.7f // Ripple covers 70% of width

        // Helper to draw a single ripple
        fun drawRadarCircle(phase: Float) {
            val radius = phase * maxRadius
            val alpha = (1f - phase).coerceIn(0f, 1f) * 0.3f // Fade out (Max opacity 0.3)

            drawCircle(
                color = Color.Gray.copy(alpha = alpha),
                radius = radius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        drawRadarCircle(phase1)
        drawRadarCircle(phase2)
        drawRadarCircle(phase3)
    }
}

@Composable
fun SearchResultCard(name: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        // Slight transparency to let the radar feel persist behind
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEEEEE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = Color.Black)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.weight(1f))

            // "FOUND" Badge
            Text(
                text = "FOUND",
                fontSize = 10.sp,
                color = Color(0xFF00C853), // Matrix Green
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}