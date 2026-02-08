package com.socialseller.newclothcrew.data.viewmodel.payment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.payment.PaymentRepository
import com.socialseller.newclothcrew.model.buynow.BuyNowModel
import com.socialseller.newclothcrew.model.buynow.BuyNowRequest
import com.socialseller.newclothcrew.model.buynow.BuyNowResponse
import com.socialseller.newclothcrew.model.orderconfirmation.OrderPlacedResponse
import com.socialseller.newclothcrew.model.payondelivery.PayOnDeliveryRequest
import com.socialseller.newclothcrew.model.payondelivery.PayOnDeliveryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel(){

    private val _payOnDelivery = MutableLiveData<Resource<BuyNowResponse>>()
    val payOnDelivery: LiveData<Resource<BuyNowResponse>> = _payOnDelivery

    fun payOnDelivery(payOnDeliveryRequest: PayOnDeliveryRequest){
        viewModelScope.launch {
            _payOnDelivery.postValue(Resource.Loading)
            val result = paymentRepository.payOnDelivery(payOnDeliveryRequest)
            _payOnDelivery.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _payOnline = MutableLiveData<Resource<BuyNowResponse>>()
    val payOnline: LiveData<Resource<BuyNowResponse>> = _payOnline

    fun payOnline(payOnDeliveryRequest: PayOnDeliveryRequest){
        viewModelScope.launch {
            _payOnline.postValue(Resource.Loading)
            val result = paymentRepository.payOnline(payOnDeliveryRequest)
            _payOnline.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
private val _useWallet = MutableLiveData<Resource<BuyNowResponse>>()
    val useWallet: LiveData<Resource<BuyNowResponse>> = _useWallet

    fun useWallet(payOnDeliveryRequest: PayOnDeliveryRequest){
        viewModelScope.launch {
            _useWallet.postValue(Resource.Loading)
            val result = paymentRepository.useWallet(payOnDeliveryRequest)
            _useWallet.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }


    private val _buyNow = MutableLiveData<Resource<BuyNowResponse>>()
    val buyNow: LiveData<Resource<BuyNowResponse>> = _buyNow

    fun buyNow(buyNowModel: BuyNowRequest){
        viewModelScope.launch {
            _buyNow.postValue(Resource.Loading)
            val result = paymentRepository.buyNow(buyNowModel)
            _buyNow.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
}