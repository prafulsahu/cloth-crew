package com.socialseller.newclothcrew.data.viewmodel.address

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.address.AddressRepository
import com.socialseller.newclothcrew.model.address.AddressDataResponse
import com.socialseller.newclothcrew.model.address.AddressRequest
import com.socialseller.newclothcrew.model.address.MyAddress
import com.socialseller.newclothcrew.model.address.MyAddressResponse
import com.socialseller.newclothcrew.model.address.MyAddressSingle
import com.socialseller.newclothcrew.model.cart.AddToCartRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(
    private val repository: AddressRepository

) : ViewModel(){

    private val _addAddress = MutableLiveData<Resource<AddressDataResponse>>()
    val addAddress: LiveData<Resource<AddressDataResponse>> = _addAddress

    private val _updateAddress = MutableLiveData<Resource<AddressDataResponse>>()
    val updateAddress: LiveData<Resource<AddressDataResponse>> = _updateAddress

    private val  _myAddress = MutableLiveData<Resource<MyAddressResponse>>()
    val myAddress : LiveData<Resource<MyAddressResponse>> = _myAddress

    private val _addressById = MutableLiveData<Resource<MyAddressSingle>>()
    val addressById : LiveData<Resource<MyAddressSingle>> = _addressById


    fun addOrEditAddress(addressRequest: AddressRequest){
        viewModelScope.launch {
            _addAddress.postValue(Resource.Loading)
            val result = repository.saveOrEditAddress(addressRequest)
            _addAddress.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    fun editAddress(addressRequest: AddressRequest, id: Int){
        viewModelScope.launch {
            _updateAddress.postValue(Resource.Loading)
            val result = repository.editAddress(addressRequest,id)
            _updateAddress.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    fun getMyAddress(){
        viewModelScope.launch {
            _myAddress.postValue(Resource.Loading)
            val result = repository.getMyAddress()
            _myAddress.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    fun getAddressById(addressId : Int){
        viewModelScope.launch {
            _addressById.postValue(Resource.Loading)
            val result = repository.getAddressById(addressId)
            _addressById.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
}