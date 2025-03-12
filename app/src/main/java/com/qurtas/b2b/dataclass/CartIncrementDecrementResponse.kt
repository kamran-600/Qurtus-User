package com.qurtas.b2b.dataclass

data class CartIncrementDecrementResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val carter_qty: Int,
        val created_at: String,
        val id: Int,
        val orderType: String,
        val product_id: Int,
        val qty: Int,
        val status: String,
        val updated_at: String,
        val user_id: String
    )
}