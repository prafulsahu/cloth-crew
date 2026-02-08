package com.socialseller.newclothcrew.model.productdetails.productvariants

import com.socialseller.newclothcrew.model.productdetails.PrimaryAttributeValue
import com.socialseller.newclothcrew.model.productdetails.SecondaryAttributeValue

data class Variants(
    val id: Int,
    val name : String?,
    val imageUrl: String?,
    val stock: Int,
    val price :String?,
    val bookingPrice :String?,
    val premiumPrice :String?,
    val cutPrice :String?,
    val securityPrice : Int?,
    val primaryAttribute: PrimaryAttributeValue?,
    val secondaryAttribute: SecondaryAttributeValue?
)

