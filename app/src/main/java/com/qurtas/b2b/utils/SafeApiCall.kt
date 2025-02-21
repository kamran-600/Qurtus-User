package com.qurtas.b2b.utils

import org.json.JSONObject
import retrofit2.Response

open class SafeApiCall {

    suspend fun <T : Any> safeApiCall(
        call: suspend () -> Response<T>, errorMessage: String
    ): ApiResult<T> {

        return try {

            val response = call.invoke()
            if (response.isSuccessful && response.body() != null) {
                ApiResult.Success(response.body()!!)
            } else if (response.errorBody() != null) {
                val jsonError =
                    response.errorBody()?.charStream()?.readText()?.let { JSONObject(it) }
                val error = jsonError?.getString("message").toString()
                ApiResult.APIError(error)
            } else {
                ApiResult.Error(Exception("$errorMessage: ${response.message()}"))
            }

        } catch (e: Exception) {
            ApiResult.Error(Exception("$errorMessage: ${e.message}"))
        }
    }
}