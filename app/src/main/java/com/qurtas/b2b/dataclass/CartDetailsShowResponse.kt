package com.qurtas.b2b.dataclass

import com.google.gson.annotations.SerializedName
import com.qurtas.b2b.dataclass.CartDetailsShowResponse.Data.Product


data class CartDetailsShowResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Total_Amount: Int,
        val default_address: DefaultAddress,
        @SerializedName("product")
        val products: List<Product>,
        val shipping_Charge: Int,
        val similar_products: List<SimilarProduct>,
        val tax: Int,
        val total_discount: Int,
        val total_mrp: Int
    ) {
        data class DefaultAddress(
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
            val user_id: Int
        )

        data class Product(
            val carter_qty: Int,
            val created_at: String,
            val id: Int,
            val orderType: String,
            val product_details: ProductDetails,
            val product_id: Int,
            val qty: Int,
            val status: String,
            val updated_at: String,
            val user_id: String
        ) {
            data class ProductDetails(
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
                val product_feature: List<ProductFeature>,
                val product_id: String,
                val qty: String,
                val `return`: String,
                val selling_price: String,
                val status: String,
                val subcategory_id: Int,
                val updated_at: String
            ) {
                data class ProductFeature(
                    val created_at: String,
                    val id: Int,
                    val name_ar: String,
                    val name_en: String,
                    val product_id: Int,
                    val status: String,
                    val type_ar: String,
                    val type_en: String,
                    val updated_at: String
                )
            }
        }

        data class SimilarProduct(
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
            val qtysold: Int,
            val `return`: String,
            val selling_price: String,
            val status: String,
            val subcategory_id: Int,
            val updated_at: String,
            var wishListStatus: Int
        )
    }
}