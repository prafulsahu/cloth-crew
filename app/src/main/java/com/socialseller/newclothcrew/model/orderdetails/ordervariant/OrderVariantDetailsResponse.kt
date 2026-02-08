package com.socialseller.newclothcrew.model.orderdetails.ordervariant

data class OrderVariantDetailsResponse(
    val data: OrderVariantData
)

data class OrderVariantData(
    val id: Int,
    val quantity: Int,
    val price: Double?,
    val selling_price: Double?,
    val status: String?,
    val is_cod_paid: Boolean?,
    val note: String?,
    val selectedSize: String?,
    val cashback_percentage_free_user: Int?,
    val cashback_percentage_Premium_user: Int?,
    val createdAt: String?,
    val updatedAt: String?,
    val VariantId: Int?,
    val OrderId: Int?,
    val ShipRocketOrderItemId: Int?,
    val CustomCourierId: Int?,
    val custom_couriers: Any?,
    val shipRocketOrderItem: Any?,
    val status_tracker: List<StatusTracker>?,
    val variant: Variant?,
    val order: Order?
)

data class StatusTracker(
    val id: Int,
    val status: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val OrderVariantId: Int?
)

data class Variant(
    val id: Int,
    val name: String?,
    val price: String?,
    val premium_price: String?,
    val strike_price: String?,
    val booking_price: String?,
    val quantity: Int?,
    val is_active: Boolean?,
    val armpit: String?,
    val biceps: String?,
    val chest: String?,
    val waist: String?,
    val hips: String?,
    val security_price: Double?,
    val createdAt: String?,
    val updatedAt: String?,
    val ProductId: Int?,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: com.socialseller.newclothcrew.model.orderdetails.Thumbnail?,
    val product: Product?
)

data class Thumbnail(
    val id: Int,
    val name: String?,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: Double?,
    val formats: String?,
    val createdAt: String?,
    val updatedAt: String?
)

data class Product(
    val id: Int,
    val name: String?
)

data class Order(
    val id: Int,
    val slug: String?,
    val payment_order_id: String?,
    val payment_id: String?,
    val payment_signature: String?,
    val price: String?,
    val payment_mode: String?,
    val is_paid: Boolean?,
    val consumer_name: String?,
    val consumer_email: String?,
    val consumer_phone: String?,
    val is_reseller_order: Boolean?,
    val gstPercentage: String?,
    val gstPrice: String?,
    val is_self_pickup: Boolean?,
    val self_pickup_address: String?,
    val storeId: Int?,
    val createdAt: String?,
    val updatedAt: String?,
    val AddressId: Int?,
    val StoreUserId: Int?,
    val address: Address?,
    val store_user: StoreUser?
)

data class Address(
    val id: Int,
    val name: String?,
    val houseNumber: String?,
    val addressLine1: String?,
    val countryCode: String?,
    val phone: String?,
    val pincode: String?,
    val city: String?,
    val state: String?,
    val country: String?,
    val addressLine2: String?,
    val area: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val StoreUserId: Int?
)

data class StoreUser(
    val id: Int,
    val name: String?,
    val email: String?,
    val password: String?,
    val confirmed: Boolean?,
    val phone: String?,
    val country_code: String?,
    val wallet_balance: Double?,
    val password_reset_token: String?,
    val FCM_app_token: String?,
    val FCM_web_token: String?,
    val isPremium: Boolean?,
    val otp: String?,
    val otp_expiration: String?,
    val sign_in_bonus: Boolean?,
    val storeRoleId: Int?,
    val storeId: Int?,
    val gst_Number: String?,
    val coins: Int?,
    val isStore: Boolean?,
    val createdAt: String?,
    val updatedAt: String?,
    val CartId: Int?,
    val RoleId: Int?,
    val AvatarId: Int?,
    val measurements: Measurements?
)

data class Measurements(
    val id: Int,
    val gender: String,
    val armpit: String,
    val chest: String,
    val sleeveLength: String,
    val hips: String,
    val thigh: String,
    val ankle: String,
    val shoulder: String,
    val biceps: String,
    val waist: String,
    val outsideLeg: String,
    val userId: Int,
    val createdAt: String,
    val updatedAt: String
)

