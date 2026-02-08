package com.socialseller.newclothcrew.model.ordelist

data class OrderListResponse(
    val data: List<Order>,
    val meta: Meta
)

data class Order(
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
    val orderVariants: List<OrderVariant>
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
    val variant: Variant
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String,
    val booking_price: String?,
    val quantity: Int,
    val is_active: Boolean,
    val armpit: String,
    val biceps: String,
    val chest: String,
    val waist: String,
    val hips: String,
    val security_price: String,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Thumbnail,
    val product : Product
)

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val return_days: Int,
    val thumbnail: Thumbnail?
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Float?,
    val formats: Any?,
    val createdAt: String,
    val updatedAt: String
)

data class Meta(
    val pagination: Pagination
)

data class Pagination(
    val page: Int,
    val pageSize: Int,
    val pageCount: Int,
    val total: Int
)

