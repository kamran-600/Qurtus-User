package com.qurtas.b2b.fragments.login

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.qurtas.b2b.authRepo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {
    val phoneNumber: MutableLiveData<String> = MutableLiveData("")
    val countryCode: MutableLiveData<String> = MutableLiveData("")
}