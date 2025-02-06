package com.qurtas.b2b.fragments.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.dataclass.RegisterUserRequest
import com.qurtas.b2b.dataclass.RegisterUserResponseDataClass
import com.qurtas.b2b.dataclass.SocialSignUpRequest
import com.qurtas.b2b.dataclass.SocialSignUpResponseDataClass
import com.qurtas.b2b.dataclass.UploadImageResponseDataClass
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.FileUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class RegisterUserViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _registerUserResponse: MutableLiveData<ApiResult<RegisterUserResponseDataClass>> =
        MutableLiveData()
    val registerUserResponse: LiveData<ApiResult<RegisterUserResponseDataClass>> =
        _registerUserResponse

    private val _uploadDocumentsResponse: MutableLiveData<ApiResult<UploadImageResponseDataClass>> =
        MutableLiveData()
    val uploadDocumentsResponse: LiveData<ApiResult<UploadImageResponseDataClass>> =
        _uploadDocumentsResponse



    fun uploadFileToDb(filePaths: String) {
        val fileParts = FileUtils.createFileParts(filePaths)
        viewModelScope.launch(Dispatchers.IO) {
            val response = authRepository.uploadBusinessDocumentsToDB(fileParts)
            _uploadDocumentsResponse.postValue(response)
        }
    }

    fun uploadFileApi(filePart : MultipartBody.Part) {

        viewModelScope.launch(Dispatchers.IO) {
            val response = authRepository.uploadBusinessDocumentsToDB(filePart)
            _uploadDocumentsResponse.postValue(response)
        }
    }

    fun registerUser(registerUserRequest: RegisterUserRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = authRepository.registerUser(registerUserRequest)
            _registerUserResponse.postValue(response)
        }
    }


    private val _socialSignupResponse: MutableLiveData<ApiResult<SocialSignUpResponseDataClass>> =
        MutableLiveData()
    val socialSignupResponse: LiveData<ApiResult<SocialSignUpResponseDataClass>> =
        _socialSignupResponse

    fun socialSignUp(socialSignUpRequest: SocialSignUpRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = authRepository.socialSignup(socialSignUpRequest)
            _socialSignupResponse.postValue(response)
        }
    }
}