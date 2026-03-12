package com.example.frontendaxxionsystem.login.data.remote.dto

data class LoginRequest(
    val email: String,
    val password: String,
    val deviceName: String = "Android Device"
)

data class LoginResponse(
    val accessToken: String,
    val tokenType: String?,
    val expiresIn: Int?
)

data class ErrorResponse(
    val error: String?,
    val mensaje: String?
)

data class UserProfileResponse(
    val id: Int,
    val nombre: String,
    val email: String,
    val roles: List<String>
)
