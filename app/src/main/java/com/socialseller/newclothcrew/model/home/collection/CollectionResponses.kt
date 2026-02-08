package com.socialseller.newclothcrew.model.home.collection

data class CollectionResponses(
    val data: List<CollectionData>,
    val meta: Meta
)

data class CollectionData(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int,
    val ProductId: Int?, // nullable
    val products: String,
    val thumbnail: Thumbnail
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: Any?, // can be changed if your API gives a specific object
    val createdAt: String,
    val updatedAt: String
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
