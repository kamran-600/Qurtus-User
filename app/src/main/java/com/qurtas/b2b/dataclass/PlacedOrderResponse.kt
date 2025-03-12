package com.qurtas.b2b.dataclass

data class PlacedOrderResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Coupon_Amount: String?,
        val Coupon_code: String?,
        val Coupon_id: String?,
        val Coupon_use: String,
        val address_id: Int,
        val created_at: String,
        val grand_total: String,
        val id: Int,
        val loyalty_amount: String?,
        val loyalty_point: String?,
        val mrp_discount: String,
        val shipping_charge: String,
        val tax: String,
        val total_mrp: String,
        val unique_transactionId: String,
        val updated_at: String,
        val use_loyality: String,
        val users_id: Int
    )
}