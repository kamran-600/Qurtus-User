package com.qurtas.b2b.dataclass

data class OrderProductRatingResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String,
        val id: Int,
        val order_id: String,
        val rating: Int,
        val review_message: String,
        val sub_orderid: Int,
        val updated_at: String,
        val users_id: Int
    )
}