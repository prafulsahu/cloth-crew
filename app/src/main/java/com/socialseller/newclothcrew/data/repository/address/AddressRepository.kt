package com.socialseller.newclothcrew.data.repository.address

import android.util.Log
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.address.AddressDataResponse
import com.socialseller.newclothcrew.model.address.AddressRequest
import com.socialseller.newclothcrew.model.address.MyAddress
import com.socialseller.newclothcrew.model.address.MyAddressResponse
import com.socialseller.newclothcrew.model.address.MyAddressSingle
import retrofit2.Response
import javax.inject.Inject

class AddressRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun saveOrEditAddress(
        addressRequest: AddressRequest
    ): Result<AddressDataResponse> {

        return try {
            val response = apiService.addAddress(addressRequest)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))

            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

    }

    suspend fun editAddress(
        addressRequest: AddressRequest, id: Int
    ): Result<AddressDataResponse> {

        return try {
            val response = apiService.editAddress(addressRequest, id)
            Log.d("DeliveryAddress", "editAddress: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))

            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

    }

    suspend fun getMyAddress(): Result<MyAddressResponse> {
        return try {
            val response = apiService.getMyAddress()
            Log.d("DeliveryAddress", "getMyAddress: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Log.e("DeliveryAddress", "getMyAddress: ${response.body()}")
                Log.e("DeliveryAddress", "getMyAddress: ${response.errorBody()}")
                Result.failure(Exception("Error: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAddressById(addressId: Int): Result<MyAddressSingle> {
        return try {
            val response = apiService.getMyAddressById(addressId)
            Log.d("DeliveryAddress", "getMyAddress: $response")
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Log.e("DeliveryAddress", "getMyAddress: ${response.body()}")
                Log.e("DeliveryAddress", "getMyAddress: ${response.errorBody()}")
                Result.failure(Exception("Error: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}