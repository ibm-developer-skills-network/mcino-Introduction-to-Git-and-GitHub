package com.interlink.mesh.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.interlink.mesh.data.model.User
import com.interlink.mesh.data.remote.FirebaseService // <--- This import fixes the red text
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// This holds the "State" of the screen
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val username: String,
                       val fullName: String,
                       val studentId: String,
                       val email: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()
    private val firebaseService = FirebaseService()

    // --- CHANGED: Parameter name matches your variable 'emailAddress' ---
    fun login(username: String, emailAddress: String, pass: String, fullName: String, studentId: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            delay(2000) // Fake network delay

            if (username.isNotBlank() && emailAddress.contains("@") && pass.length >= 4 && fullName.isNotBlank()) {

                // If ALL are true, log in using the USERNAME as the ID
                val newUser = User(
                    username = username,
                    fullName = fullName,
                    studentId = studentId,
                    email = emailAddress
                )
                firebaseService.saveUser(newUser)

                _loginState.value = LoginState.Success(
                    username = username,
                    fullName = fullName,
                    studentId = studentId,
                    email = emailAddress
                )

            } else {
                // If ANY are false, show a specific error
                _loginState.value = LoginState.Error("Please fill in all fields correctly.")
            }
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}