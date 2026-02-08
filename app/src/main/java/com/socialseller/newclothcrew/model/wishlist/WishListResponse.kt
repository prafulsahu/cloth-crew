package com.socialseller.newclothcrew.model.wishlist

data class WishListResponse(
    val message: String,
    val wishlistItems: List<WishlistItem>
)

data class WishlistItem(
    val id: String,
    val userId: String,
    val productId: String,
    val createdAt: String,
    val updatedAt: String,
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
    val booking_price: String?,
    val shipping_value_type: String,
    val yt_video_link: String?,
    val rating: Int,
    val shipping_area: String,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: Int?,
    val CategoryId: Int,
    val SubCategoryId: Int?,
    val ThumbnailId: Int,
    val thumbnail: Thumbnail,
    val variants: List<Variant>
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
    val armpit: Int,
    val biceps: Int,
    val chest: Int,
    val waist: Int,
    val hips: Int,
    val security_price: Int,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int,
    val SecondaryAttributeId: Int,
    val ThumbnailId: Int
)
data class WishlistRemoveRequest(
    val productId:Int
)

