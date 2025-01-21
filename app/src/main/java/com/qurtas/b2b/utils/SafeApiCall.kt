package com.qurtas.b2b.utils

import org.json.JSONObject
import retrofit2.Response

open class SafeApiCall {

    suspend fun <T : Any> safeApiCall(
        call: suspend () -> Response<T>, errorMessage: String
    ): ApiResult<T> {

        return try {
            val response = call.invoke()
            if (response.isSuccessful) {
                ApiResult.Success(response.body()!!)
            } else {
                val error = response.code().toString() + " " + response.message()
                ApiResult.APIError(
                    "$error-" + errorResponse(
                        JSONObject(
                            response.errorBody()?.string() ?: ""
                        )
                    )
                )
            }

        } catch (e: Exception) {
            ApiResult.Error(Exception("$errorMessage: ${e.message}"))
        }
    }

    private fun errorResponse(obj: JSONObject): String {
        return obj.optString("message")
    }
}