package com.socialseller.newclothcrew.data.repository.payment

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.buynow.BuyNowModel
import com.socialseller.newclothcrew.model.buynow.BuyNowRequest
import com.socialseller.newclothcrew.model.buynow.BuyNowResponse
import com.socialseller.newclothcrew.model.orderconfirmation.OrderPlacedResponse
import com.socialseller.newclothcrew.model.payondelivery.PayOnDeliveryRequest
import javax.inject.Inject

class PaymentRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun payOnDelivery(payOnDeliveryRequest: PayOnDeliveryRequest): Result<BuyNowResponse> {
        return try {
            val response = apiService.placeOrderByPayOnDelivery(payOnDeliveryRequest)
            Log.d("PaymentRepository", "payOnDelivery: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("PaymentRepository e", "payOnDelivery: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun payOnline(payOnDeliveryRequest: PayOnDeliveryRequest): Result<BuyNowResponse> {
        return try {
            val response = apiService.placeOrderByPayOnDelivery(payOnDeliveryRequest)
            Log.d("PaymentRepository", "payOnDelivery: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("PaymentRepository e", "payOnDelivery: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun useWallet(payOnDeliveryRequest: PayOnDeliveryRequest): Result<BuyNowResponse> {
        return try {
            val response = apiService.useWallet(payOnDeliveryRequest)
            Log.d("PaymentRepository", "payOnDelivery: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("PaymentRepository e", "payOnDelivery: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun buyNow(buyNowModel: BuyNowRequest): Result<BuyNowResponse> {
        return try {
            val response = apiService.buyNow(buyNowModel)
            Log.d("PaymentRepository", "payOnDelivery: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.d("PaymentRepository e", "payOnDelivery: ${e.message}")
            Result.failure(e)
        }
    }
}