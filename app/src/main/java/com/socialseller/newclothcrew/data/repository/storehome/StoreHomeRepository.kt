package com.socialseller.newclothcrew.data.repository.storehome

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.storehome.StoreCategoryResponse
import com.socialseller.newclothcrew.model.storehome.StoreCollectionResponse
import javax.inject.Inject

class StoreHomeRepository @Inject constructor(
    private val api : ApiService
){
    suspend fun getStoreCategories(id:Int): Result<StoreCategoryResponse>{
        return try {
            val response = api.getStoreCategories(id)
            if(response.isSuccessful){
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            }else{
                Result.failure(Exception("Error: ${response.code()}"))
            }
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun getStoreCollection(id:Int): Result<StoreCollectionResponse>{
        return try {
            val response = api.getStoreCollection(id)
            if(response.isSuccessful){
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            }else{
                Result.failure(Exception("Error: ${response.code()}"))
            }
        }catch (e: Exception){
            Result.failure(e)
        }
    }
}