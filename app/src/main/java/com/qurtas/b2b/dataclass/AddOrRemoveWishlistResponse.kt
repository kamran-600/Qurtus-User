package com.qurtas.b2b.dataclass

data class AddOrRemoveWishlistResponse(
    val `data`: Any,
    val message: String,
    val status: String
)


data class AddOrRemoveWishlistRequest(
    val product_id: String
)

