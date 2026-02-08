package com.socialseller.newclothcrew.model.storehome

data class StoreCollectionResponse(
    val message: String,
    val store: Stores,
    val collections: List<Collection>
)

data class Stores(
    val id: String,
    val name: String,
    val thumbnail: Thumbnails
)

data class Thumbnails(
    val url: String
)

data class Collection(
    val id: Int,
    val name: String,
    val thumbnail: String
)
