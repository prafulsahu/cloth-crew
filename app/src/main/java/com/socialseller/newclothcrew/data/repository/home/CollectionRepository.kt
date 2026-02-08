package com.socialseller.newclothcrew.data.repository.home

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.home.collection.CollectionResponse
import com.socialseller.newclothcrew.model.home.collection.CollectionResponses
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollectionRepository @Inject constructor(
    private val api: ApiService
){

    suspend fun getCollections(): Result<CollectionResponses> {
        return try {
            val response = api.getCollections()
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        }catch (e: Exception) {
            Result.failure(e)
        }
    }

//    suspend fun getFestivalCollections(): Result<CollectionResponse> {
//        return try {
//            Result.success(api.getFestivalCollections())
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
}