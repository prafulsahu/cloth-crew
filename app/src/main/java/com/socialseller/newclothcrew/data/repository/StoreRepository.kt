package com.socialseller.newclothcrew.data.repository

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.home.bestseller.Store
import com.socialseller.newclothcrew.model.home.bestseller.StoresResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreRepository @Inject constructor(
    private val api: ApiService
) {
    suspend fun fetchStores(): Result<StoresResponse> {
        return try {
            val response = api.getStores(isBestSeller = true)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchStoreByCity(city:String) : Result<StoresResponse>{
        return try {
            val response = api.getStoresByCity(city)
            Result.success(response)
        }catch (e:Exception){
            Result.failure(e)
        }
    }
}