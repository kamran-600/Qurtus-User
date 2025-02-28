package com.qurtas.b2b.fragments.category

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.AllProduct
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.dataclass.ProductBrandListResponse
import com.qurtas.b2b.dataclass.ProductDetailsRequest
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.dataclass.ProductHistoryClearAllResponse
import com.qurtas.b2b.dataclass.RecommendedResponse
import com.qurtas.b2b.dataclass.SubCategoryRequest
import com.qurtas.b2b.dataclass.SubCategoryResponse
import com.qurtas.b2b.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategorySubCategoryViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _allCategoryListResponse: MutableLiveData<ApiResult<CategoryResponse>> =
        MutableLiveData()
    val allCategoryListResponse: LiveData<ApiResult<CategoryResponse>> = _allCategoryListResponse

    fun getCategoryList(accessToken: String) {
        viewModelScope.launch {
            _allCategoryListResponse.value = ApiResult.Loading
            val response = authRepository.getCategoryList(accessToken)
            _allCategoryListResponse.value = response
        }
    }

    private val _recommendedProduct: MutableLiveData<ApiResult<RecommendedResponse>> =
        MutableLiveData()
    val recommenedProductData: LiveData<ApiResult<RecommendedResponse>> = _recommendedProduct

    fun hitRecommendedProduct(accessToken: String) {
        viewModelScope.launch {
            _recommendedProduct.value = ApiResult.Loading
            val response = authRepository.hitRecommendProduct(accessToken)
            _recommendedProduct.value = response
        }
    }

    private val _allProduct: MutableLiveData<ApiResult<RecommendedResponse>> =
        MutableLiveData()
    val allProductData: LiveData<ApiResult<RecommendedResponse>> = _allProduct

    fun hitAllProduct(accessToken: String) {
        viewModelScope.launch {
            _allProduct.value = ApiResult.Loading
            val response = authRepository.hitAllProduct(accessToken, AllProduct(search = ""))
            _allProduct.value = response
        }
    }


    private val _allSubCategoryListResponse: MutableLiveData<ApiResult<SubCategoryResponse>> =
        MutableLiveData()
    val allSubCategoryListResponse: LiveData<ApiResult<SubCategoryResponse>> =
        _allSubCategoryListResponse

    fun getSubCategoryList(accessToken: String, request: SubCategoryRequest) {
        viewModelScope.launch {
            _allSubCategoryListResponse.value = ApiResult.Loading
            val response = authRepository.getSubCategoryList(accessToken, request)
            _allSubCategoryListResponse.value = response
        }
    }

    //M4 api

    private val _productDetailsResponse: MutableLiveData<ApiResult<ProductDetailsResponse>> =
        MutableLiveData()
    val productDetailsResponse: LiveData<ApiResult<ProductDetailsResponse>> =
        _productDetailsResponse

    fun productDetailsHitApi(accessToken: String, request: ProductDetailsRequest) {
        viewModelScope.launch {
            _productDetailsResponse.value = ApiResult.Loading
            val response = authRepository.productDetails(accessToken, request)
            _productDetailsResponse.value = response
        }
    }


    private val _brandListResponse: MutableLiveData<ApiResult<ProductBrandListResponse>> =
        MutableLiveData()
    val brandListResponse: LiveData<ApiResult<ProductBrandListResponse>> =
        _brandListResponse

    fun brandListHitApi(accessToken: String) {
        viewModelScope.launch {
            _brandListResponse.value = ApiResult.Loading
            val response = authRepository.brandList(accessToken)
            _brandListResponse.value = response
        }
    }


}