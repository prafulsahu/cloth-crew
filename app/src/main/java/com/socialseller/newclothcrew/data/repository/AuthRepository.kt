package com.socialseller.newclothcrew.data.repository

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.login.SendOtpRequest
import com.socialseller.newclothcrew.model.login.SendOtpResponse
import com.socialseller.newclothcrew.model.login.UploadResponseItem
import com.socialseller.newclothcrew.model.login.VerifyOtpRequest
import com.socialseller.newclothcrew.model.login.VerifyOtpResponse
import com.socialseller.newclothcrew.model.measurement.MeasurementRequest
import com.socialseller.newclothcrew.model.measurement.MeasurementResponse
import com.socialseller.newclothcrew.model.profile.ProfileMeResponse
import com.socialseller.newclothcrew.utility.PreferenceManager
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: PreferenceManager
) {

    suspend fun sendOtp(phone: String): Result<SendOtpResponse> {
        return try {
            val response = api.sendOtp(SendOtpRequest(phone))
//            prefs.savePhone(phone)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyOtp(phone: String, otp: String): Result<VerifyOtpResponse> {
        return try {
            val response = api.verifyOtp(VerifyOtpRequest(phone, otp))
            Log.d("OTPVerifyFragment repo", "verifyOtp: $response")
            Log.d("OTPVerifyFragment repo", "verifyOtp: ${response.data}")
            prefs.saveToken(response.data.jwt)
            prefs.userName = response.data.user.name
            prefs.isLoggedIn = true
            prefs.savePhone(phone)
            prefs.isPremiumMember = response.data.user.isPremium
            prefs.walletBalance = response.data.user.wallet_balance.toInt()
            prefs.userId = response.data.user.id
            prefs.mobileNumber = response.data.user.phone
            prefs.avatarUrl = response.data.user.avatar?.url
            Result.success(response)
        } catch (e: Exception) {
            Log.d("OTPVerifyFragment catch", "verifyOtp: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun uploadProfileImage(imagePart: MultipartBody.Part): Result<List<UploadResponseItem>> {
        return try {
            val response = api.uploadProfileImage(imagePart)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(): Result<ProfileMeResponse> {
        return try {
            val response = api.getProfile()
            Log.d("OTPVerifyFragment repo", "getProfile: $response")
            Log.d("OTPVerifyFragment repo", "getProfile: ${response.data}")
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addMeasurement(measurementRequest: MeasurementRequest): Result<MeasurementResponse> {
        return try {
            val response = api.addMeasurement(measurementRequest)
            Log.d("OTPVerifyFragment repo", "getProfile: $response")
            Log.d("OTPVerifyFragment repo", "getProfile: ${response.data}")
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMeasurement(userId:Int,measurementRequest: MeasurementRequest): Result<MeasurementResponse> {
        return try {
            val response = api.updateMeasurement(userId,measurementRequest)
            Log.d("updateMeasurement repo", "getProfile: $response")
            Log.d("updateMeasurement repo", "getProfile: ${response.data}")
            Result.success(response)
        } catch (e: Exception) {
            Log.d("updateMeasurement repo", "getProfile: ${e.message}")
            Result.failure(e)
        }
    }

}