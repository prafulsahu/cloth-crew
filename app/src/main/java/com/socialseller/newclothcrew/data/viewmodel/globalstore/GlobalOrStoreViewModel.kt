package com.socialseller.newclothcrew.data.viewmodel.globalstore

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.globalstore.GlobalOrStoreRepository
import com.socialseller.newclothcrew.model.addmoney.AddMoneyRequest
import com.socialseller.newclothcrew.model.addmoney.AddMoneyResponse
import com.socialseller.newclothcrew.model.globaldata.GlobalResponseData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GlobalOrStoreViewModel @Inject constructor(
    private val globalOrStoreRepository: GlobalOrStoreRepository
) : ViewModel() {

    private val _globalOrStore = MutableLiveData<Resource<GlobalResponseData>>()
    val globalOrStore: LiveData<Resource<GlobalResponseData>> = _globalOrStore

    fun globalData() {
        viewModelScope.launch {
            _globalOrStore.postValue(Resource.Loading)
            val result = globalOrStoreRepository.globalData()
            _globalOrStore.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _bankDetails = MutableLiveData<Resource<BankDetailsResponse>>()
    val bankDetails: LiveData<Resource<BankDetailsResponse>> = _bankDetails

    fun getBankDetails() {
        viewModelScope.launch {
            _bankDetails.postValue(Resource.Loading)
            val result = globalOrStoreRepository.getBankDetails()
            _bankDetails.value =
                result.fold(
                    onSuccess = { Resource.Success(data = it) },
                    onFailure = { Resource.Error(message = it.message ?: "Unknown error") })

        }
    }

    private val _addMoney = MutableLiveData<Resource<AddMoneyResponse>>()
    val addMoney: LiveData<Resource<AddMoneyResponse>> = _addMoney

    fun addMoney(request: AddMoneyRequest) {
        viewModelScope.launch {
            _addMoney.postValue(Resource.Loading)
            val result = globalOrStoreRepository.addMoney(request)
            _addMoney.value =
                result.fold(
                    onSuccess = { Resource.Success(data = it) },
                    onFailure = { Resource.Error(message = it.message ?: "Unknown error") })

        }
    }


}