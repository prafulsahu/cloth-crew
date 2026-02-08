package com.socialseller.newclothcrew.data.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.UserRepository
import com.socialseller.newclothcrew.model.login.UpdateProfileRequest
import com.socialseller.newclothcrew.model.login.UpdateProfileResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _updateProfileResult = MutableLiveData<Resource<UpdateProfileResponse>>()
    val updateProfileResult: LiveData<Resource<UpdateProfileResponse>> get() = _updateProfileResult

    fun updateProfile(userId: Int, avatarId: Int, name: String, phone: String) {
        viewModelScope.launch {
            _updateProfileResult.postValue(Resource.Loading)
            try {
                val request = UpdateProfileRequest(
                    AvatarId = avatarId,
                    name = name,
                    phone = phone
                )
                val result = repository.updateProfile(userId, request)
                _updateProfileResult.postValue(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            } catch (e: Exception) {
                _updateProfileResult.postValue(Resource.Error(e.message ?: "Exception occurred"))
            }

        }
    }
}