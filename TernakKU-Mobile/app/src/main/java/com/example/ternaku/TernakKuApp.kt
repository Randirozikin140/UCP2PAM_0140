package com.example.ternaku

import android.app.Application
import android.content.Context
import com.example.ternaku.data.local.TokenManager
import com.example.ternaku.data.remote.ApiService
import com.example.ternaku.data.remote.RetrofitClient
import com.example.ternaku.data.repository.AuthRepository
import com.example.ternaku.data.repository.HewanRepository

/** Container dependensi sederhana (manual DI), dibuat sekali untuk seluruh aplikasi. */
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val apiService: ApiService = RetrofitClient.createApiService(tokenManager)
    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = HewanRepository(apiService)
}

class TernakKuApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
