package com.socialseller.newclothcrew.data.repository.collectionproduct

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.CollectionProductResponse
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.ProductData
import com.socialseller.newclothcrew.model.login.SendOtpRequest
import com.socialseller.newclothcrew.model.login.SendOtpResponse
import com.socialseller.newclothcrew.pagingsource.allproduct.CollectionProductPagingSource
import javax.inject.Inject

class CollectionProductRepository @Inject constructor(
    private val apiService: ApiService
){

    fun getCollectionProductsPager(collectionId: Int): Pager<Int, ProductData> {
        return Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = { CollectionProductPagingSource(apiService, collectionId) }
        )
    }

    suspend fun getFirstCollectionProducts(collectionId: Int): Result<CollectionProductResponse> {
        return try {
            val response = apiService.getFirstCollectionProducts(
                collectionId = collectionId,
                page = 1,
                pageSize = 10)
//            prefs.savePhone(phone)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}