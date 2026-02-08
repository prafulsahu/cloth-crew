package com.socialseller.newclothcrew.model.allproduct


data class AllProductResponse(
    val data: ProductData,
    val meta: Meta
)

data class ProductData(
    val Product: List<Product>
)

data class Product(
    val id: Int,
    val name: String,
    val description: String?,
    val thumbnail: Thumbnail?,
    val variants: List<Variant>
)

data class Thumbnail(
    val id: Int,
    val url: String
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val strike_price: String?,
    val premium_price :String?,
    val premium_booking_price:String?,
    val quantity:Int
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

