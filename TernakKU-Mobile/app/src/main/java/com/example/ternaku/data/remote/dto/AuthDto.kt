package com.example.ternaku.data.remote.dto

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

/** Respons login backend: { message, token, user: { id, username } }. */
data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null,
)

/** Respons register backend: { message, data: { id, username, email } }. */
data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null,
)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null,
    val role: String? = null,
)
