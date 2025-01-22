package com.qurtas.b2b.dataclass

data class MyOrderDetailsDataClass(
    val orderType: String,
    val arrivingTime: String,
    val itemImage: String,
    val itemName: String,
    val itemDesc: String,
    val discountedPrice: String,
    val realPrice: String
)
