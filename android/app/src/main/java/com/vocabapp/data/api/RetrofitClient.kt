package com.vocabapp.data.api

import com.vocabapp.data.local.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RetrofitClient
    @Inject
    constructor(
        private val tokenManager: TokenManager,
    ) {
        companion object {
            // 模拟器访问本机用 10.0.2.2，真机需替换为实际 IP
            private const val BASE_URL = "http://10.0.2.2:3000/"
        }

        private val authInterceptor =
            Interceptor { chain ->
                val token =
                    runBlocking {
                        withTimeoutOrNull(5_000) { tokenManager.token.firstOrNull() }
                    }
                val request =
                    chain.request().newBuilder().apply {
                        token?.let {
                            addHeader("Authorization", "Bearer $it")
                        }
                    }.build()
                chain.proceed(request)
            }

        private val loggingInterceptor =
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

        private val okHttpClient =
            OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

        private val retrofit =
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

        val api: ApiService = retrofit.create(ApiService::class.java)
    }
