package com.qurtas.b2b.utils

import android.content.Context
import android.net.ConnectivityManager
import android.util.Log
import com.qurtas.b2b.R
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class NetworkConnectionInterceptor(context: Context) : Interceptor {

    private val applicationContext = context.applicationContext
    override fun intercept(chain: Interceptor.Chain): Response {

        if (!isInternetAvailable())
            throw NoInternetException(applicationContext.getString(R.string.s_make_sure_you_have_an_active_data_connection))

        Log.e("Request", chain.request().url.toString())
        val response: Response?

        val request = chain.request().newBuilder()
        request.addHeader("language", SharedPreference.get(applicationContext).selectedLanguage)

        try {

            response = chain.proceed(request.build())
        } catch (e: Exception) {
            throw NoInternetException(applicationContext.getString(R.string.s_make_sure_you_have_an_active_data_connection))
        }
        return response
    }

    @Suppress("DEPRECATION")
    private fun isInternetAvailable(): Boolean {
        val connectivityManager =
            applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        connectivityManager.activeNetworkInfo.also {
            return it != null && it.isConnected
        }
    }
}

class NoInternetException(e: String) : IOException(e)