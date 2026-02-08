package com.socialseller.newclothcrew.model.product

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class ProductResponse(
    val message: String,
    val products: List<Product>,
    val store: Store
)
// All data classes related to the product response here so that keep it easy to find -> :):)

data class Store(
    val id: String,
    val name: String
)

@Parcelize
data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val cod_enabled: Boolean,
    val is_active: Boolean,
    val product_return: Boolean,
    val return_days: Int,
    val shipping_value: String,
    val enquiry_enabled: Boolean,
    val show_price: Boolean,
    val shipping_value_type: String,
    val yt_video_link: String?,
    val rating: Int,
    val createdAt: String,
    val updatedAt: String,
    val CategoryId: Int,
    val ThumbnailId: Int,
    val variants: List<Variant>,
    val gallery: List<Gallery>,
    val category: Category,
    val product_metrics: ProductMetrics,
    val thumbnail: Thumbnail
): Parcelable

@Parcelize
data class Gallery(
    val Product_gallery: ProductGallery,
    val id: Int,
    val name: String,
    val updatedAt: String,
    val url: String,
): Parcelable

@Parcelize
data class ProductGallery(
    val MediaId: Int,
    val ProductId: Int,
    val createdAt: String,
    val updatedAt: String
): Parcelable
@Parcelize
data class Thumbnail(
    val createdAt: String,
    val id: Int,
    val name: String,
    val updatedAt: String,
    val url: String,
): Parcelable
@Parcelize
data class ProductMetrics(
    val ProductId: Int,
    val createdAt: String,
    val id: Int,
    val ordered_count: Int,
    val return_count: Int,
    val revenue_generated: Int,
    val shares_count: Int,
    val updatedAt: String,
    val view_count: Int
): Parcelable
@Parcelize
data class Category(
    val ThumbnailId: Int,
    val createdAt: String,
    val id: Int,
    val name: String,
    val updatedAt: String
): Parcelable
@Parcelize
data class Variant(
    val ProductId: Int,
    val createdAt: String,
    val id: Int,
    val is_active: Boolean,
    val name: String,
    val price: String?,
    val quantity: Int,
    val strike_price: String?,
    val thumbnail: String?,
    val updatedAt: String
): Parcelable