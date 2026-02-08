package com.socialseller.newclothcrew.data.repository.storedata

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.appointments.AppointmentResponse
import com.socialseller.newclothcrew.model.globalbrand.StoreDataResponse
import com.socialseller.newclothcrew.model.notitfication.NotificationResponse
import com.socialseller.newclothcrew.model.review.CreateReviewRequest
import com.socialseller.newclothcrew.model.review.CreateReviewResponse
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreDataRepositories @Inject constructor(
    private val apiService: ApiService
) {

    /** 🔹 Generic safe API wrapper */
    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful || response.code() == 304) {
                Log.d("StoreDataRepositories", "safeApiCall: ${response.body()}")
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))

            } else {
                val errorMsg = response.errorBody()?.string() ?: "Something went wrong"
                Log.d("StoreDataRepositories", "errorMsg: ${errorMsg}")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.d("StoreDataRepositories", "Exception: ${e}")
            Result.failure(e)

        }
    }

    suspend fun getStoreGlobal(): Result<StoreDataResponse> {
        return safeApiCall {
            val response = apiService.getStoreGlobal()
            response
        }
    }

    suspend fun appointment(appointmentRequest: AppointmentRequest): Result<AppointmentResponse> {
        return safeApiCall {
            val response = apiService.appointment(appointmentRequest)
            response
        }
    }

    suspend fun createReview(createReviewRequest: CreateReviewRequest): Result<CreateReviewResponse> {
        return safeApiCall {
            val response = apiService.createReview(createReviewRequest)
            response
        }
    }

    suspend fun getNotification(): Result<NotificationResponse> {
        return safeApiCall {
            val response = apiService.getNotification()
            Log.d("getNotification", "Exception: $response")
            response
        }
    }

    suspend fun myAppNotification(): Result<NotificationResponse> {
        return safeApiCall {
            val response = apiService.myAppNotification()
            Log.d("getNotification", "Exception: $response")
            response
        }
    }


}