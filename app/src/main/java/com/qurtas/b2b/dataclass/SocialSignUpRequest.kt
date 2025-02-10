package com.qurtas.b2b.dataclass

import com.google.gson.annotations.SerializedName


data class SocialSignUpRequest(
    @SerializedName("device_token")
    val deviceToken: String?,
    @SerializedName("device_type")
    val deviceType: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("profile_image")
    val profileImage: String?,
    @SerializedName("socialType")
    val socialType: Int?,
    @SerializedName("unique_id")
    val uniqueId: String?,
    val latitude: Double,
    val longitude: Double
)