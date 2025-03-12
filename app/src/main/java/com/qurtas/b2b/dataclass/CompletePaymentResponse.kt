package com.qurtas.b2b.dataclass

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CompletePaymentResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {

    @Parcelize
    data class Data(
        val Coupon_Amount: String?,
        val Coupon_code: String??,
        val Coupon_id: Int,
        val Coupon_use: String?,
        val address_id: Int,
        val bank_transfer_receipt: String??,
        val created_at: String?,
        val grand_total: String?,
        val id: Int,
        val loyalty_amount: String?,
        val loyalty_point: String?,
        val mrp_discount: String?,
        val online_payment_response: String??,
        val order_delivered_status: String?,
        val payment_Method: String?,
        val payment_method: String?,
        val payment_status: String?,
        val shipping_charge: String?,
        val tax: String?,
        val total_mrp: String?,
        val unique_transactionId: String?,
        val updated_at: String?,
        val use_loyality: String?,
        val users_id: Int
    ) : Parcelable
}