package com.socialseller.newclothcrew.data.viewmodel.storelocation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.storelocation.StoreLocationRepository
import com.socialseller.newclothcrew.model.home.bestseller.StoresResponse
import com.socialseller.newclothcrew.model.storelocation.CityResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreLocationViewModel @Inject constructor(
    private val storeLocationRepository: StoreLocationRepository
) : ViewModel() {

    private val _storeLocation = MutableLiveData<Resource<CityResponse>>()
    val storeLocation: LiveData<Resource<CityResponse>> = _storeLocation
    private var isDataLoaded = false

    fun getStoreLocation(forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) return
        viewModelScope.launch {
            _storeLocation.postValue(Resource.Loading)
            val result = storeLocationRepository.getStoreLocation()
            _storeLocation.postValue(result.fold(
                onSuccess = {
                    isDataLoaded = true
                    Resource.Success(it)},
                onFailure = {
                    Resource.Error(it.message ?: "Unknown error")
                }
            ))


        }

    }
}