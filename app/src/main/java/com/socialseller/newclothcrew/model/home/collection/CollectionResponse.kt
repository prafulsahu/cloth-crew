package com.socialseller.newclothcrew.model.home.collection

import com.socialseller.newclothcrew.model.home.CategoryModel
import com.socialseller.newclothcrew.model.home.category.Meta

data class CollectionResponse(
    val data: List<CategoryModel>,
    val meta: Meta
)
