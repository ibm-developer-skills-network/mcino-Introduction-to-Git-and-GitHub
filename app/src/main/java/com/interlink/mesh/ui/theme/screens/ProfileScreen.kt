package com.interlink.mesh.ui.theme.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.data.util.StudentIdUtils
import kotlinx.coroutines.delay

// --- SOCIAL BATTERY LOGIC ---
enum class SocialBattery(val color: Color, val status: String) {
    HIGH(Color(0xFF00C853), "Ready to Yap. Send memes."),
    LOW(Color(0xFFFFD600), "Brain is lagging. Speak slowly."),
    CRITICAL(Color(0xFFFF3D00), "I am nodding but listening to nothing."),
    DEAD(Color.Gray, "Error 404: Service Unavailable (sleeping).")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    // 1. STATE VARIABLES
    var batteryState by remember { mutableStateOf(SocialBattery.HIGH) }
    var isCardFlipped by remember { mutableStateOf(false) }

    // Animation for Flip (0 -> 180)
    val rotation by animateFloatAsState(
        targetValue = if (isCardFlipped) 180f else 0f,
        animationSpec = tween(600),
        label = "flip"
    )

    // 2. GET REAL USER DATA
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)

    val username = prefs.getString("user_id", "Unknown") ?: "Unknown"
    val realName = prefs.getString("full_name", "Student Name") ?: "Student Name"
    val studentId = prefs.getString("student_id", "AUM-XX-XXXXXXX") ?: "AUM-XX-XXXXXXX"

    // 3. PARSE ID FOR ACADEMIC DETAILS
    val metadata = remember(studentId) { StudentIdUtils.parse(studentId) }

    // Construct the "B.TECH // AIDS" string dynamically
    val academicTag = if (metadata.isValid) {
        // Map "School of Engineering" (01) to "B.TECH" for the card aesthetic
        val degreeShort = if (metadata.institute.contains("Engineering")) "B.TECH" else "DEGREE"
        "$degreeShort // ${metadata.branch}"
    } else {
        "UNKNOWN // VISITOR"
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                // DISPLAY USERNAME HERE
                title = {
                    Text(
                        "ID: $username",
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- 1. HEADER (Social Battery) ---
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .clickable {
                        val nextOrdinal = (batteryState.ordinal + 1) % SocialBattery.values().size
                        batteryState = SocialBattery.values()[nextOrdinal]
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(4.dp, batteryState.color, CircleShape)
                )
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = batteryState.name,
                color = batteryState.color,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = batteryState.status,
                color = Color.Gray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- 2. THE ID CARD (3D Flip) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { isCardFlipped = !isCardFlipped }
            ) {
                if (rotation <= 90f) {
                    // FRONT SIDE (Pass Real Data)
                    IDCardFront(
                        name = realName,
                        id = studentId,
                        academicTag = academicTag,
                        batchYear = if(metadata.isValid) "'${metadata.year.takeLast(2)}" else "'XX"
                    )
                } else {
                    // BACK SIDE
                    Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                        IDCardBack()
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- 3. SYSTEM LOG ---
            // Pass the Roll No (last 3 digits)
            SystemLog(rollNo = if (metadata.isValid) metadata.rollNo else "000")

            Spacer(modifier = Modifier.height(32.dp))

            // --- 4. STATS GRID ---
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Ghost Mode", "12h", Modifier.weight(1f))
                StatCard("Relay Count", "402", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Sanity", "84%", Modifier.weight(1f))
                StatCard("Rank", "Node", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- 5. FOOTER ---
            OutlinedButton(
                onClick = { /* Edit */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Edit Profile", color = Color.Black)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Terminate Session", color = Color.Red)
            }
        }
    }
}

// --- SUB-COMPONENTS ---

@Composable
fun IDCardFront(name: String, id: String, academicTag: String, batchYear: String) {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White)
    ) {
        Box(Modifier.fillMaxSize().padding(20.dp)) {
            // Top Right Badge (Dynamic Batch)
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color.Black),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    "BATCH $batchYear",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // Center Content (Real Name & ID)
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(name.uppercase(), fontSize = 20.sp, fontWeight = FontWeight.Black)

                // Dynamic Academic Tag (e.g., B.TECH // AIDS)
                Text(academicTag, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))

                // Real Student ID
                Text(id, fontFamily = FontFamily.Monospace, fontSize = 16.sp, letterSpacing = 2.sp)
            }

            // Bottom Verification
            Row(modifier = Modifier.align(Alignment.BottomStart), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(Color(0xFF00C853), CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text("VERIFIED NODE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00C853))
            }
        }
    }
}

@Composable
fun IDCardBack() {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF212121)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.QrCode2,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "If found, return to Canteen.\nReward: 1 Samosa.",
                color = Color.LightGray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun SystemLog(rollNo: String) {
    var cursorVisible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            cursorVisible = !cursorVisible
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text("> SYSTEM_LOG_v2.5", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Prediction for Roll #$rollNo: Avoid the 3rd-floor water cooler today. Vibes are off.${if(cursorVisible) "_" else ""}",
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}