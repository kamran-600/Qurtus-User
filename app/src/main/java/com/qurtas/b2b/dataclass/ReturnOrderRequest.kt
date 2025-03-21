package com.qurtas.b2b.dataclass

data class ReturnOrderRequest(
    val orderid: String?,
    val reason_id: Int,
    val reason_text: String
)