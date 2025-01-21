package com.qurtas.b2b.authRepo

import com.qurtas.b2b.dataclass.LoginResponseDataClass
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ApiService
import com.qurtas.b2b.utils.NetworkConnectionInterceptor
import com.qurtas.b2b.utils.RetrofitInstance
import com.qurtas.b2b.utils.SafeApiCall
import com.qurtas.b2b.utils.URLs
import javax.inject.Inject

class AuthRepository @Inject constructor(networkConnectionInterceptor: NetworkConnectionInterceptor) :
    SafeApiCall() {

    private val service = RetrofitInstance.getRetrofitInstance(
        networkConnectionInterceptor, URLs.BASE_URL
    ).create(ApiService::class.java)

    suspend fun login(
        username: String
    ): ApiResult<LoginResponseDataClass> {
        return safeApiCall({
            service.login(username)
        }, "")
    }
}