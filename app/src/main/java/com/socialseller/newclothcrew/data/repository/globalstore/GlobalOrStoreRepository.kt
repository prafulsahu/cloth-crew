package com.socialseller.newclothcrew.data.repository.globalstore

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.data.viewmodel.globalstore.BankDetailsResponse
import com.socialseller.newclothcrew.model.addmoney.AddMoneyRequest
import com.socialseller.newclothcrew.model.addmoney.AddMoneyResponse
import com.socialseller.newclothcrew.model.globaldata.GlobalResponseData
import com.socialseller.newclothcrew.model.plan.PlanResponse
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlobalOrStoreRepository @Inject constructor(
    private val apiService: ApiService
) {
    /** 🔹 Generic safe API wrapper */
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

    suspend fun globalData(): Result<GlobalResponseData> {
        return safeApiCall {
            val response = apiService.storeGlobals()
            response
        }
    }

    suspend fun getBankDetails(): Result<BankDetailsResponse> {
        return safeApiCall { apiService.getBankDetails() }
    }

    suspend fun addMoney(request: AddMoneyRequest): Result<AddMoneyResponse> {
        return safeApiCall { apiService.addMoney(request) }
    }

}