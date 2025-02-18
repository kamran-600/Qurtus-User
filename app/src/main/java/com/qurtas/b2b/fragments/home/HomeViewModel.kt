package com.qurtas.b2b.fragments.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistResponse
import com.qurtas.b2b.dataclass.BannerResponse
import com.qurtas.b2b.dataclass.ProductBySubCategoryRequest
import com.qurtas.b2b.dataclass.ProductBySubCategoryResponse
import com.qurtas.b2b.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {


    private val _banner: MutableLiveData<ApiResult<BannerResponse>> =
        MutableLiveData()
    val banner: LiveData<ApiResult<BannerResponse>> = _banner

    fun banner(accessToken: String) {
        viewModelScope.launch {
            _banner.value = ApiResult.Loading
            val response = authRepository.banner(accessToken)
            _banner.value = response
        }
    }


    private val _addRemoveWishList: MutableLiveData<ApiResult<AddOrRemoveWishlistResponse>> =
        MutableLiveData()
    val addRemoveWishListResponse: LiveData<ApiResult<AddOrRemoveWishlistResponse>> =
        _addRemoveWishList

    fun addRemoveWishList(accessToken: String, request: AddOrRemoveWishlistRequest) {
        viewModelScope.launch {
            _addRemoveWishList.value = ApiResult.Loading
            val response = authRepository.addRemoveWishList(accessToken, request)
            _addRemoveWishList.value = response
        }
    }


    private val _subCategoriProductAndSearch: MutableLiveData<ApiResult<ProductBySubCategoryResponse>> =
        MutableLiveData()
    val subCategoryProductAndSearchResponse: LiveData<ApiResult<ProductBySubCategoryResponse>> =
        _subCategoriProductAndSearch

    fun subCategoryProductAndSearch(accessToken: String, request: ProductBySubCategoryRequest) {
        viewModelScope.launch {
            _subCategoriProductAndSearch.value = ApiResult.Loading
            val response = authRepository.SubCategoryProductAndSearch(accessToken, request)
            _subCategoriProductAndSearch.value = response
        }
    }


}