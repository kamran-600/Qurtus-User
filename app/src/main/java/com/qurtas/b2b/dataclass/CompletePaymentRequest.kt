package com.qurtas.b2b.dataclass

data class CompletePaymentRequest(
    val Payment_status: String,
    val online_transactionId: String,
    val payment_method: String,
    val unique_id: String,
    val upload_receipt: String
)