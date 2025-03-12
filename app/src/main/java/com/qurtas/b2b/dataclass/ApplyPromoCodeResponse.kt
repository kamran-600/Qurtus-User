package com.qurtas.b2b.dataclass

data class ApplyPromoCodeResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Coupon_Discount_Amount: Int,
        val DisCount_Type: String,
        val DisCount_Value: Int,
        val Total_Amount: Int
    )
}