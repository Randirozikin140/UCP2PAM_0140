package com.example.ternaku.data.repository

import com.example.ternaku.data.remote.dto.ApiResponse
import com.example.ternaku.data.remote.dto.ErrorResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

/** Hasil operasi repository: berisi data saat sukses, atau pesan dan kode HTTP saat gagal. */
sealed interface Resource<out T> {

    data class Success<out T>(val data: T) : Resource<T>

    data class Error(val message: String, val code: Int? = null) : Resource<Nothing> {
        /** 401 atau 403 dari backend berarti token tidak ada, tidak valid, atau kedaluwarsa. */
        val isSessionExpired: Boolean
            get() = code == 401 || code == 403
    }
}

inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> = when (this) {
    is Resource.Success -> Resource.Success(transform(data))
    is Resource.Error -> this
}

inline fun <T, R> Resource<T>.flatMap(transform: (T) -> Resource<R>): Resource<R> = when (this) {
    is Resource.Success -> transform(data)
    is Resource.Error -> this
}

/** Mengubah wrapper { success, message, data } menjadi Resource. */
fun <T> ApiResponse<T>.toResource(): Resource<T> {
    val body = data
    return if (body != null) Resource.Success(body) else Resource.Error(message ?: "Data kosong dari server")
}

private val gson = Gson()

/** Menjalankan panggilan Retrofit dan menerjemahkan error HTTP maupun jaringan menjadi Resource.Error. */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(body)
            } else {
                Resource.Error("Respons kosong dari server", response.code())
            }
        } else {
            Resource.Error(parseErrorMessage(response), response.code())
        }
    } catch (e: SocketTimeoutException) {
        Resource.Error("Koneksi ke server timeout. Coba lagi.")
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan di port 3001.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error("Terjadi kesalahan: ${e.message ?: "tidak diketahui"}")
    }
}

private fun <T> parseErrorMessage(response: Response<T>): String {
    val raw = response.errorBody()?.string()
    val parsed = raw?.let { runCatching { gson.fromJson(it, ErrorResponse::class.java) }.getOrNull() }
    return parsed?.message
        ?: parsed?.errors?.firstOrNull()?.msg
        ?: "Permintaan gagal (HTTP ${response.code()})"
}
