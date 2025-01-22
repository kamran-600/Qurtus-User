package com.qurtas.b2b.fragments.category

import androidx.lifecycle.ViewModel
import com.qurtas.b2b.authRepo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {
    // TODO: Implement the ViewModel
}