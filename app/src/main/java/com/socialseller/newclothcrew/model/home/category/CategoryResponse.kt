package com.socialseller.newclothcrew.model.home.category

data class CategoryResponse(
    val data: List<Category>,
    val meta: Meta,
    val banner: List<Banner>
)
data class Banner(
    val categorybanner: CategoryBanner
)
data class CategoryBanner(
    val id:Int,
    val url:String
)

data class Category(
    val id: Int,
    val name: String,
    val hexCode:String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int,
    val products: String,
    val sub_categories: String,
    val thumbnail: Thumbnail,
    val subCategories: List<Any>
)

data class Thumbnail(
    val id: Int,
    val url: String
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