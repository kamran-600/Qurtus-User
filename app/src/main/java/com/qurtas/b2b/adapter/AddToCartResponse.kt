package com.qurtas.b2b.adapter

data class AddToCartResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val carter_qty: String?,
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