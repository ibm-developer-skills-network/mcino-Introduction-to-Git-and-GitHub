package com.interlink.mesh.ui.theme.screens // Make sure this matches your folder structure

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
// ---------------------------------// ... imports ...

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {

    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // FIXED: Added the mandatory 'title' parameter
        TopAppBar(
            title = { Text("Mesh Chat") }, // <--- YOU MUST ADD THIS LINE
            modifier = Modifier.height(64.dp),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF6200EE),
                titleContentColor = Color.White
            )
            // actions = { ... } (optional)
        )

        // ... rest of your UI ...
        Text("Chat Content Here")
    }
}