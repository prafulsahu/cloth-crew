package com.socialseller.newclothcrew.data.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.home.BannerRepository
import com.socialseller.newclothcrew.model.home.banner.BannerResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BannerViewModel @Inject constructor(
    private val repository: BannerRepository
) : ViewModel() {

    private val _banners = MutableLiveData<Resource<BannerResponse>>()
    val banners: LiveData<Resource<BannerResponse>> = _banners

    private var isDataLoaded = false

    fun fetchBanners(forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) return

        viewModelScope.launch {
            _banners.postValue(Resource.Loading)
            val result = repository.getBanners()
            _banners.postValue(
                result.fold(
                    onSuccess = {
                        isDataLoaded = true
                        Resource.Success(it)
                    },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }
}