package com.example.data.remote

import com.example.data.remote.dto.ZenAlertResponseDto
import com.example.data.remote.dto.ZenQuoteDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ZenApiService {

    /**
     * Fetch daily Zen Quote & Mindful Affirmation
     * Endpoint: api/today or api/random
     */
    @GET("api/today")
    suspend fun getDailyZenQuote(): List<ZenQuoteDto>

    /**
     * Fetch random Zen Quotes & Mindful Affirmations
     */
    @GET("api/random")
    suspend fun getRandomZenQuote(): List<ZenQuoteDto>

    /**
     * Fetch Zen Alert Notifications & Mindful Weather Advisories
     * Endpoint: api/alerts
     */
    @GET("api/alerts")
    suspend fun getZenAlertNotifications(
        @Query("lat") lat: Double? = null,
        @Query("lon") lon: Double? = null,
        @Query("category") category: String? = "zen"
    ): ZenAlertResponseDto
}
