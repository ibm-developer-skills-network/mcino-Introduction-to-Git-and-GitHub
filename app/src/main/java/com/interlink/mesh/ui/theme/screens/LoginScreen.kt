package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.interlink.mesh.viewmodel.LoginViewModel
import com.interlink.mesh.viewmodel.LoginState

@Composable
fun LoginScreen(
    onLoginSuccess: (String, String, String, String) -> Unit,
    // Inject the ViewModel here
    loginViewModel: LoginViewModel = viewModel()
) {
    // 1. Observe the Login State (Idle, Loading, Success, Error)
    val loginState by loginViewModel.loginState.collectAsState()

    // 2. Define state variables for your inputs
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }

    // 3. Effect: Watch for "Success" state to navigate
    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            val successState = loginState as LoginState.Success
            onLoginSuccess(
                successState.username,
                successState.fullName,
                successState.studentId,
                successState.email
            )
            loginViewModel.resetState() // Reset so back button doesn't loop
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Header Section ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(bottom = 40.dp, top = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Apartment,
                        contentDescription = "Logo",
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Interlink",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Connect with your campus community!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // --- Form Section ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 4. Show Error Message if login failed
                if (loginState is LoginState.Error) {
                    Text(
                        text = (loginState as LoginState.Error).message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                LoginInputField(label = "Username", value = username, onValueChange = { username = it })

                Box(contentAlignment = Alignment.TopCenter) {
                    LoginInputField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                LoginInputField(label = "Full Name", value = name, onValueChange = { name = it })
                LoginInputField(label = "Student ID", value = studentId, onValueChange = { studentId = it })
                LoginInputField(label = "Email Address", value = emailAddress, onValueChange = { emailAddress = it })

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        loginViewModel.login(username = username, emailAddress = emailAddress, pass = password,
                            fullName = name,
                            studentId = studentId)
                    },
                    // Disable button while loading to prevent double-clicks
                    enabled = loginState !is LoginState.Loading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    // 6. Show Spinner or Text depending on state
                    if (loginState is LoginState.Loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Login", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LoginInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}