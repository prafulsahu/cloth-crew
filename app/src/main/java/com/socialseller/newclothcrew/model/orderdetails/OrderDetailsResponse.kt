package com.socialseller.newclothcrew.model.orderdetails

import com.socialseller.newclothcrew.model.orderdetails.ordervariant.Thumbnail

data class OrderDetailsResponse(
    val data: OrderDetailsData
)

data class OrderDetailsData(
    val id: Int,
    val slug: String,
    val payment_order_id: String,
    val payment_id: String?,
    val payment_signature: String?,
    val price: String,
    val payment_mode: String,
    val is_paid: Boolean,
    val consumer_name: String,
    val consumer_email: String?,
    val consumer_phone: String,
    val is_reseller_order: Boolean?,
    val gstPercentage: String,
    val gstPrice: String?,
    val is_self_pickup: Boolean,
    val self_pickup_address: String?,
    val createdAt: String,
    val updatedAt: String,
    val AddressId: Int,
    val StoreUserId: Int,
    val orderVariants: List<OrderVariant>,
    val address: OrderAddress
)

data class OrderVariant(
    val id: Int,
    val quantity: Int,
    val price: Int,
    val selling_price: String?,
    val status: String,
    val is_cod_paid: Boolean?,
    val note: String?,
    val selectedSize: String?,
    val security_price: Int,
    val createdAt: String,
    val updatedAt: String,
    val VariantId: Int,
    val OrderId: Int,
    val ShipRocketOrderItemId: String?,
    val CustomCourierId: String?,
    val variant: VariantDetails
)

data class VariantDetails(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String,
    val booking_price: String?,
    val quantity: Int,
    val is_active: Boolean,
    val armpit: Int,
    val biceps: Int,
    val chest: Int,
    val waist: Int,
    val hips: Int,
    val security_price: Int?,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Thumbnail?,
    val product: ProductDetails
)

data class ProductDetails(
    val id: Int,
    val name: String,
    val description: String,
    val return_days: Int,
    val thumbnail: Thumbnail
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
)

data class OrderAddress(
    val id: Int,
    val name: String,
    val houseNumber: String,
    val addressLine1: String,
    val countryCode: String,
    val phone: String,
    val pincode: String,
    val city: String,
    val state: String,
    val country: String,
    val addressLine2: String,
    val area: String,
    val createdAt: String,
    val updatedAt: String,
    val StoreUserId: Int
)
