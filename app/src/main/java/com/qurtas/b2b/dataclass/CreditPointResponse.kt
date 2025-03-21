package com.qurtas.b2b.dataclass

data class CreditPointResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val all_transaction: List<AllTransaction>,
        val credit_limit: Int,
        val remaining_amount: Int,
        val used_amount: Int
    ) {
        data class AllTransaction(
            val created_at: String,
            val credit: String,
            val debit: String,
            val id: Int,
            val orderType: String,
            val order_id: String,
            val status: String,
            val transactionid: String,
            val updated_at: String,
            val users_id: Int
        )
    }
}