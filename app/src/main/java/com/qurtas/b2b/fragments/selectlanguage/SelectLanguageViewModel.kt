package com.qurtas.b2b.fragments.selectlanguage

import androidx.lifecycle.ViewModel
import com.qurtas.b2b.authRepo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SelectLanguageViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

}