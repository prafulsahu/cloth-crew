package com.socialseller.newclothcrew.model.cancellationconfirm

data class CancellationItem(
    val productName: String,
    val price: String,
    val quantity: Int,
    val qrCode: String,
    val damageCharge: String,
    val securityDeposit: String,
    val imageResId: Int // You can also use String URL if images are from API
)
