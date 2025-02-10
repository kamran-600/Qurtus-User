package com.qurtas.b2b.fragments.verifyotp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.ResendOtpRequest
import com.qurtas.b2b.dataclass.ResendOtpResponseDataClass
import com.qurtas.b2b.dataclass.VerifyOtpRequest
import com.qurtas.b2b.dataclass.VerifyOtpResponseDataClass
import com.qurtas.b2b.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyOtpViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _verifyOtpResponse: MutableLiveData<ApiResult<VerifyOtpResponseDataClass>> =
        MutableLiveData()
    val verifyOtpResponse: LiveData<ApiResult<VerifyOtpResponseDataClass>> = _verifyOtpResponse


    private val _resendOtp: MutableLiveData<ApiResult<ResendOtpResponseDataClass>> =
        MutableLiveData()
    val resendOtp: LiveData<ApiResult<ResendOtpResponseDataClass>> = _resendOtp

    fun verifyOtp(verifyOtpRequest: VerifyOtpRequest) {
        viewModelScope.launch {
            _verifyOtpResponse.value = ApiResult.Loading
            val response = authRepository.verifyOtp(verifyOtpRequest)
            _verifyOtpResponse.value = response
        }
    }

    fun resendOtp(resendOtpRequest: ResendOtpRequest) {
        viewModelScope.launch {
            _resendOtp.value = ApiResult.Loading
            val response = authRepository.resendOtp(resendOtpRequest)
            _resendOtp.value = response
        }
    }
}