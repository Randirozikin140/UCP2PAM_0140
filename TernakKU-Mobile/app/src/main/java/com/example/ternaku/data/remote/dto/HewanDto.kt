package com.example.ternaku.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Model hewan dari API. Field mengikuti model Sequelize backend. */
data class HewanDto(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
)

/** Body untuk POST /hewan dan PUT /hewan/{id}. */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    val harga: Int,
    val status: String,
)
