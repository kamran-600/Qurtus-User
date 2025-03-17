package com.qurtas.b2b.dataclass

data class OrderCompleteStatusResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Coupon_Amount: String,
        val Coupon_code: String?,
        val Coupon_id: Int,
        val Coupon_use: String,
        val address: Address,
        val address_id: Int,
        val bank_transfer_receipt: String?,
        val created_at: String,
        val grand_total: String,
        val id: Int,
        val loyalty_amount: String,
        val loyalty_point: String,
        val mrp_discount: String,
        val online_payment_response: String,
        val order_delivered_status: String,
        val payment_Method: String,
        val payment_status: String,
        val products_count: Int,
        val shipping_charge: String,
        val tax: String,
        val total_mrp: String,
        val unique_transactionId: String,
        val updated_at: String,
        val use_loyality: String,
        val users_id: Int
    ) {
        data class Address(
            val address: String,
            val city: String,
            val created_at: String,
            val default_address: String,
            val email: String,
            val id: Int,
            val let: String,
            val locality_town: String,
            val long: String,
            val name: String,
            val pincode: String,
            val regionId: String,
            val save_as_address: String,
            val state: String,
            val status: String,
            val updated_at: String,
            val user_id: Int,
            val warehouse_id: Int
        )
    }
}