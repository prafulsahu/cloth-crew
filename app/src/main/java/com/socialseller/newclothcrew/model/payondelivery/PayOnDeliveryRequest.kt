package com.socialseller.newclothcrew.model.payondelivery

data class PayOnDeliveryRequest(
    val payment_mode: String,
    val variants: List<VariantRequest>,
    val consumer: ConsumerRequest,
    val AddressId: Int,
    val coupon_code: String? = null, // optional
    val order_name :String? = null,
    val order_email :String? = null,
    val order_phone :String? = null,
    val order_alternate_phone :String? = null,
    val order_address :String? = null,
)

data class VariantRequest(
    val VariantId: Int,
    val quantity: Int,
    val sellingPrice: Int,
    val security_price : Int? = null,
    val selectedSize: String? = null,
)

data class ConsumerRequest(
    val name: String?,
    val email: String?,
    val phone: String?
)

