package com.qurtas.b2b.dataclass

data class UpdateAddressRequest(
    val address: String,
    val address_id: Int,
    val city: String,
    val default: Int,
    val email: String,
    val latitude: String,
    val locality_town: String,
    val longitude: String,
    val name: String,
    val pincode: String,
    val save_as_address: String,
    val state: String
)