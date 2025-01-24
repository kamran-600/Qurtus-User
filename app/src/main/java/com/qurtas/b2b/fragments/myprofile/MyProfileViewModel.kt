package com.qurtas.b2b.fragments.myprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.LogoutResponseDataClass
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.QurtasConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {

    private val _logoutResponse: MutableLiveData<ApiResult<LogoutResponseDataClass>> =
        MutableLiveData()
    val logoutResponse: LiveData<ApiResult<LogoutResponseDataClass>> = _logoutResponse


    fun logoutUser() {
        viewModelScope.launch {
            _logoutResponse.value = ApiResult.Loading
            val response =
                repository.logoutUser("Bearer ${Prefs.getString(QurtasConstants.ACCESS_TOKEN, "")}")
            _logoutResponse.value = response
        }
    }
}