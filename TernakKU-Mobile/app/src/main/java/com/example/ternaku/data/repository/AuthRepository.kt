package com.example.ternaku.data.repository

import com.example.ternaku.data.local.TokenManager
import com.example.ternaku.data.remote.ApiService
import com.example.ternaku.data.remote.dto.LoginRequest
import com.example.ternaku.data.remote.dto.RegisterRequest
import com.example.ternaku.data.remote.dto.UserDto

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager,
) {

    /** POST auth/login. Jika berhasil, token JWT dan username disimpan ke TokenManager. */
    suspend fun login(email: String, password: String): Resource<UserDto?> {
        return when (val result = safeApiCall { api.login(LoginRequest(email, password)) }) {
            is Resource.Error -> result
            is Resource.Success -> {
                val token = result.data.token
                if (token.isNullOrBlank()) {
                    Resource.Error("Token tidak ditemukan pada respons server")
                } else {
                    tokenManager.saveSession(token, result.data.user?.username, result.data.user?.role)
                    Resource.Success(result.data.user)
                }
            }
        }
    }

    /** POST auth/register. Disiapkan untuk layar registrasi berikutnya. */
    suspend fun register(username: String, email: String, password: String): Resource<UserDto?> =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }.map { it.data }

    fun logout() = tokenManager.clearSession()
}
