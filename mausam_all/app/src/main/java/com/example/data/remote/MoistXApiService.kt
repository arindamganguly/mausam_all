package com.example.data.remote

import com.example.data.remote.dto.MoistXResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MoistXApiService {

    @GET("v1/soil-moisture")
    suspend fun getSoilMoisture(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("depth") depth: String = "0-9cm",
        @Query("key") apiKey: String = ""
    ): MoistXResponseDto
}
