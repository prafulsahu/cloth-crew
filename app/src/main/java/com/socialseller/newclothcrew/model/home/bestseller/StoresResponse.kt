package com.socialseller.newclothcrew.model.home.bestseller

data class StoresResponse(
    val message: String,
    val stores: List<Store>
)

data class Store(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val open_time: String,
    val close_time: String,
    val thumbnailId: Int,
    val city: String,
    val createdAt: String,
    val updatedAt: String,
    val longitude:String,
    val latitude:String,
    val thumbnail : Thumbnail
)

data class Thumbnail(
    val url: String,
)

