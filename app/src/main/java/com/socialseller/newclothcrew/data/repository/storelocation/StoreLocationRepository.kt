package com.socialseller.newclothcrew.data.repository.storelocation

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.storelocation.CityResponse
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class StoreLocationRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun getStoreLocation(): Result<CityResponse> {
        return try {
            val response = api.getCities()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}