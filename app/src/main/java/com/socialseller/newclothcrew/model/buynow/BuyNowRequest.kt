package com.socialseller.newclothcrew.model.buynow

data class BuyNowRequest(
    val variants: List<VariantItem>,
    val consumer: Consumer?,
    val StoreUserID: Int?,
    val AddressId: Int?,
    val payment_mode: String?,
    val selectedSize: String?
)

data class VariantItem(
    val VariantId: Int?,
    val quantity: Int?,
    val selectedSize: String? = null
)

data class Consumer(
    val name: String?,
    val phone: String?,
    val email: String?,
    val isResellerOrder: Boolean
)

