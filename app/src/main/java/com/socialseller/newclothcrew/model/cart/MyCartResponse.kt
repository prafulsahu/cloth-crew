package com.socialseller.newclothcrew.model.cart

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class MyCartResponse(
    val success: Boolean,
    val message: String,
    val data: CartData?
)
data class EmptyCartResponse(
    val message : String
)

data class CartData(
    val id: Int,
    val totalPrice: Int,
    val createdAt: String,
    val updatedAt: String,
    val StoreUserId: Int,
    val VariantId: Int?,
    val totalSecurity: Int?,
    val Variants: List<Variant>
)

@Parcelize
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
    val CartVariant: CartVariant?,
    val Product: Product?
): Parcelable

@Parcelize
data class CartVariant(
    val quantity: Int,
    val selectedSize:String?
): Parcelable

@Parcelize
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
    val yt_video_link: String,
    val rating: Int,
    val shipping_area: String,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: Int?,
    val CategoryId: Int,
    val SubCategoryId: Int?,
    val ThumbnailId: Int,
    val thumbnail: Thumbnail?
): Parcelable

@Parcelize
data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val createdAt: String,
    val updatedAt: String
): Parcelable
