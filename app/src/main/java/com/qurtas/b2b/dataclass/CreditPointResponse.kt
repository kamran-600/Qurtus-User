package com.qurtas.b2b.dataclass

data class CreditPointResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val credit_limit: Int,
        val remaining_amount: Int
    )
}