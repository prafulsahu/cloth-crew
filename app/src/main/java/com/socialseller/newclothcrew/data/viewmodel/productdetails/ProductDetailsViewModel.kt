package com.socialseller.newclothcrew.data.viewmodel.productdetails

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.productdetails.ProductDetailsRepository
import com.socialseller.newclothcrew.model.productdetails.ProductDetailsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    private val repository: ProductDetailsRepository
) : ViewModel(){

    private val _productDetails = MutableLiveData<Resource<ProductDetailsResponse>>()
    val productDetails: LiveData<Resource<ProductDetailsResponse>> = _productDetails

    fun fetchProductDetails(productId: Int){
        viewModelScope.launch {
            _productDetails.postValue(Resource.Loading)
            val result = repository.getProductDetails(productId)
            _productDetails.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )

        }
    }
}