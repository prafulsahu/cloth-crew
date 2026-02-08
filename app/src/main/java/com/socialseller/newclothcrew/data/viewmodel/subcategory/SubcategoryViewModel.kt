package com.socialseller.newclothcrew.data.viewmodel.subcategory

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.subcategory.SubcategoryRepository
import com.socialseller.newclothcrew.model.subcategory.SubcategoryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubcategoryViewModel @Inject constructor(
    private val repository: SubcategoryRepository
) : ViewModel() {

    private val _getSubcategories = MutableLiveData<Resource<SubcategoryResponse>>()
    val getSubcategories: LiveData<Resource<SubcategoryResponse>> = _getSubcategories

    fun getSubcategories(categoryId: Int) {
        viewModelScope.launch {
            _getSubcategories.postValue(Resource.Loading)
            val result = repository.getSubcategories(categoryId)
            _getSubcategories.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )

        }
    }
}