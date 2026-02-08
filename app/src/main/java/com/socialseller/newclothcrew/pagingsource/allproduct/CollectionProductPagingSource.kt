package com.socialseller.newclothcrew.pagingsource.allproduct

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.ProductData

class CollectionProductPagingSource(
    private val apiService: ApiService,
    private val collectionId: Int
) : PagingSource<Int, ProductData>()  {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ProductData> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getCollectionProducts(
                collectionId = collectionId,
                page = page,
                pageSize = params.loadSize
            )
            val products = response.data.products

            LoadResult.Page(
                data = products,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (products.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ProductData>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}