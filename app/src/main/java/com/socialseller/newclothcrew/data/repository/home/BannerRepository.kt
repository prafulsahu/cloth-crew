package com.socialseller.newclothcrew.data.repository.home

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.home.banner.BannerResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BannerRepository @Inject constructor(
    private val api: ApiService
){

    suspend fun getBanners(): Result<BannerResponse> {
        return try {
            val response = api.getBanners()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}