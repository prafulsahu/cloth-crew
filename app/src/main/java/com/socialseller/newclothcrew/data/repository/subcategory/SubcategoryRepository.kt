package com.socialseller.newclothcrew.data.repository.subcategory

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.subcategory.SubcategoryResponse
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject

class SubcategoryRepository @Inject constructor(
    private val api: ApiService
){

    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            Log.d("PlansRepository", "sendOtp: $response")
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Something went wrong"
                val errorMessage = try {
                    // Parse the JSON error
                    val json = JSONObject(errorMsg)
                    if (json.has("error")) {
                        json.getJSONObject("error").optString("message", "Something went wrong")
                    } else {
                        json.optString("message", "Something went wrong")
                    }
                } catch (e: Exception) {
                    "Something went wrong"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.d("PlansRepository", "sendOtp catch: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getSubcategories(categoryId: Int): Result<SubcategoryResponse> {
        return safeApiCall {
            val response = api.getSubcategories(categoryId)
            response
        }
    }
}