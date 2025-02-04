package com.qurtas.b2b.dataclass

data class CategoryResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String,
        val id: Int,
        val image: String,
        val name_ar: String,
        val name_en: String,
        val status: String,
        val updated_at: String
    )
}