package com.socialseller.newclothcrew.data.viewmodel.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.home.CollectionRepository
import com.socialseller.newclothcrew.model.home.collection.CollectionResponse
import com.socialseller.newclothcrew.model.home.collection.CollectionResponses
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val repository: CollectionRepository
) : ViewModel() {

    private val _collections = MutableLiveData<Resource<CollectionResponses>>()
    val collections: LiveData<Resource<CollectionResponses>> = _collections

    private var isDataLoaded = false

    private val _festivalCollections = MutableLiveData<Resource<CollectionResponse>>()
    val festivalCollections: LiveData<Resource<CollectionResponse>> = _festivalCollections

    fun fetchCollections(forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) return

        viewModelScope.launch {
            _collections.postValue(Resource.Loading)
            val result = repository.getCollections()
            _collections.postValue(
                result.fold(
                    onSuccess = {
                        Log.d("CollectionViewModel", "fetchCollections: $it.")
                        isDataLoaded = true
                        Resource.Success(it)
                    },
                    onFailure = {
                        Log.d("CollectionViewModel", "fetchCollections: $it.")
                        Resource.Error(it.message ?: "Unknown error")
                    }
                )
            )
        }
    }
//later uncomment
//    fun fetchFestivalCollections() {
//        viewModelScope.launch {
//            _festivalCollections.postValue(Resource.Loading)
//            val result = repository.getFestivalCollections()
//            _festivalCollections.postValue(
//                result.fold(
//                    onSuccess = { Resource.Success(it) },
//                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
//                )
//            )
//        }
//    }
}