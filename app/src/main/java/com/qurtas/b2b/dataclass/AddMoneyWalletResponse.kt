package com.qurtas.b2b.dataclass

data class AddMoneyWalletResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String,
        val credit: String,
        val debit: String,
        val id: Int,
        val orderType: String,
        val transactionid: String,
        val updated_at: String,
        val users_id: Int
    )
}