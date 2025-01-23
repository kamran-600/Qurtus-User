package com.qurtas.b2b.dataclass

data class RegisterUserResponseDataClass(
    val `data`: RegisterUserResponseData, val message: String, val status: String
)

data class RegisterUserResponseData(
    val business_name: String,
    val country_code: String,
    val created_at: String,
    val email: String,
    val `file`: String,
    val id: Int,
    val mobile: String,
    val name: String,
    val number_in_whatsapp: String,
    val otp: String,
    val updated_at: String
)