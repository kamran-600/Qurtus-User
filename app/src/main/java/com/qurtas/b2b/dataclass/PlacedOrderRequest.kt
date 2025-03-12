package com.qurtas.b2b.dataclass

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PlacedOrderRequest(
    val Coupon_Amount: String,
    val Coupon_code: String,
    val Coupon_id: String,
    val Coupon_use: String,
    var address_id: Int,
    val grand_total: String,
    val loyalty_amount: String,
    val loyalty_point: String,
    val mrp_discount: String,
    val shipping_charge: String,
    val tax: String,
    val total_mrp: String,
    val use_loyality: String
) : Parcelable