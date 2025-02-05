package com.qurtas.b2b.dataclass

data class AddMoneyCompletePaymentRequest(
    val online_transactionid: String,
    val payment_method: String,
    val status: String,
    val transactionid: String
)