package com.socialseller.newclothcrew.model.payondelivery

data class PayOnDeliveryResponse(
    val is_active: Boolean,
    val id: Int,
    val name: String,
    val validity: Int,
    val price: String,
    val description: String,
    val updatedAt: String,
    val createdAt: String
)

