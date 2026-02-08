package com.socialseller.newclothcrew.data.repository.searchproduct

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.searchproduct.SearchProduct
import com.socialseller.newclothcrew.pagingsource.searchproduct.SearchProductPagingSource
import javax.inject.Inject

class ProductRepository @Inject constructor(
    private val api: ApiService
) {
    fun searchProducts(query: String): Pager<Int, SearchProduct> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { SearchProductPagingSource(api, query) }
        )
    }
}