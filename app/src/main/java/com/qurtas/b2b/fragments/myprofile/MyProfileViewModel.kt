package com.qurtas.b2b.fragments.myprofile

import androidx.lifecycle.ViewModel
import com.qurtas.b2b.authRepo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor(private val repository: AuthRepository): ViewModel() {

}