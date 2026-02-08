package com.socialseller.newclothcrew.model.collection

data class FirstCollectionProduct(
    val productId :Int,
    val variantId :Int?=null,
    val title :String?,
    val imageUrl :String?,
    val price : Int,
    val mrp :Int
)
