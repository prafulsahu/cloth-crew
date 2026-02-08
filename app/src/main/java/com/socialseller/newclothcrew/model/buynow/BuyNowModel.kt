package com.socialseller.newclothcrew.model.buynow

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BuyNowModel(
    val imageUrl :String?,
    val productName : String?,
    val productId:Int?,
    val variantId:Int?,
    val quantity:Int?,
    val price:Int?,
    val variant : String?,
    val selectedSize :String?
): Parcelable
