package com.example.ternaku.core

/**
 * Konfigurasi koneksi ke backend.
 * 10.0.2.2 adalah alamat localhost komputer dari sudut pandang emulator Android.
 * Untuk HP fisik, ganti dengan IP komputer di jaringan yang sama, contoh: http://192.168.1.10:3001/api/v1/
 */
object ApiConfig {
    const val BASE_URL = "http://10.0.2.2:3001/api/v1/"
    const val TIMEOUT_SECONDS = 15L
}
