package com.qurtas.b2b.dataclass

data class LoyaltyPointResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val User_loyality_points: Int,
        val all_transaction: List<Any>,
        val loyalty_status: String,
        val loyalty_table: LoyaltyTable
    ) {
        data class LoyaltyTable(
            val created_at: String?,
            val id: Int,
            val max_earning_points: Int,
            val one_loyalty_point: String,
            val redeem_max_coin_points: Int,
            val redeem_min_coin_points: Int,
            val single_order: Int,
            val status: String,
            val updated_at: String
        )
    }
}