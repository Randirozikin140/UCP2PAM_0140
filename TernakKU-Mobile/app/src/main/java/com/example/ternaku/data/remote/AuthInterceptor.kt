package com.example.ternaku.data.remote

import com.example.ternaku.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header "Authorization: Bearer <token>" hanya untuk endpoint /hewan.
 * Endpoint /auth/login dan /auth/register tidak membawa token.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val needsToken = original.url.pathSegments.contains("hewan")
        val token = tokenManager.getToken()

        if (!needsToken || token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val authorized = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }
}
