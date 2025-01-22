package com.qurtas.b2b.dataclass

data class ResendOtpResponseDataClass(
    val `data`: ResendOtpData, val message: String, val status: String
)

data class ResendOtpData(
    val Plan_level: Int,
    val business_name: String,
    val country_code: String,
    val created_at: String,
    val device_token: Any,
    val device_type: Any,
    val email: String,
    val `file`: String,
    val id: Int,
    val is_block: String,
    val is_otp_verified: String,
    val is_user_verified: Int,
    val mobile: String,
    val name: String,
    val number_in_whatsapp: Int,
    val otp: Int,
    val password1: Any,
    val profile_image: Any,
    val socialType: Any,
    val unique_id: Any,
    val updated_at: String
)