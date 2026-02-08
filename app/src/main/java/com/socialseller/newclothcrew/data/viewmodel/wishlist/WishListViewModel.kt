package com.socialseller.newclothcrew.data.viewmodel.wishlist

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.wishlist.WishListRepository
import com.socialseller.newclothcrew.model.wishlist.addtowishlist.AddToWishListResponse
import com.socialseller.newclothcrew.model.wishlist.WishListRequest
import com.socialseller.newclothcrew.model.wishlist.WishListResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishListViewModel @Inject constructor(
    private val wishListRepository: WishListRepository
) : ViewModel() {

    private val _addToWishList = MutableLiveData<Resource<AddToWishListResponse>>()
    val addToWishList: LiveData<Resource<AddToWishListResponse>> = _addToWishList

    private val _deleteWishList = MutableLiveData<Resource<WishListResponse>>()
    val deleteWishList: LiveData<Resource<WishListResponse>> = _deleteWishList

    private val _getWishList = MutableLiveData<Resource<WishListResponse>>()
    val getWishList: LiveData<Resource<WishListResponse>> = _getWishList

    fun addToWishList(addWishListRequest: WishListRequest) {
        viewModelScope.launch {
            _addToWishList.postValue(Resource.Loading)
            val result = wishListRepository.addTOWishList(addWishListRequest)
            _addToWishList.postValue(
                result.fold(
                    onSuccess = {
                        Resource.Success(it)
                    },
                    onFailure = {
                        Resource.Error(it.message ?: "Unknown error")
                    }
                )
            )
        }

    }

    fun deleteWishList(addWishListRequest: WishListRequest) {
        viewModelScope.launch {
            _deleteWishList.postValue(Resource.Loading)
            val result = wishListRepository.deleteWishList(addWishListRequest)
            _deleteWishList.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }

    }

    fun getWishList() {
        viewModelScope.launch {
            _getWishList.postValue(Resource.Loading)
            val result = wishListRepository.getWishList()
            _getWishList.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }

    }
}