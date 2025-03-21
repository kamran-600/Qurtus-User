package com.qurtas.b2b.dataclass

data class ReturnOrderResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val orderid: List<String>
    )
}