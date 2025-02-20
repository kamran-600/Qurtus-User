package com.qurtas.b2b.dataclass

data class ProductHistoryDisplayResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String,
        val id: Int,
        val name: String,
        val status: String,
        val updated_at: String,
        val user_id: Int
    )
}