package com.socialseller.newclothcrew.data.repository.order

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.socialseller.newclothcrew.data.networklayer.ApiService
//import com.socialseller.newclothcrew.model.ordelist.Order
import com.socialseller.newclothcrew.model.order.OrderData
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderRequest
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderResponse
import com.socialseller.newclothcrew.model.orderdetails.OrderDetailsResponse
import com.socialseller.newclothcrew.model.orderdetails.ordervariant.OrderVariantDetailsResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyResponse
import com.socialseller.newclothcrew.model.rented.BookedProductResponse
import com.socialseller.newclothcrew.pagingsource.order.OrdersPagingSource
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject

class OrderRepository @Inject constructor(
    private val api: ApiService
) {

    /** 🔹 Generic safe API wrapper */
    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            Log.d("OrderRepository", "sendOtp: $response")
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
                Log.d("OrderRepository", "safeApiCall: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.d("OrderRepository", "sendOtp catch: ${e.message}")
            Result.failure(e)
        }
    }

    fun getOrders(status: String? = null): Pager<Int, OrderData> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { OrdersPagingSource(api,status) }
        )
    }

    suspend fun getOrdersDetails(id: Int): Result<OrderDetailsResponse> {
        return safeApiCall { api.getOrderDetails(id)}

    }

    suspend fun getOrderVariantDetails(id: Int): Result<OrderVariantDetailsResponse> {
        return safeApiCall { api.getOrderVariantDetails(id)}

    }

    suspend fun cancelOrder(orderVariantId: Int,request: CancelOrderRequest): Result<CancelOrderResponse> {
        return safeApiCall { api.cancelOrder(orderVariantId= orderVariantId,request)}

    }

    suspend fun getBookingOrder(userId: Int): Result<BookedProductResponse> {
        return safeApiCall { api.getBookingOrder(id= userId)}
    }



//    suspend fun getOrdersDetails(id: Int): Result<OrderDetailsResponse> {
//        return try {
//            val response = api.getOrderDetails(id)
//            Log.d("getOrdersDetails", "getOrdersDetails: $response")
//            if (response.isSuccessful) {
//                response.body()?.let {
//                    Result.success(it)
//                } ?: Result.failure(Exception("Empty response"))
//            } else {
//                Result.failure(Exception("Error: ${response.code()}"))
//            }
//
//        } catch (e: Exception) {
//            Result.failure(e)
//
//        }
//    }

//    suspend fun cancelOrder(variantId: Int): Result<CancelOrderResponse> {
//        return try {
//            val response = api.cancelOrder(variantId= variantId)
//            if (response.isSuccessful) {
//                response.body()?.let {
//                    Result.success(it)
//                } ?: Result.failure(Exception("Empty response"))
//            } else {
//                Result.failure(Exception("Error: ${response.code()}"))
//            }
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//
//    }
}