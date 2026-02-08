package com.socialseller.newclothcrew.data.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.GridProductRepository
import com.socialseller.newclothcrew.model.product.ProductResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GridProductViewModel @Inject constructor(
    private val gridProductRepository: GridProductRepository
) : ViewModel(){

    private val _gridProduct = MutableLiveData<Resource<ProductResponse>>()
    var gridProduct: LiveData<Resource<ProductResponse>> = _gridProduct
    private var isDataLoaded = false

    fun getGridProduct(storeID: Int,forceRefresh: Boolean = false){
        if (isDataLoaded && !forceRefresh) return
        viewModelScope.launch {
            _gridProduct.postValue(Resource.Loading)
            val result = gridProductRepository.fetchStoreProduct(storeID)
            _gridProduct.postValue(
                result.fold(
                    onSuccess = {
                        Log.d("GridProductViewModel", "getGridProduct: $storeID ${it.products}")
                        isDataLoaded = true
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )

        }
    }


}