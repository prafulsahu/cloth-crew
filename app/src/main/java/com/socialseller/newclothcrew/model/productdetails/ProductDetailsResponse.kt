package com.socialseller.newclothcrew.model.productdetails

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

data class ProductDetailsResponse(
    val data: ProductData
)

data class ProductData(
    val product: Product,
    val randomProducts: List<Product>
)

data class Product(
    val id: Int,
    val name: String,
    val brand_name:String?,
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
    val rating: Int?,
    val shipping_area: String?,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: Int?,
    val CategoryId: Int?,
    val SubCategoryId: Int?,
    val ThumbnailId: Int?,
    val ratings: String?,
    val variants: List<Variant>,
    val category: Category?,
    val thumbnail: Media?,
    val gallery: List<Media>
)

@Parcelize
data class Variant(
    val id: Int,
    val name: String?,
    val price: String?,          // 👈 string in API
    val premium_price: String?,
    val strike_price: String?,   // 👈 string in API
    val booking_price: String?,
    val premium_booking_price :String?,
    val quantity: Int?,
    val is_active: Boolean,
    val armpit: Double?,
    val biceps: Double?,
    val chest: Double?,
    val waist: Double?,
    val hips: Double?,
    val security_price: Int?,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Media?,
    val gallery: List<Media>,
    val bulk_pricings: List<String>, // empty array, safe as list of strings
    val primary_attribute: PrimaryAttributeValue?,
    val secondary_attribute: SecondaryAttributeValue?
): Parcelable

@Parcelize
data class PrimaryAttributeValue(
    val id: Int,
    val value: String?, // String or List<String>
    val hex_code: String?,
    val createdAt: String,
    val updatedAt: String,
    val AttributeId: Int?,
    val attribute: Attributes?
) : Parcelable

@Parcelize
data class SecondaryAttributeValue(
    val id: Int,
    val value: List<String>?, // String or List<String>
    val hex_code: String?,
    val createdAt: String,
    val updatedAt: String,
    val AttributeId: Int?,
    val attribute: Attributes?
) : Parcelable
@Parcelize
data class Attributes(
    val id : Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String
): Parcelable

@Parcelize
data class Category(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int?
): Parcelable

@Parcelize
data class Media(
    val id: Int,
    val name: String?,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: String?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
): Parcelable
