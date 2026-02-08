package com.socialseller.newclothcrew.data.viewmodel.searchproduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.socialseller.newclothcrew.data.repository.searchproduct.ProductRepository
import com.socialseller.newclothcrew.model.searchproduct.SearchProduct
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel(){
    fun searchProducts(query: String): Flow<PagingData<SearchProduct>> {
        return repository.searchProducts(query)
            .flow
            .cachedIn(viewModelScope)
    }
}