package com.qurtas.b2b.fragments.signup

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CreateAccountViewModel : ViewModel() {
    val fullName: MutableLiveData<String> = MutableLiveData("")
    val businessName: MutableLiveData<String> = MutableLiveData("")
    val mobileNumber: MutableLiveData<String> = MutableLiveData("")
    val emailId: MutableLiveData<String> = MutableLiveData("")
}