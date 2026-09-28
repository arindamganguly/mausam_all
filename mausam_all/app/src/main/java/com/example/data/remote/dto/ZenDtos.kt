package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Zen Quotes API DTO (ZenQuotes.io API response item)
 */
@JsonClass(generateAdapter = true)
data class ZenQuoteDto(
    @Json(name = "q") val quote: String? = null,
    @Json(name = "a") val author: String? = null,
    @Json(name = "h") val html: String? = null
)

/**
 * Zen Alert Notification DTO
 */
@JsonClass(generateAdapter = true)
data class ZenAlertDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "severity") val severity: String? = "LOW",
    @Json(name = "category") val category: String? = "Zen & Mindful",
    @Json(name = "timestamp") val timestamp: String? = null,
    @Json(name = "zenAdvice") val zenAdvice: String? = null,
    @Json(name = "quote") val quote: String? = null,
    @Json(name = "author") val author: String? = null
)

/**
 * Zen Alert Notification Endpoint Response Wrapper
 */
@JsonClass(generateAdapter = true)
data class ZenAlertResponseDto(
    @Json(name = "status") val status: String? = "success",
    @Json(name = "alerts") val alerts: List<ZenAlertDto>? = emptyList(),
    @Json(name = "zenQuote") val zenQuote: ZenQuoteDto? = null
)
