package com.qurtas.b2b.dataclass

import java.io.Serializable
import android.os.Parcelable
import com.qurtas.b2b.dataclass.WishListDisplayResponse.Data.Product.WarehouseStockQuantity
import kotlinx.parcelize.Parcelize

data class ProductDetailsResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val similarproducts: List<Similarproduct>,
        val singleProductDetails: SingleProductDetails
    ) {
        @Parcelize
        data class Similarproduct(
            val about: String?,
            val brand_id: Int,
            val cart_qty_limit: String,
            val cartonmrp: String?,
            val cartonsellingprice: String?,
            val category_id: Int,
            val created_at: String,
            val days: String,
            val deleted_at: String?,
//            val description_en: String?,
            val description_ar: String,
            val description_en: String?,
            val direct_price: String,
            val discount: String,
            val id: Int,
            val image: String,
            val mrp: String,
            val productName_ar: String,
            val productName_en: String,
            val product_id: String,
            val qty: String?,
            val qtysold: Int,
            val `return`: String,
            val selling_price: String,
            val status: String,
            val subcategory_id: Int,
            val updated_at: String,
            val warehouse_Stock_quantity: WarehouseStockQuantity?,
            var wishListStatus: Int
        ) : Parcelable {
            @Parcelize
            data class WarehouseStockQuantity(
                val created_at: String?,
                val id: Int?,
                val next_stock: String?,
                val product_id: Int?,
                val qty: Int?,
                val status: Int?,
                val threshold: Int?,
                val update_unit: String?,
                val updated_at: String?,
                val warehouse_id: Int?
            ) : Parcelable
        }

        data class SingleProductDetails(
            val about: String?,
            val aboutproducts: List<Aboutproduct>,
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
            val product_image: List<ProductImage>,
            val productdetails: List<Productdetail>,
            val qty: String?,
            val `return`: String,
            val selling_price: String,
            val status: String,
            val subcategory_id: Int,
            val updated_at: String,
            val warehouse_Stock_quantity: WarehouseStockQuantity
        ) {
            data class Aboutproduct(
                val about_ar: String,
                val about_en: String,
                val created_at: String,
                val id: Int,
                val product_id: String,
                val status: String,
                val updated_at: String
            )

            data class ProductImage(
                val created_at: String,
                val id: Int,
                val image: String,
                val product_id: Int,
                val status: String,
                val updated_at: String
            )

            data class Productdetail(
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