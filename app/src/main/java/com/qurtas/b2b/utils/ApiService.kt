package com.qurtas.b2b.utils

import com.qurtas.b2b.dataclass.LoginResponseDataClass
import retrofit2.Response
import retrofit2.http.POST

interface ApiService {

    @POST("/login")
    suspend fun login(username: String): Response<LoginResponseDataClass>

}