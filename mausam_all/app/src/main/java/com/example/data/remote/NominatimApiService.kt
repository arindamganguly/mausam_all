package com.example.data.remote

import com.example.data.remote.dto.IpApiLocationDto
import com.example.data.remote.dto.NominatimReverseResultDto
import com.example.data.remote.dto.NominatimSearchResultDto
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import retrofit2.http.Url

interface NominatimApiService {

    @Headers(
        "User-Agent: MausamAndroidApp/1.0 (https://github.com/mausam/weather)",
        "Accept: application/json"
    )
    @GET("search")
    suspend fun searchLocations(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("limit") limit: Int = 10
    ): List<NominatimSearchResultDto>

    @Headers(
        "User-Agent: MausamAndroidApp/1.0 (https://github.com/mausam/weather)",
        "Accept: application/json"
    )
    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("format") format: String = "json",
        @Query("addressdetails") addressDetails: Int = 1
    ): NominatimReverseResultDto

    @GET
    suspend fun traceIpGeolocation(
        @Url url: String = "http://ip-api.com/json/"
    ): IpApiLocationDto
}

fun createDefaultNominatimService(): NominatimApiService {
    val moshi = com.squareup.moshi.Moshi.Builder()
        .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
        .build()

    val okHttpClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    return retrofit2.Retrofit.Builder()
        .baseUrl("https://nominatim.openstreetmap.org/")
        .client(okHttpClient)
        .addConverterFactory(retrofit2.converter.moshi.MoshiConverterFactory.create(moshi))
        .build()
        .create(NominatimApiService::class.java)
}

