package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlink.mesh.viewmodel.ChatViewModel

@Composable
fun MeshXLoginScreen(viewModel: ChatViewModel, // 👈 1. Accept ViewModel
    onLoginSuccess: () -> Unit // 👈 2. Add callback for navigation) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("MESH - X", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { if (username.isNotBlank()) {
                    // 1. Tell the backend who is logged in
                    viewModel.setUserIdentity(username)
                    
                    // 2. Navigate to the Chat Screen
                    onLoginSuccess()
                } },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log in")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("OR", fontSize = 14.sp)

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { /* Handle Google login */ },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log in with Google", color = Color.Blue)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = buildAnnotatedString {
                withLink(
                    link = LinkAnnotation.Clickable("forgot_password") { /* Navigate to forgot password */ }
                ) {
                    append("Forgot Password?")
                }
            },
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Black)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = buildAnnotatedString {
                withLink(
                    link = LinkAnnotation.Clickable("sign_up") { /* Navigate to sign-up */ }
                ) {
                    append("Don't have an account? Sign-up")
                }
            },
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Blue)
        )
    }
}
