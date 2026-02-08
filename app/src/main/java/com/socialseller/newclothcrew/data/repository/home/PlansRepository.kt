package com.socialseller.newclothcrew.data.repository.home

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.plan.BuyPlanRequest
import com.socialseller.newclothcrew.model.plan.BuyPlanResponse
import com.socialseller.newclothcrew.model.plan.PlanPhotoResponse
import com.socialseller.newclothcrew.model.plan.PlanResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyResponse
import com.socialseller.newclothcrew.model.rented.ProductRentRequest
import com.socialseller.newclothcrew.model.rented.ProductRentResponse
import com.socialseller.newclothcrew.utility.PreferenceManager
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlansRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: PreferenceManager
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

    /** 🔹 Send OTP */
    suspend fun storesPlans(): Result<PlanResponse> {
        return safeApiCall {
            val response = api.storesPlans()
            response
        }
    }

    suspend fun buyPlans(buyPlanResponse: BuyPlanRequest): Result<BuyPlanResponse> {
        return safeApiCall {
            val response = api.buyPlans(buyPlanResponse)
            response
        }
    }

    suspend fun premiumPlanForm(premiumPlanFormRequest: PremiumPlanFormRequest): Result<PremiumPlanFormResponse> {
        return safeApiCall {
            val response = api.premiumPlanForm(premiumPlanFormRequest)
            response
        }
    }

    suspend fun planVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Result<PremiumPlanVerifyResponse> {
        return safeApiCall { api.planVerify(premiumPlanVerifyRequest) }
    }

    suspend fun buyOrderVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Result<PremiumPlanVerifyResponse> {
        return safeApiCall { api.buyOrderVerify(premiumPlanVerifyRequest) }
    }

    suspend fun productBookingVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Result<PremiumPlanVerifyResponse> {
        return safeApiCall { api.productBookingVerify(premiumPlanVerifyRequest) }
    }

    suspend fun productRent(productRentRequest: ProductRentRequest): Result<ProductRentResponse> {
        return safeApiCall { api.productRent(productRentRequest) }
    }

    suspend fun getPlanPhoto(): Result<PlanPhotoResponse> {
        return safeApiCall { api.getPlanPhoto() }
    }

}