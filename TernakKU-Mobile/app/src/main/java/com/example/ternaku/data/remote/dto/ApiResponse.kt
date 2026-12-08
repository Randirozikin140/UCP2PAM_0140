package com.example.ternaku.data.remote.dto

/** Wrapper respons hewan dari backend: { success, message, data }. */
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
)

/** Respons yang hanya berisi pesan, misalnya DELETE /hewan/{id}. */
data class MessageResponse(
    val success: Boolean = false,
    val message: String? = null,
)

/** Bentuk error backend: { message } atau { success, errors: [{ msg, path }] } dari express-validator. */
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<FieldError>? = null,
)

data class FieldError(
    val msg: String? = null,
    val path: String? = null,
)
