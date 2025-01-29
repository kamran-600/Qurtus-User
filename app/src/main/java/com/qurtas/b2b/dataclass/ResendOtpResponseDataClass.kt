package com.qurtas.b2b.dataclass

data class ResendOtpResponseDataClass(
    val `data`: ResendOtpData, val message: String, val status: String
)

data class ResendOtpData(
    val Plan_level: Int,
    val business_name: String,
    val country_code: String,
    val created_at: String,
    val device_token: String?,
    val device_type: String?,
    val email: String,
    val `file`: String,
    val id: Int,
    val is_block: String,
    val is_otp_verified: String,
    val is_user_verified: Int,
    val mobile: String,
    val name: String,
    val number_in_whatsapp: Int,
    val otp: String?,
    val password1: String?,
    val profile_image: String?,
    val socialType: String?,
    val unique_id: String?,
    val updated_at: String
)