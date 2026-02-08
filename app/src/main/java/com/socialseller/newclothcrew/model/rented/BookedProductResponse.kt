package com.socialseller.newclothcrew.model.rented

data class BookedProductResponse(
    val success: Boolean,
    val bookings: List<Booking>
)

data class Booking(
    val id: Int,
    val userId: Int,
    val productId: Int,
    val variantId: Int,
    val selectedSize: String,
    val bookingDate: String,
    val bookingTime: String,
    val expireDate: String,
    val bookingCancellation: Boolean,
    val productQuantity: Int,
    val currentQuantity: Int,
    val amountPerDay: Int,
    val totalAmount: Int,
    val addressId: Int,
    val storeId: Int?,
    val bookingCancellationDateTime: String?,
    val numberOfDays: Int,
    val paymentMethod: String,
    val paymentStatus: String,
    val status: String,
    val deliveryType: String,
    val razorpayOrderId: String?,
    val razorpayPaymentId: String?,
    val razorpaySignature: String?,
    val createdAt: String,
    val updatedAt: String,
    val store_user: StoreUser?,
    val product: Product?,
    val variant: Variant?
)

data class StoreUser(
    val name: String,
    val email: String
)

data class Product(
    val name: String,
    val ThumbnailId: Int,
    val thumbnail: Thumbnail?
)

data class Thumbnail(
    val id: Int,
    val url: String
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String,
    val booking_price: String,
    val quantity: Int,
    val is_active: Boolean,
    val armpit: String?,
    val biceps: String?,
    val chest: String?,
    val waist: String?,
    val hips: String?,
    val security_price: Int,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int,
    val SecondaryAttributeId: Int,
    val ThumbnailId: Int,
    val primary_attribute: AttributeDetail?,
    val secondary_attribute: SecondaryAttribute?,
    val thumbnail : Thumbnail?
)

data class AttributeDetail(
    val id: Int,
    val value: String,
    val hex_code: String?,
    val createdAt: String,
    val updatedAt: String,
    val AttributeId: Int,
    val attribute: Attribute?
)

data class SecondaryAttribute(
    val id: Int,
    val value: List<String>,
    val hex_code: String?,
    val createdAt: String,
    val updatedAt: String,
    val AttributeId: Int,
    val attribute: Attribute?
)

data class Attribute(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String
)

