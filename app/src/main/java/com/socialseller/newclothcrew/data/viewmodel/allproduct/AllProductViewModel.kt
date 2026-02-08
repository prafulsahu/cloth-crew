package com.socialseller.newclothcrew.data.viewmodel.allproduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.allproduct.Product
import com.socialseller.newclothcrew.pagingsource.ProductPagingSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AllProductViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    fun getProducts(categoryId: Int): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(pageSize = 9, enablePlaceholders = false),
            pagingSourceFactory = { ProductPagingSource(apiService, categoryId) }
        ).flow.cachedIn(viewModelScope)
    }
}