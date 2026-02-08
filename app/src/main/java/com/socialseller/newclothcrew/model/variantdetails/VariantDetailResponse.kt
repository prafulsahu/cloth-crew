package com.socialseller.newclothcrew.model.variantdetails

data class VariantDetailResponse(
    val id: Int,
    val name: String,
    val price: String?,
    val premium_price: String?,
    val strike_price: String?,
    val booking_price: String?,
    val quantity: Int,
    val security_price: Int,
    val ProductId: Int,
    val thumbnail: Thumbnail?,
    val product: Product?,
    val primary_attribute: PrimaryAttribute?,
    val secondary_attribute: SecondaryAttribute?
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: String?,
    val height: String?,
    val size: String?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
)

data class Product(
    val id: Int,
    val name: String,
    val brand_name: String,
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
    val yt_video_link: String,
    val rating: Int,
    val shipping_area: String,
    val cashback_percentage_free_user: Int,
    val cashback_percentage_Premium_user: Int,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: String?,
    val CategoryId: Int,
    val SubCategoryId: String?,
    val ThumbnailId: Int
)


data class PrimaryAttribute(
    val id: Int,
    val value: String,
    val hex_code: String,
    val createdAt: String,
    val updatedAt: String,
    val AttributeId: Int,
    val attribute: Attribute
)

data class SecondaryAttribute(
    val id: Int,
    val value: List<String>,
    val hex_code: String?,
    val createdAt: String,
    val updatedAt: String,
    val AttributeId: Int,
    val attribute: Attribute
)

data class Attribute(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String
)

