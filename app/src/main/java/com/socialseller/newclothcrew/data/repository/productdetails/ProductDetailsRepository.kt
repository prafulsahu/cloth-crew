package com.socialseller.newclothcrew.data.repository.productdetails

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.productdetails.ProductDetailsResponse
import javax.inject.Inject

class ProductDetailsRepository @Inject constructor(
    private val apiService: ApiService
) {


    suspend fun getProductDetails(productId: Int): Result<ProductDetailsResponse> {
        return try {
            val response = apiService.getProductDetails(productId)
            Log.d("ProductDetailsRepository", "getProductDetails: $response")
            Log.d("ProductDetailsRepository", "getProductDetails: ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("ProductDetailsRepository", "getProductDetails: ${e.message}")
            Result.failure(e)
        }
    }
}