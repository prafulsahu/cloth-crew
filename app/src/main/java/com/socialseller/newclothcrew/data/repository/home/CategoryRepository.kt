package com.socialseller.newclothcrew.data.repository.home

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.home.category.CategoryResponse
import javax.inject.Inject

class CategoryRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun getCategories(): Result<CategoryResponse> {
        return try {
            val response = api.getCategories()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}