package com.socialseller.newclothcrew.model.myorder

data class MyOrderResponse(
    val data: List<OrderItem>,
    val meta: Meta
)

data class OrderItem(
    val id: Int,
    val quantity: Int,
    val price: Int,
    val selling_price: Int?,
    val status: String,
    val is_cod_paid: Boolean?,
    val note: String?,
    val selectedSize: String?,
    val createdAt: String,
    val updatedAt: String,
    val VariantId: Int,
    val OrderId: Int,
    val ShipRocketOrderItemId: Int?,
    val CustomCourierId: Int?,
    val order: Order,
    val variant: Variant
)

data class Order(
    val id: Int,
    val slug: String,
    val payment_order_id: String?,
    val payment_id: String?,
    val payment_signature: String?,
    val price: Int?,
    val payment_mode: String,
    val is_paid: Boolean,
    val consumer_name: String,
    val consumer_email: String,
    val consumer_phone: String,
    val is_reseller_order: Boolean,
    val buyer: String?,
    val createdAt: String,
    val updatedAt: String,
    val AddressId: Int?,
    val UserId: Int,
    val ResellerId: Int
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String,
    val user_strike_price: String,
    val margin_price: String?,
    val quantity: Int,
    val is_active: Boolean,
    val reselling_price: String,
    val total_quantity: Int?,
    val add_quantity: Int?,
    val reseller_purchase_price: String?,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val ProductId: Int,
    val PrimaryAttributeId: Int,
    val SecondaryAttributeId: Int,
    val ThumbnailId: Int,
    val product: Product
)

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val is_active: Boolean,
    val cod_enabled: Boolean,
    val product_return: Boolean,
    val return_days: Int,
    val shipping_value: String,
    val enquiry_enabled: Boolean,
    val show_price: Boolean,
    val shipping_value_type: String,
    val yt_video_link: String,
    val rating: Double,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val CollectionStaticId: Int?,
    val CategoryId: Int,
    val SubCategoryId: Int,
    val ThumbnailId: Int,
    val thumbnail: Thumbnail,
    val gallery: List<Gallery>
)

data class Thumbnail(
    val url: String
)

data class Gallery(
    val url: String,
    val Product_gallery: ProductGallery
)

data class ProductGallery(
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val MediaId: Int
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

