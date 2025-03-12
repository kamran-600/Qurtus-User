package com.qurtas.b2b.dataclass


data class ProductSearchResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val about: String,
        val brand_id: Int,
        val cart_qty_limit: String,
        val category_id: Int,
        val created_at: Any?,
        val deleted_at: Any?,
        val description_ar: String,
        val description_en: String,
        val direct_price: String,
        val id: Int,
        val image: String,
        val discount: String?,
        val mrp: String,
        val productName_ar: String,
        val productName_en: String,
        val product_id: String,
        val qty: String,
        val qtysold: Int,
        val `return`: String,
        val selling_price: String,
        val status: String,
        val subcategory_id: Int,
        val updated_at: Any?,
        var wishListStatus: Int
    )
}