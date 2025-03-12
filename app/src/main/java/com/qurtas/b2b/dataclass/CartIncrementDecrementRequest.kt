package com.qurtas.b2b.dataclass

data class CartIncrementDecrementRequest(
    val cart_id: String,
    val value: String
)