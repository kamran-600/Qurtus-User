package com.qurtas.b2b.dataclass

data class BannerResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val banner: String,
        val category_id: Int,
        val created_at: String,
        val end_date: String,
        val id: Int,
        val name_ar: String,
        val name_en: String,
        val region_id: List<String>,
        val start_date: String,
        val status: String,
        val updated_at: String
    )
}