package com.qurtas.b2b.dataclass

data class CancelOrReturnOrderReasonListResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val created_at: String?,
        val ename_ar: String,
        val id: Int,
        val name_en: String,
        val status: String,
        val type: String,
        val updated_at: String?
    )
}

