package com.qurtas.b2b.dataclass

data class OrderProductRatingRequest(
    val orderid: String,
    val rating: Int,
    val review_message: String,
    val sub_orderid: Int
)