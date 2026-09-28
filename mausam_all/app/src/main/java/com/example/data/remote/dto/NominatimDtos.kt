package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NominatimSearchResultDto(
    @Json(name = "place_id") val placeId: Long? = 0L,
    @Json(name = "lat") val lat: String? = "0.0",
    @Json(name = "lon") val lon: String? = "0.0",
    @Json(name = "name") val name: String? = "",
    @Json(name = "display_name") val displayName: String? = "",
    @Json(name = "type") val type: String? = "",
    @Json(name = "address") val address: NominatimAddressDto? = null
)

@JsonClass(generateAdapter = true)
data class NominatimReverseResultDto(
    @Json(name = "place_id") val placeId: Long? = 0L,
    @Json(name = "lat") val lat: String? = "0.0",
    @Json(name = "lon") val lon: String? = "0.0",
    @Json(name = "name") val name: String? = "",
    @Json(name = "display_name") val displayName: String? = "",
    @Json(name = "address") val address: NominatimAddressDto? = null
)

@JsonClass(generateAdapter = true)
data class NominatimAddressDto(
    @Json(name = "road") val road: String? = null,
    @Json(name = "suburb") val suburb: String? = null,
    @Json(name = "neighbourhood") val neighbourhood: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "town") val town: String? = null,
    @Json(name = "village") val village: String? = null,
    @Json(name = "municipality") val municipality: String? = null,
    @Json(name = "county") val county: String? = null,
    @Json(name = "state_district") val stateDistrict: String? = null,
    @Json(name = "state") val state: String? = null,
    @Json(name = "postcode") val postcode: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "country_code") val countryCode: String? = null
)

@JsonClass(generateAdapter = true)
data class IpApiLocationDto(
    @Json(name = "status") val status: String? = "",
    @Json(name = "country") val country: String? = "",
    @Json(name = "countryCode") val countryCode: String? = "",
    @Json(name = "regionName") val regionName: String? = "",
    @Json(name = "city") val city: String? = "",
    @Json(name = "zip") val zip: String? = "",
    @Json(name = "lat") val lat: Double? = 0.0,
    @Json(name = "lon") val lon: Double? = 0.0
)
