package com.qurtas.b2b.dataclass

data class WalletTransactionResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val WalletAmount: Int,
        val all_transaction: List<AllTransaction>
    ) {
        data class AllTransaction(
            val created_at: String,
            val credit: String,
            val debit: String,
            val id: Int,
            val online_transactionid: String?,
            val orderType: String,
            val payment_method: String?,
            val status: String,
            val transactionid: String,
            val updated_at: String,
            val users_id: Int
        )
    }
}