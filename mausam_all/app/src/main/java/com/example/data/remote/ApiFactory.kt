package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiFactory {

    val sharedMoshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    val sharedOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun createWeatherbitService(): WeatherbitApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.weatherbit.io/")
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(WeatherbitApiService::class.java)
    }

    fun createOpenMeteoService(): OpenMeteoApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    fun createMoistXService(): MoistXApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/") // Default robust agricultural endpoint
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(MoistXApiService::class.java)
    }

    fun createBeachDayService(): BeachDayApiService {
        return Retrofit.Builder()
            .baseUrl("https://marine-api.open-meteo.com/") // Default global marine endpoint
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(BeachDayApiService::class.java)
    }

    fun createOpenUvService(): OpenUvApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.openuv.io/")
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(OpenUvApiService::class.java)
    }

    fun createTomTomService(): TomTomTrafficApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.tomtom.com/")
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(TomTomTrafficApiService::class.java)
    }

    fun createZenService(): ZenApiService {
        return Retrofit.Builder()
            .baseUrl("https://zenquotes.io/")
            .client(sharedOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(ZenApiService::class.java)
    }
}
