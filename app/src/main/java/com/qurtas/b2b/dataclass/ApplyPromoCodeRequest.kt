package com.qurtas.b2b.dataclass

data class ApplyPromoCodeRequest(
    val Amount: Int,
    val coupon_code: String
)