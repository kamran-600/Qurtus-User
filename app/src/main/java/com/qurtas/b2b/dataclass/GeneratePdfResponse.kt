package com.qurtas.b2b.dataclass

import com.google.gson.annotations.SerializedName


data class GeneratePdfResponse(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val Path: String
    )
}