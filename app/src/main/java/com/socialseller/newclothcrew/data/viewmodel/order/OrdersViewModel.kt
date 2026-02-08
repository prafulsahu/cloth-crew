package com.socialseller.newclothcrew.data.viewmodel.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.order.OrderRepository
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderRequest
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderResponse
import com.socialseller.newclothcrew.model.orderdetails.OrderDetailsResponse
import com.socialseller.newclothcrew.model.orderdetails.ordervariant.OrderVariantDetailsResponse
import com.socialseller.newclothcrew.model.rented.BookedProductResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val repository: OrderRepository
) : ViewModel(){

    fun orders(status: String? = null) = repository.getOrders(status)
        .flow
        .cachedIn(viewModelScope)

    private val _orderDetails = MutableLiveData<Resource<OrderDetailsResponse>>()
    val orderDetails: LiveData<Resource<OrderDetailsResponse>> = _orderDetails
    fun getOrdersDetails(id : Int){ //getOrderVariantDetails
        viewModelScope.launch {
            _orderDetails.postValue(Resource.Loading)
            val result = repository.getOrdersDetails(id =id )
            _orderDetails.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
    private val _orderVariantDetails = MutableLiveData<Resource<OrderVariantDetailsResponse>>()
    val orderVariantDetails: LiveData<Resource<OrderVariantDetailsResponse>> = _orderVariantDetails
    fun getOrderVariantDetails(id : Int){ //getOrderVariantDetails
        viewModelScope.launch {
            _orderVariantDetails.postValue(Resource.Loading)
            val result = repository.getOrderVariantDetails(id =id )
            _orderVariantDetails.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _cancelOrder = MutableLiveData<Resource<CancelOrderResponse>>()
    val cancelOrder: LiveData<Resource<CancelOrderResponse>> = _cancelOrder
    fun cancelOrder(orderVariantId : Int,request: CancelOrderRequest){
        viewModelScope.launch {
            _cancelOrder.postValue(Resource.Loading)
            val result = repository.cancelOrder(orderVariantId = orderVariantId,request)
            _cancelOrder.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _bookedProduct = MutableLiveData<Resource<BookedProductResponse>>()
    val bookedProduct: LiveData<Resource<BookedProductResponse>> = _bookedProduct
    fun getBookingOrder(userId: Int){
        viewModelScope.launch {
            _bookedProduct.postValue(Resource.Loading)
            val result = repository.getBookingOrder(userId = userId)
            _bookedProduct.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }

    }


}