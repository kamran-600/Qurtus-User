package com.qurtas.b2b.dataclass

data class GetAllAddressResponse(
    val `data`: List<Data>,
    val message: String,
    val status: String
) {
    data class Data(
        val address: String,
        val city: String,
        val created_at: String,
        val default_address: String,
        val email: String,
        val id: Int,
        val let: String,
        val locality_town: String,
        val long: String,
        val name: String,
        val pincode: String,
        val regionId: String,
        val save_as_address: String,
        val state: String,
        val status: String,
        val updated_at: String,
        val user_id: Int,
    )
}