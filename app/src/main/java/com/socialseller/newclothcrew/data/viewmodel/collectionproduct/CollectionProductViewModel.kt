package com.socialseller.newclothcrew.data.viewmodel.collectionproduct

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.collectionproduct.CollectionProductRepository
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.CollectionProductResponse
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.ProductData
import com.socialseller.newclothcrew.model.login.SendOtpResponse
import com.socialseller.newclothcrew.utility.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionProductViewModel @Inject constructor(
    private val repository: CollectionProductRepository
) : ViewModel() {

    fun getCollectionProducts(collectionId: Int): Flow<PagingData<ProductData>> {
        return repository.getCollectionProductsPager(collectionId)
            .flow
            .cachedIn(viewModelScope)
    }

    private val _getFirstCollectionProducts = MutableLiveData<Event<Resource<CollectionProductResponse>>>()
    val getFirstCollectionProducts: LiveData<Event<Resource<CollectionProductResponse>>> = _getFirstCollectionProducts
    fun getFirstCollectionProducts(collectionId: Int) {
        viewModelScope.launch {
            _getFirstCollectionProducts.postValue(Event(Resource.Loading))
            val result = repository.getFirstCollectionProducts(collectionId = collectionId)
            _getFirstCollectionProducts.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }
}