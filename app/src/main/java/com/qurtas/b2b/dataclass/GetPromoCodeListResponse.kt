package com.qurtas.b2b.dataclass

data class GetPromoCodeListResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val apply_coupon_min_discount_amount: String,
        val coupon_code: String,
        val created_at: String,
        val discount_type: String,
        val discount_value: String,
        val end_date: String,
        val id: Int,
        val level_id: List<String>,
        val max_discount_upto: String,
        val plan_status: Int,
        val region_id: List<String>,
        val start_date: String,
        val status: String,
        val terms_conditions_ar: String,
        val terms_conditions_en: String,
        val title_ar: String,
        val title_en: String,
        val updated_at: String,
        val usage_limit_user: Int
    )
}