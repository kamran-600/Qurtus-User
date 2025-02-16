package com.qurtas.b2b.dataclass

data class VerifyOtpResponseDataClass(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Plan_level: Int,
        val access_token: String,
        val business_name: String,
        val country_code: String,
        val created_at: String,
        val credit_limit_status: String,
        val device_token: String?,
        val device_type: String?,
        val document_verified: String,
        val email: String,
        val `file`: String,
        val id: Int,
        val is_block: String,
        val is_otp_verified: String,
        val is_user_verified: Int,
        val latitude: String,
        val longitude: String,
        val mobile: String,
        val name: String,
        val number_in_whatsapp: Int,
        val otp: String,
        val password1: String?,
        val profile_image: String?,
        val region_id: String,
        val rejected_reason_arabic: String?,
        val rejected_reason_english: String?,
        val rejection_type: String?,
        val socialType: String?,
        val unique_id: String?,
        val updated_at: String
    )
}