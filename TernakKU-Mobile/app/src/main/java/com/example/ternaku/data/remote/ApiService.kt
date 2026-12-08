package com.example.ternaku.data.remote

import com.example.ternaku.data.remote.dto.ApiResponse
import com.example.ternaku.data.remote.dto.HewanDto
import com.example.ternaku.data.remote.dto.HewanRequest
import com.example.ternaku.data.remote.dto.LoginRequest
import com.example.ternaku.data.remote.dto.LoginResponse
import com.example.ternaku.data.remote.dto.MessageResponse
import com.example.ternaku.data.remote.dto.RegisterRequest
import com.example.ternaku.data.remote.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<ApiResponse<List<HewanDto>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<HewanDto>>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): Response<ApiResponse<HewanDto>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): Response<ApiResponse<HewanDto>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<MessageResponse>
}
