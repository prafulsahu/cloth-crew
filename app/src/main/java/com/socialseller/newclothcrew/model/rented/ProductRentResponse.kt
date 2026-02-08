package com.socialseller.newclothcrew.model.rented

data class ProductRentResponse(
    val success: Boolean,
    val message: String,
    val orderId: String,
    val amount: Int,
    val currency: String,
    val bookingId: Int,
    val key: String
)
