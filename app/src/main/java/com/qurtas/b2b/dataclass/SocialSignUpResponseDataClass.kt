package com.qurtas.b2b.dataclass

import com.google.gson.annotations.SerializedName


data class SocialSignUpResponseDataClass(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("status")
    val status: String?
) {
    data class Data(
        @SerializedName("access_token")
        val accessToken: String?,
        @SerializedName("business_name")
        val businessName: String?,
        @SerializedName("country_code")
        val countryCode: String?,
        @SerializedName("created_at")
        val createdAt: String?,
        @SerializedName("device_token")
        val deviceToken: String?,
        @SerializedName("device_type")
        val deviceType: String?,
        @SerializedName("email")
        val email: String?,
        @SerializedName("file")
        val `file`: String?,
        @SerializedName("id")
        val id: Int?,
        @SerializedName("is_block")
        val isBlock: String?,
        @SerializedName("is_otp_verified")
        val isOtpVerified: String?,
        @SerializedName("is_user_verified")
        val isUserVerified: Int?,
        @SerializedName("mobile")
        val mobile: String?,
        @SerializedName("name")
        val name: String?,
        @SerializedName("number_in_whatsapp")
        val numberInWhatsapp: Int?,
        @SerializedName("otp")
        val otp: String?,
        @SerializedName("password1")
        val password1: String?,
        @SerializedName("Plan_level")
        val planLevel: Int?,
        @SerializedName("profile_image")
        val profileImage: String?,
        @SerializedName("socialType")
        val socialType: String?,
        @SerializedName("unique_id")
        val uniqueId: String?,
        @SerializedName("updated_at")
        val updatedAt: String?
    )
}