package com.qurtas.b2b.fragments.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.LoginResponseDataClass
import com.qurtas.b2b.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginResponse: MutableLiveData<ApiResult<LoginResponseDataClass>> =
        MutableLiveData()
    val loginResponse: LiveData<ApiResult<LoginResponseDataClass>> = _loginResponse

    private val _error: MutableLiveData<String?> = MutableLiveData()
    val error: LiveData<String?> = _error

    private val _loading: MutableLiveData<Boolean> = MutableLiveData()
    val loading: LiveData<Boolean> = _loading

    fun login(loginRequest: LoginRequest) {
        viewModelScope.launch {
            _loading.value = true
            val response = authRepository.login(loginRequest)
            _loginResponse.value = response
        }
    }
}
