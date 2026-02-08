package com.socialseller.newclothcrew.model.address

data class AddressRequest(
    val addressLine1: String,
    val addressLine2: String,
    val area: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val houseNumber: String,
    val name: String,
    val phone: String,
    val pincode: String,
    val state: String
)