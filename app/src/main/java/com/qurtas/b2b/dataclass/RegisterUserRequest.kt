package com.qurtas.b2b.dataclass

data class RegisterUserRequest(
    val name: String,
    val business_name: String,
    val country_code: String,
    val mobile: String,
    val email: String,
    val `file`: String?,
    val number_in_whatsapp: String,
    val latitude: Double,
    val longitude: Double
)