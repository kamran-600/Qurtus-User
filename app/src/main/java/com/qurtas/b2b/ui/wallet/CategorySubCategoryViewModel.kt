package com.qurtas.b2b.ui.wallet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.ResendOtpResponseDataClass
import com.qurtas.b2b.dataclass.VerifyOtpRequest
import com.qurtas.b2b.dataclass.CategoryResponse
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
}