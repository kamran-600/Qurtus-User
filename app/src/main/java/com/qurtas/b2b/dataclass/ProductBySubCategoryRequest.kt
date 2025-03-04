package com.qurtas.b2b.dataclass

data class ProductBySubCategoryRequest(
    val brand_id: List<String>,
    val category_id: String,
    val max_price: Double?,
    val min_price: Double?,
    val sort_by: String,
    val subcategory_id: String,
    val search: String,
    val discount: String?,

    )

data class SortingListModelRequest(val name: String)

