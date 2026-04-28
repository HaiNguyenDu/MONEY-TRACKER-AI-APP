package com.example.moneytrackerai.core.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit

object RetrofitFactory {

    fun create(
        okHttpClient: OkHttpClient,
        baseUrl: String = ApiConstants.BASE_URL,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .build()
    }
}
