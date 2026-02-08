package com.socialseller.newclothcrew.pagingsource.searchproduct

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.searchproduct.SearchProduct

class SearchProductPagingSource(
    private val api: ApiService,
    private val query: String
) : PagingSource<Int, SearchProduct>(){

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SearchProduct> {
        return try {
            val page = params.key ?: 1
            val response = api.searchProducts(page, params.loadSize, query)

            // ✅ Log the response
            Log.d("ProductPagingSource search", "Query: $query, Page: $page, Items: ${response}")

            if (response.isSuccessful) {
                val body = response.body()
                val products = body?.data ?: emptyList()
                val pagination = body?.meta?.pagination
                Log.d("ProductPagingSource search", "Query: $query, Page: $page, Items: ${response}")
                LoadResult.Page(
                    data = products,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (page < (pagination?.pageCount ?: 1)) page + 1 else null
                )

            } else {
                Log.d("ProductPagingSource search", "Query: $query, Page: $page, Items: ${response}")
                LoadResult.Error(Exception("API error: ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.d("ProductPagingSource search", "load: ${e.message}")
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, SearchProduct>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }

}