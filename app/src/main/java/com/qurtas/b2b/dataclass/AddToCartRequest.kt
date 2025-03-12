package com.qurtas.b2b.dataclass

data class AddToCartRequest(
    val orderType: String, //single', 'carton'
    val product_id: String,
    val qty: String
)