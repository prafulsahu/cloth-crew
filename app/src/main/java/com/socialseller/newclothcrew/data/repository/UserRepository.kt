package com.socialseller.newclothcrew.data.repository

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.login.UpdateProfileRequest
import com.socialseller.newclothcrew.model.login.UpdateProfileResponse
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val api: ApiService
){

    suspend fun updateProfile(userId: Int, request: UpdateProfileRequest): Result<UpdateProfileResponse> {
        return try {
            val response = api.updateProfile(userId, request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}