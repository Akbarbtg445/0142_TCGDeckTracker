package com.example.ucppam.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val data: UserMetadataRequest
)

@Serializable
data class UserMetadataRequest(
    val username: String,
    val role: String = "player"
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class AuthResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String = "bearer",
    @SerialName("expires_in") val expiresIn: Int = 3600,
    val user: AuthUserDto
)

@Serializable
data class AuthUserDto(
    val id: String,
    val email: String? = null
)

@Serializable
data class UserDto(
    @SerialName("user_id") val userId: String,
    val username: String,
    val email: String,
    val role: String = "player",
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class UserUpdateRequest(
    val username: String
)