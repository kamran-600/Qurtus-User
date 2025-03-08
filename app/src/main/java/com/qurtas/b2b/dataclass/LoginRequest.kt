package com.qurtas.b2b.dataclass

data class LoginRequest(
    val country_code: String,
    val mobile: String,
    val latitude: Double?,
    val longitude: Double?
)
