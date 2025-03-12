package com.qurtas.b2b.dataclass

data class AddNewAddressRequest(
    val address: String,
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