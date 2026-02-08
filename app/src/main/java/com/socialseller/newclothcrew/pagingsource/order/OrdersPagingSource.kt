package com.socialseller.newclothcrew.pagingsource.order

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.socialseller.newclothcrew.data.networklayer.ApiService
import com.socialseller.newclothcrew.model.order.OrderData

//import com.socialseller.newclothcrew.model.ordelist.Order

class OrdersPagingSource(
    private val api: ApiService,
    private val status: String? = null
) : PagingSource<Int, OrderData>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, OrderData> {
        return try {
            val currentPage = params.key ?: 1
            val response = api.getOrders( status = status,currentPage, params.loadSize)
            Log.d("OrdersPagingSource", "load: $response")

            LoadResult.Page(
                data = response.data,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (response.data.isEmpty()) null else currentPage + 1
            )

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, OrderData>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}
