package com.socialseller.newclothcrew.pagingsource

import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.allproduct.Product
import androidx.paging.PagingSource
import androidx.paging.PagingState

class ProductPagingSource(
    private val apiService: ApiService,
    private val categoryId: Int
) : PagingSource<Int, Product>(){

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        return try {
            val page = params.key ?: 1
            val response = apiService.getProducts(categoryId, page, params.loadSize)

            LoadResult.Page(
                data = response.data.Product,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page < response.meta.pagination.pageCount) page + 1 else null
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}