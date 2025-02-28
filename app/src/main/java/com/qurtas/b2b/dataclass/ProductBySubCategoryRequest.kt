package com.qurtas.b2b.dataclass

data class ProductBySubCategoryRequest(
    val brand_id: List<String>,
    val category_id: String,
    val max_price: Int,
    val min_price: Int,
    val sort_by: String,
    val subcategory_id: String,
    val search: String,

    )
data class SortingListModelRequest(val name:String)

