package com.socialseller.newclothcrew.data.viewmodel.storehome

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.storehome.StoreHomeRepository
import com.socialseller.newclothcrew.model.storehome.StoreCategoryResponse
import com.socialseller.newclothcrew.model.storehome.StoreCollectionResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreHomeViewModel @Inject constructor(
    private val repository: StoreHomeRepository
) : ViewModel() {

    private val _storeCategory = MutableLiveData<Resource<StoreCategoryResponse>>()
    val storeCategory: LiveData<Resource<StoreCategoryResponse>> = _storeCategory

    private val _storeCollection = MutableLiveData<Resource<StoreCollectionResponse>>()
    val storeCollection: LiveData<Resource<StoreCollectionResponse>> = _storeCollection

    fun getStoreCategories(id: Int) {
        viewModelScope.launch {
            _storeCategory.postValue(Resource.Loading)
            val result = repository.getStoreCategories(id)
            _storeCategory.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    fun getStoreCollection(id: Int) {
        viewModelScope.launch {
            _storeCollection.postValue(Resource.Loading)
            val result = repository.getStoreCollection(id)
            _storeCollection.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
}