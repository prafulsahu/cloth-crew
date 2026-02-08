package com.socialseller.newclothcrew.model.rented

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RentNowModel(
    val imageUrl :String?,
    val productName : String?,
    val productId:Int?,
    val variantId:Int?,
    val quantity:Int?,
    val price:String?,
    val variant : String?,
    val selectedSize :String?,
    val securityPrice :Int?,
    val startDate:String?,
    val endDate:String ?,
    val numberOfDays : Int?
):Parcelable
