package com.socialseller.newclothcrew.data.repository

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.product.ProductResponse
import com.socialseller.newclothcrew.utility.PreferenceManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GridProductRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: PreferenceManager
){

    suspend fun fetchStoreProduct(storeID: Int) : Result<ProductResponse>{
        return try {
            val response = api.getProductFromStore(storeID)
            Result.success(response)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
}