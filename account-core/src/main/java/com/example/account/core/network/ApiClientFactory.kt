package com.example.account.core.network

import android.util.Log
import com.example.account.core.data.model.DomainToken
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class ApiClientFactory(
    private val tokenProvider: suspend () -> DomainToken?,
    private val refreshTokenAction: suspend () -> DomainToken?
) {
    fun create(baseUrl: String): Retrofit {
        val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val authInterceptor = Interceptor { chain ->
            val original: Request = chain.request()
            val token = runBlocking { tokenProvider() }
            val requestWithAuth = if (token?.accessToken != null) {
                original.newBuilder()
                    .header("Authorization", "Bearer ${token.accessToken}")
                    .build()
            } else original

            var response: Response = chain.proceed(requestWithAuth)
            if (response.code == 401) {
                response.close()
                val refreshed = runBlocking { refreshTokenAction() }
                val retryToken = refreshed?.accessToken
                if (retryToken != null) {
                    val retryReq = original.newBuilder()
                        .header("Authorization", "Bearer $retryToken")
                        .build()
                    response = chain.proceed(retryReq)
                } else {
                    response = chain.proceed(original)
                }
            }
            response
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logger)
            .addInterceptor(authInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }
}
