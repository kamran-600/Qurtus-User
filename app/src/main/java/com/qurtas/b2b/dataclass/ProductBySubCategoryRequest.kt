package com.qurtas.b2b.dataclass

data class ProductBySubCategoryRequest(
    val brand_id: List<String>,
    val category_id: Int,
    val max_price: Double?,
    val min_price: Double?,
    val sort_by: String,
    val subcategory_id: String,
    val search: String,
    val discount: String?,
    val see_more_button: String,

    )

data class SortingListModelRequest(val name: String)

