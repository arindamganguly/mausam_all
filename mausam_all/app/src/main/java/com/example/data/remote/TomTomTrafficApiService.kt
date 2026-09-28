package com.example.data.remote

import com.example.data.remote.dto.TomTomTrafficFlowDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TomTomTrafficApiService {

    @GET("traffic/services/4/flowSegmentData/{style}/{zoom}/json")
    suspend fun getTrafficFlow(
        @Path("style") style: String = "absolute",
        @Path("zoom") zoom: Int = 10,
        @Query("point") point: String, // "lat,lon"
        @Query("key") apiKey: String
    ): TomTomTrafficFlowDto
}
