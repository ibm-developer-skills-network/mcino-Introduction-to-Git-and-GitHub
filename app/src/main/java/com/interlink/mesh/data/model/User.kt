package com.interlink.mesh.data.model

/**
 * Minimal user representation for backend messaging logic.
 */
data class User(
    val userId: String,      // Unique identifier
    val name: String,        // Display name
    val role: UserRole       // STUDENT or TEACHER
)
enum class UserRole {
    STUDENT,
    TEACHER
}