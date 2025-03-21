package com.qurtas.b2b.dataclass

data class PayCreditAmountResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String,
        val credit: Int,
        val debit: Int,
        val id: Int,
        val orderType: String,
        val order_id: Int,
        val status: Int,
        val transactionid: String,
        val updated_at: String,
        val users_id: Int
    )
}