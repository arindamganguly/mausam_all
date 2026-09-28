package com.example.data.remote

import com.example.data.remote.dto.OpenUvResponseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface OpenUvApiService {

    @GET("api/v1/uv")
    suspend fun getRealtimeUv(
        @Query("lat") lat: Double,
        @Query("lng") lon: Double,
        @Header("x-access-token") apiKey: String = ""
    ): OpenUvResponseDto
}
