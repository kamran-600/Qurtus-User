package com.qurtas.b2b.dataclass

import java.io.Serializable

data class SingleOrderDetailsResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Coupon_Amount: String,
        val Coupon_code: String?,
        val Coupon_id: Int,
        val Coupon_use: String,
        val address: Address?,
        val address_id: Int,
        val bank_transfer_receipt: String?,
        val created_at: String,
        val grand_total: String,
        val id: Int,
        val loyalty_amount: String,
        val loyalty_point: String,
        val mrp_discount: String,
        val online_payment_response: String?,
        val order_delivered_status: String,
        val order_details: List<OrderDetail>,
        val order_status: String,
        val payment_Method: String,
        val payment_status: String,
        val reason_id: Int,
        val reason_text: String,
        val shipping_charge: String,
        val tax: String,
        val total_mrp: String,
        val unique_transactionId: String,
        val updated_at: String,
        val use_loyality: String,
        val users_id: Int
    ) {
        data class Address(
            val address: String?,
            val city: String?,
            val created_at: String?,
            val default_address: String?,
            val email: String?,
            val id: Int?,
            val let: String?,
            val locality_town: String?,
            val long: String?,
            val name: String?,
            val pincode: String?,
            val regionId: String?,
            val save_as_address: String?,
            val state: String?,
            val status: String?,
            val updated_at: String?,
            val user_id: Int?,
            val warehouse_id: Int?
        )

        data class OrderDetail(
            val address_id: Int,
            val carter_qty: Int,
            val created_at: String,
            val id: Int,
            val orderType: String,
            val order_id: Int,
            val order_product: List<OrderProduct>,
            val order_product_image: List<OrderProductImage>,
            val order_status: String,
            val payment_status: String,
            val price: String,
            val product_id: String,
            val qty: Int,
            val total_amount: String,
            val updated_at: String,
            val users_id: String
        ) : Serializable {
            data class OrderProduct(
                val about: String?,
                val brand_id: Int,
                val cart_qty_limit: String,
                val cartonmrp: String,
                val cartonsellingprice: String,
                val category_id: Int,
                val created_at: String,
                val days: String,
                val deleted_at: String?,
                val description_ar: String,
                val description_en: String,
                val direct_price: String,
                val discount: String,
                val id: Int,
                val image: String,
                val mrp: String,
                val productName_ar: String,
                val productName_en: String,
                val product_id: String,
                val qty: String,
                val `return`: String,
                val selling_price: String,
                val status: String,
                val subcategory_id: Int,
                val updated_at: String
            ) : Serializable

            data class OrderProductImage(
                val created_at: String,
                val id: Int,
                val image: String,
                val product_id: Int,
                val status: String,
                val updated_at: String
            ) : Serializable
        }
    }
}