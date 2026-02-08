package com.socialseller.newclothcrew.data.viewmodel.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.CategoryUiState
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.home.CategoryRepository
import com.socialseller.newclothcrew.model.home.category.CategoryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repository: CategoryRepository
) : ViewModel() {

    private val _categoriesResult = MutableLiveData<CategoryUiState>()
    val categoriesResult: LiveData<CategoryUiState> = _categoriesResult

    private var isDataLoaded = false

    fun fetchCategories(forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) return   // ✅ prevents duplicate call
        viewModelScope.launch {
            _categoriesResult.value = CategoryUiState.Loading
            val result = repository.getCategories()
            _categoriesResult.postValue(
                result.fold(
                    onSuccess = {
                        Log.d("CategoryViewModel", "fetchCategories: ${it.data}")
                        isDataLoaded = true
                        CategoryUiState.Success(it.data,it.banner)
                    },
                    onFailure = { CategoryUiState.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

}