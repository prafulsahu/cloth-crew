package com.socialseller.newclothcrew.model.address

data class AddressDataResponse(
    val message: String,
    val data: AddressData
)

data class AddressData(
    val id: Int,
    val houseNumber: String,
    val addressLine1: String,
    val pincode: String,
    val city: String,
    val state: String,
    val country: String,
    val addressLine2: String?,
    val area: String?,
    val StoreUserId: Int?,
    val updatedAt: String,
    val createdAt: String
)
