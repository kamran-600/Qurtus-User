package com.qurtas.b2b.dataclass

data class SocialSignUpRequest(
    val device_token: String,
    val device_type: String,
    val email: String,
    val name: String,
    val profile_image: String,
    val socialType: String,
    val unique_id: String
)