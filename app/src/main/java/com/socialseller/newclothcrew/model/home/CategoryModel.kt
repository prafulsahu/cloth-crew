package com.socialseller.newclothcrew.model.home

import androidx.annotation.DrawableRes
import com.socialseller.newclothcrew.model.home.category.Thumbnail

data class CategoryModel(
    val id : Int,
    val name: String,
//    val imageUrl: String   //when we have image in url
    val thumbnail: String?,
    val products: String?,
    val ThumbnailId : String?,
    val ProductId : String?
)
