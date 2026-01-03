package com.interlink.mesh.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.interlink.mesh.data.model.User
import com.interlink.mesh.data.remote.FirebaseService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// This holds the "State" of the screen
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(
        val username: String,
        val fullName: String,
        val studentId: String,
        val email: String
    ) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()

    // Direct instantiation (Simpler for this specific screen)
    private val firebaseService = FirebaseService()

    fun login(username: String, emailAddress: String, pass: String, fullName: String, studentId: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            delay(500) // Fake network delay for UX

            // Validation Logic (Safety net in case UI checks fail)
            if (username.isNotBlank() && emailAddress.contains("@") && pass.length >= 4 && fullName.isNotBlank()) {

                // Create the User Object
                val newUser = User(
                    username = username,
                    fullName = fullName,
                    studentId = studentId,
                    email = emailAddress
                )

                // Save to Cloud
                firebaseService.saveUser(newUser)

                // Pass success data to the UI
                _loginState.value = LoginState.Success(
                    username = username,
                    fullName = fullName,
                    studentId = studentId,
                    email = emailAddress
                )

            } else {
                _loginState.value = LoginState.Error("Please fill in all fields correctly.")
            }
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}