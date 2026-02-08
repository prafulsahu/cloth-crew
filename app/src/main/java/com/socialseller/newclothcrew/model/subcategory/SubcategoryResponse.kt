package com.socialseller.newclothcrew.model.subcategory

data class SubcategoryResponse(
    val data : Subcategory
)

data class Subcategory(
    val id:Int,
    val name :String?,
    val hexCode:String?,
    val sub_categories:String?,
    val thumbnail:Thumbnail,
    val subCategories: List<Subcategories>
)
data class Thumbnail(
    val id: Int,
    val url:String?,
)
data class Subcategories(
    val id: Int,
    val name: String?,
    val thumbnail: Thumbnail
)
