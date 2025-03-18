package com.qurtas.b2b.ui.m4.wallet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentRequest
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentResponse
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.dataclass.AddMoneyWalletRequest
import com.qurtas.b2b.dataclass.AddMoneyWalletResponse
import com.qurtas.b2b.dataclass.GeneratePdfResponse
import com.qurtas.b2b.dataclass.WalletTransactionResponse
import com.qurtas.b2b.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _addMoneyWalletResponse: MutableLiveData<ApiResult<AddMoneyWalletResponse>> =
        MutableLiveData()
    val addMoneyWalletResponse: LiveData<ApiResult<AddMoneyWalletResponse>> =
        _addMoneyWalletResponse

    fun addMoneyWallet(accessToken: String, request: AddMoneyWalletRequest) {
        viewModelScope.launch {
            _addMoneyWalletResponse.value = ApiResult.Loading
            val response = authRepository.addMoneyWallet(accessToken, request)
            _addMoneyWalletResponse.value = response
        }
    }


    private val _addMoneyCompletePaymentResponse: MutableLiveData<ApiResult<AddMoneyCompletePaymentResponse>> =
        MutableLiveData()
    val addMoneyCompletePaymentResponse: LiveData<ApiResult<AddMoneyCompletePaymentResponse>> =
        _addMoneyCompletePaymentResponse

    fun addMoneyCompletePayment(accessToken: String, request: AddMoneyCompletePaymentRequest) {
        viewModelScope.launch {
            _addMoneyCompletePaymentResponse.value = ApiResult.Loading
            val response = authRepository.addMoneyCompletePayment(accessToken, request)
            _addMoneyCompletePaymentResponse.value = response
        }
    }


    private val _walletTransactionResponse: MutableLiveData<ApiResult<WalletTransactionResponse>> =
        MutableLiveData()
    val walletTransactionResponse: LiveData<ApiResult<WalletTransactionResponse>> =
        _walletTransactionResponse

    fun walletTransaction(accessToken: String) {
        viewModelScope.launch {
            _walletTransactionResponse.value = ApiResult.Loading
            val response = authRepository.walletTransaction(accessToken)
            _walletTransactionResponse.value = response
        }
    }


    private val _generatePdfResponse: MutableLiveData<ApiResult<GeneratePdfResponse>> =
        MutableLiveData()
    val generatePdfResponse: LiveData<ApiResult<GeneratePdfResponse>> =
        _generatePdfResponse

    fun generatePdf(accessToken: String) {
        viewModelScope.launch {
            _generatePdfResponse.value = ApiResult.Loading
            val response = authRepository.generatePdf(accessToken)
            _generatePdfResponse.value = response
        }
    }
}