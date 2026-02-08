package com.socialseller.newclothcrew.model.searchproduct

data class SearchProductResponse(
    val data: List<SearchProduct>,
    val meta: Meta
)

data class SearchProduct(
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
    val rating: Double?,
    val shipping_area: String?,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: Int?,
    val CategoryId: Int,
    val SubCategoryId: Int?,
    val ThumbnailId: Int,
    val variants: List<Variant>,
    val category: Category,
    val thumbnail: Thumbnail,
    val tags: List<String>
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
    val armpit: Int,
    val biceps: Int,
    val chest: Int,
    val waist: Int,
    val hips: Int,
    val security_price: Int,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Thumbnail,
)

data class Category(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int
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

data class Meta(
    val pagination: Pagination
)

data class Pagination(
    val page: Int,
    val pageSize: Int,
    val pageCount: Int,
    val total: Int
)

