package com.socialseller.newclothcrew.data.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.StoreRepository
import com.socialseller.newclothcrew.model.home.bestseller.Store
import com.socialseller.newclothcrew.model.home.bestseller.StoresResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val repository: StoreRepository
) : ViewModel() {

    private val _stores = MutableLiveData<Resource<StoresResponse>>()
    val stores: LiveData<Resource<StoresResponse>> = _stores

    private val _storesByCity = MutableLiveData<Resource<StoresResponse>>()
    val storesByCity: LiveData<Resource<StoresResponse>> = _storesByCity

    private var isDataLoaded = false


    fun getStores(forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) return
        viewModelScope.launch {
            _stores.postValue(Resource.Loading)
            val result = repository.fetchStores()
            _stores.postValue(
                result.fold(
                    onSuccess = {
                        isDataLoaded = true
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )


        }
    }

    fun getStoresByCities(city:String,forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) return
        viewModelScope.launch {
            _storesByCity.postValue(Resource.Loading)
            val result = repository.fetchStoreByCity(city = city)
            _storesByCity.postValue(
                result.fold(
                    onSuccess = {
                        isDataLoaded = true
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )


        }
    }
}