package com.interlink.mesh.data.model

data class User(
    val username: String,
    val fullName: String,
    val studentId: String,
    val email: String,
    val lastLogin: Long = System.currentTimeMillis()
)