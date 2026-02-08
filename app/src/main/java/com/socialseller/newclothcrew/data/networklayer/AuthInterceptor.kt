package com.socialseller.newclothcrew.data.networklayer

import android.content.Context
import android.content.Intent
import android.util.Log
import com.socialseller.newclothcrew.MainActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(private val preferenceManager: PreferenceManager,@ApplicationContext private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        preferenceManager.getToken()?.let { token ->
            Log.d("AuthInterceptor", "intercept: $token")
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        val response = chain.proceed(requestBuilder.build())

        // Handle expired token (401)
        if (response.code == 401) {
            Log.e("AuthInterceptor", "Token expired or invalid — redirecting to AuthActivity")
            preferenceManager.logout()
            redirectToLogin()
        }

        return response
    }

    private fun redirectToLogin() {
        // Start AuthActivity as a new task (since we’re in a background thread)
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        context.startActivity(intent)

    }
}