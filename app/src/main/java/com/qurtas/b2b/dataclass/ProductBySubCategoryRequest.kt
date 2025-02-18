package com.qurtas.b2b.dataclass

data class ProductBySubCategoryRequest(
    val category_id: String,
    val search: String,
    val subcategory_id: String
)