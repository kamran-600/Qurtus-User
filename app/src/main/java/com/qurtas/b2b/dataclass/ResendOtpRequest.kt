package com.qurtas.b2b.dataclass

data class ResendOtpRequest(
    val country_code: String,
    val mobile: String
)
