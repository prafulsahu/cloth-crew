package com.socialseller.newclothcrew.model.rented

data class ProductRentRequest(
    val userId: Int,
    val productId: Int,
    val variantId: Int,
    val productQuantity: Int,
    val booking_price: String,
    val bookingDate: String,
    val numberOfDays: Int,
    val paymentMethod: String,
    val deliveryType: String,
    val addressId: Int,
    val storeId: Int?,          // Nullable because it can be null in JSON
    val selectedSize: String
)

