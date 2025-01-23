package com.qurtas.b2b.dataclass

data class SocialSignUpResponseDataClass(
    val `data`: SocialData,
    val message: String,
    val status: String
)

data class SocialData(
    val Plan_level: Int,
    val access_token: String,
    val business_name: Any,
    val country_code: Any,
    val created_at: String,
    val device_token: String,
    val device_type: String,
    val email: String,
    val `file`: Any,
    val id: Int,
    val is_block: String,
    val is_otp_verified: String,
    val is_user_verified: Int,
    val mobile: Any,
    val name: String,
    val number_in_whatsapp: Int,
    val otp: String,
    val password1: Any,
    val profile_image: Any,
    val socialType: Any,
    val unique_id: String,
    val updated_at: String
)