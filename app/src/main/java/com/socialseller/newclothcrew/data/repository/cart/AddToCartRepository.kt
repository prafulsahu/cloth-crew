package com.socialseller.newclothcrew.data.repository.cart

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.cart.AddToCartRequest
import com.socialseller.newclothcrew.model.cart.AddToCartResponse
import com.socialseller.newclothcrew.model.cart.CartRemoveResponse
import com.socialseller.newclothcrew.model.cart.EmptyCartResponse
import com.socialseller.newclothcrew.model.cart.MyCartResponse
import com.socialseller.newclothcrew.model.variantdetails.VariantDetailResponse
import javax.inject.Inject

class AddToCartRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun addToCart(addToCartRequest: AddToCartRequest): Result<AddToCartResponse> {

        return try {
            val response = apiService.addToCart(addToCartRequest)
            Log.d("AddToCartRepository", "addToCart: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))

            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("AddToCartRepository", "addToCart: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getVariant(variantId: Int): Result<VariantDetailResponse>{
        return try {
            val response = apiService.getVariant(variantId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))

            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyCart(): Result<MyCartResponse> {
        return try {
            val response = apiService.getMyCart()
            Log.d("Total items", "getMyCart: $response")
            Log.d("Total items", "getMyCart: ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("Total items", "getMyCart: ${e.message}")
            Result.failure(e)

        }
    }

    suspend fun emptyCart(): Result<EmptyCartResponse> {
        return try {
            val response = apiService.emptyCart()
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(variantId : Int): Result<CartRemoveResponse> {
        return try {
            val response = apiService.removeFromCart(variantId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
}