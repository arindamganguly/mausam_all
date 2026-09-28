package com.example.data.remote

import com.example.data.remote.dto.BeachDayResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface BeachDayApiService {

    @GET("v1/beach-conditions")
    suspend fun getBeachConditions(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("key") apiKey: String = ""
    ): BeachDayResponseDto
}
