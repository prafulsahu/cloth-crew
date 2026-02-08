package com.socialseller.newclothcrew.model.storehome

data class StoreCategoryResponse(
    val message: String,
    val store: Store,
    val categories: List<Category>
)

data class Store(
    val id: String,
    val name: String,
    val thumbnail: Thumbnail
)

data class Thumbnail(
    val url: String
)

data class Category(
    val id: Int,
    val name: String,
    val url: String
)
