package com.socialseller.newclothcrew.model.orderconfirmation

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class OrderPlacedResponse(
    val data: OrderDataWrapper
): Parcelable
@Parcelize
data class OrderDataWrapper(
    val id: String,
    val order_id: Int,
    val orderData: OrderData
): Parcelable
@Parcelize
data class OrderData(
    val variants_details: List<VariantDetail>,
    val variantsPrice: Map<String, Int>,
    val totalAmount: Int,
    val razorpayOrder: RazorpayOrder,
    val PG_used: String,
    val StoreUserId: Int,
    val order_id: Int
): Parcelable
@Parcelize
data class VariantDetail(
    val id: Int,
    val name: String,
    val price: Int,
    val premium_price: Int?,
    val strike_price: String,
    val booking_price: String?,
    val quantity: Int,
    val is_active: Boolean,
    val armpit: Int,
    val biceps: Int,
    val chest: Int,
    val waist: Int,
    val hips: Int,
    val security_price: Int?,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val product: Product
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
    val booking_price: Int?,
    val shipping_value_type: String,
    val yt_video_link: String,
    val rating: Int,
    val shipping_area: String,
    val createdAt: String,
    val updatedAt: String,
    val CollectionStaticId: Int?,
    val CategoryId: Int,
    val SubCategoryId: Int?,
    val ThumbnailId: Int
): Parcelable
@Parcelize
data class RazorpayOrder(
    val id: String
): Parcelable

