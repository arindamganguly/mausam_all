package com.example.repository

import android.util.Log
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class OtpSendResult(
    val success: Boolean,
    val otpCode: String,
    val timestampFormatted: String,
    val location: String,
    val preferences: String,
    val targetEmail: String,
    val targetName: String,
    val message: String
)

interface EmailJsRepository {
    suspend fun generateAndSendOtp(
        profile: UserProfile,
        customServiceId: String? = null,
        customTemplateId: String? = null,
        customPublicKey: String? = null
    ): OtpSendResult
    fun verifyOtp(enteredCode: String, expectedCode: String): Boolean
}

class EmailJsRepositoryImpl(
    private val okHttpClient: OkHttpClient = OkHttpClient()
) : EmailJsRepository {

    private val emailJsUrl = "https://api.emailjs.com/api/v1.0/email/send"
    private val defaultServiceId = "service_p8jagpg"
    private val defaultTemplateId = "template_d4pjkj7"
    private val defaultPublicKey = "0TG2lzqbM8AFvEGSz"

    override suspend fun generateAndSendOtp(
        profile: UserProfile,
        customServiceId: String?,
        customTemplateId: String?,
        customPublicKey: String?
    ): OtpSendResult = withContext(Dispatchers.IO) {
        val now = Date()
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.getDefault())
        val currentTimeFormatted = timeFormat.format(now)

        // Generate dynamic 6-digit OTP code in the app before sending
        val generatedOtp = (100000 + Random.nextInt(900000)).toString()

        val locationStr = if (profile.district.isNotBlank()) {
            "${profile.district}, ${profile.state}"
        } else {
            "Kolkata, West Bengal"
        }

        val preferenceStr = if (profile.selectedPersonas.isNotEmpty()) {
            profile.selectedPersonas.joinToString { it.title }
        } else {
            "General Weather"
        }

        val targetEmail = if (profile.emailOrPhone.isNotBlank()) profile.emailOrPhone else "user@example.com"
        val targetName = if (profile.name.isNotBlank()) profile.name else "Mausam User"

        val activeServiceId = if (!customServiceId.isNullOrBlank()) customServiceId else defaultServiceId
        val activeTemplateId = if (!customTemplateId.isNullOrBlank()) customTemplateId else defaultTemplateId
        val activePublicKey = if (!customPublicKey.isNullOrBlank()) customPublicKey else defaultPublicKey

        Log.d("EmailJsRepository", "Generated OTP: $generatedOtp")
        Log.d("EmailJsRepository", "Sending OTP to: $targetEmail")

        try {
            val templateParams = JSONObject().apply {
                put("to_email", targetEmail)
                put("to_name", targetName)
                put("otp_code", generatedOtp)
                put("time", currentTimeFormatted)
                put("current_time", currentTimeFormatted)
                put("user_location", locationStr)
                put("user_preference", preferenceStr)
            }

            val payloadJson = JSONObject().apply {
                put("service_id", activeServiceId)
                put("template_id", activeTemplateId)
                put("user_id", activePublicKey)
                put("template_params", templateParams)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = payloadJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(emailJsUrl)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build()

            val response = okHttpClient.newCall(request).execute()
            val isSuccess = response.isSuccessful
            val responseBody = response.body?.string() ?: ""

            Log.d("EmailJsRepository", "EmailJS response code: ${response.code}, body: $responseBody")

            OtpSendResult(
                success = isSuccess,
                otpCode = generatedOtp,
                timestampFormatted = currentTimeFormatted,
                location = locationStr,
                preferences = preferenceStr,
                targetEmail = targetEmail,
                targetName = targetName,
                message = if (isSuccess) 
                    "OTP sent successfully to $targetEmail! Please check your Gmail inbox (including Spam/Promotions)." 
                else 
                    "EmailJS error (${response.code}): $responseBody. Check template/service configuration."
            )
        } catch (e: Exception) {
            Log.w("EmailJsRepository", "EmailJS network call exception: ${e.message}", e)
            OtpSendResult(
                success = false,
                otpCode = generatedOtp,
                timestampFormatted = currentTimeFormatted,
                location = locationStr,
                preferences = preferenceStr,
                targetEmail = targetEmail,
                targetName = targetName,
                message = "Failed to send OTP to $targetEmail: ${e.message}. Please check your network connection."
            )
        }
    }

    override fun verifyOtp(enteredCode: String, expectedCode: String): Boolean {
        return enteredCode.trim() == expectedCode.trim() && enteredCode.isNotBlank()
    }
}
