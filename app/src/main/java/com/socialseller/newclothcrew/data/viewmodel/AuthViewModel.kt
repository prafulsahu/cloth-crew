package com.socialseller.newclothcrew.data.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.AuthRepository
import com.socialseller.newclothcrew.model.login.SendOtpResponse
import com.socialseller.newclothcrew.model.login.UploadResponseItem
import com.socialseller.newclothcrew.model.login.VerifyOtpResponse
import com.socialseller.newclothcrew.model.measurement.MeasurementRequest
import com.socialseller.newclothcrew.model.measurement.MeasurementResponse
import com.socialseller.newclothcrew.model.profile.ProfileMeResponse
import com.socialseller.newclothcrew.utility.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {



    private val _verifyOtpResult = MutableLiveData<Resource<VerifyOtpResponse>>()
    val verifyOtpResult: LiveData<Resource<VerifyOtpResponse>> = _verifyOtpResult

    private val _uploadResult = MutableLiveData<Resource<List<UploadResponseItem>>>()
    val uploadResult: LiveData<Resource<List<UploadResponseItem>>> = _uploadResult

    private val _sendOtpResult = MutableLiveData<Event<Resource<SendOtpResponse>>>()
    val sendOtpResult: LiveData<Event<Resource<SendOtpResponse>>> = _sendOtpResult
    fun sendOtp(phone: String) {
        viewModelScope.launch {
            _sendOtpResult.postValue(Event(Resource.Loading))
            val result = repository.sendOtp(phone)
            _sendOtpResult.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    fun verifyOtp(phone: String, otp: String) {
        viewModelScope.launch {
            _verifyOtpResult.postValue(Resource.Loading)
            val result = repository.verifyOtp(phone, otp)
            _verifyOtpResult.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    fun uploadImage(file: File) {
        viewModelScope.launch {
            _uploadResult.postValue(Resource.Loading)

            try {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                val result = repository.uploadProfileImage(body)
                _uploadResult.postValue(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    ))
            } catch (e: Exception) {
                _uploadResult.postValue(Resource.Error(e.message ?: "Unknown error"))
            }

        }
    }

    private val _profileMeResponse = MutableLiveData<Resource<ProfileMeResponse>>()
    val profileMeResponse: LiveData<Resource<ProfileMeResponse>> = _profileMeResponse

    fun getProfile(){
        viewModelScope.launch {
            _profileMeResponse.postValue(Resource.Loading)
            val result = repository.getProfile()
            _profileMeResponse.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
    private val _measurementRequest = MutableLiveData<Resource<MeasurementResponse>>()
    val measurementRequest: LiveData<Resource<MeasurementResponse>> = _measurementRequest

    fun addMeasurement(measurementRequest: MeasurementRequest){
        viewModelScope.launch {
            _measurementRequest.postValue(Resource.Loading)
            val result = repository.addMeasurement(measurementRequest)
            _measurementRequest.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

private val _updateMeasurementRequest = MutableLiveData<Resource<MeasurementResponse>>()
    val updateMeasurementRequest: LiveData<Resource<MeasurementResponse>> = _updateMeasurementRequest

    fun updateMeasurement(userId:Int,measurementRequest: MeasurementRequest){
        viewModelScope.launch {
            _updateMeasurementRequest.postValue(Resource.Loading)
            val result = repository.updateMeasurement(userId,measurementRequest)
            _updateMeasurementRequest.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }


}