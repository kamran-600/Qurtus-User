package com.qurtas.b2b.dataclass

data class LoyaltyPointResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val loyalty_status: String
    )
}