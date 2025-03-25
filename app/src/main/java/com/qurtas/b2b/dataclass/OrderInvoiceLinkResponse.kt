package com.qurtas.b2b.dataclass

data class OrderInvoiceLinkResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Path: String
    )
}