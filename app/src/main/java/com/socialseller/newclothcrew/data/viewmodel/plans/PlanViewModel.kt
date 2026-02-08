package com.socialseller.newclothcrew.data.viewmodel.plans

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.home.PlansRepository
import com.socialseller.newclothcrew.model.plan.BuyPlanRequest
import com.socialseller.newclothcrew.model.plan.BuyPlanResponse
import com.socialseller.newclothcrew.model.plan.PlanPhotoResponse
import com.socialseller.newclothcrew.model.productdetails.ProductDetailsResponse
import com.socialseller.newclothcrew.model.plan.PlanResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyResponse
import com.socialseller.newclothcrew.model.rented.ProductRentRequest
import com.socialseller.newclothcrew.model.rented.ProductRentResponse
import com.socialseller.newclothcrew.utility.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlanViewModel @Inject constructor(
    private val repository: PlansRepository
) : ViewModel() {

    private val _storesPlans = MutableLiveData<Resource<PlanResponse>>()
    val storesPlans: LiveData<Resource<PlanResponse>> = _storesPlans

    fun storesPlans() {
        viewModelScope.launch {
            _storesPlans.postValue(Resource.Loading)
            val result = repository.storesPlans()
            _storesPlans.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _buyPlans = MutableLiveData<Resource<BuyPlanResponse>>()
    val buyPlans: LiveData<Resource<BuyPlanResponse>> = _buyPlans

    fun buyPlans(buyPlanResponse: BuyPlanRequest) {
        viewModelScope.launch {
            _buyPlans.postValue(Resource.Loading)
            val result = repository.buyPlans(buyPlanResponse)
            _buyPlans.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _premiumPlanForm = MutableLiveData<Event<Resource<PremiumPlanFormResponse>>>()
    val premiumPlanForm: LiveData<Event<Resource<PremiumPlanFormResponse>>> = _premiumPlanForm

    fun premiumPlanForm(premiumPlanFormRequest: PremiumPlanFormRequest) {
        viewModelScope.launch {
            _premiumPlanForm.postValue(Event(Resource.Loading))
            val result = repository.premiumPlanForm(premiumPlanFormRequest)
            _premiumPlanForm.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )

        }
    }


    private val _planVerify = MutableLiveData<Event<Resource<PremiumPlanVerifyResponse>>>()
    val planVerify: LiveData<Event<Resource<PremiumPlanVerifyResponse>>> = _planVerify

    fun planVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest) {
        viewModelScope.launch {
            _planVerify.postValue(Event(Resource.Loading))
            val result = repository.planVerify(premiumPlanVerifyRequest)
            _planVerify.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    fun buyOrderVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest) {
        viewModelScope.launch {
            _planVerify.postValue(Event(Resource.Loading))
            val result = repository.buyOrderVerify(premiumPlanVerifyRequest)
            _planVerify.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    fun productBookingVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest) {
        viewModelScope.launch {
            _planVerify.postValue(Event(Resource.Loading))
            val result = repository.productBookingVerify(premiumPlanVerifyRequest)
            _planVerify.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    private val _productRent = MutableLiveData<Resource<ProductRentResponse>>()
    val productRent: LiveData<Resource<ProductRentResponse>> = _productRent

    fun productRent(productRentRequest: ProductRentRequest) {
        viewModelScope.launch {
            _productRent.postValue(Resource.Loading)
            val result = repository.productRent(productRentRequest)
            _productRent.postValue(

                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )

            )
        }
    }
private val _getPlanPhoto = MutableLiveData<Resource<PlanPhotoResponse>>()
    val getPlanPhoto: LiveData<Resource<PlanPhotoResponse>> = _getPlanPhoto

    fun getPlanPhoto() {
        viewModelScope.launch {
            _getPlanPhoto.postValue(Resource.Loading)
            val result = repository.getPlanPhoto()
            _getPlanPhoto.postValue(

                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )

            )
        }
    }


}