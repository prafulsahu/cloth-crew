package com.socialseller.newclothcrew.data.repository.wishlist

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.wishlist.addtowishlist.AddToWishListResponse
import com.socialseller.newclothcrew.model.wishlist.WishListRequest
import com.socialseller.newclothcrew.model.wishlist.WishListResponse
import org.json.JSONObject
import javax.inject.Inject

class WishListRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun addTOWishList(addWishListRequest: WishListRequest): Result<AddToWishListResponse> {
        return try {
            val response = apiService.addToWishList(addWishListRequest)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "{}").optString("message", "Error: ${response.code()}")
                } catch (e: Exception) {
                    "Error: ${response.code()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteWishList(addWishListRequest: WishListRequest): Result<WishListResponse> {
        return try {
            val response = apiService.deleteWishList(addWishListRequest)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Log.d("Saved fragment", "deleteWishList catch: ${response}")
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("Saved fragment", "deleteWishList catch: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getWishList(): Result<WishListResponse> {
        return try {
            val response = apiService.getWishList()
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
}