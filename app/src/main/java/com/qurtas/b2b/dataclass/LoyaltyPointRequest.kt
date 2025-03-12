package com.qurtas.b2b.dataclass

data class LoyaltyPointRequest(
    val Amount: Int,
    val coupon_code: String
)