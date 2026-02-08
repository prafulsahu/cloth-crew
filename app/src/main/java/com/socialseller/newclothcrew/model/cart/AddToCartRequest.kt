package com.socialseller.newclothcrew.model.cart

data class AddToCartRequest(
    val VariantId : Int,
    val quantity : Int= 1,
    val selectedSize : String,
)
