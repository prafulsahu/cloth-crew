package com.socialseller.newclothcrew.model.allproduct.collectionproduct

data class CollectionProductResponse(
    val data: CollectionDataWrapper,
    val meta: Meta
)

data class CollectionDataWrapper(
    val collection: CollectionData,
    val products: List<ProductData>
)

data class CollectionData(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int,
    val ProductId: Int?,
    val thumbnail: Thumbnail
)

data class ProductData(
    val id: Int,
    val name: String,
    val description: String?,
    val is_active: Boolean,
    val cod_enabled: Boolean,
    val product_return: Boolean,
    val return_days: Int?,
    val shipping_value: String?,
    val enquiry_enabled: Boolean,
    val show_price: Boolean,
    val booking_price: String?,
    val shipping_value_type: String?,
    val yt_video_link: String?,
    val rating: String?,
    val shipping_area: String?,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: Int?,
    val CategoryId: Int?,
    val SubCategoryId: Int?,
    val ThumbnailId: Int?,
    val variants: List<VariantData>,
    val tags: List<Any>,
    val gallery: List<GalleryData>,
    val thumbnail: Thumbnail,
    val sub_category: Any?,
    val category: Category?
)

data class VariantData(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String?,
    val booking_price: String?,
    val quantity: Int,
    val is_active: Boolean,
    val armpit: Int?,
    val biceps: Int?,
    val chest: Int?,
    val waist: Int?,
    val hips: Int?,
    val security_price: Int?,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int?,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val gallery: List<Any>,
    val thumbnail: Thumbnail,
    val bulk_pricings: List<Any>
)

data class GalleryData(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: Any?,
    val createdAt: String,
    val updatedAt: String,
    val Product_gallery: ProductGallery?
)

data class ProductGallery(
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val MediaId: Int
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: Any?,
    val createdAt: String,
    val updatedAt: String
)

data class Category(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int?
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

