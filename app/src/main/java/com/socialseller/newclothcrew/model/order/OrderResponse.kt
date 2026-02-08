package com.socialseller.newclothcrew.model.order

data class OrderResponse(
    val data: List<OrderData>,
    val meta: Meta
)

data class OrderData(
    val id: Int,
    val quantity: Int,
    val price: Int,
    val OrderId:Int,
    val selectedSize:String?,
    val status: String?,
    val createdAt: String,
    val variant: Variant
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String?,
    val security_price: Int?,
    val thumbnail: Thumbnail?,
    val product: Product
)

data class Thumbnail(
    val url: String?
)

data class Product(
    val id: Int,
    val name: String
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

