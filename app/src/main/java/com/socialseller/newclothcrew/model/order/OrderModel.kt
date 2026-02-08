package com.socialseller.newclothcrew.model.order

data class OrderModel(
    val orderNo: String,
    val title: String,
    val size: String,
    val security: String = "",
    val date: String,
    val returnDate: String,
    val price: String,
    val imageResId: Int
)
