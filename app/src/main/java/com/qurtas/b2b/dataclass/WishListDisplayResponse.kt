package com.qurtas.b2b.dataclass

data class WishListDisplayResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String,
        val id: Int,
        val product: List<Product>,
        val product_id: Int,
        val status: String,
        val updated_at: String,
        val user_id: Int
    ) {
        data class Product(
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
            val id: Int,
            val image: String?,
            val mrp: String,
            val productName_ar: String,
            val productName_en: String,
            val product_id: String,
            val qty: String,
            val discount: String?,
            val qtysold: Int,
            val `return`: String,
            val selling_price: String,
            val status: String,
            val subcategory_id: Int,
            val updated_at: String,
            val wishListStatus: Int,
            val warehouse_Stock_quantity: WarehouseStockQuantity
        ) {
            data class WarehouseStockQuantity(
                val created_at: String,
                val id: Int,
                val next_stock: String,
                val product_id: Int,
                val qty: Int,
                val status: Int,
                val threshold: Int,
                val update_unit: String?,
                val updated_at: String,
                val warehouse_id: Int
            )
        }
    }
}