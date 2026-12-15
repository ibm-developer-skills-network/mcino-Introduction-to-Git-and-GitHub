package com.interlink.mesh.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.interlink.mesh.viewmodel.LoginViewModel
import com.interlink.mesh.viewmodel.LoginState
import com.interlink.mesh.data.util.StudentIdUtils

@Composable
fun LoginScreen(
    onLoginSuccess: (String, String, String, String) -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    // 1. Observe State
    val loginState by loginViewModel.loginState.collectAsState()

    // 2. Input State
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // --- SMART LOGIC: PARSERS & VALIDATORS ---

    // FIX: Wrapped in 'remember(studentId)'
    // This ensures the "Random Quote" only changes when the ID changes,
    // not when you type in Name or Password fields.
    val metadata = remember(studentId) {
        StudentIdUtils.parse(studentId)
    }

    // B. Check Password Strength
    val hasLetter = password.any { it.isLetter() }
    val hasNumber = password.any { it.isDigit() }
    val hasSpecial = password.any { !it.isLetterOrDigit() }
    val isPasswordValid = hasLetter && hasNumber && hasSpecial && password.length >= 8

    // C. Name Filter
    val isNameAllowed = !name.lowercase().let {
        it.contains("admin") || it.contains("mod") || it.contains("staff")
    }

    // 3. Effect: Handle Success
    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            val success = loginState as LoginState.Success
            onLoginSuccess(success.username, success.fullName, success.studentId, success.email)
            loginViewModel.resetState()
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
            // --- HEADER SECTION ---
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

            // --- FORM SECTION ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Error Message
                if (loginState is LoginState.Error) {
                    Text(
                        text = (loginState as LoginState.Error).message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                // 1. Username
                LoginInputField(label = "Username", value = username, onValueChange = { username = it })

                // 2. Student ID (THE SMART FIELD)
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { if (it.length <= 12) studentId = it.uppercase() },
                    label = { Text("Student ID (e.g. AUM25...)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = studentId.length == 12 && !metadata.isValid,
                    colors = OutlinedTextFieldDefaults.colors(
                        // If valid, turn the border the "Tier Color" (Gold/Silver/Green)
                        focusedBorderColor = if (metadata.isValid) metadata.textColor else MaterialTheme.colorScheme.primary,
                        focusedLabelColor = if (metadata.isValid) metadata.textColor else MaterialTheme.colorScheme.primary
                    )
                )

                // --- VIBE CARD (Appears when ID is valid) ---
                if (metadata.isValid) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = metadata.themeColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(metadata.tierEmoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = metadata.welcomeMessage,
                                color = metadata.textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 3. Name & Email
                LoginInputField(label = "Full Name", value = name, onValueChange = { name = it })
                if (!isNameAllowed && name.isNotEmpty()) {
                    Text("Reserved name.", color = Color.Red, fontSize = 10.sp)
                }

                LoginInputField(label = "Email Address", value = emailAddress, onValueChange = { emailAddress = it })

                // 4. Password (With Toggle & Checklist)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                        }
                    }
                )

                // --- PASSWORD CHECKLIST ---
                if (password.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PasswordRequirementCheck(isValid = password.length >= 8, label = "8+ Chars")
                        PasswordRequirementCheck(isValid = hasLetter && hasNumber, label = "Alphanumeric")
                        PasswordRequirementCheck(isValid = hasSpecial, label = "Symbol")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Login Button
                Button(
                    onClick = {
                        loginViewModel.login(
                            username = username,
                            emailAddress = emailAddress,
                            pass = password,
                            fullName = name,
                            studentId = studentId
                        )
                    },
                    // ENFORCE RULES: Button disabled until everything is valid
                    enabled = loginState !is LoginState.Loading &&
                            metadata.isValid &&
                            isPasswordValid &&
                            isNameAllowed &&
                            emailAddress.contains("@"),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (loginState is LoginState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Login", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Reuse the existing helper for simple fields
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

// Small helper for the checkmarks
@Composable
fun PasswordRequirementCheck(isValid: Boolean, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (isValid) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isValid) Color(0xFF00C853) else Color.Gray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = if (isValid) Color(0xFF00C853) else Color.Gray)
    }
}