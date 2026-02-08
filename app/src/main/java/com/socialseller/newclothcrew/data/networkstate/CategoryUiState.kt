package com.socialseller.newclothcrew.data.networkstate

import com.socialseller.newclothcrew.model.home.category.Banner
import com.socialseller.newclothcrew.model.home.category.Category

sealed class CategoryUiState {


    data class Success(val categories: List<Category>, val banner: List<Banner>? = null) : CategoryUiState()
    data class Error(val message: String) : CategoryUiState()
    object Loading : CategoryUiState()
}