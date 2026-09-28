package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ----------------------------------------------------------------------------
// MoistX API DTOs (Soil Moisture & Agricultural Metrics)
// ----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class MoistXResponseDto(
    @Json(name = "status") val status: String? = "success",
    @Json(name = "latitude") val latitude: Double? = 0.0,
    @Json(name = "longitude") val longitude: Double? = 0.0,
    @Json(name = "data") val data: MoistXDataDto? = null
)

@JsonClass(generateAdapter = true)
data class MoistXDataDto(
    @Json(name = "surface_moisture_percent") val surfaceMoisturePercent: Int? = 45,
    @Json(name = "deep_moisture_percent") val deepMoisturePercent: Int? = 58,
    @Json(name = "soil_temperature_c") val soilTempCelsius: Double? = 22.5,
    @Json(name = "evapotranspiration_mm") val evapotranspirationMm: Double? = 3.2,
    @Json(name = "crop_suitability") val cropSuitability: String? = "Ideal for crops",
    @Json(name = "primary_crop") val primaryCrop: String? = "Maize, Soybean",
    @Json(name = "planting_advice") val plantingAdvice: String? = "Soil temperature and rainfall are ideal for planting."
)

// ----------------------------------------------------------------------------
// BeachDay API DTOs (Marine Surf, Tides & Coastal Water)
// ----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class BeachDayResponseDto(
    @Json(name = "status") val status: String? = "success",
    @Json(name = "spot_name") val spotName: String? = "Sunset Beach",
    @Json(name = "wave_height_meters") val waveHeightMeters: Double? = 1.2,
    @Json(name = "swell_height_meters") val swellHeightMeters: Double? = 1.0,
    @Json(name = "swell_period_seconds") val swellPeriodSeconds: Int? = 11,
    @Json(name = "swell_direction") val swellDirection: String? = "SE",
    @Json(name = "water_temperature_c") val waterTempCelsius: Int? = 24,
    @Json(name = "low_tide_time") val lowTideTime: String? = "08:14 AM",
    @Json(name = "low_tide_height_m") val lowTideHeightM: Double? = 0.4,
    @Json(name = "high_tide_time") val highTideTime: String? = "02:32 PM",
    @Json(name = "high_tide_height_m") val highTideHeightM: Double? = 1.8,
    @Json(name = "surf_condition") val surfCondition: String? = "Calm (Great for surfing)",
    @Json(name = "best_surf_window") val bestSurfWindow: String? = "9:00 AM – 12:00 PM"
)

// ----------------------------------------------------------------------------
// OpenUV API DTOs (Real-time UV & Fitzpatrick Phototype Safe Exposure)
// ----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class OpenUvResponseDto(
    @Json(name = "result") val result: OpenUvResultDto? = null
)

@JsonClass(generateAdapter = true)
data class OpenUvResultDto(
    @Json(name = "uv") val uv: Double? = 8.0,
    @Json(name = "uv_max") val uvMax: Double? = 9.4,
    @Json(name = "uv_max_time") val uvMaxTime: String? = null,
    @Json(name = "ozone") val ozone: Double? = 285.0,
    @Json(name = "safe_exposure_time") val safeExposureTime: OpenUvSafeExposureDto? = null
)

@JsonClass(generateAdapter = true)
data class OpenUvSafeExposureDto(
    @Json(name = "st1") val st1: Int? = 18,
    @Json(name = "st2") val st2: Int? = 25,
    @Json(name = "st3") val st3: Int? = 40,
    @Json(name = "st4") val st4: Int? = 55,
    @Json(name = "st5") val st5: Int? = 75,
    @Json(name = "st6") val st6: Int? = 100
)

// ----------------------------------------------------------------------------
// TomTom Traffic APIs DTOs (Flow Segment & Incident Details)
// ----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class TomTomTrafficFlowDto(
    @Json(name = "flowSegmentData") val flowSegmentData: TomTomFlowSegmentDto? = null
)

@JsonClass(generateAdapter = true)
data class TomTomFlowSegmentDto(
    @Json(name = "currentSpeed") val currentSpeed: Int? = 38,
    @Json(name = "freeFlowSpeed") val freeFlowSpeed: Int? = 55,
    @Json(name = "currentTravelTime") val currentTravelTime: Int? = 1140,
    @Json(name = "freeFlowTravelTime") val freeFlowTravelTime: Int? = 840,
    @Json(name = "confidence") val confidence: Double? = 0.95,
    @Json(name = "roadClosure") val roadClosure: Boolean? = false
)
