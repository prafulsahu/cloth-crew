package com.socialseller.newclothcrew.model.address

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class MyAddressResponse(
    val data: List<MyAddress>
)

data class MyAddressSingle(
    val data : MyAddress
)

@Parcelize
data class MyAddress(
    val id: Int,
    val name: String,
    val houseNumber: String,
    val addressLine1: String,
    val addressLine2: String,
    val area: String,
    val city: String,
    val state: String,
    val country: String,
    val pincode: String,
    val phone: String,
    val countryCode: String,
    val createdAt: String, // Use String or change to Date if using a date converter
    val updatedAt: String, // Same as above
    val storeUserId: Int
): Parcelable
