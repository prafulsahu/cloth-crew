package com.socialseller.newclothcrew.data.viewmodel.cart

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope


import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.cart.AddToCartRepository
import com.socialseller.newclothcrew.model.cart.AddToCartRequest
import com.socialseller.newclothcrew.model.cart.AddToCartResponse
import com.socialseller.newclothcrew.model.cart.CartRemoveResponse
import com.socialseller.newclothcrew.model.cart.EmptyCartResponse
import com.socialseller.newclothcrew.model.cart.MyCartResponse
import com.socialseller.newclothcrew.model.variantdetails.VariantDetailResponse
import com.socialseller.newclothcrew.utility.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddToCartViewModel @Inject constructor(
    private val repository: AddToCartRepository
) : ViewModel() {


    private val _addToCart = MutableLiveData<Resource<AddToCartResponse>>()
    val addToCart: LiveData<Resource<AddToCartResponse>> = _addToCart
    fun addToCart(addToCartRequest: AddToCartRequest) {
        viewModelScope.launch {
            _addToCart.postValue(Resource.Loading)
            val result = repository.addToCart(addToCartRequest)
            _addToCart.postValue(
                result.fold(
                    onSuccess = {
                        increaseCount()
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _getVariant = MutableLiveData<Resource<VariantDetailResponse>>()
    val getVariant: LiveData<Resource<VariantDetailResponse>> = _getVariant
    fun getVariant(variantId: Int) { //VariantDetailResponse
        viewModelScope.launch {
            _getVariant.postValue(Resource.Loading)
            val result = repository.getVariant(variantId)
            _getVariant.postValue(
                result.fold(
                    onSuccess = {
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _getMyCart = MutableLiveData<Resource<MyCartResponse>>()
    val getMyCart: LiveData<Resource<MyCartResponse>> = _getMyCart
    fun getMyCart() {
        viewModelScope.launch {
            _getMyCart.postValue(Resource.Loading)
            val result = repository.getMyCart()
            _getMyCart.postValue(
                result.fold(
                    onSuccess = {
                        updateCartCount(it.data?.Variants?.size ?: 0)
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _emptyCart = MutableLiveData<Resource<EmptyCartResponse>>()
    val emptyCart: LiveData<Resource<EmptyCartResponse>> = _emptyCart

    fun emptyCart() {
        viewModelScope.launch {
            _emptyCart.postValue(Resource.Loading)
            val result = repository.emptyCart()
            _emptyCart.postValue(
                result.fold(
                    onSuccess = {
                        clearCount()
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _removeFromCart = MutableLiveData<Resource<CartRemoveResponse>>()
    val removeFromCart: LiveData<Resource<CartRemoveResponse>> = _removeFromCart
    fun removeFromCart(variantId: Int) {
        viewModelScope.launch {
            _removeFromCart.postValue(Resource.Loading)
            val result = repository.removeFromCart(variantId)
            _removeFromCart.postValue(

                    result.fold(
                        onSuccess = {
                            decreaseCount()
                            Resource.Success(it)
                        },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )


            )
        }

    }

    private val _cartCount = MutableLiveData(0)
    val cartCount: LiveData<Int> = _cartCount

    fun updateCartCount(count: Int) {
        _cartCount.postValue(count)
    }

    fun increaseCount() {
        _cartCount.postValue((_cartCount.value ?: 0) + 1)
    }

    fun decreaseCount() {
        val current = _cartCount.value ?: 0
        if (current > 0) _cartCount.postValue(current - 1)
    }

    fun clearCount() {
        _cartCount.postValue(0)
    }

}